<div align="center">

<img src="launcher/assets/logo.png" width="140" alt="DeepSeek Client logo">

# DeepSeek Client

**Кастомный лаунчер для Minecraft-клиента DeepSeek (Fabric)**



**новости чит клента и бета тесты только в нашем тгк https://t.me/deepseek_Client_2026**

[![Downloads](https://img.shields.io/github/downloads/uralek11/deepseek-client/total?style=for-the-badge&color=2ea44f)](../../releases)
[![Latest release](https://img.shields.io/github/v/release/uralek11/deepseek-client?style=for-the-badge)](../../releases/latest)
[![License](https://img.shields.io/badge/license-personal%20use%20only-lightgrey?style=for-the-badge)](#лицензия)

[Скачать последнюю версию](../../releases/latest) · [Как запустить](#-как-запустить)

</div>

---


## О проекте

**DeepSeek Client** — лаунчер для Fabric-клиента DeepSeek (Minecraft). У лаунчера
своя файловая система (папки логов, модов, версий), автоматическая загрузка
нужных файлов Minecraft/Fabric и приятный интерфейс — всё в одном `.exe`.

В этом репозитории публикуется **только исходный код самого лаунчера** (на Go).
Исходники самого игрового мода (клиента) закрыты и не публикуются — в релизах
доступен только уже собранный `.jar` мода и готовый `.exe` лаунчера.
новости чит клента и бета тесты только в нашем тгк https://t.me/deepseek_Client_2026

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

## 🛠️ Сборка лаунчера из исходников

Нужен установленный [Go](https://go.dev/) 1.24+.

```bash
cd launcher
go build -o DeepSeekLauncher.exe .
```

Для сборки под Windows с другой платформы:

```bash
GOOS=windows GOARCH=amd64 go build -ldflags "-s -w -H=windowsgui" -o DeepSeekLauncher.exe .
```

## Лицензия

Проект сделан для личного использования. Исходники лаунчера открыты для
ознакомления; использование и распространение мода (`.jar`) за пределами
личного применения не предполагается.
