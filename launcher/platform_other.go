//go:build !windows

package main

import (
	"fmt"
	"os"
	"os/exec"
	"syscall"
)

func hideWindow(cmd *exec.Cmd) {}

func openPath(p string) { _ = exec.Command("xdg-open", p).Start() }

func totalRAMMB() int { return 16384 }

func openWindow(url string, p Paths) { fmt.Println("DeepSeek Launcher UI:", url) }

func processAlive(pid int) bool {
	p, err := os.FindProcess(pid)
	if err != nil {
		return false
	}
	return p.Signal(syscall.Signal(0)) == nil
}

func closeWindow() {}
