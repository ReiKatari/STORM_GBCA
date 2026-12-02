<p align="center">
  <img src="logo.png" width="220" alt="STORM GBCA Logo" />
</p>

<h1 align="center">STORM GBCA</h1>

<p align="center">
  <strong>Флагманский кроссплатформенный эмулятор Nintendo Game Boy, Game Boy Color, Game Boy Advance, Nintendo Pokemon Mini, Analogue Pocket (.pocket) и GB Studio для Android и Windows x64 (единое оптимизированное ядро STORM CORE + STORM COMPILER + Vulkan 1.1 + RetroArch librashader + 54 аутентичных 3D-скина + 19 стилей кнопок + Link Cable / Wireless RFU / Dolphin JoyBus / GB Printer + интерфейс STORM DS Watermelon / AuroraFluid)</strong><br />
  Версия <code>2.5.0</code> | Платформы: <code>Android (arm64-v8a, armeabi-v7a, x86_64)</code> и <code>Windows x64</code>
</p>

<p align="center">
  <a href="https://github.com/ReiKatari/STORM_GBCA">GitHub Repository</a> -
  <a href="https://github.com/ReiKatari/STORM_GBCA/releases/tag/2.5.0">Релиз STORM GBCA 2.5.0</a> -
  <a href="https://stormgamesworld.ru/programs?repo=STORM_GBCA">Страница на STORM GAMES WORLD</a> -
  <a href="PRIVACY_POLICY.md">Политика конфиденциальности (Privacy Policy)</a> -
  <a href="THIRD_PARTY_LICENSES.md">Лицензии и компоненты (Third-Party Licenses)</a>
</p>

---

## О проекте

**STORM GBCA** - это современный 100% бесплатный эмулятор с открытым исходным кодом (MPL-2.0, без рекламы, без платных подписок и без телеметрии) для семейства портативных консолей **Nintendo Game Boy (DMG / Pocket / Light / Super Game Boy)**, **Nintendo Game Boy Color (GBC)**, **Nintendo Game Boy Advance (GBA / GBA SP / Game Boy Micro)**, **Nintendo Pokemon Mini (`.min`)**, **Analogue Pocket (`.pocket`)** и проектов **GB Studio** для **Android 8.0+ (API 26+)** и **Windows 10/11 (x64)**.

Проект выполнен в фирменном визуальном стиле экосистемы **STORM** (единая дизайн-система **Watermelon** на Android и **AuroraFluid** на Windows, полностью повторяющая эргономику **STORM DS** и **STORM 3DS**), открывается мгновенно в истинно полноэкранном режиме без системных панелей и стартовой заставки, полностью очищен от элементов Nintendo DS / 3DS и работает на едином оптимизированном нативном ядре **STORM CORE** с ускорителем **STORM COMPILER**, поддержкой **Vulkan 1.1**, **шейдеров RetroArch (`.slangp` via `librashader`)**, внутреннего **апскейлинга `1x..4x`**, **54 аутентичных 3D-корпусов консолей**, **19 стилей кнопок**, **раздельных кнопок A/B/C и быстрых действий с полной настройкой расположения**, **полного сетевого и локального мультиплеера (Link Cable / Wireless RFU / IR / Dolphin JoyBus / GB Printer)** и **живого сканера читов в RAM**.

---

## Что нового в версии 2.5.0

- **Все 6 платформ в STORM GAMES WORLD с полными названиями (Android и Windows):** каталог и фильтры теперь загружают и отображают все поддерживаемые системы без скрытия и сокращений (`Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket`, `GB Studio`) с живыми счётчиками и поддержкой `.min` / `.pocket` ROM-образов при загрузке и обновлении.
- **Компактные окна подтверждения как в STORM DS (Android):** окно `Выход` и `Сброс` в меню паузы переведено на точную компактную карточку `PauseConfirmationModal` (ширина до `330dp`, без пустого растяжения на `85%` высоты и лишней нижней кнопки назад); диалоги сброса настроек, сброса статистики/конфигурации игры, выхода из RetroAchievements, предупреждения Hardcore, удаления/предупреждения Vulkan-драйвера и импорта сохранений переведены на компактный `StormDsCompactConfirmDialog`, а вспомогательные модальные окна (`Переименование`, `Чит`, `Сортировка`, `Тест соединения`, `Вход в RA`, `Аудио`, `Сенсоры`, `Ползунок`) обтекают своё содержимое по высоте (`fillHeight = false`).
- **Синхронизация всех изменений 2.4.0 и паритет UI 1:1 с STORM DS:** сохранены единое ядро `STORM CORE` и `STORM COMPILER`, Vulkan по умолчанию (`OpenGL / Vulkan`), канонические коды регионов (`USA`, `EUR`, `JPN`, `RUS`, `WW`) и строгий верхний регистр после `STORM`.

