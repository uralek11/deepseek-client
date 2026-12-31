package main

import (
	"fmt"
	"os"
	"path/filepath"
	"sync"
	"time"
)

// logHub keeps a ring buffer for the UI console and mirrors everything to logs/launcher-DATE.log.
type logHub struct {
	mu    sync.Mutex
	lines []string
	base  int // index of lines[0]
	file  *os.File
	path  string
}

func newLogHub(p Paths) *logHub {
	h := &logHub{path: filepath.Join(p.Logs, "launcher-"+time.Now().Format("2006-01-02")+".log")}
	h.file, _ = os.OpenFile(h.path, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0o644)
	return h
}

func (h *logHub) add(format string, a ...any) {
	line := fmt.Sprintf(format, a...)
	stamp := time.Now().Format("15:04:05")
	h.mu.Lock()
	defer h.mu.Unlock()
	h.lines = append(h.lines, line)
	if len(h.lines) > 3000 {
		drop := len(h.lines) - 2000
		h.lines = append([]string(nil), h.lines[drop:]...)
		h.base += drop
	}
	if h.file != nil {
		fmt.Fprintf(h.file, "[%s] %s\n", stamp, line)
	}
}

func (h *logHub) since(n int) ([]string, int) {
	h.mu.Lock()
	defer h.mu.Unlock()
	if n < h.base {
		n = h.base
	}
	idx := n - h.base
	if idx > len(h.lines) {
		idx = len(h.lines)
	}
	out := append([]string(nil), h.lines[idx:]...)
	return out, h.base + len(h.lines)
}
