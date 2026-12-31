package main

import (
	"encoding/json"
	"strings"
	"testing"
)

func TestOfflineUUID(t *testing.T) {
	// java.util.UUID.nameUUIDFromBytes("OfflinePlayer:Notch") == b50ad385-829d-3141-a216-7e7d7539ba7f
	if got := offlineUUID("Notch"); got != "b50ad385-829d-3141-a216-7e7d7539ba7f" {
		t.Fatalf("got %s", got)
	}
}

func TestMavenPath(t *testing.T) {
	if got := mavenPath("net.fabricmc:fabric-loader:0.19.5"); got != "net/fabricmc/fabric-loader/0.19.5/fabric-loader-0.19.5.jar" {
		t.Fatal(got)
	}
	if got := mavenPath("org.lwjgl:lwjgl:3.3.3:natives-windows"); got != "org/lwjgl/lwjgl/3.3.3/lwjgl-3.3.3-natives-windows.jar" {
		t.Fatal(got)
	}
}

func TestRules(t *testing.T) {
	var rules []Rule
	_ = json.Unmarshal([]byte(`[{"action":"allow"},{"action":"disallow","os":{"name":"osx"}}]`), &rules)
	if !ruleAllowed(rules, nil) {
		t.Fatal("should be allowed on non-osx")
	}
	_ = json.Unmarshal([]byte(`[{"action":"allow","features":{"has_custom_resolution":true}}]`), &rules)
	if ruleAllowed(rules, map[string]bool{}) || !ruleAllowed(rules, map[string]bool{"has_custom_resolution": true}) {
		t.Fatal("feature rule")
	}
}

func TestExpandAndSubstitute(t *testing.T) {
	raw := []json.RawMessage{
		json.RawMessage(`"--username"`), json.RawMessage(`"${auth_player_name}"`),
		json.RawMessage(`{"rules":[{"action":"allow","features":{"has_custom_resolution":true}}],"value":["--width","${resolution_width}"]}`),
		json.RawMessage(`{"rules":[{"action":"allow","features":{"is_demo_user":true}}],"value":"--demo"}`),
		json.RawMessage(`"--unknown"`), json.RawMessage(`"${nope}"`),
	}
	args := expandArgs(raw, map[string]bool{"has_custom_resolution": true})
	out := substitute(args, map[string]string{"auth_player_name": "Steve", "resolution_width": "1280"})
	want := "--username Steve --width 1280"
	if strings.Join(out, " ") != want {
		t.Fatalf("got %q", strings.Join(out, " "))
	}
}

func TestMergeVersions(t *testing.T) {
	p := &VersionJSON{ID: "26.2", MainClass: "net.minecraft.client.main.Main", Libraries: []Library{{Name: "a:b:1"}, {Name: "org.ow2.asm:asm:9.0"}}}
	c := &VersionJSON{ID: "fabric-loader-0.19.5-26.2", MainClass: "net.fabricmc.loader.impl.launch.knot.KnotClient", Libraries: []Library{{Name: "org.ow2.asm:asm:9.8"}}}
	m := mergeVersions(p, c)
	if m.MainClass != c.MainClass || len(m.Libraries) != 2 || m.Libraries[0].Name != "org.ow2.asm:asm:9.8" {
		t.Fatalf("%+v", m.Libraries)
	}
}

func TestJavaVersion(t *testing.T) {
	cases := map[string]int{`openjdk version "25.0.1" 2026-01-20`: 25, `java version "1.8.0_391"`: 8, `openjdk version "21" 2023`: 21, "junk": 0}
	for in, want := range cases {
		if got := parseJavaMajor(in); got != want {
			t.Errorf("%q: got %d want %d", in, got, want)
		}
	}
}

func TestNick(t *testing.T) {
	if !validNick("Steve_1") || validNick("ab") || validNick("bad nick") || validNick("тест123") {
		t.Fatal("nick validation")
	}
}