---

## Что нового в версии 2.3.0

- **Единое оптимизированное ядро STORM GBCA:** все поддерживаемые платформы (**Game Boy**, **Game Boy Color**, **Super Game Boy**, **Game Boy Advance**, **Nintendo Pokemon Mini**, **Analogue Pocket** и **GB Studio**) объединены под единым высокопроизводительным ядром **STORM GBCA** с автоматическим аппаратным маршрутизатором без отдельных переключателей сторонних ядер в меню (полные благодарности и лицензии сохранены в разделе «О программе» и `THIRD_PARTY_LICENSES.md`).
- **Глубокие нативные оптимизации и синхронизация кадров:** wait-free кольцевой буфер SPSC (65536 фреймов) с замкнутым DRC и шаблонными DSP-фильтрами, O(1) вытеснение истории перемотки назад, 32K RGB555 LUT цветокоррекции и ускоренный целочисленный апскейлер, агрессивные оптимизации `-O3`/`/O2`, динамический тайминг кадров (`59.7275 Гц` / `72 Гц`) на Android и защита опроса GB Printer.
- **Дедупликация и перегруппировка настроек (Android и Windows):** параметры цвета, 28 палитр DMG, гостинга LCD, рамок Super Game Boy и палитры Pokemon Mini вынесены в `Видео и графика`, 24 карточки управления на Android компактно объединены в сетку выбора систем `2x3` + 4 карточки.
- **Адаптивная верхняя панель для малых экранов (Android):** корректная вёрстка заголовка на экранах `<400dp`/`<350dp` без обрезки и наложения кнопок; иконка `Мультиплеер` по умолчанию скрыта с верхней панели и включается в настройках или доступна в меню `...`.

---

## Что нового в версии 2.2.0

- **1:1 диалоги и ползунки настроек как в STORM DS (Android):** `StormDsDialogScaffold` выровнен до полной 85% высоты (`fillMaxHeight(0.85f)`) с правильным затемнением фона (`0.82f` / `0.65f`), все окна выбора (`Внутреннее разрешение`, рендерер, фильтры, FSR, звук, язык, темы, акценты с цветовыми точками и активным значением в подзаголовке) отображаются как полноценные 85% панели без схлопывания вниз экрана, `StormDsSeekBarPreferenceCard` получил встроенный ползунок, а все 13 оставшихся системных/паузных/чит/RAM/Vulkan-диалогов переведены на `StormDsDialogScaffold` (`StormUpdateDialogCardShell` для обновлений).
- **100% единая терминология STORM DS во всех 11 языках (Android и Windows):** выровнены названия всех разделов, категорий, настроек, полных названий 9 тем оформления, вариантов масштаба (`%dx Нативное`) и переключателя звука (`Включить звук`) в `strings.xml` (все 11 локалей) и `GbcaLoc.cs` на Windows.

---

## Что нового в версии 2.1.0

