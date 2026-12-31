package main

import (
	"fmt"
	"net"
	"net/http"
	"os"
	"path/filepath"
	"strconv"
	"strings"
	"time"
)

func atoiSafe(s string) (int, error) { return strconv.Atoi(strings.TrimSpace(s)) }

func main() {
	root := resolveRoot()
	paths := newPaths(root)
	if err := paths.ensure(); err != nil {
		fmt.Fprintln(os.Stderr, "cannot create", root, err)
		os.Exit(1)
	}
	lockPath := filepath.Join(paths.Launcher, "launcher.lock")

	// single instance: if a launcher is already alive, just show its window
	if b, err := os.ReadFile(lockPath); err == nil {
		if port, _ := atoiSafe(string(b)); port > 0 && pingExisting(port) {
			openWindow(fmt.Sprintf("http://127.0.0.1:%d/", port), paths)
			return
		}
	}

	ln, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		fmt.Fprintln(os.Stderr, "cannot listen:", err)
		os.Exit(1)
	}
	port := ln.Addr().(*net.TCPAddr).Port
	_ = os.WriteFile(lockPath, []byte(strconv.Itoa(port)), 0o644)
	defer os.Remove(lockPath)

	initVerifyCache(paths.Cache)
	app := &App{paths: paths, cfg: loadConfig(paths), logs: newLogHub(paths)}
	app.logs.add("%s %s started, root: %s", launcherName, launcherVersion, root)
	srv := &server{app: app, lastBeat: time.Now().UnixNano()}
	go srv.watchdog()

	url := fmt.Sprintf("http://127.0.0.1:%d/", port)
	go func() {
		time.Sleep(150 * time.Millisecond)
		openWindow(url, paths)
	}()
	if err := http.Serve(ln, srv.routes()); err != nil {
		fmt.Fprintln(os.Stderr, err)
	}
	os.Remove(lockPath)
}

func pingExisting(port int) bool {
	c := http.Client{Timeout: 1200 * time.Millisecond}
	resp, err := c.Get(fmt.Sprintf("http://127.0.0.1:%d/api/ping", port))
	if err != nil {
		return false
	}
	resp.Body.Close()
	return resp.StatusCode == 200
}
