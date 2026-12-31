package main

import (
	"encoding/json"
	"strings"
	"testing"
)

func TestQuickPlayArgs(t *testing.T) {
	raw := `{"arguments":{"game":["--username","${auth_player_name}",
	 {"rules":[{"action":"allow","features":{"has_custom_resolution":true}}],"value":["--width","${resolution_width}","--height","${resolution_height}"]},
	 {"rules":[{"action":"allow","features":{"has_quick_plays_support":true}}],"value":["--quickPlayPath","${quickPlayPath}"]},
	 {"rules":[{"action":"allow","features":{"is_quick_play_multiplayer":true}}],"value":["--quickPlayMultiplayer","${quickPlayMultiplayer}"]}],
	 "jvm":["-cp","${classpath}"]},"mainClass":"x.Main","assetIndex":{"id":"a"}}`
	var v VersionJSON
	if err := json.Unmarshal([]byte(raw), &v); err != nil {
		t.Fatal(err)
	}
	p := newPaths(t.TempDir())
	s := defaultSettings()
	s.Server = "play.example.com:25565"
	f := map[string]bool{"has_custom_resolution": true, "is_quick_play_multiplayer": true, "has_quick_plays_support": true}
	got := strings.Join(buildArgs(&v, s, p, f, []string{"a.jar"}, "n", "fabric"), " ")
	if !strings.Contains(got, "--quickPlayMultiplayer play.example.com:25565") || !strings.Contains(got, "--quickPlayPath ") {
		t.Fatal(got)
	}
	s.Fullscreen = true
	f["has_custom_resolution"] = false
	got = strings.Join(buildArgs(&v, s, p, f, []string{"a.jar"}, "n", "fabric"), " ")
	if !strings.Contains(got, "--fullscreen") || strings.Contains(got, "--width") {
		t.Fatal(got)
	}
}