- **1:1 редизайн интерфейса и настроек под STORM DS (Android):** выровнен порядок верхней панели (`Мультиплеер -> STORM GAMES WORLD`) без лишних иконок обновлений, `StormBottomBackBar` по умолчанию без разделителя (`showDivider = false`), все настройки переведены на карточки `StormDsPreferenceCard`, переключатели `StormDsSwitch` / `SwitchCompat` и диалоги `StormDsDialogScaffold`, добавлен живой поиск по настройкам и обновлённый раздел «О приложении и авторы».
- **RetroAchievements 1:1 STORM DS (Android и Windows):** двойные метрики прогресса (`Обычный (Softcore)` и `Хардкор (2x очки)`), карточки `RetroAchievementsProfileCard` и `WatermelonAchievementCard`, оверлей деталей `AchievementDetailOverlay`, диалоги входа и диагностики подключения.
- **Мультиплеер 1:1, сетка сохранений 4:3 и паритет Windows:** добавлены `MultiplayerHubOverlay` на Android, раздел `NetplayView` и четвёртая пилюля состояния связи в `CustomTitleBar` на Windows, единый порядок вкладок `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, сетка выбора языка `4x11`, сетка сохранений `4:3`, обновлённый экран `RomDetails` (центрированная обложка, фильтры категорий и читы Pink-Magenta) и 100% синхронизация 11 языков.

---

## Что нового в версии 2.0.0

- **Нативная поддержка Nintendo Pokemon Mini (`.min`):** интегрировано ядро **PokeMini** (GPL-3.0) со встроенным **FreeBIOS** (внешний BIOS опционален), нативным экраном **`96x64 @ 72 Гц`**, 14 фирменными палитрами LCD, поддержкой EEPROM-сохранений, назначением клавиш **`C` / `Power` / `Shake` (датчик встряски)** в оверлее, меню паузы, физическом вводе и достижениями **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Нативная поддержка Analogue Pocket (`.pocket`) и детектор GB Studio:** добавлен аппаратный режим **Analogue Pocket** в **SameBoy** с перестановкой битов регистров `0xFF4E` LCDC и `0xFF41` STAT для `.pocket`-образов, а также автоматическое распознавание ROM движка **GB Studio** (`.gb` / `.gbc` / `.pocket`) с выделенными профилями экрана, оверлея и фильтром библиотеки.
- **14 новых 3D-корпусов консолей (всего 54) и 5 новых стилей кнопок (всего 19):** добавлены 4 скина **Pokemon Mini** (`Wooper Blue`, `Chikorita Green`, `Smoochum Purple`, `STORM Aurora Mini`), 6 скинов **Analogue Pocket** (`Obsidian Black`, `Classic White`, `Glow in the Dark`, `Transparent Smoke`, `Aluminum Silver`, `STORM Aurora Pocket`), 4 скина **GB Studio** (`DevKit Classic`, `Dark Studio`, `Cartridge Teal`, `STORM Aurora Studio`) и 5 тематических стилей оверлея (`PM Wooper Blue`, `PM Chikorita Leaf`, `Pocket Minimal Black`, `Pocket Smoked Glass`, `GBS Studio Cyan`).
- **Полный 1:1 паритет UI/меню/настроек/библиотеки/паузы/инспектора/трея/окна со STORM DS и полная 11-язычная локализация:** выровнены разделы настроек (включая `Сохранения и автосохранение`, поиск по настройкам, счётчик FPS и позицию, задержку и интерполяцию звука, сброс всех настроек, копирование диагностики, статистику игрока, случайную игру и редактор раскладки с тестом нажатий и привязкой к сетке) на Android и Windows с 100% переводом на все 11 языков (`en`, `ru`, `de`, `fr`, `es`, `it`, `pt`, `ja`, `zh`, `ko`, `hi`).

---
## Что нового в версии 1.9.9

- **100% полная локализация на 11 языков (`ru`, `en`, `de`, `fr`, `es`, `it`, `pt`, `ja`, `zh`, `ko`, `hi`) на Android, Windows и в установщике:** добавлен полный перевод Android на **хинди (`values-b+hi/strings.xml`, `locales_config.xml`)**, переведены все 40 3D-корпусов, 14 стилей кнопок, 13 акцентов, 9 тем, шейдеры, экраны паузы, мультиплеера, RetroAchievements, RAM Finder, Bento-карточки, статус-бар и системные ошибки.
- **Живое переключение языка на Windows:** все экраны, вкладки, инспектор картриджа, студия 3D-корпусов и диалоги обновляются мгновенно через `GbcaLoc.LanguageChanged` с правильными формами множественного числа для каждого языка.

---

## Что нового в версии 1.9.8

- **1:1 паритет окна обновлений и автообновление со STORM GAMES WORLD:** диалоги Android (`StormUpdateDialog`, `StormUpdateProgressDialog`, `StormUpdateInfoDialog`) и Windows (`StormUpdateModal` + 4-чанк `AuroraDualMirrorUpdater`) выровнены 1-в-1 со **STORM DS** с переключателем `GitHub` / `STORM GAMES WORLD`, честным отображением ошибок и откатом на резервное зеркало.
- **Графический движок, пресеты FSR 1:1 и 2.5D-движок 3D-глубины:** унифицирован выбор рендерера и пресетов FSR (`Ультра качество (3.0x)`, `Качество (2.5x)`, `Баланс (2.0x)`, `Производительность (1.5x)`), а также реализован полноценный режим 3D-глубины (`Гироскопический 3D-параллакс`, `3D-анаглиф`, `XR / VR стереопара`) в OpenGL ES 3.2, Vulkan и Windows SkSL.
- **1:1 Центр драйверов Vulkan:** расширен до 15 репозиториев, добавлены пилюли телеметрии, очистка кэша шейдеров рядом с `Импорт ZIP`, динамические фильтры `Adreno 8xx` / `Adreno 710/720` и раскрываемые заметки релиза.

---

## Что нового в версии 1.9.7

- **Полное устранение системной панели навигации Android во всех окнах, диалогах и всплывающих меню:** системная панель (`|||  O  <`) больше не появляется поверх диалогов (`StormModalDialog`, `FullScreenCoverDialog`, `VulkanDriverManagerSheet`), выпадающих меню (`DropdownMenu`), при смене фокуса или закрытии экранной клавиатуры; все системные `AlertDialog` заменены на единый стилизованный `StormModalDialog`.
- **Единое фиксированное положение кнопки «Назад» по центру снизу как в STORM DS:** круглая кнопка `UnifiedBackButton` (`44.dp`, отступ снизу `16.dp`) закреплена в одной и той же координате на каждом экране, в меню паузы (портрет и ландшафт), редакторе раскладки, полноэкранном просмотре обложки и во всех модальных диалогах без смещения по высоте и дублирования.

---

## Что нового в версии 1.9.6

- **Полный 1:1 паритет UI со STORM DS (Android):** выровнены главный экран (`QuickResumeBannerCard`, палитра 9 тем, плашки `StormCoverPlatformPill`), карточки сетки и строки списка (`512:458`, чистые обложки, верхние правые пилюли, кнопка деталей), контекстное меню долгого нажатия (3 блока с `32.dp` иконками, экспорт/импорт `.sav`) и витрина `STORM GAMES WORLD`.
- **Новый экран информации об игре с 5 вкладками (`RomDetailsActivity` + `FullScreenCoverDialog`):** вкладки `Обзор`, `Конфигурация`, `Читы`, `Достижения` (RetroAchievements) и `Офлайн`, а также полноэкранный просмотр обложки с масштабированием и сохранением в `PNG` / `JPG` / `WEBP`.

---

## Что нового в версии 1.9.3

- **Единые системные отступы и круглая кнопка «Назад» по центру снизу:**
  - Унифицирован безопасный отступ от верхней системной панели и выреза камеры (`stormTopSystemBarPadding`) и нижняя круглая кнопка «Назад» (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) во всех экранах, всех 11 страницах Настроек, Редакторе раскладки, Паузе (портрет и ландшафт) и во всех диалогах.
- **STORM GAMES WORLD в стиле STORM DS с региональными обложками и изоляцией веток:**
  - Добавлен 2-колоночный мастер-детальный макет (и раскрываемая карточка деталей в портрете) с обложками по региону, цветными пилюлями `StormBadgePills`, счётчиками `(N)` во всех 5 вкладках (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Переводы`, `Обновления`), фильтрами статуса/региона, сортировкой, копируемым `ID` и некликабельной кнопкой «Установлена»; оригинал обновляется строго на оригинал, а перевод `STORM TEAM` только на перевод `STORM TEAM`.
