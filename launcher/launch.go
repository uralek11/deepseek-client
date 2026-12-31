package main

import (
	"bufio"
	"context"
	"encoding/json"
	"errors"
	"fmt"
	"io"
	"os"
	"os/exec"
	"path/filepath"
	"runtime"
	"strconv"
	"strings"
	"sync"
	"time"
)

var stageNames = []string{"java", "minecraft", "fabric", "libraries", "assets", "mods", "launch"}

type Status struct {
	Stage    string       `json:"stage"`
	StageIdx int          `json:"stageIdx"`
	Percent  float64      `json:"percent"`
	Message  string       `json:"message"`
	Crash    *CrashReport `json:"crash,omitempty"`
	Quit     bool         `json:"quit"`
	Busy     bool         `json:"busy"`
	Running  bool         `json:"running"`
	Error    string       `json:"error"`
	PID      int          `json:"pid"`
}

type App struct {
	paths    Paths
	cfg      *configStore
	logs     *logHub
	mu       sync.Mutex
	status   Status
	cancel   context.CancelFunc
	game     *exec.Cmd
	stopping bool
	stopAt   *time.Timer
}

func (a *App) getStatus() Status {
	a.mu.Lock()
	defer a.mu.Unlock()
	return a.status
}

func (a *App) update(f func(s *Status)) {
	a.mu.Lock()
	f(&a.status)
	a.mu.Unlock()
}

func (a *App) setStage(idx int, msg string) {
	a.update(func(s *Status) {
		s.StageIdx, s.Stage, s.Message = idx, stageNames[idx], msg
		s.Percent = float64(idx) / float64(len(stageNames)) * 100
	})
}

func (a *App) setProgress(idx int, frac float64, msg string) {
	a.update(func(s *Status) {
		s.StageIdx, s.Stage = idx, stageNames[idx]
		if msg != "" {
			s.Message = msg
		}
		s.Percent = (float64(idx) + frac) / float64(len(stageNames)) * 100
	})
}

func (a *App) startLaunch() error {
	a.mu.Lock()
	if a.status.Busy || a.status.Running {
		a.mu.Unlock()
		return errors.New("already running")
	}
	ctx, cancel := context.WithCancel(context.Background())
	a.cancel = cancel
	a.status = Status{Busy: true, Message: "…"}
	a.stopping = false
	a.mu.Unlock()
	go func() {
		err := a.run(ctx)
		a.update(func(s *Status) {
			s.Busy = false
			if err != nil {
				if errors.Is(err, context.Canceled) {
					s.Error, s.Message = "", "cancelled"
				} else {
					s.Error = err.Error()
				}
			}
		})
		if err != nil && !errors.Is(err, context.Canceled) {
			a.logs.add("ERROR: %v", err)
		}
	}()
	return nil
}

func (a *App) cancelLaunch() {
	a.mu.Lock()
	c := a.cancel
	a.mu.Unlock()
	if c != nil {
		c()
	}
}

