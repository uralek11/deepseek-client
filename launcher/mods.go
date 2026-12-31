package main

import (
	"context"
	"fmt"
	"io"
	"net/url"
	"os"
	"path/filepath"
	"sort"
	"strings"
	"time"
)

type modInfo struct {
	Name    string `json:"name"`
	Size    int64  `json:"size"`
	Enabled bool   `json:"enabled"`
	Core    bool   `json:"core"`
}

func listMods(p Paths) []modInfo {
	var out []modInfo
	entries, _ := os.ReadDir(p.Mods)
	for _, e := range entries {
		n := e.Name()
		low := strings.ToLower(n)
		if e.IsDir() || !(strings.HasSuffix(low, ".jar") || strings.HasSuffix(low, ".jar.disabled")) {
			continue
		}
		st, err := e.Info()
		if err != nil {
			continue
		}
		out = append(out, modInfo{Name: n, Size: st.Size(), Enabled: strings.HasSuffix(low, ".jar"),
			Core: strings.HasPrefix(low, "deepseek-client")})
	}
	sort.Slice(out, func(i, j int) bool { return out[i].Name < out[j].Name })
	return out
}

func safeModName(name string) (string, error) {
	name = filepath.Base(name)
	low := strings.ToLower(name)
	if name == "." || name == ".." || !(strings.HasSuffix(low, ".jar") || strings.HasSuffix(low, ".jar.disabled")) {
		return "", fmt.Errorf("invalid mod file name")
	}
	return name, nil
}

func toggleMod(p Paths, name string) error {
	name, err := safeModName(name)
	if err != nil {
		return err
	}
	src := filepath.Join(p.Mods, name)
	var dst string
	if strings.HasSuffix(strings.ToLower(name), ".disabled") {
		dst = strings.TrimSuffix(src, filepath.Ext(src))
	} else {
		dst = src + ".disabled"
	}
	return os.Rename(src, dst)
}

func deleteMod(p Paths, name string) error {
	name, err := safeModName(name)
	if err != nil {
		return err
	}
	if isCoreModName(name) {
		return fmt.Errorf("deepseek-client is the client itself and cannot be removed here - disable it instead")
	}
	return os.Remove(filepath.Join(p.Mods, name))
}

func isCoreModName(name string) bool {
	return strings.HasPrefix(strings.ToLower(strings.TrimSuffix(name, ".disabled")), "deepseek-client")
}

func saveUploadedMod(p Paths, name string, r io.Reader) error {
	name, err := safeModName(name)
	if err != nil {
		return err
	}
	dst := filepath.Join(p.Mods, name)
	if low := strings.ToLower(name); strings.HasPrefix(low, "deepseek-client") && strings.HasSuffix(low, ".jar") {
		old, _ := filepath.Glob(filepath.Join(p.Mods, "deepseek-client-*.jar*"))
		for _, o := range old {
			os.Remove(o)
		}
	}
	tmp := dst + ".part"
	f, err := os.Create(tmp)
	if err != nil {
		return err
	}
	if _, err := io.Copy(f, io.LimitReader(r, 512<<20)); err != nil {
		f.Close()
		os.Remove(tmp)
		return err
	}
	f.Close()
	return os.Rename(tmp, dst)
}