- **Плашка обновления, долгое нажатие по игре и системные уведомления Android:**
  - Верхняя центральная плашка обновления ROM, контекстное меню и окно технической информации (`RomTechnicalInfoDialog`) приведены к стандарту `STORM DS`, добавлены системные уведомления Android об обновлениях (`UpdateNotificationHelper`) и раздел обновлений в Настройках («О программе») по образцу `STORM 3DS`.
- **Точное сопоставление версий и чистая замена ROM при обновлении:**
  - Статус «Установлено» / «Обновление» проверяется строго по установленным региону, изданию и версии на устройстве (включая сравнение версий перевода, например `1.4` -> `1.5`), без ложной отметки всех вариантов игры. При обновлении старый файл удаляется (без переименования), а новый ROM сохраняется с оригинальным именем файла с сервера, сохраняя все сейвы, состояния, скриншоты, обложки и статистику.
- **Главная библиотека в стиле STORM DS и индекс быстрого перехода:**
  - Информационные бейджи включены по умолчанию (регион, платформа, перевод RUS, RA, аппаратные модули, обновления), а справа добавлен индекс быстрого перехода по символам (`#`), цифрам (`0-9`) и буквам (`A-Z`, `А-Я`).
- **Глобальная блокировка ориентации экрана (Android):**
  - Настройка ориентации (`Авто`, `Всегда вертикально`, `Всегда горизонтально`) применяется мгновенно ко всему приложению и ко всем играм.