func (a *App) run(ctx context.Context) error {
	s := a.cfg.get()
	if !validNick(s.Nick) {
		return errors.New("invalid nickname (3-16 chars: letters, digits, _)")
	}
	log := a.logs.add
	log("=== Launch: Minecraft %s, Fabric %s, player %s ===", s.MCVersion, s.Loader, s.Nick)

	// 1. Java
	a.setStage(0, "")
	need := 25
	javaPath, jv := findJava(s.JavaPath, a.paths, need)
	if javaPath == "" {
		log("Java %d not found, downloading Temurin…", need)
		if err := installJava(ctx, a.paths, need, func(m string) { a.update(func(st *Status) { st.Message = m }) }); err != nil {
			return fmt.Errorf("Java %d is required and could not be installed: %w", need, err)
		}
		javaPath, jv = findJava(s.JavaPath, a.paths, need)
		if javaPath == "" {
			return fmt.Errorf("Java %d installation failed", need)
		}
	}
	log("Java %d: %s", jv, javaPath)

	// 2. Minecraft
	a.setStage(1, "")
	vanilla, err := fetchVersionJSON(ctx, a.paths, s.MCVersion, log)
	if err != nil {
		return err
	}
	if m := vanilla.JavaVersion.MajorVersion; m > jv {
		return fmt.Errorf("Minecraft %s needs Java %d, found %d", s.MCVersion, m, jv)
	}
	clientJar := filepath.Join(a.paths.Versions, s.MCVersion, s.MCVersion+".jar")
	if err := downloadFile(ctx, vanilla.Downloads.Client.URL, clientJar, vanilla.Downloads.Client.SHA1, vanilla.Downloads.Client.Size, nil); err != nil {
		return err
	}

	// 3. Fabric
	a.setStage(2, "")
	fabric, fabricID, err := fetchFabricProfile(ctx, a.paths, s.MCVersion, s.Loader)
	if err != nil {
		return err
	}
	ver := mergeVersions(vanilla, fabric)
	log("Profile: %s (main class %s)", fabricID, ver.MainClass)

	features := map[string]bool{"has_custom_resolution": !s.Fullscreen && s.Width > 0, "is_quick_play_multiplayer": s.Server != "", "has_quick_plays_support": s.Server != ""}

	// 4. Libraries
	a.setStage(3, "")
	nativesDir := filepath.Join(a.paths.Natives, s.MCVersion)
	_ = os.MkdirAll(nativesDir, 0o755)
	var jobs []fileJob
	var classpath []string
	var nativeJars []string
	for _, l := range ver.Libraries {
		for _, lf := range libraryFiles(l, a.paths.Libraries, features) {
			jobs = append(jobs, lf.Job)
			if lf.Classpt {
				classpath = append(classpath, lf.Job.Dest)
			}
			if lf.Native {
				nativeJars = append(nativeJars, lf.Job.Dest)
			}
		}
	}
	err = downloadAll(ctx, jobs, 12, func(d, t int) {
		a.setProgress(3, float64(d)/float64(t), fmt.Sprintf("%d / %d", d, t))
	})
	if err != nil {
		return err
	}
	for _, nj := range nativeJars {
		if err := extractNatives(nj, nativesDir); err != nil {
			log("WARNING: natives %s: %v", filepath.Base(nj), err)
		}
	}
	classpath = append(classpath, clientJar)

	// 5. Assets
	a.setStage(4, "")
	if err := a.ensureAssets(ctx, ver); err != nil {
		return err
	}

	// 6. Mods
	a.setStage(5, "")
	src, err := ensureMods(ctx, a.paths, s.MCVersion, s.ClientJar, log)
	if err != nil {
		return err
	}
	if src != "" && src != s.ClientJar {
		cur := a.cfg.get()
		cur.ClientJar = src
		_ = a.cfg.set(cur)
	}

	// 7. Launch
	a.setStage(6, "")
	if s.AutoRam {
		adv := recommendRAM(totalRAMMB(), enabledModCount(a.paths), "ru")
		log("Smart RAM: %d MB (installed %d MB)", adv.RecMB, totalRAMMB())
		s.RamMB = adv.RecMB
	}
	if err := applyGameOptions(a.paths, s); err != nil {
		log("WARNING: options.txt: %v", err)
	}
	if !s.NoOptJvm {
		applyPerfOptions(a.paths.Root)
	}
	vcache.flush()
	args := buildArgs(ver, s, a.paths, features, classpath, nativesDir, fabricID)
	log("Command: java %s", redactArgs(args))
	cmd := exec.Command(javaPath, args...)
	cmd.Dir = a.paths.Root
	hideWindow(cmd)
	stdout, _ := cmd.StdoutPipe()
	stderr, _ := cmd.StderrPipe()
	log("Starting game…")
	if err := cmd.Start(); err != nil {
		return err
	}
	a.superviseGame(cmd, stdout, stderr, log)
	if s.CloseOnLaunch {
		time.AfterFunc(8*time.Second, a.quit)
	}
	return nil
}

func pump(r io.Reader, f func(string)) {
	sc := bufio.NewScanner(r)
	sc.Buffer(make([]byte, 1<<20), 1<<20)
	for sc.Scan() {
		f(sc.Text())
	}
}

func (a *App) ensureAssets(ctx context.Context, ver *VersionJSON) error {
	if ver.AssetIndex.ID == "" {
		return nil
	}
	idxPath := filepath.Join(a.paths.Assets, "indexes", ver.AssetIndex.ID+".json")
	if err := downloadFile(ctx, ver.AssetIndex.URL, idxPath, ver.AssetIndex.SHA1, ver.AssetIndex.Size, nil); err != nil {
		return err
	}
	raw, err := os.ReadFile(idxPath)
	if err != nil {
		return err
	}
	var idx struct {
		Objects map[string]struct {
			Hash string `json:"hash"`
			Size int64  `json:"size"`
		} `json:"objects"`
	}
	if err := json.Unmarshal(raw, &idx); err != nil {
		return err
	}
	seen := map[string]bool{}
	var jobs []fileJob
	for _, o := range idx.Objects {
		if seen[o.Hash] {
			continue
		}
		seen[o.Hash] = true
		p := o.Hash[:2] + "/" + o.Hash
		jobs = append(jobs, fileJob{"https://resources.download.minecraft.net/" + p, filepath.Join(a.paths.Assets, "objects", filepath.FromSlash(p)), o.Hash, o.Size})
	}
	return downloadAll(ctx, jobs, 16, func(d, t int) {
		a.setProgress(4, float64(d)/float64(t), fmt.Sprintf("%d / %d", d, t))
	})
}

