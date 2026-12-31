package main

import (
	"os"
	"path/filepath"
	"regexp"
	"sort"
	"strings"
	"time"
)

// CrashReport is a human readable explanation of why the game stopped.
type CrashReport struct {
	Title  string `json:"title"`
	Cause  string `json:"cause"`
	Fix    string `json:"fix"`
	Detail string `json:"detail"`
	File   string `json:"file"`
	Code   int    `json:"code"`
	Time   string `json:"time"`
}

type crashRule struct {
	re         *regexp.Regexp
	title      string
	cause, fix func(m []string) string
}

func s(v string) func([]string) string { return func([]string) string { return v } }

var crashRules = []crashRule{
	{regexp.MustCompile(`ClassCastException: class java\.util\.ArrayList cannot be cast to class org\.objectweb\.asm\.tree\.AnnotationNode|FactoryRedirectWrapperMixinTransformer`),
		"Конфликт версий Mixin (Fabric Loader слишком старый)",
		s("ViaFabricPlus использует более новый MixinExtras, чем встроен в вашу версию Fabric Loader."),
		s("В настройках поставьте Fabric Loader 0.19.5 или новее и запустите игру снова.")},
	{regexp.MustCompile(`(?:NoClassDefFoundError|ClassNotFoundException): ([\w./$]+)`),
		"Не хватает библиотеки",
		func(m []string) string {
			return "Мод пытается загрузить класс " + strings.ReplaceAll(m[1], "/", ".") + ", но его нет ни в одном моде."
		},
		s("Пересоберите клиент через start.bat (он докачивает нужные библиотеки) и положите новый jar в папку mods. Если ошибка про другой мод, переустановите его.")},
	{regexp.MustCompile(`Could not execute entrypoint stage '(\w+)' due to errors, provided by '([\w-]+)'`),
		"Мод упал при запуске",
		func(m []string) string {
			return "Мод «" + m[2] + "» вызвал ошибку на этапе «" + m[1] + "»."
		},
		s("Отключите этот мод во вкладке «Моды» и запустите снова. Если это DeepSeek Client, пришлите отчёт разработчику.")},
	{regexp.MustCompile(`Mixin transformation of ([\w.$]+) failed|MixinTransformerError|InvalidInjectionException|MixinApplyError`),
		"Ошибка Mixin: моды конфликтуют",
		s("Два мода пытаются изменить один и тот же код Minecraft, либо мод собран под другую версию игры."),
		s("Отключите лишние моды (особенно рендер-моды вроде Sodium/Iris) и проверьте, что версия мода подходит к Minecraft.")},
	{regexp.MustCompile(`OutOfMemoryError|GC overhead limit exceeded|Could not reserve enough space`),
		"Не хватило оперативной памяти",
		s("Java израсходовала всю выделенную память или Windows не смогла её выделить."),
		s("Во вкладке «Настройки» нажмите «Рекомендовать» у памяти или уменьшите объём, если он больше свободной памяти компьютера.")},
	{regexp.MustCompile(`UnsupportedClassVersionError|class file version (\d+)|requires Java (\d+)`),
		"Неподходящая версия Java",
		s("Мод или игра собраны под более новую Java, чем та, что запускает игру."),
		s("Нужна Java 25. Оставьте поле «Путь к Java» пустым, и лаунчер скачает нужную версию.")},
	{regexp.MustCompile(`Mod resolution failed|Incompatible mod set|Unmet dependency|requires (?:any )?version`),
		"Несовместимый набор модов",
		s("Какому-то моду нужен другой мод или другая версия Minecraft/Fabric."),
		s("Прочитайте строку «Mod X requires …» в логе и поставьте недостающий мод либо удалите мешающий.")},
	{regexp.MustCompile(`GLFW error|GLFW_VERSION_UNAVAILABLE|Failed to create (?:the )?window|OpenGL|WGL|Pixel format not accelerated|Could not create Vulkan|vkCreate`),
		"Проблема с видеокартой или драйвером",
		s("Игра не смогла создать окно или инициализировать графику."),
		s("Обновите драйвер видеокарты. Если используете оверлеи (Discord, MSI Afterburner, OBS), отключите их на время запуска.")},
	{regexp.MustCompile(`EXCEPTION_ACCESS_VIOLATION|SIGSEGV|A fatal error has been detected by the Java Runtime`),
		"Аварийное падение Java",
		s("Сбой произошёл в нативной библиотеке: чаще всего драйвер видеокарты, оверлей или антивирус."),
		s("Обновите драйвер, закройте оверлеи, добавьте папку DeepSeekClient в исключения антивируса.")},
	{regexp.MustCompile(`UnknownHostException|SocketTimeoutException|Connection timed out|Failed to download`),
		"Нет подключения к сети",
		s("Не удалось связаться с сервером (загрузка файлов или подключение)."),
		s("Проверьте интернет, VPN и брандмауэр, затем попробуйте снова.")},
	{regexp.MustCompile(`AccessDeniedException|FileSystemException|Permission denied`),
		"Нет доступа к файлу",
		s("Файл занят другой программой или защищён от записи."),
		s("Закройте другие копии игры и антивирус, который может блокировать папку, и запустите снова.")},
	{regexp.MustCompile(`java\.lang\.NullPointerException|java\.lang\.IllegalStateException|java\.lang\.RuntimeException`),
		"Ошибка внутри мода или игры",
		s("В коде произошло необработанное исключение."),
		s("Откройте отчёт ниже: в строках «at …» видно, какой мод виноват. Отключите его и повторите.")},
}

