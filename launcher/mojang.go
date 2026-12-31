package main

import (
	"context"
	"encoding/json"
	"fmt"
	"os"
	"path/filepath"
	"runtime"
	"strings"
)

type Artifact struct {
	Path string `json:"path"`
	URL  string `json:"url"`
	SHA1 string `json:"sha1"`
	Size int64  `json:"size"`
}

type Rule struct {
	Action string `json:"action"`
	OS     *struct {
		Name string `json:"name"`
		Arch string `json:"arch"`
	} `json:"os"`
	Features map[string]bool `json:"features"`
}

type Library struct {
	Name      string `json:"name"`
	URL       string `json:"url"`
	SHA1      string `json:"sha1"`
	Downloads *struct {
		Artifact    *Artifact           `json:"artifact"`
		Classifiers map[string]Artifact `json:"classifiers"`
	} `json:"downloads"`
	Rules   []Rule            `json:"rules"`
	Natives map[string]string `json:"natives"`
}

type VersionJSON struct {
	ID           string `json:"id"`
	InheritsFrom string `json:"inheritsFrom"`
	MainClass    string `json:"mainClass"`
	Assets       string `json:"assets"`
	Type         string `json:"type"`
	AssetIndex   struct {
		ID   string `json:"id"`
		URL  string `json:"url"`
		SHA1 string `json:"sha1"`
		Size int64  `json:"size"`
	} `json:"assetIndex"`
	Downloads struct {
		Client Artifact `json:"client"`
	} `json:"downloads"`
	Libraries []Library `json:"libraries"`
	Arguments struct {
		Game []json.RawMessage `json:"game"`
		JVM  []json.RawMessage `json:"jvm"`
	} `json:"arguments"`
	MinecraftArguments string `json:"minecraftArguments"`
	JavaVersion        struct {
		MajorVersion int `json:"majorVersion"`
	} `json:"javaVersion"`
}

type argEntry struct {
	Rules []Rule          `json:"rules"`
	Value json.RawMessage `json:"value"`
}

// ruleAllowed implements the Mojang rule semantics for Windows x64.
func ruleAllowed(rules []Rule, features map[string]bool) bool {
	if len(rules) == 0 {
		return true
	}
	allowed := false
	for _, r := range rules {
		match := true
		if r.OS != nil {
			if r.OS.Name != "" && r.OS.Name != osName() {
				match = false
			}
			if r.OS.Arch != "" && r.OS.Arch == "x86" {
				match = false
			}
		}
		for k, v := range r.Features {
			if features[k] != v {
				match = false
			}
		}
		if match {
			allowed = r.Action == "allow"
		}
	}
	return allowed
}

func osName() string {
	switch runtime.GOOS {
	case "windows":
		return "windows"
	case "darwin":
		return "osx"
	}
	return "linux"
}

// expandArgs flattens the Mojang "arguments" arrays into plain strings.
func expandArgs(raw []json.RawMessage, features map[string]bool) []string {
	var out []string
	for _, r := range raw {
		var s string
		if json.Unmarshal(r, &s) == nil {
			out = append(out, s)
			continue
		}
		var e argEntry
		if json.Unmarshal(r, &e) != nil || !ruleAllowed(e.Rules, features) {
			continue
		}
		var one string
		if json.Unmarshal(e.Value, &one) == nil {
			out = append(out, one)
			continue
		}
		var many []string
		if json.Unmarshal(e.Value, &many) == nil {
			out = append(out, many...)
		}
	}
	return out
}

// mavenPath converts group:artifact:version[:classifier] to a repository path.
func mavenPath(name string) string {
	ext := "jar"
	if i := strings.Index(name, "@"); i >= 0 {
		ext = name[i+1:]
		name = name[:i]
	}
	p := strings.Split(name, ":")
	if len(p) < 3 {
		return name
	}
	file := p[1] + "-" + p[2]
	if len(p) > 3 {
		file += "-" + p[3]
	}
	return strings.ReplaceAll(p[0], ".", "/") + "/" + p[1] + "/" + p[2] + "/" + file + "." + ext
}

func libKey(name string) string {
	p := strings.Split(name, ":")
	if len(p) >= 4 {
		return p[0] + ":" + p[1] + ":" + p[3]
	}
	if len(p) >= 2 {
		return p[0] + ":" + p[1]
	}
	return name
}

