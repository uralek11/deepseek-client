//go:build windows

package main

import (
	"os/exec"
	"strconv"
)

func killTree(c *exec.Cmd) {
	k := exec.Command("taskkill", "/PID", strconv.Itoa(c.Process.Pid), "/T", "/F")
	hideWindow(k)
	_ = k.Run()
	_ = c.Process.Kill()
}
