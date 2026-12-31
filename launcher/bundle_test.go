package main

import (
	"archive/zip"
	"bytes"
	"os"
	"path/filepath"
	"testing"
	"time"
)

func TestBundleRoundTrip(t *testing.T) {
	dir := t.TempDir()
	exe := filepath.Join(dir, "x.exe")
	os.WriteFile(exe, bytes.Repeat([]byte("MZ"), 5000), 0o644)
	if openBundle(exe) != nil {
		t.Fatal("plain exe must have no bundle")
	}
	var buf bytes.Buffer
	zw := zip.NewWriter(&buf)
	h := &zip.FileHeader{Name: "deepseek-client-1.0.0.jar", Method: zip.Deflate, Modified: time.Now()}
	w, _ := zw.CreateHeader(h)
	w.Write([]byte("jar-bytes"))
	w2, _ := zw.Create("fabric-api-1.jar")
	w2.Write([]byte("api"))
	mw, _ := zw.Create("bundle.txt")
	mw.Write([]byte("deepseek-client-1.0.0.jar|1700000000\r\n"))
	zw.Close()
	if err := appendBundle(exe, buf.Bytes()); err != nil {
		t.Fatal(err)
	}
	b := openBundle(exe)
	if b == nil {
		t.Fatal("bundle not found")
	}
	defer b.Close()
	e := b.find("deepseek-client")
	if e == nil || e.Size != 9 {
		t.Fatalf("bad entry %+v", e)
	}
	if e.Modified.Unix() != 1700000000 {
		t.Fatalf("stamp %v", e.Modified)
	}
	dst := filepath.Join(dir, "out.jar")
	if err := e.extract(dst); err != nil {
		t.Fatal(err)
	}
	if got, _ := os.ReadFile(dst); string(got) != "jar-bytes" {
		t.Fatalf("got %q", got)
	}
	if b.find("fabric-api") == nil {
		t.Fatal("fabric-api missing")
	}
}
