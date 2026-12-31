package main

import (
	"embed"
	"encoding/json"
	"io"
	"io/fs"
	"net/http"
	"os"
	"path/filepath"
	"sync/atomic"
	"time"
)

//go:embed ui
var uiFS embed.FS

type server struct {
	app       *App
	lastBeat  int64 // unix nano
	firstBeat int32
}

func writeJSON(w http.ResponseWriter, v any) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	w.Header().Set("Cache-Control", "no-store")
	_ = json.NewEncoder(w).Encode(v)
}

func fail(w http.ResponseWriter, code int, msg string) {
	w.WriteHeader(code)
	writeJSON(w, map[string]string{"error": msg})
}

func (s *server) routes() http.Handler {
	mux := http.NewServeMux()
	sub, _ := fs.Sub(uiFS, "ui")
	mux.Handle("/", http.FileServer(http.FS(sub)))

	mux.HandleFunc("/api/ping", func(w http.ResponseWriter, r *http.Request) {
		atomic.StoreInt64(&s.lastBeat, time.Now().UnixNano())
		atomic.StoreInt32(&s.firstBeat, 1)
		writeJSON(w, map[string]any{"ok": true, "app": launcherName})
	})
	mux.HandleFunc("/api/state", func(w http.ResponseWriter, r *http.Request) {
		writeJSON(w, map[string]any{
			"settings": s.app.cfg.get(), "status": s.app.getStatus(), "root": s.app.paths.Root,
			"version": launcherVersion, "totalRamMB": totalRAMMB(), "stages": stageNames,
			"ram": recommendRAM(totalRAMMB(), enabledModCount(s.app.paths), s.app.cfg.get().Lang),
		})
	})
	mux.HandleFunc("/api/client", func(w http.ResponseWriter, r *http.Request) {
		p := s.app.paths
		out := map[string]any{"installed": "", "size": 0, "found": ""}
		if m, _ := filepath.Glob(filepath.Join(p.Mods, "deepseek-client-*.jar")); len(m) > 0 {
			if st, err := os.Stat(m[0]); err == nil {
				out["installed"], out["size"], out["time"] = filepath.Base(m[0]), st.Size(), st.ModTime().Format("02.01.2006 15:04")
			}
		}
		out["found"] = findClientJarCached(s.app.cfg.get().ClientJar)
		exe, _ := os.Executable()
		if b := openBundle(exe); b != nil {
			if e := b.find("deepseek-client"); e != nil {
				out["embedded"] = e.Name
			}
			b.Close()
		}
		writeJSON(w, out)
	})
	mux.HandleFunc("/api/crash/dismiss", func(w http.ResponseWriter, r *http.Request) {
		s.app.update(func(st *Status) { st.Crash, st.Error = nil, "" })
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/crash/open", func(w http.ResponseWriter, r *http.Request) {
		dir := filepath.Join(s.app.paths.Root, "crash-reports")
		_ = os.MkdirAll(dir, 0o755)
		openPath(dir)
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/settings", func(w http.ResponseWriter, r *http.Request) {
		var in Settings
		if err := json.NewDecoder(io.LimitReader(r.Body, 1<<20)).Decode(&in); err != nil {
			fail(w, 400, err.Error())
			return
		}
		if err := s.app.cfg.set(in); err != nil {
			fail(w, 500, err.Error())
			return
		}
		writeJSON(w, s.app.cfg.get())
	})
	mux.HandleFunc("/api/launch", func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost {
			fail(w, 405, "POST only")
			return
		}
		if err := s.app.startLaunch(); err != nil {
			fail(w, 409, err.Error())
			return
		}
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/cancel", func(w http.ResponseWriter, r *http.Request) {
		s.app.cancelLaunch()
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/stop", func(w http.ResponseWriter, r *http.Request) {
		s.app.killGame("stopped from the launcher")
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/log", func(w http.ResponseWriter, r *http.Request) {
		n := 0
		if v := r.URL.Query().Get("since"); v != "" {
			n, _ = atoiSafe(v)
		}
		lines, next := s.app.logs.since(n)
		writeJSON(w, map[string]any{"lines": lines, "next": next})
	})
	mux.HandleFunc("/api/mods", func(w http.ResponseWriter, r *http.Request) {
		writeJSON(w, listMods(s.app.paths))
	})
	mux.HandleFunc("/api/mods/toggle", func(w http.ResponseWriter, r *http.Request) {
		var in struct{ Name string }
		_ = json.NewDecoder(r.Body).Decode(&in)
		if err := toggleMod(s.app.paths, in.Name); err != nil {
			fail(w, 400, err.Error())
			return
		}
		writeJSON(w, listMods(s.app.paths))
	})
	mux.HandleFunc("/api/mods/delete", func(w http.ResponseWriter, r *http.Request) {
		var in struct{ Name string }
		_ = json.NewDecoder(r.Body).Decode(&in)
		if err := deleteMod(s.app.paths, in.Name); err != nil {
			fail(w, 400, err.Error())
			return
		}
		writeJSON(w, listMods(s.app.paths))
	})
	mux.HandleFunc("/api/mods/upload", func(w http.ResponseWriter, r *http.Request) {
		if err := saveUploadedMod(s.app.paths, r.URL.Query().Get("name"), r.Body); err != nil {
			fail(w, 400, err.Error())
			return
		}
		writeJSON(w, listMods(s.app.paths))
	})
	mux.HandleFunc("/api/open", func(w http.ResponseWriter, r *http.Request) {
		p := s.app.paths
		target := map[string]string{"root": p.Root, "mods": p.Mods, "logs": p.Logs, "data": p.Data}[r.URL.Query().Get("what")]
		if target == "" {
			fail(w, 400, "unknown folder")
			return
		}
		openPath(target)
		writeJSON(w, map[string]bool{"ok": true})
	})
	mux.HandleFunc("/api/logfile", func(w http.ResponseWriter, r *http.Request) {
		p := s.app.paths
		path := filepath.Join(p.Logs, "latest.log")
		if r.URL.Query().Get("name") == "launcher" {
			path = s.app.logs.path
		}
		w.Header().Set("Content-Type", "text/plain; charset=utf-8")
		w.Header().Set("Cache-Control", "no-store")
		f, err := os.Open(path)
		if err != nil {
			return
		}
		defer f.Close()
		if st, err := f.Stat(); err == nil && st.Size() > 200*1024 {
			_, _ = f.Seek(-200*1024, io.SeekEnd)
		}
		_, _ = io.Copy(w, f)
	})
	mux.HandleFunc("/api/logfile/clear", func(w http.ResponseWriter, r *http.Request) {
		_ = os.Truncate(filepath.Join(s.app.paths.Logs, "latest.log"), 0)
		writeJSON(w, map[string]bool{"ok": true})
	})
	return localOnly(mux)
}

// localOnly rejects requests whose Host header is not loopback (DNS rebinding protection).
func localOnly(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		h := r.Host
		ok := false
		for _, p := range []string{"127.0.0.1:", "localhost:"} {
			if len(h) > len(p) && h[:len(p)] == p {
				ok = true
			}
		}
		if !ok {
			http.Error(w, "forbidden", 403)
			return
		}
		if r.Method == http.MethodPost && r.Header.Get("Origin") != "" && r.Header.Get("Origin") != "http://"+h {
			http.Error(w, "forbidden", 403)
			return
		}
		next.ServeHTTP(w, r)
	})
}

// watchdog exits the launcher when the window (page heartbeat) is gone.
func (s *server) watchdog() {
	start := time.Now()
	for range time.Tick(2 * time.Second) {
		if atomic.LoadInt32(&s.firstBeat) == 0 {
			if time.Since(start) > 90*time.Second {
				os.Exit(0)
			}
			continue
		}
		if time.Since(time.Unix(0, atomic.LoadInt64(&s.lastBeat))) > 15*time.Second {
			s.app.logs.add("window closed, exiting")
			os.Exit(0)
		}
	}
}
