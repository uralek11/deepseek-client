package main

import (
	"archive/zip"
	"context"
	"fmt"
	"io"
	"os"
	"os/exec"
	"path/filepath"
	"regexp"
	"runtime"
	"strconv"
	"strings"
	"sync/atomic"
	"time"
)

var javaVerRe = regexp.MustCompile(`version "(\d+)(?:\.(\d+))?`)

func parseJavaMajor(output string) int {
	m := javaVerRe.FindStringSubmatch(output)
	if m == nil {
		return 0
	}
	major, _ := strconv.Atoi(m[1])
	if major == 1 && m[2] != "" { // 1.8.0 style
		major, _ = strconv.Atoi(m[2])
	}
	return major
}

func javaMajor(path string) int {
	cmd := exec.Command(path, "-version")
	hideWindow(cmd)
	out, err := cmd.CombinedOutput()
	if err != nil && len(out) == 0 {
		return 0
	}
	return parseJavaMajor(string(out))
}

func javaExeName() string {
	if runtime.GOOS == "windows" {
		return "java.exe"
	}
	return "java"
}

func findJava(custom string, paths Paths, min int) (string, int) {
	var cands []string
	if custom != "" {
		cands = append(cands, custom)
	}
	if entries, err := filepath.Glob(filepath.Join(paths.Runtime, "*", "bin", javaExeName())); err == nil {
		cands = append(cands, entries...)
	}
	if entries, err := filepath.Glob(filepath.Join(paths.Runtime, "*", "*", "bin", javaExeName())); err == nil {
		cands = append(cands, entries...)
	}
	if jh := os.Getenv("JAVA_HOME"); jh != "" {
		cands = append(cands, filepath.Join(jh, "bin", javaExeName()))
	}
	if p, err := exec.LookPath("java"); err == nil {
		cands = append(cands, p)
	}
	if runtime.GOOS == "windows" {
		for _, env := range []string{"ProgramFiles", "ProgramFiles(x86)", "LOCALAPPDATA"} {
			base := os.Getenv(env)
			if base == "" {
				continue
			}
			for _, pat := range []string{"Eclipse Adoptium/jdk-*", "Eclipse Adoptium/jre-*", "Java/jdk-*", "Java/jre-*", "Microsoft/jdk-*", "Zulu/zulu-*", "BellSoft/LibericaJDK-*", "Amazon Corretto/jdk*", "Semeru/jdk-*", "Programs/Eclipse Adoptium/jdk-*"} {
				m, _ := filepath.Glob(filepath.Join(base, filepath.FromSlash(pat), "bin", "java.exe"))
				cands = append(cands, m...)
			}
		}
		if h, err := os.UserHomeDir(); err == nil {
			m, _ := filepath.Glob(filepath.Join(h, ".jdks", "*", "bin", "java.exe"))
			cands = append(cands, m...)
		}
	}
	for _, c := range cands {
		if _, err := os.Stat(c); err != nil {
			continue
		}
		if v := javaMajor(c); v >= min {
			return c, v
		}
	}
	return "", 0
}

// installJava downloads Temurin (JRE, then JDK as fallback) into ROOT/runtime.
func installJava(ctx context.Context, paths Paths, major int, setMsg func(string)) error {
	if runtime.GOOS != "windows" {
		return fmt.Errorf("automatic Java download is only supported on Windows; install Java %d manually", major)
	}
	var last error
	for _, kind := range []string{"jre", "jdk"} {
		url := fmt.Sprintf("https://api.adoptium.net/v3/binary/latest/%d/ga/windows/x64/%s/hotspot/normal/eclipse", major, kind)
		zipPath := filepath.Join(paths.Cache, fmt.Sprintf("temurin-%d-%s.zip", major, kind))
		var counter int64
		done := make(chan struct{})
		go func() {
			t := time.NewTicker(300 * time.Millisecond)
			defer t.Stop()
			for {
				select {
				case <-done:
					return
				case <-t.C:
					setMsg(fmt.Sprintf("Java %d: %.1f MB", major, float64(atomic.LoadInt64(&counter))/1048576))
				}
			}
		}()
		_ = os.Remove(zipPath)
		err := downloadFile(ctx, url, zipPath, "", 0, &counter)
		close(done)
		if err != nil {
			last = err
			continue
		}
		setMsg("Unpacking Java…")
		if err := unzipSafe(zipPath, paths.Runtime); err != nil {
			last = err
			continue
		}
		_ = os.Remove(zipPath)
		return nil
	}
	return last
}

func unzipSafe(zipPath, dest string) error {
	r, err := zip.OpenReader(zipPath)
	if err != nil {
		return err
	}
	defer r.Close()
	destClean := filepath.Clean(dest) + string(os.PathSeparator)
	for _, f := range r.File {
		target := filepath.Join(dest, f.Name)
		if !strings.HasPrefix(filepath.Clean(target)+string(os.PathSeparator), destClean) && filepath.Clean(target) != filepath.Clean(dest) {
			return fmt.Errorf("illegal path in archive: %s", f.Name)
		}
		if f.FileInfo().IsDir() {
			if err := os.MkdirAll(target, 0o755); err != nil {
				return err
			}
			continue
		}
		if err := os.MkdirAll(filepath.Dir(target), 0o755); err != nil {
			return err
		}
		if err := extractOne(f, target); err != nil {
			return err
		}
	}
	return nil
}

func extractOne(f *zip.File, target string) error {
	rc, err := f.Open()
	if err != nil {
		return err
	}
	defer rc.Close()
	out, err := os.Create(target)
	if err != nil {
		return err
	}
	defer out.Close()
	_, err = io.Copy(out, rc)
	return err
}
