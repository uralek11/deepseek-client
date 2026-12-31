package main

import (
	"encoding/json"
	"flag"
	"os"
	"path/filepath"
	"regexp"
	"runtime"
	"sync"
)

const (
	launcherName    = "DeepSeekLauncher"
	launcherVersion = "1.0.0"
)

// Settings are persisted in ROOT/launcher/launcher.json.
type Settings struct {
	Nick          string `json:"nick"`
	MCVersion     string `json:"mcVersion"`
	Loader        string `json:"loader"`
	RamMB         int    `json:"ramMB"`
	JavaPath      string `json:"javaPath"`
	JvmArgs       string `json:"jvmArgs"`
	Server        string `json:"server"`
	Width         int    `json:"width"`
	Height        int    `json:"height"`
	Fullscreen    bool   `json:"fullscreen"`
	CloseOnLaunch bool   `json:"closeOnLaunch"`
	Lang          string `json:"lang"`
	Theme         string `json:"theme"`  // ocean | purple | black | custom
	Accent        string `json:"accent"` // custom theme colors (#rrggbb)
	Accent2       string `json:"accent2"`
	AnimOff       bool   `json:"animOff"` // animated background is ON unless disabled
	AutoRam       bool   `json:"autoRam"`
	ClientJar     string `json:"clientJar"` // remembered location of deepseek-client-*.jar
	NoOptJvm      bool   `json:"noOptJvm"`  // performance JVM flags + first-launch video options are ON unless disabled
}

var hexColor = regexp.MustCompile(`^#[0-9a-fA-F]{6}$`)

func defaultSettings() Settings {
	return Settings{
		Nick: "Player", MCVersion: "26.2", Loader: "0.19.5", RamMB: 4096,
		Width: 1280, Height: 720, Lang: "ru", Theme: "ocean", Accent: "#2f7bff", Accent2: "#33d0ff",
	}
}

// Paths is the launcher's own file system.
type Paths struct {
	Root, Launcher, Logs, Mods, Data, Runtime, Versions, Libraries, Assets, Natives, Cache string
}

func resolveRoot() string {
	home := flag.String("home", "", "root folder of DeepSeek Client")
	flag.Parse()
	if *home != "" {
		return *home
	}
	if v := os.Getenv("DEEPSEEK_HOME"); v != "" {
		return v
	}
	if runtime.GOOS == "windows" {
		if ad := os.Getenv("APPDATA"); ad != "" {
			return filepath.Join(ad, "DeepSeekClient")
		}
	}
	h, _ := os.UserHomeDir()
	return filepath.Join(h, ".deepseek-client")
}

func newPaths(root string) Paths {
	return Paths{
		Root: root, Launcher: filepath.Join(root, "launcher"), Logs: filepath.Join(root, "logs"),
		Mods: filepath.Join(root, "mods"), Data: filepath.Join(root, "data"), Runtime: filepath.Join(root, "runtime"),
		Versions: filepath.Join(root, "versions"), Libraries: filepath.Join(root, "libraries"),
		Assets: filepath.Join(root, "assets"), Natives: filepath.Join(root, "natives"),
		Cache: filepath.Join(root, "launcher", "cache"),
	}
}

func (p Paths) ensure() error {
	for _, d := range []string{p.Root, p.Launcher, p.Logs, p.Mods, p.Data, p.Runtime, p.Versions, p.Libraries, p.Assets, p.Natives, p.Cache,
		filepath.Join(p.Root, "saves"), filepath.Join(p.Root, "resourcepacks"), filepath.Join(p.Root, "screenshots"), filepath.Join(p.Root, "config")} {
		if err := os.MkdirAll(d, 0o755); err != nil {
			return err
		}
	}
	return nil
}

type configStore struct {
	mu   sync.Mutex
	path string
	s    Settings
}

func loadConfig(p Paths) *configStore {
	c := &configStore{path: filepath.Join(p.Launcher, "launcher.json"), s: defaultSettings()}
	if b, err := os.ReadFile(c.path); err == nil {
		_ = json.Unmarshal(b, &c.s)
		if c.s.Loader == "0.19.3" || c.s.Loader == "0.19.4" {
			c.s.Loader = "0.19.5" // 0.19.3/0.19.4 ship MixinExtras 0.5.4, which crashes with ViaFabricPlus 5.0.3
		}
	}
	c.sanitize()
	return c
}

func (c *configStore) sanitize() {
	d := defaultSettings()
	if !validNick(c.s.Nick) {
		c.s.Nick = d.Nick
	}
	if c.s.MCVersion == "" {
		c.s.MCVersion = d.MCVersion
	}
	if c.s.Loader == "" {
		c.s.Loader = d.Loader
	}
	if c.s.RamMB < 1024 {
		c.s.RamMB = d.RamMB
	}
	if c.s.Width < 320 || c.s.Height < 240 {
		c.s.Width, c.s.Height = d.Width, d.Height
	}
	switch c.s.Theme {
	case "ocean", "purple", "black", "custom":
	default:
		c.s.Theme = d.Theme
	}
	if !hexColor.MatchString(c.s.Accent) {
		c.s.Accent = d.Accent
	}
	if !hexColor.MatchString(c.s.Accent2) {
		c.s.Accent2 = d.Accent2
	}
	if c.s.Lang != "en" {
		c.s.Lang = "ru"
	}
}

func (c *configStore) get() Settings {
	c.mu.Lock()
	defer c.mu.Unlock()
	return c.s
}

func (c *configStore) set(s Settings) error {
	c.mu.Lock()
	defer c.mu.Unlock()
	c.s = s
	c.sanitize()
	b, _ := json.MarshalIndent(c.s, "", "  ")
	return atomicWrite(c.path, b)
}

func validNick(n string) bool {
	if len(n) < 3 || len(n) > 16 {
		return false
	}
	for _, r := range n {
		if !(r >= 'a' && r <= 'z' || r >= 'A' && r <= 'Z' || r >= '0' && r <= '9' || r == '_') {
			return false
		}
	}
	return true
}

func atomicWrite(path string, data []byte) error {
	tmp := path + ".tmp"
	if err := os.WriteFile(tmp, data, 0o644); err != nil {
		return err
	}
	return os.Rename(tmp, path)
}