// findClientJar looks for the newest deepseek-client-*.jar. It does not matter where the launcher .exe lives:
// besides the exe folder it checks the remembered location, the project's output\mods, Desktop, Downloads,
// Documents (plain and inside OneDrive) and their sub folders called "deepseek..." / "дипсик...".
func findClientJar(remembered string) string {
	exe, _ := os.Executable()
	base := filepath.Dir(exe)
	cwd, _ := os.Getwd()
	home, _ := os.UserHomeDir()
	var roots []string
	add := func(d string) {
		if d != "" {
			roots = append(roots, d)
		}
	}
	if remembered != "" {
		add(filepath.Dir(remembered))
		if st, err := os.Stat(remembered); err == nil && !st.IsDir() {
			roots = append(roots, "") // handled below via direct candidate
		}
	}
	for _, b := range []string{base, cwd} {
		for d, n := b, 0; d != "" && n < 4; n++ {
			add(d)
			nd := filepath.Dir(d)
			if nd == d {
				break
			}
			d = nd
		}
	}
	add(`C:\DeepSeek-Client`)
	var wide []string
	for _, h := range []string{home, os.Getenv("OneDrive"), filepath.Join(home, "OneDrive")} {
		if h == "" {
			continue
		}
		for _, f := range []string{"Desktop", "Downloads", "Documents", "Рабочий стол", "Загрузки"} {
			wide = append(wide, filepath.Join(h, f))
		}
	}
	for _, w := range wide {
		add(w)
		es, _ := os.ReadDir(w)
		for _, e := range es {
			n := strings.ToLower(e.Name())
			if e.IsDir() && (strings.Contains(n, "deepseek") || strings.Contains(n, "дипсик")) {
				add(filepath.Join(w, e.Name()))
			}
		}
	}
	var best string
	var bestTime int64
	seen := map[string]bool{}
	consider := func(f string) {
		low := strings.ToLower(filepath.Base(f))
		if seen[f] || strings.HasSuffix(low, "-sources.jar") || strings.HasSuffix(low, "-dev.jar") || strings.HasSuffix(low, "-javadoc.jar") {
			return
		}
		seen[f] = true
		if st, err := os.Stat(f); err == nil && !st.IsDir() && st.ModTime().UnixNano() > bestTime {
			best, bestTime = f, st.ModTime().UnixNano()
		}
	}
	if remembered != "" {
		consider(remembered)
	}
	for _, d := range roots {
		if d == "" {
			continue
		}
		for _, sub := range []string{"", "mods", filepath.Join("output", "mods"), filepath.Join("build", "libs")} {
			m, _ := filepath.Glob(filepath.Join(d, sub, "deepseek-client-*.jar"))
			for _, f := range m {
				consider(f)
			}
		}
	}
	return best
}

func hasMod(p Paths, prefix string) bool {
	m, _ := filepath.Glob(filepath.Join(p.Mods, "*.jar"))
	for _, f := range m {
		if strings.HasPrefix(strings.ToLower(filepath.Base(f)), prefix) {
			return true
		}
	}
	return false
}

func copyFile(src, dst string) error {
	in, err := os.Open(src)
	if err != nil {
		return err
	}
	defer in.Close()
	tmp := dst + ".part"
	out, err := os.Create(tmp)
	if err != nil {
		return err
	}
	if _, err := io.Copy(out, in); err != nil {
		out.Close()
		return err
	}
	out.Close()
	return os.Rename(tmp, dst)
}

type modrinthVersion struct {
	Files []struct {
		URL      string            `json:"url"`
		Filename string            `json:"filename"`
		Primary  bool              `json:"primary"`
		Hashes   map[string]string `json:"hashes"`
	} `json:"files"`
}

func installFromModrinth(ctx context.Context, p Paths, project, mc string, log func(string, ...any)) error {
	api := fmt.Sprintf("https://api.modrinth.com/v2/project/%s/version?game_versions=%s&loaders=%s",
		project, url.QueryEscape(`["`+mc+`"]`), url.QueryEscape(`["fabric"]`))
	var versions []modrinthVersion
	if err := getJSON(ctx, api, &versions); err != nil {
		return err
	}
	if len(versions) == 0 {
		return fmt.Errorf("%s has no release for Minecraft %s", project, mc)
	}
	v := versions[0]
	idx := 0
	for i, f := range v.Files {
		if f.Primary {
			idx = i
		}
	}
	if len(v.Files) == 0 {
		return fmt.Errorf("%s: empty file list", project)
	}
	f := v.Files[idx]
	name, err := safeModName(f.Filename)
	if err != nil {
		return err
	}
	dest := filepath.Join(p.Mods, name)
	if err := downloadFile(ctx, f.URL, dest, "", 0, nil); err != nil {
		return err
	}
	if want := f.Hashes["sha512"]; want != "" {
		if got, err := sha512File(dest); err == nil && got != want {
			os.Remove(dest)
			return fmt.Errorf("%s: checksum mismatch", name)
		}
	}
	log("Installed mod: %s", name)
	return nil
}

