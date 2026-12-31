package main

import (
	"context"
	"crypto/sha1"
	"crypto/sha512"
	"encoding/hex"
	"encoding/json"
	"errors"
	"fmt"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"sync"
	"sync/atomic"
	"time"
)

var httpClient = &http.Client{Timeout: 0, Transport: &http.Transport{
	Proxy: http.ProxyFromEnvironment, MaxIdleConnsPerHost: 32, MaxIdleConns: 64, ForceAttemptHTTP2: true, TLSHandshakeTimeout: 15 * time.Second, ResponseHeaderTimeout: 30 * time.Second,
}}

type fileJob struct {
	URL, Dest, SHA1 string
	Size            int64
}

func fileOK(path, sha string, size int64) bool {
	st, err := os.Stat(path)
	if err != nil || st.IsDir() || st.Size() == 0 {
		return false
	}
	if size > 0 && st.Size() != size {
		return false
	}
	if sha == "" {
		return true
	}
	mt := st.ModTime().UnixNano()
	if vcache.trusted(path, st.Size(), mt) {
		return true
	}
	f, err := os.Open(path)
	if err != nil {
		return false
	}
	defer f.Close()
	h := sha1.New()
	if _, err := io.Copy(h, f); err != nil {
		return false
	}
	if hex.EncodeToString(h.Sum(nil)) != sha {
		return false
	}
	vcache.remember(path, st.Size(), mt)
	return true
}

// downloadFile downloads url to dest (atomic, 3 attempts, optional sha1 check).
func downloadFile(ctx context.Context, url, dest, sha string, size int64, counter *int64) error {
	if fileOK(dest, sha, size) {
		return nil
	}
	if err := os.MkdirAll(filepath.Dir(dest), 0o755); err != nil {
		return err
	}
	var last error
	for attempt := 1; attempt <= 3; attempt++ {
		if ctx.Err() != nil {
			return ctx.Err()
		}
		last = downloadOnce(ctx, url, dest, sha, counter)
		if last == nil {
			return nil
		}
		time.Sleep(time.Duration(attempt) * 700 * time.Millisecond)
	}
	return fmt.Errorf("%s: %w", url, last)
}

func downloadOnce(ctx context.Context, url, dest, sha string, counter *int64) error {
	req, err := http.NewRequestWithContext(ctx, "GET", url, nil)
	if err != nil {
		return err
	}
	req.Header.Set("User-Agent", launcherName+"/"+launcherVersion)
	resp, err := httpClient.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()
	if resp.StatusCode != 200 {
		return fmt.Errorf("HTTP %d", resp.StatusCode)
	}
	tmp := dest + ".part"
	f, err := os.Create(tmp)
	if err != nil {
		return err
	}
	h := sha1.New()
	var w io.Writer = io.MultiWriter(f, h)
	if counter != nil {
		w = io.MultiWriter(w, countWriter{counter})
	}
	_, err = io.Copy(w, resp.Body)
	f.Close()
	if err != nil {
		os.Remove(tmp)
		return err
	}
	if sha != "" && hex.EncodeToString(h.Sum(nil)) != sha {
		os.Remove(tmp)
		return errors.New("checksum mismatch")
	}
	if err := os.Rename(tmp, dest); err != nil {
		return err
	}
	if sha != "" {
		if st, err := os.Stat(dest); err == nil {
			vcache.remember(dest, st.Size(), st.ModTime().UnixNano())
		}
	}
	return nil
}

type countWriter struct{ n *int64 }

func (c countWriter) Write(p []byte) (int, error) {
	atomic.AddInt64(c.n, int64(len(p)))
	return len(p), nil
}

// downloadAll downloads jobs with a worker pool, reporting progress as done/total.
func downloadAll(ctx context.Context, jobs []fileJob, workers int, progress func(done, total int)) error {
	total := len(jobs)
	if total == 0 {
		return nil
	}
	ch := make(chan fileJob)
	var wg sync.WaitGroup
	var done int32
	var firstErr error
	var errOnce sync.Once
	cctx, cancel := context.WithCancel(ctx)
	defer cancel()
	for i := 0; i < workers; i++ {
		wg.Add(1)
		go func() {
			defer wg.Done()
			for j := range ch {
				if err := downloadFile(cctx, j.URL, j.Dest, j.SHA1, j.Size, nil); err != nil {
					errOnce.Do(func() { firstErr = err; cancel() })
					return
				}
				progress(int(atomic.AddInt32(&done, 1)), total)
			}
		}()
	}
loop:
	for _, j := range jobs {
		select {
		case ch <- j:
		case <-cctx.Done():
			break loop
		}
	}
	close(ch)
	wg.Wait()
	vcache.flush()
	if firstErr != nil {
		return firstErr
	}
	return ctx.Err()
}

func getJSON(ctx context.Context, url string, out any) error {
	var last error
	for attempt := 1; attempt <= 3; attempt++ {
		req, err := http.NewRequestWithContext(ctx, "GET", url, nil)
		if err != nil {
			return err
		}
		req.Header.Set("User-Agent", launcherName+"/"+launcherVersion)
		resp, err := httpClient.Do(req)
		if err == nil {
			body, rerr := io.ReadAll(resp.Body)
			resp.Body.Close()
			if resp.StatusCode == 200 && rerr == nil {
				return json.Unmarshal(body, out)
			}
			last = fmt.Errorf("HTTP %d", resp.StatusCode)
		} else {
			last = err
		}
		if ctx.Err() != nil {
			return ctx.Err()
		}
		time.Sleep(time.Duration(attempt) * 700 * time.Millisecond)
	}
	return fmt.Errorf("%s: %w", url, last)
}

func sha512File(path string) (string, error) {
	f, err := os.Open(path)
	if err != nil {
		return "", err
	}
	defer f.Close()
	h := sha512.New()
	if _, err := io.Copy(h, f); err != nil {
		return "", err
	}
	return hex.EncodeToString(h.Sum(nil)), nil
}