---

## Ключевые особенности и архитектура

### 1. Единое оптимизированное нативное ядро STORM GBCA: GB / GBC / GBA / Pokemon Mini / Analogue Pocket / GB Studio
- **Единый высокоскоростной движок `STORM GBCA`**: полная совместимость с **GBA, GBC, GB, Super Game Boy, Nintendo Pokemon Mini (`.min`), Analogue Pocket (`.pocket`) и GB Studio**, встроенный HLE BIOS (плюс FreeBIOS для `.min`), поддержка архивов `.zip` и `.7z` (включая полные Unicode/кириллические пути на Windows), автоопределение типов сохранений (`SRAM`, `Flash 64K/128K`, `EEPROM`), `RTC`, `Solar Sensor`, `Gyro`, `Tilt`, `Rumble`, **Dolphin JoyBus** и **Game Boy Printer**.
- **Аппаратная точность и специализированные режимы**: нативный режим **Analogue Pocket (`.pocket`)** с перестановкой битов регистров `0xFF4E` LCDC и `0xFF41` STAT, нативная эмуляция `.min` на частоте **`96x64 @ 72 Гц`** с 14 палитрами LCD и кнопками **`C` / `Power` / `Shake`**, 7 режимов аппаратной цветокоррекции LCD на базе 32K RGB555 LUT, 3 режима фильтра верхних частот, автоопределение **GB Studio** и достижения **RetroAchievements** (`RC_CONSOLE_POKEMON_MINI` / GB / GBC / GBA).
- **Vulkan 1.1 + OpenGL ES 3.2 + RetroArch `librashader`**: полноценное аппаратное ускорение и многопроходные шейдеры `.slangp` в дополнение к встроенному постпроцессору `storm_gbca_lcd.glsl` (по мотивам **SkyEmu**).
- **Улучшения звука и цвета из NanoBoyAdvance (`phoenix`)**: качественная кубическая/Эрмитова (Hermite) интерполяция звука 48 кГц для GBA DirectSound/MP2K и калиброванные цветовые матрицы экранов AGB-001 / AGS-101.
- **Низкая задержка и плавность из ares (`148`)**: динамический контроль частоты (**Dynamic Rate Control, DRC**) для идеального звука без щелчков при синхронизации `59.7275 Гц -> 60 Гц` и упреждение кадров (**Run-Ahead `0..2` кадра**).
- **Палитры, микшер, читы и датчики из Gambatte, MesenCE, VBA-M и GBE+**:
  - **28 кураторских палитр DMG/GBC/SGB** + настраиваемая 4-цветная палитра.
  - **6-канальный аудиомикшер** (`PSG 1 Pulse`, `PSG 2 Pulse`, `PSG 3 Wave`, `PSG 4 Noise`, `GBA DMA A`, `GBA DMA B`, общая громкость).
  - **Универсальный движок чит-кодов + живой RAM Cheat Finder**: GameShark 1/3, Action Replay 3, CodeBreaker / GameShark SP, Game Genie (GB/GBC), Raw-коды и интерактивный поиск значений в памяти.
  - **Мягкое патчирование на лету (Soft-Patching)**: встроенная поддержка форматов **IPS, IPS32, UPS и BPS**.
  - **Аппаратные датчики и аксессуары**: датчик солнечного света Boktai (`0..10 LUX`), гироскоп и акселерометр, тактильная отдача `Rumble`, часы реального времени (`RTC`), **Game Boy Printer** и рамки **Super Game Boy (`256x224`)**.

