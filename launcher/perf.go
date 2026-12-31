package main

import (
	"encoding/json"
	"fmt"
	"os"
	"path/filepath"
	"strconv"
	"strings"
	"sync"
	"time"
)

// ---------------------------------------------------------------------------
// Verified-file cache: Minecraft needs ~3000+ files (assets, libraries). Re-hashing every one on each
// launch is what makes "Play" slow. A file whose size and modification time are unchanged since the
// last successful SHA-1 check is trusted without reading it again.
// ---------------------------------------------------------------------------

type vEntry struct {
	Size int64 `json:"s"`
	MT   int64 `json:"m"`
}

type verifyStore struct {
	mu    sync.Mutex
	path  string
	m     map[string]vEntry
	dirty bool
}

var vcache = &verifyStore{m: map[string]vEntry{}}

func initVerifyCache(cacheDir string) {
	vcache.mu.Lock()
	defer vcache.mu.Unlock()
	vcache.path = filepath.Join(cacheDir, "verified.json")
	vcache.m = map[string]vEntry{}
	if b, err := os.ReadFile(vcache.path); err == nil {
		_ = json.Unmarshal(b, &vcache.m)
	}
}

func (v *verifyStore) trusted(path string, size, mt int64) bool {
	v.mu.Lock()
	defer v.mu.Unlock()
	e, ok := v.m[path]
	return ok && e.Size == size && e.MT == mt
}

func (v *verifyStore) remember(path string, size, mt int64) {
	v.mu.Lock()
	v.m[path] = vEntry{size, mt}
	v.dirty = true
	v.mu.Unlock()
}

func (v *verifyStore) flush() {
	v.mu.Lock()
	defer v.mu.Unlock()
	if !v.dirty || v.path == "" {
		return
	}
	b, err := json.Marshal(v.m)
	if err != nil {
		return
	}
	tmp := v.path + ".tmp"
	if os.WriteFile(tmp, b, 0o644) == nil {
		if os.Rename(tmp, v.path) == nil {
			v.dirty = false
		}
	}
}

// ---------------------------------------------------------------------------
// JVM tuning
// ---------------------------------------------------------------------------

// heapStartMB is -Xms: big enough to avoid the early heap-resize stutters, but never the whole heap.
func heapStartMB(ramMB int) int {
	x := ramMB / 2
	if x > 3072 {
		x = 3072
	}
	if x < 1024 {
		x = 1024
	}
	if x > ramMB {
		x = ramMB
	}
	return x
}

// optimizedJVM returns the performance flags for Java 21+ (tested set: all of them are accepted by
// JDK 21 and 25). They are put BEFORE the user's own JVM args, so the user can still override any of them.
func optimizedJVM(cacheDir string) []string {
	return []string{
		"-XX:+UseG1GC",
		"-XX:MaxGCPauseMillis=40",
		"-XX:+UnlockExperimentalVMOptions",
		"-XX:G1NewSizePercent=25",
		"-XX:G1MaxNewSizePercent=45",
		"-XX:G1HeapRegionSize=16M",
		"-XX:G1ReservePercent=20",
		"-XX:G1HeapWastePercent=5",
		"-XX:G1MixedGCCountTarget=4",
		"-XX:InitiatingHeapOccupancyPercent=20",
		"-XX:G1MixedGCLiveThresholdPercent=90",
		"-XX:SurvivorRatio=32",
		"-XX:MaxTenuringThreshold=1",
		"-XX:+ParallelRefProcEnabled",
		"-XX:+PerfDisableSharedMem",
		"-XX:+UseStringDeduplication",
		"-XX:ReservedCodeCacheSize=400M",
		"-XX:+UseCompressedOops",
		"-Dfile.encoding=UTF-8",
		"-Dsun.java2d.d3d=false",
		// class-data sharing archive: created automatically after the first run, the next starts load
		// the game classes from a memory-mapped archive instead of parsing them again
		"-XX:+AutoCreateSharedArchive",
		"-XX:SharedArchiveFile=" + filepath.Join(cacheDir, "game-cds.jsa"),
	}
}

// ---------------------------------------------------------------------------
// First-launch video options (never touches options.txt keys again after the player changed them)
// ---------------------------------------------------------------------------

var perfOptions = [][2]string{
	{"renderDistance", "10"},
	{"simulationDistance", "8"},
	{"maxFps", "260"},
	{"enableVsync", "false"},
	{"particles", "1"},
	{"biomeBlendRadius", "1"},
	{"entityDistanceScaling", "0.75"},
	{"mipmapLevels", "2"},
}

// applyPerfOptions adds the performance defaults to options.txt, but only for keys that are not
// there yet (i.e. on the first launch) - it never overwrites what the player has chosen.
func applyPerfOptions(root string) {
	path := filepath.Join(root, "options.txt")
	b, _ := os.ReadFile(path)
	text := strings.ReplaceAll(string(b), "\r\n", "\n")
	have := map[string]bool{}
	for _, l := range strings.Split(text, "\n") {
		if i := strings.IndexByte(l, ':'); i > 0 {
			have[l[:i]] = true
		}
	}
	var add []string
	for _, kv := range perfOptions {
		if !have[kv[0]] {
			add = append(add, kv[0]+":"+kv[1])
		}
	}
	if len(add) == 0 {
		return
	}
	if text != "" && !strings.HasSuffix(text, "\n") {
		text += "\n"
	}
	_ = os.WriteFile(path, []byte(text+strings.Join(add, "\n")+"\n"), 0o644)
}

// ---------------------------------------------------------------------------
// natives: extract once per jar (marker = jar size)
// ---------------------------------------------------------------------------

func nativesUpToDate(jar, dest string) bool {
	st, err := os.Stat(jar)
	if err != nil {
		return false
	}
	b, err := os.ReadFile(filepath.Join(dest, "."+filepath.Base(jar)+".ok"))
	return err == nil && strings.TrimSpace(string(b)) == strconv.FormatInt(st.Size(), 10)
}

func markNatives(jar, dest string) {
	if st, err := os.Stat(jar); err == nil {
		_ = os.WriteFile(filepath.Join(dest, "."+filepath.Base(jar)+".ok"), []byte(strconv.FormatInt(st.Size(), 10)), 0o644)
	}
}

// ---------------------------------------------------------------------------
// findClientJar result cache (the settings page polls it; scanning Desktop/OneDrive each time is slow)
// ---------------------------------------------------------------------------

var (
	jarCacheMu   sync.Mutex
	jarCacheAt   time.Time
	jarCacheKey  string
	jarCacheVal  string
	jarCacheLife = 20 * time.Second
)

func findClientJarCached(remembered string) string {
	jarCacheMu.Lock()
	defer jarCacheMu.Unlock()
	if jarCacheKey == remembered && time.Since(jarCacheAt) < jarCacheLife {
		return jarCacheVal
	}
	v := findClientJar(remembered)
	jarCacheKey, jarCacheVal, jarCacheAt = remembered, v, time.Now()
	return v
}

func invalidateJarCache() {
	jarCacheMu.Lock()
	jarCacheAt = time.Time{}
	jarCacheMu.Unlock()
}

func describeJVM(a []string) string { return fmt.Sprintf("%d optimisation flags", len(a)) }
