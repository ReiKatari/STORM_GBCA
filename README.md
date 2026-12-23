<p align="center"><img src="logo.png" width="220" alt="STORM GBCA Logo" /></p>
<h1 align="center">STORM GBCA</h1>
<img src="https://img.shields.io/badge/Platform-GB%20%7C%20GBC%20%7C%20GBA%20%7C%20Pokemon%20Mini-00E5FF?style=flat-square" alt="Platform GB GBC GBA Pokemon Mini" />
<img src="https://img.shields.io/badge/Core-mGBA%20%7C%20SameBoy%20%7C%20PokeMini-7C3AED?style=flat-square" alt="Core mGBA SameBoy PokeMini" />
<img src="https://img.shields.io/badge/Android-Kotlin%20%7C%20Jetpack%20Compose%20%7C%20API%2026%2B-3DDC84?style=flat-square" alt="Android Kotlin Jetpack Compose API 26+" />
<img src="https://img.shields.io/badge/Desktop-.NET%2010%20%7C%20Avalonia%20UI%20%7C%20SkiaSharp-8B5CF6?style=flat-square" alt="Desktop .NET 10 Avalonia UI SkiaSharp" />
<img src="https://img.shields.io/badge/Graphics-Vulkan%201.1%20%7C%20GLES%203.2%20%7C%20librashader-F97316?style=flat-square" alt="Graphics Vulkan 1.1 GLES 3.2 librashader" />
<img src="https://img.shields.io/badge/License-MPL--2.0-22C55E?style=flat-square" alt="License MPL-2.0" />

> Флагманский кроссплатформенный эмулятор Nintendo Game Boy, Game Boy Color, Game Boy Advance, Super Game Boy, Nintendo Pokemon Mini, Analogue Pocket и GB Studio для Android и Windows x64 с единым ядром STORM CORE, 54 аутентичными 3D-скинами, мультиплеером и RetroAchievements.

