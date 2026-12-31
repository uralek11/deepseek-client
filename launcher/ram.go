package main

import "path/filepath"

// RamAdvice is a memory recommendation for the game.
type RamAdvice struct {
	RecMB  int    `json:"recMB"`
	MaxMB  int    `json:"maxMB"`
	MinMB  int    `json:"minMB"`
	Reason string `json:"reason"`
}

// recommendRAM picks a heap size from installed RAM and the number of enabled mods.
func recommendRAM(totalMB, enabledMods int, lang string) RamAdvice {
	var rec int
	switch {
	case totalMB <= 4096:
		rec = 2048
	case totalMB <= 6144:
		rec = 3072
	case totalMB <= 8192:
		rec = 4096
	case totalMB <= 12288:
		rec = 5120
	case totalMB <= 16384:
		rec = 6144
	default:
		rec = 8192
	}
	if extra := enabledMods - 8; extra > 0 {
		rec += (extra / 10) * 512
	}
	max := totalMB * 3 / 4
	max = max / 256 * 256
	if max < 2048 {
		max = 2048
	}
	if rec > max {
		rec = max
	}
	rec = rec / 256 * 256
	if rec < 2048 {
		rec = 2048
	}
	reason := "Установлено " + gb(totalMB) + " ГБ, включено модов: " + itoa(enabledMods) + ". Остальное оставляем Windows и браузеру."
	if lang == "en" {
		reason = gb(totalMB) + " GB installed, " + itoa(enabledMods) + " mods enabled. The rest stays for Windows and background apps."
	}
	return RamAdvice{RecMB: rec, MaxMB: max, MinMB: 2048, Reason: reason}
}

func gb(mb int) string {
	v := float64(mb) / 1024
	return trimZero(v)
}

func trimZero(v float64) string {
	s := itoa(int(v * 10))
	if len(s) < 2 {
		s = "0" + s
	}
	whole, frac := s[:len(s)-1], s[len(s)-1:]
	if frac == "0" {
		return whole
	}
	return whole + "." + frac
}

func itoa(n int) string {
	if n == 0 {
		return "0"
	}
	neg := n < 0
	if neg {
		n = -n
	}
	var b []byte
	for n > 0 {
		b = append([]byte{byte('0' + n%10)}, b...)
		n /= 10
	}
	if neg {
		b = append([]byte{'-'}, b...)
	}
	return string(b)
}

func enabledModCount(p Paths) int {
	m, _ := filepath.Glob(filepath.Join(p.Mods, "*.jar"))
	return len(m)
}
