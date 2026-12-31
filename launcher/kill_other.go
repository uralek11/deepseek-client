//go:build !windows

package main

import "os/exec"

func killTree(c *exec.Cmd) { _ = c.Process.Kill() }
