package main

import (
	"os"
	"path/filepath"
	"strings"
	"testing"
)

func TestVerifyCacheSkipsRehash(t *testing.T) {
	dir := t.TempDir()
	initVerifyCache(dir)
	f := filepath.Join(dir, "a.bin")
	os.WriteFile(f, []byte("hello"), 0o644)
	const sha = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d" // sha1("hello")
	if !fileOK(f, sha, 5) {
		t.Fatal("valid file rejected")
	}
	vcache.flush()
	// same size + mtime but different content must be trusted ONLY from the cache (proves no re-hash)
	st, _ := os.Stat(f)
	os.WriteFile(f, []byte("HELLO"), 0o644)
	os.Chtimes(f, st.ModTime(), st.ModTime())
	if !fileOK(f, sha, 5) {
		t.Fatal("cache was not used")
	}
	// a fresh process (reload the cache from disk) behaves the same
	initVerifyCache(dir)
	if !fileOK(f, sha, 5) {
		t.Fatal("persisted cache not used")
	}
	// size change invalidates
	os.WriteFile(f, []byte("hello!"), 0o644)
	if fileOK(f, sha, 5) {
		t.Fatal("changed file accepted")
	}
	// wrong hash is never remembered
	g := filepath.Join(dir, "b.bin")
	os.WriteFile(g, []byte("x"), 0o644)
	if fileOK(g, sha, 1) || fileOK(g, sha, 1) {
		t.Fatal("bad hash accepted")
	}
}

func TestHeapStart(t *testing.T) {
	cases := map[int]int{1024: 1024, 2048: 1024, 4096: 2048, 8192: 3072, 16384: 3072}
	for in, want := range cases {
		if got := heapStartMB(in); got != want {
			t.Fatalf("heapStartMB(%d)=%d want %d", in, got, want)
		}
	}
}

func TestOptimizedJVMFirstThenUserArgs(t *testing.T) {
	p := newPaths(t.TempDir())
	s := defaultSettings()
	s.JvmArgs = "-XX:MaxGCPauseMillis=10"
	args := buildArgs(&VersionJSON{}, s, p, map[string]bool{}, []string{"a.jar"}, p.Natives, "fabric")
	joined := strings.Join(args, " ")
	if !strings.Contains(joined, "-XX:+UseG1GC") || !strings.Contains(joined, "game-cds.jsa") || !strings.Contains(joined, "-Xms2048M") {
		t.Fatalf("optimised flags missing: %s", joined)
	}
	// user flag comes AFTER the preset so it wins
	if strings.LastIndex(joined, "MaxGCPauseMillis=10") < strings.Index(joined, "MaxGCPauseMillis=40") {
		t.Fatal("user args must override the preset")
	}
	s.NoOptJvm = true
	joined = strings.Join(buildArgs(&VersionJSON{}, s, p, map[string]bool{}, []string{"a.jar"}, p.Natives, "fabric"), " ")
	if strings.Contains(joined, "UseG1GC") || !strings.Contains(joined, "-Xms1024M") {
		t.Fatalf("opt-out ignored: %s", joined)
	}
}

func TestPerfOptionsNeverOverwrite(t *testing.T) {
	dir := t.TempDir()
	os.WriteFile(filepath.Join(dir, "options.txt"), []byte("renderDistance:32\r\nfullscreen:true"), 0o644)
	applyPerfOptions(dir)
	b, _ := os.ReadFile(filepath.Join(dir, "options.txt"))
	s := string(b)
	if !strings.Contains(s, "renderDistance:32") || strings.Contains(s, "renderDistance:10") {
		t.Fatalf("player's option overwritten: %s", s)
	}
	if !strings.Contains(s, "maxFps:260") || !strings.Contains(s, "fullscreen:true") {
		t.Fatalf("defaults not added: %s", s)
	}
	applyPerfOptions(dir) // second run changes nothing
	b2, _ := os.ReadFile(filepath.Join(dir, "options.txt"))
	if string(b2) != s {
		t.Fatal("not idempotent")
	}
}

func TestNativesExtractedOnce(t *testing.T) {
	dir := t.TempDir()
	jar := filepath.Join(dir, "n.jar")
	os.WriteFile(jar, []byte("not a zip"), 0o644)
	if nativesUpToDate(jar, dir) {
		t.Fatal("no marker yet")
	}
	markNatives(jar, dir)
	if !nativesUpToDate(jar, dir) {
		t.Fatal("marker ignored")
	}
	if err := extractNatives(jar, dir); err != nil { // would fail on the fake zip if it tried to extract
		t.Fatalf("re-extracted: %v", err)
	}
	os.WriteFile(jar, []byte("changed jar!"), 0o644)
	if nativesUpToDate(jar, dir) {
		t.Fatal("changed jar still trusted")
	}
}