func extractNatives(jar, dest string) error {
	if nativesUpToDate(jar, dest) {
		return nil
	}
	if err := unzipFiltered(jar, dest); err != nil {
		return err
	}
	markNatives(jar, dest)
	return nil
}

func buildArgs(ver *VersionJSON, s Settings, p Paths, features map[string]bool, classpath []string, nativesDir, fabricID string) []string {
	sep := string(os.PathListSeparator)
	vars := map[string]string{
		"auth_player_name": s.Nick, "version_name": fabricID, "game_directory": p.Root, "assets_root": p.Assets,
		"assets_index_name": ver.AssetIndex.ID, "auth_uuid": offlineUUID(s.Nick), "auth_access_token": "0", "clientid": "0",
		"auth_xuid": "0", "user_type": "legacy", "version_type": firstNonEmpty(ver.Type, "release"),
		"resolution_width": strconv.Itoa(s.Width), "resolution_height": strconv.Itoa(s.Height),
		"natives_directory": nativesDir, "launcher_name": launcherName, "launcher_version": launcherVersion,
		"classpath": strings.Join(classpath, sep), "classpath_separator": sep, "library_directory": p.Libraries,
		"user_properties": "{}", "auth_session": "0", "game_assets": p.Assets, "quickPlayMultiplayer": s.Server,
		"quickPlayPath": filepath.Join(p.Root, "quickPlay", "log.json"),
	}
	var jvm []string
	if s.NoOptJvm {
		jvm = append(jvm, fmt.Sprintf("-Xms%dM", minInt(s.RamMB, 1024)), fmt.Sprintf("-Xmx%dM", s.RamMB))
	} else {
		jvm = append(jvm, fmt.Sprintf("-Xms%dM", heapStartMB(s.RamMB)), fmt.Sprintf("-Xmx%dM", s.RamMB))
		jvm = append(jvm, optimizedJVM(p.Cache)...)
	}
	jvm = append(jvm, strings.Fields(s.JvmArgs)...)
	jvm = append(jvm, "-Ddeepseek.home="+p.Data, "-Dminecraft.launcher.brand="+launcherName, "-Dminecraft.launcher.version="+launcherVersion)
	mojangJVM := expandArgs(ver.Arguments.JVM, features)
	game := expandArgs(ver.Arguments.Game, features)
	if ver.MinecraftArguments != "" && len(game) == 0 {
		game = strings.Fields(ver.MinecraftArguments)
	}
	if len(mojangJVM) == 0 {
		mojangJVM = []string{"-Djava.library.path=${natives_directory}", "-cp", "${classpath}"}
	}
	out := append(jvm, substitute(mojangJVM, vars)...)
	out = append(out, ver.MainClass)
	out = append(out, substitute(game, vars)...)
	if s.Fullscreen {
		out = append(out, "--fullscreen")
	}
	return out
}

// substitute replaces ${vars}; arguments with unknown variables are dropped together with their flag.
func substitute(in []string, vars map[string]string) []string {
	var out []string
	for _, a := range in {
		for k, v := range vars {
			a = strings.ReplaceAll(a, "${"+k+"}", v)
		}
		if strings.Contains(a, "${") || (a == "" && len(out) > 0 && strings.HasPrefix(out[len(out)-1], "--") && !strings.Contains(out[len(out)-1], "=")) {
			if n := len(out); n > 0 && strings.HasPrefix(out[n-1], "--") && !strings.Contains(out[n-1], "=") {
				out = out[:n-1]
			}
			continue
		}
		out = append(out, a)
	}
	return out
}

func firstNonEmpty(a, b string) string {
	if a != "" {
		return a
	}
	return b
}

func minInt(a, b int) int {
	if a < b {
		return a
	}
	return b
}

var _ = runtime.GOOS

// stopGrace is how long the game may keep running after Minecraft printed "Stopping!".
var stopGrace = 7 * time.Second

