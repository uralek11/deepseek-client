package main

import (
	"archive/zip"
	"os"
	"path/filepath"
	"strings"
)

// unzipFiltered extracts a natives jar, skipping META-INF and directories.
func unzipFiltered(jar, dest string) error {
	r, err := zip.OpenReader(jar)
	if err != nil {
		return err
	}
	defer r.Close()
	clean := filepath.Clean(dest) + string(os.PathSeparator)
	for _, f := range r.File {
		if f.FileInfo().IsDir() || strings.HasPrefix(f.Name, "META-INF") {
			continue
		}
		target := filepath.Join(dest, filepath.Base(f.Name))
		if !strings.HasPrefix(target, clean) {
			continue
		}
		if err := extractOne(f, target); err != nil {
			return err
		}
	}
	return nil
}