// analyzeCrash looks at the newest crash report (written after `since`) and the tail of the game log.
func analyzeCrash(p Paths, since time.Time, exitCode int, tail []string) *CrashReport {
	text := ""
	file := ""
	dir := filepath.Join(p.Root, "crash-reports")
	type cf struct {
		path string
		t    time.Time
	}
	var files []cf
	if es, err := os.ReadDir(dir); err == nil {
		for _, e := range es {
			if st, err := e.Info(); err == nil && !e.IsDir() && st.ModTime().After(since.Add(-2*time.Second)) {
				files = append(files, cf{filepath.Join(dir, e.Name()), st.ModTime()})
			}
		}
	}
	sort.Slice(files, func(i, j int) bool { return files[i].t.After(files[j].t) })
	if len(files) > 0 {
		if b, err := os.ReadFile(files[0].path); err == nil {
			text, file = string(b), files[0].path
		}
	}
	if m, _ := filepath.Glob(filepath.Join(p.Root, "hs_err_pid*.log")); len(m) > 0 && text == "" {
		sort.Strings(m)
		if st, err := os.Stat(m[len(m)-1]); err == nil && st.ModTime().After(since) {
			if b, err := os.ReadFile(m[len(m)-1]); err == nil {
				text, file = string(b), m[len(m)-1]
			}
		}
	}
	joined := strings.Join(tail, "\n")
	if text == "" {
		text = joined
	}
	if len(text) > 400*1024 {
		text = text[:400*1024]
	}
	rep := &CrashReport{Code: exitCode, File: file, Time: time.Now().Format("15:04:05"),
		Title: "Игра завершилась с ошибкой", Cause: "Точную причину определить не удалось.",
		Fix: "Откройте вкладку «Логи» и пришлите последние строки разработчику."}
	for _, r := range crashRules {
		if m := r.re.FindStringSubmatch(text); m != nil {
			rep.Title, rep.Cause, rep.Fix = r.title, r.cause(m), r.fix(m)
			break
		}
	}
	rep.Detail = crashExcerpt(text)
	return rep
}

func crashExcerpt(text string) string {
	lines := strings.Split(strings.ReplaceAll(text, "\r", ""), "\n")
	for i, l := range lines {
		if strings.HasPrefix(l, "Description:") || strings.Contains(l, "Exception") || strings.Contains(l, "ERROR") {
			end := i + 14
			if end > len(lines) {
				end = len(lines)
			}
			out := strings.Join(lines[i:end], "\n")
			if len(out) > 3000 {
				out = out[:3000]
			}
			return out
		}
	}
	if len(lines) > 12 {
		lines = lines[len(lines)-12:]
	}
	return strings.Join(lines, "\n")
}