**Версия:** `2.13.12` | **GitHub:** [STORM_GBCA](https://github.com/ReiKatari/STORM_GBCA) | **Релизы:** [Релиз 2.13.12](https://github.com/ReiKatari/STORM_GBCA/releases/tag/2.13.12) | **STORM GAMES WORLD:** [Страница программы](https://stormgamesworld.ru/programs?repo=STORM_GBCA) | **Конфиденциальность:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md) | **Лицензии:** [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md)

## О проекте

**STORM GBCA** - это современный бесплатный эмулятор с открытым исходным кодом (MPL-2.0, без рекламы, подписок и телеметрии) для портативных систем **Nintendo Game Boy (DMG / Pocket / Light / Super Game Boy)**, **Nintendo Game Boy Color**, **Nintendo Game Boy Advance (GBA / GBA SP / Game Boy Micro)**, **Nintendo Pokemon Mini (`.min`)**, **Analogue Pocket (`.pocket`)** и проектов **GB Studio** на **Android 8.0+ (API 26+)** и **Windows 10/11 (x64)**.

Приложение открывается в полноэкранном режиме без системных панелей и стартовой заставки, использует единое оптимизированное нативное ядро **STORM CORE** с ускорителем **STORM COMPILER**, поддерживает шейдеры RetroArch (`librashader`), внутреннее масштабирование `1x..4x`, аппаратные датчики и аксессуары (RTC, Solar Sensor, Gyro, Tilt, Rumble, Dolphin JoyBus, Game Boy Printer), а также полную локализацию на 12 языков.

## Технологический стек

- **Ядро и компилятор**: C/C++20, mGBA, SameBoy, PokeMini, STORM COMPILER (W^X JIT, SIMD, AVX2, ARM64 NEON)
- **Android**: Kotlin, Jetpack Compose, Android NDK 28, Google Oboe, Coil, libadrenotools
- **Windows x64**: .NET 10, Avalonia UI, SkiaSharp, WinMM Audio, STORM INSTALLER
- **Графика и шейдеры**: Vulkan 1.1, OpenGL ES 3.2, librashader (.glsl, .glslp, .slang, .slangp), FSR 1, FSR 3
- **Онлайн и архивы**: RetroAchievements (rcheevos), Link Cable / RFU / IR / JoyBus Netplay, libretro-thumbnails, Apache Commons Compress, ZIP, 7Z
- **Сборка и качество**: CMake, Ninja, Gradle, MSVC, 317 правил EQ8 Ultra (E001-E317)

## Поддерживаемые платформы и форматы

| Платформа | Форматы | Особенности и BIOS |
| --- | --- | --- |
| **Nintendo Game Boy / Super Game Boy** | `.gb`, `.sgb`, `.zip`, `.7z` | Встроенный HLE BIOS, 28 палитр DMG/GBC/SGB, рамки SGB (`256x224`), GB Printer |
| **Nintendo Game Boy Color** | `.gbc`, `.zip`, `.7z` | 7 режимов цветокоррекции LCD (32K RGB555 LUT), IR, 3-режимный high-pass фильтр |
| **Nintendo Game Boy Advance** | `.gba`, `.zip`, `.7z` | Встроенный HLE BIOS, RTC, Solar Sensor, Gyro, Tilt, Rumble, Wireless RFU, Dolphin JoyBus |
| **Nintendo Pokemon Mini** | `.min`, `.zip`, `.7z` | Встроенный FreeBIOS, нативный экран `96x64 @ 72 Гц`, 14 палитр LCD, клавиши `C` / `Power` / `Shake`, EEPROM |
| **Analogue Pocket** | `.pocket`, `.zip`, `.7z` | Аппаратная перестановка регистров `0xFF4E` LCDC и `0xFF41` STAT |
| **GB Studio** | `.gb`, `.gbc`, `.pocket` | Автоопределение движка, профили экрана и оверлея |

| Файл релиза | Платформа | Описание |
| --- | --- | --- |
| `STORM_GBCA_2.13.12.apk` | Android 8.0+ (`arm64-v8a`, `armeabi-v7a`, `x86_64`) | Подписанный APK с единым ядром, 54 3D-скинами, `/storage/emulated/0/STORM GBCA/` и 12 языками |
| `STORM_GBCA_2.13.12_Windows.zip` | Windows 10/11 (x64) | Портативная сборка `STORM GBCA.exe` + `storm_gbca_core.dll` |
| `STORM_GBCA_2.13.12_Setup.exe` | Windows 10/11 (x64) | Установщик `STORM INSTALLER` с подписью `STORM TEAM` и чистым удалением |

## Ключевые возможности

- **Единое ядро STORM CORE и STORM COMPILER**: автоматическая маршрутизация GB, GBC, GBA, SGB, Pokemon Mini, Analogue Pocket и GB Studio без лишних переключателей в меню, wait-free SPSC-буфер (65536 фреймов), кубическая/Эрмитова интерполяция звука 48 кГц, Dynamic Rate Control (`59.7275 Гц -> 60 Гц`), Run-Ahead `0..2` кадра, выравнивание `alignas(64)` и флаги `-O3` / `/O2 /Gy /OPT:REF /OPT:ICF`.
- **Графика, Vulkan и шейдеры**: Vulkan 1.1 и OpenGL ES 3.2, менеджер драйверов ARM Mali PanVK (`malisx2`) и Qualcomm Adreno (`libadrenotools`), встроенный LCD-постпроцессор, `dot.glsl`, `lcd-grid-v2`, `zfast-lcd`, `crt-geom`, `crt-lottes`, `pixellate`, `sabr-v3`, FSR 1/3, режимы 3D-глубины и 7 калибровочных ТВ-таблиц с живым фоном.
- **54 процедурных 3D-скина, безели и оверлеи**: отдельные профили для каждой из 6 платформ (12 GB + 12 GBC + 16 GBA + 4 Pokemon Mini + 6 Analogue Pocket + 4 GB Studio), 19 стилей кнопок, блок `TB/TA` над `B/A`, 6 системных безелей с импортом PNG/JPG/WebP, автоскрытие сенсорного оверлея при подключении геймпада и проверенная геометрия без наложений.
- **Быстрое сохранение/загрузка и перемотка**: мгновенные слоты сохранений (`F5` / `F8`), автосохранение, перемотка времени назад (Rewind) с O(1) вытеснением и 64-байтным XOR дельта-сжатием, а также блокировка загрузки состояний, перемотки, читов и разгона в режиме RetroAchievements **Hardcore**.
- **Читы, RAM-сканер и патчи**: поддержка GameShark 1/3, Action Replay 3, CodeBreaker / GameShark SP, Game Genie, Raw-кодов, живого RAM Cheat Finder и мягкого патчирования IPS, IPS32, UPS, BPS.
- **Онлайн, мультиплеер и аудио DSP**: Link Cable, GBA Wireless Adapter (RFU), GBC IR, Dolphin JoyBus, Game Boy Printer, RetroAchievements (Softcore / Hardcore 2x с офлайн-очередью), 6-канальный аудиомикшер и двухступенчатая стереопанорама Dual-Stage (якорь баса 140 Гц, псевдостерео >220 Гц, мягкий лимитер 0.85, кэш `std::exp`).
- **Единая папка хранения `/storage/emulated/0/STORM GBCA/` (E317)**: при наличии разрешения доступа к файлам создаются все 13 стандартных подпапок (`bios`, `saves`, `states`, `cheats`, `covers`, `screenshots`, `shaders`, `bezels`, `roms`, `logs`, `settings`, `drivers`, `cache`) с безопасным односторонним копированием существующих данных и откатом к Scoped Storage; драйверы Vulkan `.so` остаются в `filesDir/vulkan_drivers`.
- **Каталог SGW, обновления и 12 языков**: интеграция с STORM GAMES WORLD (проверка `md5`, `crc`, `fileSizeBytes`, `chdSha1`, приоритет `/dl/<releaseId>`), двойное зеркало обновлений (GitHub / SGW) и 100% локализация на 12 языков (`ru`, `en`, `de`, `fr`, `es`, `it`, `pt`, `ja`, `zh`, `ko`, `hi`, `id`) с живым переключением на Windows.

## Инструкция по использованию и горячие клавиши

### Быстрый старт (Android и Windows)
1. Запустите **STORM GBCA** и добавьте папку с ROM в **«Настройки -> Библиотека, обложки и бейджи -> Папки с ROM»** или загрузите игру из каталога **STORM GAMES WORLD** (также поддерживается перетаскивание `.gb`, `.gbc`, `.gba`, `.sgb`, `.min`, `.pocket`, `.zip`, `.7z` в окно на Windows).
2. Настройте независимые 3D-скин, тему, безел, стиль кнопок, шейдер RetroArch и раскладку для каждой из 6 платформ в настройках или меню паузы.
3. Для переназначения физического геймпада и клавиатуры откройте **«Настройки -> Управление, экраны и 3D-скины -> Физический геймпад и клавиши»**, а для сетевой игры и аксессуаров - **«Настройки -> Сетевая и локальная игра»**.

### Горячие клавиши (Windows)
- **Управление**: Стрелки / `WASD` (D-Pad), `Z` / `J` (B), `X` / `K` (A), `C` (кнопка `C` Pokemon Mini), `A` / `Q` (L), `S` / `E` (R), `Enter` (Start), `Backspace` (Select), геймпады **XInput** с виброотдачей.
- **`Ctrl+K`** - Быстрый поиск и запуск игры
- **`Esc`** - Открыть / закрыть меню паузы
- **`F5` / `F8`** - Быстрое сохранение / Быстрая загрузка
- **`Space`** - Ускорение эмуляции (Fast-Forward)
- **`R`** - Перемотка времени назад (Rewind)
- **`F11`** - Полноэкранный режим
- **`F12`** - Сохранить скриншот в PNG (`%APPDATA%\STORM_GBCA\screenshots`)

## Сборка из исходного кода

### Требования
- **Android**: JDK 21, Android SDK Platform 36 (`compileSdk = 36`, `minSdk = 26`), Android NDK `28.0.13004108`, CMake `3.22.1+`, Ninja.
- **Windows x64**: Visual Studio 2022 / Insiders (MSVC), CMake, Ninja, Windows SDK 10.0, .NET 10 SDK (`10.0+`).

### Команды сборки
```bash
git clone https://github.com/ReiKatari/STORM_GBCA.git
cd STORM_GBCA

# 1. Нативное ядро (Windows x64, низконагруженная сборка)
cmake -S core -B core/build_win -G Ninja -DCMAKE_BUILD_TYPE=Release
cmake --build core/build_win --parallel 4
./core/build_win/core_smoke_test.exe

# 2. Клиент Windows x64 (.NET 10 + Avalonia)
dotnet publish windows/src/StormGbca.Desktop/StormGbca.Desktop.csproj -c Release -r win-x64 --self-contained true -m:2

# 3. Релизная сборка Android APK (низконагруженная сборка)
./gradlew :app:assembleRelease --max-workers=2 -Dorg.gradle.priority=low
```

## Благодарности и открытые проекты (Credits)

Проект **STORM GBCA** создан благодаря ценному вкладу тестировщиков и выдающейся работе авторов открытых проектов:

- **[master1274 (4PDA)](https://4pda.to/forum/index.php?showuser=5042804)** - особая благодарность за тестирование, подробные отчёты об ошибках и предложения по улучшению интерфейса и производительности.
- **[mGBA](https://github.com/mgba-emu/mgba)** (**endrift** и участники проекта) - основное высокоскоростное и точное ядро эмуляции Nintendo Game Boy, Game Boy Color, Super Game Boy и Game Boy Advance, поддержка Dolphin JoyBus и Game Boy Printer.
- **[SameBoy](https://github.com/LIJI32/SameBoy)** (**Lior Halphon / LIJI32**) - дополнительное высокоточное ядро для GB/GBC/SGB и **Analogue Pocket (`.pocket`)**, эталонные 7 режимов цветокоррекции LCD и 3-режимный фильтр верхних частот аудио.
- **[PokeMini](https://github.com/libretro/PokeMini)** (**JustBurn** и участники libretro) - ядро эмуляции **Nintendo Pokemon Mini** (`.min`, `96x64 @ 72 Гц`, FreeBIOS, EEPROM, датчик встряски, GPL-3.0).
- **[librashader](https://github.com/SnowflakePowered/librashader)** (**Ronny Chan / SnowflakePowered**) - высокопроизводительный кросс-API движок шейдеров RetroArch `.slangp` для OpenGL ES 3 и Vulkan.
- **[SkyEmu](https://github.com/skylersaleh/SkyEmu)** (**Skyler Saleh**) - архитектура единого LCD/субпиксельного шейдера с гостингом и концепция 64-байтного XOR дельта-сжатия буфера перемотки назад.
- **[NanoBoyAdvance (`phoenix`)](https://codeberg.org/nba-emu/NanoBoyAdvance)** (**fleroviux**) - референс высококачественной интерполяции GBA-аудио (MP2K / DirectSound) и цветовых матриц LCD AGB-001 / AGS-101.
- **[ares](https://github.com/ares-emulator/ares)** (**Near** и команда ares) - идеи динамического контроля частоты аудио (Dynamic Rate Control) и упреждения кадров Run-Ahead.
- **[Gambatte-libretro](https://github.com/libretro/gambatte-libretro)** (**sinamas** и команда libretro) - вдохновение и коллекция классических цветовых палитр DMG / GBC / SGB / TWB64.
- **[VisualBoyAdvance-M](https://github.com/visualboyadvance-m/visualboyadvance-m)**, **[MesenCE](https://github.com/nesdev-org/MesenCE)** (**Sour**) и **[GBE+](https://github.com/shonumi/gbe-plus)** (**Shonumi**) - вдохновение для универсального парсера чит-кодов, поканального 6-канального аудиомикшера, RAM Cheat Finder и работы с периферией и датчиками.
- **[RetroAchievements / rcheevos](https://github.com/RetroAchievements/rcheevos)** (**Jamiras** и сообщество RetroAchievements) - официальная C-библиотека хеширования ROM, живого исполнения достижений, таблиц лидеров, Rich Presence и 100% соответствия режиму **Hardcore** (проверенные HTTP POST запросы, 3-сегментный User-Agent, блокировка загрузки состояний, перемотки, читов, RAM Finder, разгона, замедления и покадрового шага в Hardcore с сохранением возможности сохранения состояний для отладки, а также офлайн-очередь синхронизации).
- **[Google Oboe](https://github.com/google/oboe)** - библиотека низколатентного вывода аудио AAudio / OpenSL ES для Android.
- **[WatermelonDS](https://github.com/SapphireRhodonite/WatermelonDS)** (**SapphireRhodonite**) - референс визуальной дизайн-системы, 3D-экран настройки клавиш, структура настроек и меню паузы, раздельные кнопки быстрых действий, процедурные 3D-скины и двойное зеркало обновлений.
- **[Avalonia UI](https://avaloniaui.net/)**, **[SkiaSharp](https://github.com/mono/SkiaSharp)**, **Jetpack Compose**, **Coil** и **[Libretro Thumbnails](https://github.com/libretro-thumbnails)** - UI-фреймворки, процедурный 2D/3D-рендеринг и официальная база обложек игр.

## Лицензия, конфиденциальность и информация о бесплатности

**STORM GBCA** полностью бесплатен и распространяется с открытым исходным кодом (**MPL-2.0**): **0** рекламы, **0** платных версий и подписок, **0** встроенных покупок и **0** телеметрии. Подробные условия и перечень компонентов доступны в файлах [LICENSE](LICENSE), [PRIVACY_POLICY.md](PRIVACY_POLICY.md), [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) и на портале [stormgamesworld.ru](https://stormgamesworld.ru/programs?repo=STORM_GBCA).
