# Third-Party Notices - STORM GBCA

**STORM GBCA** incorporates or interacts with open-source software, emulation cores, libraries, standards, and utilities developed by their respective authors. All trademarks and copyrights belong to their respective owners.

## Attributed Components and Upstream Projects

### Ядра эмуляции и референсы

- **[mGBA](https://github.com/mgba-emu/mgba)** (**endrift** и участники проекта) - основное высокоскоростное и точное ядро эмуляции Nintendo Game Boy, Game Boy Color, Super Game Boy и Game Boy Advance, поддержка Dolphin JoyBus и Game Boy Printer.
- **[SameBoy](https://github.com/LIJI32/SameBoy)** (**Lior Halphon / LIJI32**) - дополнительное высокоточное ядро для GB/GBC/SGB и **Analogue Pocket (`.pocket`)**, эталонные 7 режимов цветокоррекции LCD и 3-режимный фильтр верхних частот аудио.
- **[PokeMini](https://github.com/libretro/PokeMini)** (**JustBurn** и участники libretro) - ядро эмуляции **Nintendo Pokemon Mini**.
- **[SkyEmu](https://github.com/skylersaleh/SkyEmu)** (**Skyler Saleh**) - архитектура единого LCD/субпиксельного шейдера с гостингом и концепция 64-байтного XOR дельта-сжатия буфера перемотки назад.
- **[NanoBoyAdvance (`phoenix`)](https://codeberg.org/nba-emu/NanoBoyAdvance)** (**fleroviux**) - референс высококачественной интерполяции GBA-аудио (MP2K / DirectSound) и цветовых матриц LCD AGB-001 / AGS-101.
- **[ares](https://github.com/ares-emulator/ares)** (**Near** и команда ares) - идеи динамического контроля частоты аудио (Dynamic Rate Control) и упреждения кадров Run-Ahead.
- **[Gambatte-libretro](https://github.com/libretro/gambatte-libretro)** (**sinamas** и команда libretro) - вдохновение и коллекция классических цветовых палитр DMG / GBC / SGB / TWB64.
- **[VisualBoyAdvance-M](https://github.com/visualboyadvance-m/visualboyadvance-m)**, **[MesenCE](https://github.com/nesdev-org/MesenCE)** (**Sour**) и **[GBE+](https://github.com/shonumi/gbe-plus)** (**Shonumi**) - вдохновение для универсального парсера чит-кодов, поканального 6-канального аудиомикшера, RAM Cheat Finder и работы с периферией и датчиками.

### Форматы, архивы, аудио и образы

- **[Google Oboe](https://github.com/google/oboe)** - библиотека низколатентного вывода аудио AAudio / OpenSL ES для Android.

### Шейдеры, графика и масштабирование

- **[librashader](https://github.com/SnowflakePowered/librashader)** (**Ronny Chan / SnowflakePowered**) - высокопроизводительный кросс-API движок шейдеров RetroArch `.slangp` для OpenGL ES 3 и Vulkan.
- **Jetpack Compose**, **Coil** и **[Libretro Thumbnails](https://github.com/libretro-thumbnails)** - UI-фреймворки, процедурный 2D/3D-рендеринг и официальная база обложек игр.

### Библиотеки, интерфейсные фреймворки и рантаймы

- **[WatermelonDS](https://github.com/SapphireRhodonite/WatermelonDS)** (**SapphireRhodonite**) - референс визуальной дизайн-системы, 3D-экран настройки клавиш, структура настроек и меню паузы, раздельные кнопки быстрых действий, процедурные 3D-скины и двойное зеркало обновлений.
- **Rust, Tao, Wry, Axum, Tokio, WebView2, WASAPI, XInput, WebGL2:** авторы и сообщества соответствующих открытых проектов - основа нового настольного клиента Windows.

### Драйверы GPU

- **libadrenotools и драйверы Vulkan / Turnip для устройств Qualcomm Adreno на Android.**

### Инструменты, сервисы и тестирование

- **[master1274 (4PDA)](https://4pda.to/forum/index.php?showuser=5042804)** - особая благодарность за тестирование, подробные отчёты об ошибках и предложения по улучшению интерфейса и производительности.
- **[RetroAchievements / rcheevos](https://github.com/RetroAchievements/rcheevos)** (**Jamiras** и сообщество RetroAchievements) - официальная C-библиотека хеширования ROM, живого исполнения достижений, таблиц лидеров, Rich Presence и 100% соответствия режиму **Hardcore** (проверенные HTTP POST запросы, 3-сегментный User-Agent, блокировка загрузки состояний, перемотки, читов, RAM Finder, разгона, замедления и покадрового шага в Hardcore с сохранением возможности сохранения состояний для отладки, а также офлайн-очередь синхронизации).

## Prebuilt Native Libraries (Android `jniLibs`)

The repository includes prebuilt native shared libraries required for reproducible Android APK packaging:

- `app/src/main/jniLibs/arm64-v8a/liblibrashader.so`
- `app/src/main/jniLibs/armeabi-v7a/liblibrashader.so`
- `app/src/main/jniLibs/x86_64/liblibrashader.so`

## License Compliance

Upstream third-party components retain their original licenses (MIT, Apache-2.0, BSD, MPL-2.0, LGPL, or GPL as specified in their respective source trees and upstream repositories).
