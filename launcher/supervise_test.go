//go:build !windows

package main

import (
	"os/exec"
	"testing"
	"time"
)

func newTestApp(t *testing.T) *App {
	p := newPaths(t.TempDir())
	_ = p.ensure()
	return &App{paths: p, cfg: loadConfig(p), logs: newLogHub(p)}
}

func startFake(t *testing.T, a *App, script string) *exec.Cmd {
	cmd := exec.Command("sh", "-c", script)
	so, _ := cmd.StdoutPipe()
	se, _ := cmd.StderrPipe()
	if err := cmd.Start(); err != nil {
		t.Fatal(err)
	}
	a.superviseGame(cmd, so, se, a.logs.add)
	return cmd
}

func waitRunning(t *testing.T, a *App, want bool, d time.Duration) {
	t.Helper()
	end := time.Now().Add(d)
	for time.Now().Before(end) {
		if a.getStatus().Running == want {
			return
		}
		time.Sleep(50 * time.Millisecond)
	}
	t.Fatalf("Running never became %v", want)
}

func TestNormalExit(t *testing.T) {
	a := newTestApp(t)
	startFake(t, a, "echo hello; sleep 0.3")
	waitRunning(t, a, true, time.Second)
	waitRunning(t, a, false, 5*time.Second)
	if a.getStatus().Crash != nil {
		t.Fatal("normal exit must not produce a crash report")
	}
}

func TestStoppingWatchdog(t *testing.T) {
	stopGrace = 800 * time.Millisecond
	a := newTestApp(t)
	startFake(t, a, `echo "[12:00:00] [Render thread/INFO]: Stopping!"; sleep 60`)
	waitRunning(t, a, true, time.Second)
	waitRunning(t, a, false, 6*time.Second)
}

func TestStopButton(t *testing.T) {
	a := newTestApp(t)
	startFake(t, a, "sleep 60")
	waitRunning(t, a, true, time.Second)
	a.killGame("test")
	waitRunning(t, a, false, 5*time.Second)
	if a.getStatus().Crash != nil {
		t.Fatal("a stopped game is not a crash")
	}
}

func TestCrashReport(t *testing.T) {
	a := newTestApp(t)
	startFake(t, a, `echo "Caused by: java.lang.NoClassDefFoundError: com/github/javafaker/Faker"; exit 1`)
	waitRunning(t, a, true, time.Second)
	waitRunning(t, a, false, 5*time.Second)
	time.Sleep(200 * time.Millisecond)
	c := a.getStatus().Crash
	if c == nil || c.Title != "Не хватает библиотеки" {
		t.Fatalf("bad crash report: %+v", c)
	}
}

func TestOptionsFullscreen(t *testing.T) {
	a := newTestApp(t)
	s := a.cfg.get()
	s.Fullscreen = true
	if err := applyGameOptions(a.paths, s); err != nil {
		t.Fatal(err)
	}
	s.Fullscreen = false
	if err := applyGameOptions(a.paths, s); err != nil {
		t.Fatal(err)
	}
}

func TestRAM(t *testing.T) {
	if r := recommendRAM(16384, 3, "ru"); r.RecMB != 6144 {
		t.Fatalf("16GB -> %d", r.RecMB)
	}
	if r := recommendRAM(4096, 3, "ru"); r.RecMB != 2048 {
		t.Fatalf("4GB -> %d", r.RecMB)
	}
}