// superviseGame owns the game process: it streams its output, notices the exit (by Wait AND by polling the
// process), and makes sure the "running" state can never get stuck.
func (a *App) superviseGame(cmd *exec.Cmd, stdout, stderr io.Reader, log func(string, ...any)) {
	started := time.Now()
	pid := cmd.Process.Pid
	a.update(func(st *Status) { st.Running, st.PID, st.Message, st.Percent, st.Crash = true, pid, "", 100, nil })
	a.mu.Lock()
	a.game = cmd
	a.mu.Unlock()
	var tailMu sync.Mutex
	var tail []string
	onLine := func(l string) {
		log("[game] %s", l)
		tailMu.Lock()
		tail = append(tail, l)
		if len(tail) > 400 {
			tail = tail[len(tail)-300:]
		}
		tailMu.Unlock()
		// Minecraft prints "Stopping!" when its window is closed. Client threads can keep the JVM alive after
		// that, so end the process ourselves a few seconds later.
		if strings.HasSuffix(strings.TrimSpace(l), "]: Stopping!") {
			a.mu.Lock()
			if a.stopAt != nil {
				a.stopAt.Stop()
			}
			a.stopAt = time.AfterFunc(stopGrace, func() { a.killGame("window closed, process still alive") })
			a.mu.Unlock()
		}
	}
	go pump(stdout, onLine)
	go pump(stderr, onLine)
	var once sync.Once
	done := make(chan struct{})
	finish := func(code int, how string) {
		once.Do(func() {
			close(done)
			log("Game exited with code %d (%s)", code, how)
			a.mu.Lock()
			wasStopped := a.stopping
			a.game = nil
			if a.stopAt != nil {
				a.stopAt.Stop()
				a.stopAt = nil
			}
			a.mu.Unlock()
			var rep *CrashReport
			if code != 0 && !wasStopped {
				tailMu.Lock()
				tl := append([]string(nil), tail...)
				tailMu.Unlock()
				rep = analyzeCrash(a.paths, started, code, tl)
			}
			a.update(func(st *Status) {
				st.Running, st.PID = false, 0
				if rep != nil {
					st.Crash = rep
					st.Error = rep.Title
				}
			})
			if rep != nil {
				log("CRASH: %s | %s | %s", rep.Title, rep.Cause, rep.Fix)
			}
		})
	}
	go func() {
		err := cmd.Wait()
		code := 0
		if ee, ok := err.(*exec.ExitError); ok {
			code = ee.ExitCode()
		} else if err != nil {
			code = -1
		}
		finish(code, "wait")
	}()
	go func() { // safety net: Wait() can stay blocked, so look at the process itself
		t := time.NewTicker(1500 * time.Millisecond)
		defer t.Stop()
		for {
			select {
			case <-done:
				return
			case <-t.C:
				if !processAlive(pid) {
					time.Sleep(700 * time.Millisecond) // give Wait() the chance to report the real exit code
					finish(0, "process gone")
					return
				}
			}
		}
	}()
}

// killGame ends the game process tree (Stop button and exit watchdog).
func (a *App) killGame(reason string) {
	a.mu.Lock()
	c := a.game
	a.stopping = true
	a.mu.Unlock()
	if c == nil || c.Process == nil {
		a.update(func(s *Status) { s.Running, s.PID = false, 0 })
		return
	}
	a.logs.add("Stopping game process (%s)", reason)
	killTree(c)
	go func() { // if the OS did not report the exit, do not leave the UI in "running"
		time.Sleep(2500 * time.Millisecond)
		a.mu.Lock()
		still := a.game == c
		a.mu.Unlock()
		if still {
			a.update(func(s *Status) { s.Running, s.PID = false, 0 })
		}
	}()
}

// quit closes the launcher window and the launcher itself (used by "close after launch").
func (a *App) quit() {
	a.update(func(s *Status) { s.Quit = true })
	a.logs.add("Closing launcher (close after launch)")
	closeWindow()
	time.AfterFunc(2500*time.Millisecond, func() { os.Exit(0) })
}

// redactArgs prints the java command line without secrets.
func redactArgs(args []string) string {
	out := make([]string, len(args))
	for i, a := range args {
		out[i] = a
		if i > 0 && args[i-1] == "--accessToken" {
			out[i] = "***"
		}
	}
	return strings.Join(out, " ")
}

// applyGameOptions writes the settings that the game only reads from options.txt (full screen).
func applyGameOptions(p Paths, s Settings) error {
	_ = os.MkdirAll(filepath.Join(p.Root, "quickPlay"), 0o755)
	path := filepath.Join(p.Root, "options.txt")
	want := "fullscreen:" + strconv.FormatBool(s.Fullscreen)
	b, err := os.ReadFile(path)
	if err != nil {
		return os.WriteFile(path, []byte(want+"\n"), 0o644)
	}
	lines := strings.Split(strings.ReplaceAll(string(b), "\r\n", "\n"), "\n")
	found := false
	for i, l := range lines {
		if strings.HasPrefix(l, "fullscreen:") {
			lines[i], found = want, true
		}
	}
	if !found {
		if n := len(lines); n > 0 && lines[n-1] == "" {
			lines = append(lines[:n-1], want, "")
		} else {
			lines = append(lines, want)
		}
	}
	return os.WriteFile(path, []byte(strings.Join(lines, "\n")), 0o644)
}