// mergeVersions applies child (Fabric) on top of parent (vanilla).
func mergeVersions(parent, child *VersionJSON) *VersionJSON {
	m := *parent
	m.ID = child.ID
	if child.MainClass != "" {
		m.MainClass = child.MainClass
	}
	seen := map[string]bool{}
	var libs []Library
	for _, l := range child.Libraries {
		seen[libKey(l.Name)] = true
		libs = append(libs, l)
	}
	for _, l := range parent.Libraries {
		if !seen[libKey(l.Name)] {
			libs = append(libs, l)
		}
	}
	m.Libraries = libs
	m.Arguments.Game = append(append([]json.RawMessage{}, parent.Arguments.Game...), child.Arguments.Game...)
	m.Arguments.JVM = append(append([]json.RawMessage{}, parent.Arguments.JVM...), child.Arguments.JVM...)
	return &m
}

type libFile struct {
	Job     fileJob
	Native  bool
	Classpt bool
}

// libraryFiles resolves which jars of a library must exist and whether they go to the classpath.
func libraryFiles(l Library, libDir string, features map[string]bool) []libFile {
	if !ruleAllowed(l.Rules, features) {
		return nil
	}
	var out []libFile
	if l.Natives != nil { // legacy natives
		cls, ok := l.Natives[osName()]
		if !ok {
			return nil
		}
		cls = strings.ReplaceAll(cls, "${arch}", "64")
		if l.Downloads != nil {
			if a, ok := l.Downloads.Classifiers[cls]; ok {
				out = append(out, libFile{Job: fileJob{a.URL, filepath.Join(libDir, filepath.FromSlash(a.Path)), a.SHA1, a.Size}, Native: true})
			}
		}
		return out
	}
	if l.Downloads != nil && l.Downloads.Artifact != nil {
		a := l.Downloads.Artifact
		path := a.Path
		if path == "" {
			path = mavenPath(l.Name)
		}
		if a.URL == "" { // some artifacts are provided locally only
			return nil
		}
		return []libFile{{Job: fileJob{a.URL, filepath.Join(libDir, filepath.FromSlash(path)), a.SHA1, a.Size}, Classpt: true}}
	}
	base := l.URL
	if base == "" {
		base = "https://libraries.minecraft.net/"
	}
	if !strings.HasSuffix(base, "/") {
		base += "/"
	}
	p := mavenPath(l.Name)
	return []libFile{{Job: fileJob{base + p, filepath.Join(libDir, filepath.FromSlash(p)), l.SHA1, 0}, Classpt: true}}
}

func offlineUUID(nick string) string {
	return uuidV3("OfflinePlayer:" + nick)
}

func fetchVersionJSON(ctx context.Context, paths Paths, mc string, log func(string, ...any)) (*VersionJSON, error) {
	local := filepath.Join(paths.Versions, mc, mc+".json")
	var v VersionJSON
	if b, err := os.ReadFile(local); err == nil && json.Unmarshal(b, &v) == nil && v.MainClass != "" {
		return &v, nil
	}
	var manifest struct {
		Versions []struct {
			ID  string `json:"id"`
			URL string `json:"url"`
		} `json:"versions"`
	}
	if err := getJSON(ctx, "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json", &manifest); err != nil {
		return nil, err
	}
	for _, e := range manifest.Versions {
		if e.ID == mc {
			if err := getJSON(ctx, e.URL, &v); err != nil {
				return nil, err
			}
			raw, _ := json.Marshal(v)
			_ = os.MkdirAll(filepath.Dir(local), 0o755)
			_ = atomicWrite(local, raw)
			return &v, nil
		}
	}
	return nil, fmt.Errorf("Minecraft version %q not found in Mojang manifest", mc)
}

func fetchFabricProfile(ctx context.Context, paths Paths, mc, loader string) (*VersionJSON, string, error) {
	if loader == "" || loader == "auto" {
		var list []struct {
			Version string `json:"version"`
			Stable  bool   `json:"stable"`
		}
		if err := getJSON(ctx, "https://meta.fabricmc.net/v2/versions/loader", &list); err != nil {
			return nil, "", err
		}
		for _, l := range list {
			if l.Stable {
				loader = l.Version
				break
			}
		}
		if loader == "" {
			return nil, "", fmt.Errorf("no stable Fabric loader found")
		}
	}
	id := "fabric-loader-" + loader + "-" + mc
	local := filepath.Join(paths.Versions, id, id+".json")
	var v VersionJSON
	url := fmt.Sprintf("https://meta.fabricmc.net/v2/versions/loader/%s/%s/profile/json", mc, loader)
	if err := getJSON(ctx, url, &v); err != nil {
		if b, rerr := os.ReadFile(local); rerr == nil && json.Unmarshal(b, &v) == nil && v.MainClass != "" {
			return &v, id, nil // offline fallback
		}
		return nil, "", err
	}
	raw, _ := json.Marshal(v)
	_ = os.MkdirAll(filepath.Dir(local), 0o755)
	_ = atomicWrite(local, raw)
	return &v, id, nil
}