// ensureMods puts the client jar, Fabric API and ViaFabricPlus into ROOT/mods.
// It returns the path of the client jar it installed from (empty when nothing newer was found).
func ensureMods(ctx context.Context, p Paths, mc string, remembered string, log func(string, ...any)) (string, error) {
	src := ""
	exe, _ := os.Executable()
	bun := openBundle(exe)
	defer bun.Close()
	emb := bun.find("deepseek-client")
	jar := findClientJar(remembered)
	var jarInfo os.FileInfo
	if jar != "" {
		jarInfo, _ = os.Stat(jar)
	}
	// the newest build wins: either the one built into this exe, or a newer one found on this PC
	useEmbedded := emb != nil && (jarInfo == nil || emb.Modified.After(jarInfo.ModTime()))
	switch {
	case useEmbedded:
		dst := filepath.Join(p.Mods, emb.Name)
		b, errB := os.Stat(dst)
		if errB != nil || b.Size() != emb.Size || emb.Modified.After(b.ModTime().Add(2*time.Second)) {
			old, _ := filepath.Glob(filepath.Join(p.Mods, "deepseek-client-*.jar*"))
			for _, o := range old {
				os.Remove(o)
			}
			if err := emb.extract(dst); err != nil {
				return "", err
			}
			log("Client jar installed from the launcher itself: %s", emb.Name)
		} else {
			log("Client jar is up to date: %s (built into the launcher)", emb.Name)
		}
	case jar != "":
		src = jar
		dst := filepath.Join(p.Mods, filepath.Base(jar))
		a, errA := os.Stat(jar)
		b, errB := os.Stat(dst)
		if errB != nil || errA == nil && (a.Size() != b.Size() || a.ModTime().After(b.ModTime())) {
			if err := installClientJar(p, jar); err != nil {
				return src, err
			}
			log("Client jar installed: %s (from %s)", filepath.Base(jar), filepath.Dir(jar))
		} else {
			log("Client jar is up to date: %s", filepath.Base(dst))
		}
	case hasMod(p, "deepseek-client"):
		log("Client jar: using the installed copy (no newer build found on this PC)")
	default:
		return "", fmt.Errorf("deepseek-client-*.jar not found. Use DeepSeekLauncher-Full.exe (made by start.bat) or add the jar in the Mods tab")
	}
	cleanDuplicateClient(p)
	for _, m := range []struct{ prefix, project string }{{"fabric-api", "fabric-api"}, {"viafabricplus", "viafabricplus"}} {
		if hasMod(p, m.prefix) {
			continue
		}
		if bf := bun.find(m.prefix); bf != nil {
			if err := bf.extract(filepath.Join(p.Mods, bf.Name)); err == nil {
				log("Installed from the launcher itself: %s", bf.Name)
				continue
			}
		}
		log("Downloading %s…", m.project)
		if err := installFromModrinth(ctx, p, m.project, mc, log); err != nil {
			log("WARNING: could not install %s: %v", m.project, err)
			if m.project == "fabric-api" {
				continue
			}
		}
	}
	return src, nil
}

// installClientJar copies jar into the mods folder and removes older client jars.
func installClientJar(p Paths, jar string) error {
	dst := filepath.Join(p.Mods, filepath.Base(jar))
	old, _ := filepath.Glob(filepath.Join(p.Mods, "deepseek-client-*.jar*"))
	for _, o := range old {
		os.Remove(o)
	}
	invalidateJarCache()
	return copyFile(jar, dst)
}

// cleanDuplicateClient keeps only the newest deepseek-client jar (Fabric refuses two copies of one mod).
func cleanDuplicateClient(p Paths) {
	m, _ := filepath.Glob(filepath.Join(p.Mods, "deepseek-client-*.jar"))
	if len(m) < 2 {
		return
	}
	sort.Slice(m, func(i, j int) bool {
		a, _ := os.Stat(m[i])
		b, _ := os.Stat(m[j])
		return a != nil && b != nil && a.ModTime().After(b.ModTime())
	})
	for _, o := range m[1:] {
		os.Remove(o)
	}
}