### 2. Независимые 3D-скины, темы, экраны, оверлеи и шейдеры для 6 систем
- **54 фотореалистичных процедурных 3D-корпуса + режим «Без корпуса (Полный экран)»** (единый каталог на Android и Windows: 12 GB + 12 GBC + 16 GBA + 4 Pokemon Mini + 6 Analogue Pocket + 4 GB Studio) и **19 стилей кнопок оверлея**.
- **Независимые профили темы, экрана, оверлея и RetroArch-шейдера для GB, GBC, GBA, Pokemon Mini, Analogue Pocket и GB Studio**: для каждой консоли отдельно сохраняются тема интерфейса, пресет экрана (`Внутри 3D-корпуса` / `Максимум` / `Во весь экран 100%` / `Пиксель-в-пиксель` / `Свободная`), размеры/позиция/поворот экрана, независимые портретные и альбомные координаты всех кнопок (`D-Pad`, `A/B`, `SELECT`, `START`, `L/R` и 5 отдельных кнопок быстрых действий), стиль кнопок, шейдер RetroArch `.slangp`, прозрачность, масштаб и виброотклик.

---

## Релиз 2.3.0

| Файл релиза | Назначение | Ключевые возможности |
| --- | --- | --- |
| `STORM_GBCA_2.3.0.apk` | Подписанная универсальная сборка для Android 8.0+ (`arm64-v8a`, `armeabi-v7a`, `x86_64`) | Единое оптимизированное ядро **STORM GBCA**, wait-free SPSC-аудио и динамический FPS, дедуплицированные настройки (`Видео` / `Управление 2x3`), адаптивный `TopAppBar` для малых экранов, **54 3D-скина**, **19 стилей кнопок**, **RetroAchievements** Softcore/Hardcore 2x, **STORM GAMES WORLD** и 100% локализация на 11 языков |
| `STORM_GBCA_2.3.0_Windows.zip` | Портативная сборка для Windows 10/11 (x64) | Автономный `STORM GBCA.exe` + оптимизированный `storm_gbca_core.dll` (`STORM GBCA 2.3.0`), перегруппированные настройки видео/графики, раздел **Netplay**, 4-я пилюля состояния связи в заголовке, вкладки в порядке **STORM DS**, дуальные карточки **Softcore / Hardcore 2x**, сетка языков `4x11`, каталог **STORM GAMES WORLD** и живое переключение 11 языков |
| `STORM_GBCA_2.3.0_Setup.exe` | Установщик для Windows 10/11 (x64) | Эталонный `STORM INSTALLER` (`840x580`, 11 языков, 9 тем, 13 акцентов, Standard/Portable, Drag-and-Drop, подпись `STORM TEAM`), распаковка в `C:\Program Files\STORM GBCA`, создание ярлыков, регистрация в Windows и чистое удаление |

---

## Инструкция по использованию и горячие клавиши

### Быстрый старт (Android и Windows)
1. Запустите **STORM GBCA** и добавьте папку с ROM в **«Настройки -> Библиотека, обложки и бейджи -> Папки с ROM»** (или откройте отдельный файл кнопкой **«Файл»**; на Windows также поддерживается перетаскивание файлов `.gb`, `.gbc`, `.gba`, `.sgb`, `.min`, `.pocket`, `.zip`, `.7z` прямо в окно программы).
2. На главном экране библиотеки по умолчанию отображаются информационные **бейджи** (регион, платформа, перевод RUS, RA, аппаратные модули, обновления) и правый индекс быстрого перехода (`#`, `0-9`, `A-Z`, `А-Я`); обложки и состав бейджей можно настроить в **«Настройки -> Библиотека, обложки и бейджи»**, а блокировку ориентации экрана (`Авто` / `Всегда вертикально` / `Всегда горизонтально`) - в общих настройках.
3. Настройте **отдельные 3D-скин, тему, стиль кнопок, шейдер RetroArch и раскладку** для **GB**, **GBC**, **GBA**, **Pokemon Mini**, **Analogue Pocket** и **GB Studio** в **«Настройки -> Управление, экраны и 3D-скины»** или прямо из игрового меню паузы.
4. Для переназначения физического геймпада и клавиатуры откройте **«Настройки -> Управление, экраны и 3D-скины -> Физический геймпад и клавиши»**.
5. Для сетевой игры по Wi-Fi / LAN, подключения **GBA Wireless Adapter (RFU)**, **GBC IR**, **Dolphin GameCube JoyBus** или **Game Boy Printer** откройте **«Настройки -> Сетевая и локальная игра»**.

