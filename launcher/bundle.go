package main

import (
	"archive/zip"
	"encoding/binary"
	"io"
	"os"
	"path/filepath"
	"strconv"
	"strings"
	"time"
)

// The "full" launcher carries the mod jars inside the .exe itself: a zip appended to the end of the file,
// followed by an 8-byte size and a 16-byte magic. Windows ignores data after the PE image, so the exe still runs.
const bundleMagic = "DSCLIENTBUNDLE01"

type bundleFile struct {
	Name     string
	Modified time.Time
	Size     int64
	open     func() (io.ReadCloser, error)
}

type bundle struct {
	f     *os.File
	files []bundleFile
}

// openBundle reads the zip appended to exePath. It returns nil when the exe has no bundle.
func openBundle(exePath string) *bundle {
	f, err := os.Open(exePath)
	if err != nil {
		return nil
	}
	st, err := f.Stat()
	if err != nil || st.Size() < 24 {
		f.Close()
		return nil
	}
	tail := make([]byte, 24)
	if _, err := f.ReadAt(tail, st.Size()-24); err != nil || string(tail[8:]) != bundleMagic {
		f.Close()
		return nil
	}
	size := int64(binary.LittleEndian.Uint64(tail[:8]))
	off := st.Size() - 24 - size
	if size <= 0 || off < 0 {
		f.Close()
		return nil
	}
	zr, err := zip.NewReader(io.NewSectionReader(f, off, size), size)
	if err != nil {
		f.Close()
		return nil
	}
	b := &bundle{f: f}
	stamps := map[string]int64{} // bundle.txt: "name|unix seconds" (zip DOS times carry no time zone)
	for _, zf := range zr.File {
		if strings.EqualFold(zf.Name, "bundle.txt") {
			if rc, err := zf.Open(); err == nil {
				data, _ := io.ReadAll(io.LimitReader(rc, 1<<16))
				rc.Close()
				for _, ln := range strings.Split(strings.ReplaceAll(string(data), "\r", ""), "\n") {
					if i := strings.LastIndex(ln, "|"); i > 0 {
						if n, err := strconv.ParseInt(strings.TrimSpace(ln[i+1:]), 10, 64); err == nil {
							stamps[ln[:i]] = n
						}
					}
				}
			}
		}
	}
	for _, zf := range zr.File {
		zf := zf
		if zf.FileInfo().IsDir() || !strings.HasSuffix(strings.ToLower(zf.Name), ".jar") {
			continue
		}
		mod := zf.Modified
		if n, ok := stamps[filepath.Base(zf.Name)]; ok {
			mod = time.Unix(n, 0)
		}
		b.files = append(b.files, bundleFile{Name: filepath.Base(zf.Name), Modified: mod, Size: int64(zf.UncompressedSize64),
			open: func() (io.ReadCloser, error) { return zf.Open() }})
	}
	if len(b.files) == 0 {
		f.Close()
		return nil
	}
	return b
}

func (b *bundle) Close() {
	if b != nil && b.f != nil {
		b.f.Close()
	}
}

func (b *bundle) find(prefix string) *bundleFile {
	if b == nil {
		return nil
	}
	for i := range b.files {
		if strings.HasPrefix(strings.ToLower(b.files[i].Name), prefix) {
			return &b.files[i]
		}
	}
	return nil
}

// extract writes the embedded file to dst atomically.
func (bf *bundleFile) extract(dst string) error {
	rc, err := bf.open()
	if err != nil {
		return err
	}
	defer rc.Close()
	tmp := dst + ".part"
	out, err := os.Create(tmp)
	if err != nil {
		return err
	}
	if _, err := io.Copy(out, rc); err != nil {
		out.Close()
		os.Remove(tmp)
		return err
	}
	out.Close()
	_ = os.Chtimes(tmp, bf.Modified, bf.Modified)
	os.Remove(dst)
	return os.Rename(tmp, dst)
}

// appendBundle is used by tests (the PowerShell tool does the same on Windows).
func appendBundle(exe string, zipBytes []byte) error {
	f, err := os.OpenFile(exe, os.O_APPEND|os.O_WRONLY, 0o644)
	if err != nil {
		return err
	}
	defer f.Close()
	if _, err := f.Write(zipBytes); err != nil {
		return err
	}
	var n [8]byte
	binary.LittleEndian.PutUint64(n[:], uint64(len(zipBytes)))
	if _, err := f.Write(n[:]); err != nil {
		return err
	}
	_, err = f.WriteString(bundleMagic)
	return err
}
