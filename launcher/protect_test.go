package main

import (
	"os"
	"path/filepath"
	"strings"
	"testing"
)

func TestCoreModCannotBeDeleted(t *testing.T) {
	p := newPaths(t.TempDir())
	os.MkdirAll(p.Mods, 0o755)
	jar := filepath.Join(p.Mods, "deepseek-client-1.0.0.jar")
	os.WriteFile(jar, []byte("x"), 0o644)

	if err := deleteMod(p, "deepseek-client-1.0.0.jar"); err == nil {
		t.Fatal("core mod was deleted")
	}
	if _, err := os.Stat(jar); err != nil {
		t.Fatal("core mod file disappeared")
	}

	// the .disabled form must be protected too (can't delete by disabling first)
	if err := toggleMod(p, "deepseek-client-1.0.0.jar"); err != nil {
		t.Fatalf("toggle (disable) should still work: %v", err)
	}
	if err := deleteMod(p, "deepseek-client-1.0.0.jar.disabled"); err == nil {
		t.Fatal("core mod was deleted while disabled")
	}

	// a different mod is unaffected
	other := filepath.Join(p.Mods, "fabric-api-0.161.0.jar")
	os.WriteFile(other, []byte("y"), 0o644)
	if err := deleteMod(p, "fabric-api-0.161.0.jar"); err != nil {
		t.Fatalf("non-core mod should still delete: %v", err)
	}
	if _, err := os.Stat(other); !os.IsNotExist(err) {
		t.Fatal("non-core mod was not actually deleted")
	}
}

func TestIsCoreModName(t *testing.T) {
	cases := map[string]bool{
		"deepseek-client-1.0.0.jar":          true,
		"deepseek-client-1.0.0.jar.disabled": true,
		"DeepSeek-Client-2.0.jar":            true,
		"fabric-api-0.161.0.jar":             false,
	}
	for name, want := range cases {
		if got := isCoreModName(name); got != want {
			t.Fatalf("isCoreModName(%q)=%v want %v", name, got, want)
		}
	}
	_ = strings.ToLower
}
