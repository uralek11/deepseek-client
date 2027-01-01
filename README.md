<div align="center">

<img src="launcher/assets/logo.png" width="140" alt="DeepSeek Client logo">

# DeepSeek Client

**Чит-клиент для Minecraft (Fabric) со своим лаунчером**

**Новости чит-клиента и бета-тесты — в нашем ТГК: https://t.me/deepseek_Client_2026**



**новости чит клента и бета тесты только в нашем тгк https://t.me/deepseek_Client_2026**

[![Downloads](https://img.shields.io/github/downloads/uralek11/deepseek-client/total?style=for-the-badge&color=2ea44f)](../../releases)
[![Latest release](https://img.shields.io/github/v/release/uralek11/deepseek-client?style=for-the-badge)](../../releases/latest)
[![License](https://img.shields.io/badge/license-free%20to%20use-2ea44f?style=for-the-badge)](#лицензия)

[Скачать последнюю версию](../../releases/latest) · [Как запустить](#-как-запустить)

</div>

---

## О проекте

**DeepSeek Client** — клиентский мод для Minecraft (Fabric) со своим лаунчером.
У лаунчера своя файловая система (папки логов, модов, версий), автоматическая
загрузка нужных файлов Minecraft/Fabric и приятный интерфейс — всё в одном `.exe`.

В этом репозитории публикуется исходный код лаунчера (на Go) **и исходный код
самого мода** (`mod/`) — всё, что относится непосредственно к DeepSeek Client.
Сторонние вендорные зависимости (Baritone, Meteor Client и т.д., подключаемые
как обычные библиотеки, а не как собственный код проекта) в исходники не
включены — это отдельные open-source проекты со своими репозиториями.

## 📦 Как запустить

1. Перейди в [Releases](../../releases/latest).
2. Скачай `DeepSeekLauncher.exe` и `deepseek-client.jar`.
3. Положи `deepseek-client.jar` в папку лаунчера (`mods/`, создаётся автоматически
   при первом запуске) — либо просто запусти `DeepSeekLauncher.exe`, он сам
   предложит, куда его поместить.
4. Запусти `DeepSeekLauncher.exe` и жми **Играть**.

Требования: Java 25 (лаунчер подскажет, если её нет).

## ✨ Возможности лаунчера

- Свой интерфейс: ник, память (RAM), настройки, список модов вкл/выкл.
- Собственная файловая система: `logs/`, `mods/`, `versions/`, `config/`.
- Автоматическая загрузка Fabric Loader и файлов Minecraft при первом запуске.
- Отчёт о вылете игры с понятным описанием причины.
- Индикатор состояния игры (запущена / остановлена) и кнопка остановки.

## 🛠️ Сборка из исходников

Нужен установленный [Go](https://go.dev/) 1.24+ для лаунчера и JDK 25 + Gradle
(через `gradlew`) для мода.

**Лаунчер:**

```bash
cd launcher
go build -o DeepSeekLauncher.exe .
```

Для сборки под Windows с другой платформы:

```bash
GOOS=windows GOARCH=amd64 go build -ldflags "-s -w -H=windowsgui" -o DeepSeekLauncher.exe .
```

**Мод:** проект в `mod/` — стандартный Fabric/Gradle-проект. Собирается через
`./gradlew build` (нужны также зависимости, не входящие в этот репозиторий —
см. раздел выше).

## Лицензия

DeepSeek Client можно свободно скачивать и использовать — каждый, кто скачал
лаунчер или мод, может им пользоваться без ограничений по личному использованию.

Что нельзя:
- Выдавать проект за свой, удаляя упоминание DeepSeek Client и авторства.
- Продавать клиент или брать деньги за доступ к нему.

Проект распространяется «как есть», без каких-либо гарантий.
