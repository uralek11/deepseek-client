//go:build windows

package main

import (
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"syscall"
	"unsafe"
)

func hideWindow(cmd *exec.Cmd) {
	cmd.SysProcAttr = &syscall.SysProcAttr{HideWindow: true, CreationFlags: 0x08000000}
}

// openPath opens a folder in Explorer and brings it to the front (a background
// process is not allowed to steal focus, so Explorer would open behind the window).
func openPath(p string) {
	u := syscall.NewLazyDLL("user32.dll")
	kb := u.NewProc("keybd_event")
	kb.Call(0x12, 0, 0, 0) // Alt down: lets the next window take the foreground
	kb.Call(0x12, 0, 2, 0) // Alt up
	cmd := exec.Command("explorer.exe", filepath.Clean(p))
	_ = cmd.Start()
	go func() { _ = cmd.Wait() }()
}

type memStatusEx struct {
	Length, MemoryLoad                                                                  uint32
	TotalPhys, AvailPhys, TotalPageFile, AvailPageFile, TotalVirtual, AvailVirtual, Ext uint64
}

func totalRAMMB() int {
	var m memStatusEx
	m.Length = uint32(unsafe.Sizeof(m))
	proc := syscall.NewLazyDLL("kernel32.dll").NewProc("GlobalMemoryStatusEx")
	if r, _, _ := proc.Call(uintptr(unsafe.Pointer(&m))); r == 0 {
		return 16384
	}
	return int(m.TotalPhys / 1048576)
}

func openWindow(url string, p Paths) {
	var browsers []string
	for _, env := range []string{"ProgramFiles(x86)", "ProgramFiles", "LOCALAPPDATA"} {
		if b := os.Getenv(env); b != "" {
			browsers = append(browsers,
				filepath.Join(b, "Microsoft", "Edge", "Application", "msedge.exe"),
				filepath.Join(b, "Google", "Chrome", "Application", "chrome.exe"))
		}
	}
	profile := filepath.Join(p.Launcher, "webview")
	for _, b := range browsers {
		if _, err := os.Stat(b); err == nil {
			cmd := exec.Command(b, "--app="+url, "--user-data-dir="+profile, "--window-size=1100,700",
				"--no-first-run", "--no-default-browser-check", "--disable-features=Translate", "--disable-extensions")
			if cmd.Start() == nil {
				browserCmd = cmd
				go func() { _ = cmd.Wait() }()
				return
			}
		}
	}
	fmt.Println("opening default browser:", url)
	_ = exec.Command("rundll32", "url.dll,FileProtocolHandler", url).Start()
}

func processAlive(pid int) bool {
	h, err := syscall.OpenProcess(0x1000, false, uint32(pid)) // PROCESS_QUERY_LIMITED_INFORMATION
	if err != nil {
		return false
	}
	defer syscall.CloseHandle(h)
	var code uint32
	if syscall.GetExitCodeProcess(h, &code) != nil {
		return false
	}
	return code == 259 // STILL_ACTIVE
}

var browserCmd *exec.Cmd

// closeWindow closes the app window (the browser process tree we started).
func closeWindow() {
	if browserCmd != nil && browserCmd.Process != nil {
		k := exec.Command("taskkill", "/PID", fmt.Sprint(browserCmd.Process.Pid), "/T", "/F")
		hideWindow(k)
		_ = k.Run()
	}
}