### Горячие клавиши (Windows)
- **Управление**: Стрелки / `WASD` (D-Pad), `Z` / `J` (B), `X` / `K` (A), `C` (кнопка `C` Pokemon Mini), `A` / `Q` (L), `S` / `E` (R), `Enter` (Start), `Backspace` (Select), клавиши `Power` и `Shake` (датчик встряски Pokemon Mini) + полная поддержка геймпадов **XInput** с виброотдачей.
- **`Ctrl+K`** - Быстрый поиск и запуск игры
- **`Esc`** - Открыть / закрыть меню паузы
- **`F5` / `F8`** - Быстрое сохранение / Быстрая загрузка
- **`Space`** - Ускорение эмуляции (Fast-Forward)
- **`R`** - Перемотка времени назад (Rewind)
- **`F11`** - Полноэкранный режим
- **`F12`** - Сохранить скриншот в PNG (`%APPDATA%\STORM_GBCA\screenshots`)

---

## Сборка из исходного кода

### Требования (Android)
- **JDK**: 21
- **Android SDK**: Platform 36 (`compileSdk = 36`, `minSdk = 26`)
- **Android NDK**: `28.0.13004108`
- **CMake**: `3.22.1+` + **Ninja**

### Требования (Windows x64)
- **Visual Studio 2022 / Insiders (MSVC)** + **CMake** + **Ninja** + **Windows SDK 10.0** (для нативной библиотеки `storm_gbca_core.dll`)
- **.NET 10 SDK** (`10.0+`) (для интерфейса Avalonia UI и установщика)

### Команды сборки
```bash
git clone https://github.com/ReiKatari/STORM_GBCA.git
cd STORM_GBCA

# 1. Нативное ядро (Windows x64, низконагруженная сборка)
cmake -S core -B core/build_win -G Ninja -DCMAKE_BUILD_TYPE=Release
cmake --build core/build_win --parallel 4
./core/build_win/core_smoke_test.exe

# 2. Клиент Windows x64 (.NET 10 + Avalonia)
dotnet publish windows/src/StormGbca.Desktop/StormGbca.Desktop.csproj -c Release -r win-x64 --self-contained true -m:4

# 3. Релизная сборка Android APK (низконагруженная сборка)
./gradlew :app:assembleRelease --max-workers=3 -Dorg.gradle.priority=low
```
Готовые артефакты релиза сохраняются в папку `releases/`:
- `releases/STORM_GBCA_2.3.0.apk`
- `releases/STORM_GBCA_2.3.0_Windows.zip`
- `releases/STORM_GBCA_2.3.0_Setup.exe`

---

## Благодарности и открытые проекты (Credits)

Проект **STORM GBCA** создан благодаря выдающейся работе авторов и сообществ следующих открытых проектов:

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
- **[WatermelonDS](https://github.com/SapphireRhodonite/WatermelonDS)** (**SapphireRhodonite**), **[STORM 3DS](https://github.com/ReiKatari/STORM_3DS)** и **[STORM DS](https://github.com/ReiKatari/STORM_DS)** (**STORM TEAM**) - фирменная визуальная дизайн-система STORM Watermelon / AuroraFluid, 3D-экран настройки клавиш, структура настроек и меню паузы, раздельные кнопки быстрых действий, процедурные 3D-скины и двойное зеркало обновлений.
- **[Avalonia UI](https://avaloniaui.net/)**, **[SkiaSharp](https://github.com/mono/SkiaSharp)**, **Jetpack Compose**, **Coil** и **[Libretro Thumbnails](https://github.com/libretro-thumbnails)** - UI-фреймворки, процедурный 2D/3D-рендеринг и официальная база обложек игр.

---

## Лицензия, конфиденциальность и раскрытие монетизации

- **Монетизация:** STORM GBCA полностью бесплатен и распространяется с открытым исходным кодом (**MPL-2.0**) без платных версий, встроенных покупок, подписок, рекламы и телеметрии.
- **Политика конфиденциальности:** [PRIVACY_POLICY.md](PRIVACY_POLICY.md) (ноль телеметрии, хранение только локальных файлов и токена RA при явном входе, подробная таблица всех необязательных внешних подключений и прав GDPR).
- **Сторонние лицензии:** [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) (полный перечень версий, лицензий и исходных репозиториев mGBA, SameBoy, PokeMini, rcheevos, librashader, Oboe, Avalonia UI, SkiaSharp и библиотек Android).
