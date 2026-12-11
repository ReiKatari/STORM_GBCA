# STORM GBCA 2.12.0

## Русский (RU)
- **Единые оверлеи, 3D-анимации и 8-осевой аркадный рычаг:** обновлена анимация утапливания крестовины во всех эмуляторах, добавлен анимированный 8-осевой рычаг для аркадных платформ, горячие клавиши скрываются по умолчанию в аккуратную 2-рядную панель с быстрой заменой и переменой местами стика и крестовины.
- **Стабильный Vulkan 1.0 и поворот экрана:** устранен ложный откат Vulkan на OpenGL при повороте в ландшафтный режим и добавлены безопасные фоллбэки Vulkan 1.0 для старых устройств.
- **Ядро, производительность и исправления:** исправлен ошибочный откат Vulkan на OpenGL при повороте экрана в ландшафтный режим и улучшена совместимость Vulkan 1.0 на старых устройствах.

## English (EN)
- **Unified Overlays, 3D Press Animations & 8-Way Arcade Lever:** upgraded inward-depress D-Pad animations across all emulators, added an animated 8-way arcade lever for arcade systems, and unified hotkeys into a hidden-by-default 2-row drawer with 1-tap D-Pad/Stick toggle and position swap.
- **Stable Vulkan 1.0 & Landscape Rotation:** eliminated false Vulkan-to-OpenGL fallbacks during landscape rotation and added safe Vulkan 1.0 fallbacks for older devices.
- **Core, Performance & Fixes:** fixed spurious Vulkan-to-OpenGL fallback when rotating to landscape mode and improved Vulkan 1.0 compatibility on older devices.

## Español (ES)
- **STORM GBCA 2.12.0:** Animaciones unificadas de cruceta hundida, palanca arcade de 8 direcciones, panel desplegable de 2 filas para teclas rapidas con intercambio de cruceta y stick, correccion de Vulkan 1.0 en horizontal y mejoras de rendimiento y estabilidad.

## Français (FR)
- **STORM GBCA 2.12.0:** Animations unifiees de croix directionnelle, levier arcade 8 directions, tiroir de raccourcis sur 2 lignes masque par defaut avec permutation croix/stick, correctif Vulkan 1.0 en mode paysage et optimisations de performances.

## Deutsch (DE)
- **STORM GBCA 2.12.0:** Einheitliche 3D-Steuerkreuz-Animationen, animierter 8-Wege-Arcade-Hebel, standardmaessig ausgeblendete 2-zeilige Hotkey-Leiste mit D-Pad/Stick-Tausch, Vulkan-1.0-Querformat-Fix sowie Leistungs- und Stabilitaetsverbesserungen.

## Italiano (IT)
- **STORM GBCA 2.12.0:** Animazioni unificate del D-Pad, leva arcade a 8 direzioni, pannello tasti rapidi su 2 righe nascosto di default con scambio D-Pad/Stick, correzione Vulkan 1.0 in orizzontale e miglioramenti di prestazioni e stabilita.

## Português (PT-BR)
- **STORM GBCA 2.12.0:** Animacoes unificadas do D-Pad, alavanca arcade de 8 direcoes, painel recolhivel de atalhos em 2 linhas com troca de posicao D-Pad/Stick, correcao do Vulkan 1.0 no modo paisagem e melhorias de desempenho e estabilidade.

## Bahasa Indonesia (ID)
- **STORM GBCA 2.12.0:** Animasi D-Pad terpadu, tuas arkade 8 arah, panel tombol pintas 2 baris tersembunyi secara default dengan penukaran posisi D-Pad/Stick, perbaikan Vulkan 1.0 mode lanskap, serta peningkatan performa dan stabilitas.

## 日本語 (JA)
- **STORM GBCA 2.12.0:** 全エミュレータ共通の十字キー押し込みアニメーション、8方向アーケードレバー、標準非表示の2段ホットキーパネル(十字キー/スティック切替・位置入替対応)、横画面Vulkan 1.0修正、パフォーマンスと安定性の向上を実施しました。

## 한국어 (KO)
- **STORM GBCA 2.12.0:** 통합 십자키 눌림 애니메이션, 8방향 아케이드 레버, 기본 숨김 2줄 단축키 패널(십자키/스틱 전환 및 위치 교환 지원), 가로 화면 Vulkan 1.0 수정 및 성능/안정성 개선을 적용했습니다.

## 简体中文 (ZH-Hans)
- **STORM GBCA 2.12.0:** 统一十字键下沉按压动画与8方向街机摇杆，新增默认隐藏的双行快捷键抽屉(支持十字键与摇杆切换及位置互换)，修复横屏 Vulkan 1.0 回退问题并全面优化核心性能与稳定性。

## हिन्दी (HI)
- **STORM GBCA 2.12.0:** एकीकृत D-Pad एनिमेशन, 8-दिशा आर्केड लीवर, डिफॉल्ट रूप से छिपा हुआ 2-पंक्ति हॉटकी पैनल (D-Pad/स्टिक स्विच और स्थान अदला-बदली सहित), लैंडस्केप Vulkan 1.0 सुधार तथा प्रदर्शन और स्थिरता अनुकूलन शामिल हैं।

---

# STORM GBCA 2.11.0

## Русский (RU)
- **Vulkan 1.0 и поддержка драйвера MaliSX2 0.7.0:** снижено минимальное требование Vulkan с 1.1 до 1.0 для старых устройств и внедрена полная поддержка драйвера `bmdhacks/malisx2` 0.7.0 (включая GPU Mali 5-го поколения и Android 9+).
- **Гибкая настройка управления и оверлеев:** расширены настройки оверлея (иконки, цветовые акценты, стили стиков и кнопок) и исправлено срабатывание анимации левого стика при нажатии на крестовину.
- **Оптимизация и исправления платформы:** фильтр `Super Game Boy` теперь отображает только SGB-совместимые игры, система `Nintendo Pokemon Mini` переименована в единый формат, добавлена полная кастомизация оверлея.

## English (EN)
- **Vulkan 1.0 & MaliSX2 0.7.0 Driver Support:** lowered minimum Vulkan requirement from 1.1 to 1.0 for older devices and integrated full `bmdhacks/malisx2` 0.7.0 driver support (including 5th-gen Mali GPUs and Android 9+).
- **Flexible Controls & Overlay Customization:** expanded touch overlay customization (icons, accent colors, stick and button styles) and fixed D-Pad presses triggering left stick animation.
- **Platform Optimizations & Fixes:** `Super Game Boy` filter now shows SGB-supported games only, renamed `Nintendo Pokemon Mini` to the unified format, and added full overlay customization.

## Español (ES)
- **STORM GBCA 2.11.0:** Soporte completo de Vulkan 1.0 y controlador `bmdhacks/malisx2` 0.7.0, personalizacion flexible de controles y superposiciones, ademas de mejoras de rendimiento y estabilidad de plataforma.

## Français (FR)
- **STORM GBCA 2.11.0:** Prise en charge de Vulkan 1.0 et du pilote `bmdhacks/malisx2` 0.7.0, personnalisation avancee des commandes tactiles, ainsi que des optimisations de performances et correctifs de plateforme.

## Deutsch (DE)
- **STORM GBCA 2.11.0:** Volle Vulkan-1.0-Unterstuetzung und `bmdhacks/malisx2` 0.7.0 Treiberintegration, flexible Overlay- und Steuerungsanpassung sowie Plattform-Optimierungen und Fehlerbehebungen.

## Italiano (IT)
- **STORM GBCA 2.11.0:** Supporto completo Vulkan 1.0 e driver `bmdhacks/malisx2` 0.7.0, personalizzazione avanzata dei controlli e degli overlay, insieme a miglioramenti di prestazioni e stabilita.

## Português (PT-BR)
- **STORM GBCA 2.11.0:** Suporte a Vulkan 1.0 e driver `bmdhacks/malisx2` 0.7.0, personalizacao flexivel de controles e overlays, alem de otimizacoes de desempenho e correcoes de plataforma.

## Bahasa Indonesia (ID)
- **STORM GBCA 2.11.0:** Dukungan penuh Vulkan 1.0 dan driver `bmdhacks/malisx2` 0.7.0, kustomisasi kontrol dan overlay yang fleksibel, serta optimasi performa dan perbaikan platform.

## 日本語 (JA)
- **STORM GBCA 2.11.0:** Vulkan 1.0対応および `bmdhacks/malisx2` 0.7.0 ドライバー統合、柔軟なオーバーレイ・操作カスタマイズ、プラットフォーム最適化と不具合修正を実施しました。

## 한국어 (KO)
- **STORM GBCA 2.11.0:** Vulkan 1.0 지원 및 `bmdhacks/malisx2` 0.7.0 드라이버 통합, 유연한 오버레이 및 컨트롤 사용자 지정, 플랫폼 성능 최적화와 오류 수정을 적용했습니다.

## 简体中文 (ZH-Hans)
- **STORM GBCA 2.11.0:** 完整支持 Vulkan 1.0 与 `bmdhacks/malisx2` 0.7.0 驱动，新增灵活的触控覆盖层与按键定制，并进行平台性能优化与问题修复。

## हिन्दी (HI)
- **STORM GBCA 2.11.0:** Vulkan 1.0 और `bmdhacks/malisx2` 0.7.0 ड्राइवर समर्थन, लचीला कंट्रोल व ओवरले कस्टमाइजेशन, तथा प्लेटफॉर्म प्रदर्शन अनुकूलन और बग सुधार शामिल किए गए हैं।

---

# STORM GBCA 2.10.1

## Русский (RU)
- **STORM GAMES WORLD (вкладка «Все»):** фильтр «Все» теперь всегда отображается первым и открывается по умолчанию на Android и Windows.
- **Обложки игр (BoxArt):** добавлена загрузка всех индексов `boxart_index` (включая `pokemini.txt`), онлайн-резерв Libretro при отсутствии совпадений, резерв обложек SGW при сканировании библиотеки на Android и сохранение `CoverUrl` SGW на Windows даже при конфликте тега региона.
- **Встроенный BIOS (Windows):** исправлено автоматическое копирование `assets/bios/` в рабочую папку `bios` при запуске с автоподключением непустых путей GB, GBC, GBA, SGB и Pokemon Mini.
- **Унификация UI и бейдж RA:** бейдж достижений сокращен до компактного `RA` на карточках, в инспекторе и каталоге SGW; очищены подписи шейдеров и заменено устаревшее упоминание на `STORM LCD`.

## English (EN)
- **STORM GAMES WORLD ("All" Tab):** the "All" filter chip is now always placed first and selected by default on both Android and Windows.
- **Cover Art / BoxArt Loading:** verified full loading of all `boxart_index` files (including `pokemini.txt`), added online Libretro index fallback when local matches miss, added SGW `coverUrl` final fallback on Android ROM cover scans, and retained valid SGW `CoverUrl` fallback on Windows even on conflicting region tags.
- **Embedded BIOS Auto-Copy (Windows):** fixed startup copying of `assets/bios/` into the runtime `bios` directory and automatic wiring of non-empty GB, GBC, GBA, SGB, and Pokemon Mini BIOS paths when empty.
- **UI Unification & Compact RA Badge:** shortened the achievement badge to compact `RA` across ROM cards, hero, inspector, and SGW catalog, unified shader labels, and updated built-in shader text to `STORM LCD`.

## Español (ES)
- **STORM GAMES WORLD y carátulas (2.10.1):** filtro "Todos" primero y predeterminado, carga completa de `boxart_index` y respaldo en línea/SGW, copia automática de BIOS en Windows, insignia compacta `RA` y etiquetas unificadas `STORM LCD` y shaders.

## Français (FR)
- **STORM GAMES WORLD et jaquettes (2.10.1) :** onglet "Tout" en premier par défaut, chargement complet de `boxart_index` avec repli en ligne/SGW, copie automatique des BIOS sous Windows, badge compact `RA` et libellés unifiés `STORM LCD` et shaders.

## Deutsch (DE)
- **STORM GAMES WORLD & Cover (2.10.1):** Filter "Alle" zuerst und standardmäßig aktiv, vollständiger `boxart_index`-Abruf samt Online-/SGW-Fallback, automatisches BIOS-Kopieren unter Windows, kompaktes `RA`-Abzeichen sowie bereinigte `STORM LCD`- und Shader-Texte.

## Italiano (IT)
- **STORM GAMES WORLD e copertine (2.10.1):** filtro "Tutti" per primo e predefinito, caricamento completo di `boxart_index` con fallback online/SGW, copia automatica dei BIOS su Windows, badge compatto `RA` ed etichette unificate `STORM LCD` e shader.

## Português (PT-BR)
- **STORM GAMES WORLD e capas (2.10.1):** filtro "Todos" em primeiro e padrão, carregamento completo de `boxart_index` com fallback online/SGW, cópia automática de BIOS no Windows, selo compacto `RA` e rótulos unificados `STORM LCD` e shaders.

## Bahasa Indonesia (ID)
- **STORM GAMES WORLD & Sampul (2.10.1):** filter "Semua" di posisi pertama dan bawaan, pemuatan penuh `boxart_index` dengan cadangan online/SGW, salin otomatis BIOS di Windows, lencana ringkas `RA`, serta label `STORM LCD` dan shader terpadu.

## 日本語 (JA)
- **STORM GAMES WORLD・カバー・BIOS改善 (2.10.1):** 「すべて」フィルターを先頭かつ初期選択に変更、`boxart_index` 全プラットフォーム読み込みとオンライン/SGWフォールバック追加、Windows版BIOS自動コピー修正、コンパクトな `RA` バッジおよび `STORM LCD`/シェーダー表記の統一を行いました。

## 한국어 (KO)
- **STORM GAMES WORLD 및 커버/BIOS 개선 (2.10.1):** "전체" 필터를 첫 번째 기본 탭으로 변경, `boxart_index` 전체 로드 및 온라인/SGW 폴백 추가, Windows BIOS 자동 복사 및 경로 연결 수정, 간결한 `RA` 배지와 `STORM LCD`/셰이더 라벨 통일을 적용했습니다.

## 简体中文 (ZH-Hans)
- **STORM GAMES WORLD 与封面/BIOS 修复 (2.10.1):** 将“全部”筛选置顶并设为默认选项卡，修复 `boxart_index` 全索引加载并新增在线/SGW 封面回退，修复 Windows 启动时自动复制内置 BIOS 并绑定路径，统一精简 `RA` 徽章以及 `STORM LCD` 和着色器标签。

## हिन्दी (HI)
- **STORM GAMES WORLD व कवर/BIOS सुधार (2.10.1):** "सभी" फ़िल्टर को पहला और डिफ़ॉल्ट बनाया गया, पूर्ण `boxart_index` लोडिंग व ऑनलाइन/SGW फ़ॉलबैक जोड़ा गया, Windows पर BIOS ऑटो-कॉपी और पाथ वायरिंग ठीक की गई, संक्षिप्त `RA` बैज तथा `STORM LCD` व शेडर लेबल एकीकृत किए गए।

---

# STORM GBCA 2.10.0

## Русский (RU)
- **Кристально четкое изображение без размытия и сдвига цвета:** по умолчанию включен режим пиксельной резкости, сохранение оригинальной цветопередачи во всех шейдерах/бэкендах и 100% заполнение экрана по высоте в горизонтальной ориентации с сохранением исходных пропорций.
- **Студийные рамки и защита от конфликтов:** добавлены высокодетализированные безелы (альбомный и портретный режимы в стиле Mega Bezel / Duimon) и автоматическая взаимная блокировка конфликтующих опций (3D-скины и рамки, шейдеры и встроенные фильтры, FSR 3.1, соотношение сторон).
- **AMD FSR 3.1 (6 профилей):** добавлен полный 6-уровневый масштабатор AMD FSR 3.1 с режимом «Супер качество (80%)» по умолчанию.
- **STORM GAMES WORLD и платформы:** устранено дублирование карточек обновлений, добавлено мгновенное обновление статуса при установке, обновлении и удалении игр, возвращены полные названия платформ, связанные вкладки фильтров, а также встроенные BIOS-файлы и оптимизации STORM CORE / STORM COMPILER (AVX2/NEON + Lock-Free Triple Buffer).
- **Мультиплеер (4 режима):** полная поддержка локальной игры, локальной сети (LAN), игры через интернет по коду комнаты и режима «Локальный через интернет».

## English (EN)
- **Crisp Zero-Blur Video & Color Fidelity:** pixel-sharp default filtering, color-neutral swapchains/shaders, and full top-to-bottom height scaling in landscape while preserving original aspect ratio.
- **Studio Bezels & Setting Interlocks:** high-resolution landscape and portrait Mega Bezel / Duimon studio bezels plus automatic mutual exclusion for conflicting video/netplay options (including 3D Skin vs Bezel).
- **AMD FSR 3.1 (6 Tiers):** full 6-tier AMD FidelityFX FSR 3.1 pipeline defaulting to Super Quality (80%).
- **STORM GAMES WORLD, Platforms & Core Speed:** canonical update card deduplication, live install/update/delete status sync, full official platform names with linked tabs, embedded BIOS assets, and AVX2/NEON + lock-free Triple Buffer core optimizations.
- **4-Mode Multiplayer:** Local, LAN Discovery/TCP, Internet Room Code Relay, and Local-over-Internet tunneling.

## Español (ES)
- **STORM GBCA 2.10.0:** Video nitido sin desenfoque ni alteracion de color, altura completa en horizontal con proporcion original, biseles HD en vertical y horizontal, AMD FSR 3.1 (Super Quality 80%), bloqueo automatico de ajustes conflictivos, BIOS integrados, mejoras AVX2/NEON y multijugador Local, LAN, Internet y Local por Internet.

## Français (FR)
- **STORM GBCA 2.10.0:** Image nette sans flou ni derive de couleur, hauteur 100% en paysage avec ratio original, bordures HD portrait/paysage, AMD FSR 3.1 (Super Quality 80%), verrouillage mutuel des options conflictuelles, BIOS integres, optimisations AVX2/NEON et multijoueur Local, LAN, Internet et Local sur Internet.

## Deutsch (DE)
- **STORM GBCA 2.10.0:** Gestochen scharfes Bild ohne Unschaerfe oder Farbverschiebung, volle Hoehe im Querformat bei Original-Seitenverhaeltnis, HD-Bezels im Hoch- und Querformat, AMD FSR 3.1 (Super Quality 80%), automatische Konfliktsperre, integrierte BIOS-Dateien, AVX2/NEON-Optimierungen und Mehrspieler (Lokal, LAN, Internet, Lokal ueber Internet).

## Italiano (IT)
- **STORM GBCA 2.10.0:** Video nitido pixel-perfetto senza alterazioni di colore, schermo a tutta altezza in orizzontale con proporzioni originali, cornici HD verticali e orizzontali, AMD FSR 3.1 (Super Quality 80%), blocco automatico delle impostazioni in conflitto, BIOS integrati, ottimizzazioni AVX2/NEON e multigiocatore Locale, LAN, Internet e Locale via Internet.

## Português (PT-BR)
- **STORM GBCA 2.10.0:** Imagem nitida sem desfoque ou desvio de cor, altura total na horizontal mantendo proporcao original, molduras HD em retrato e paisagem, AMD FSR 3.1 (Super Quality 80%), bloqueio mutuo de opcoes conflitantes, BIOS embutidos, otimizacoes AVX2/NEON e multiplayer Local, LAN, Internet e Local pela Internet.

## Bahasa Indonesia (ID)
- **STORM GBCA 2.10.0:** Tampilan tajam tanpa blur atau pergeseran warna, tinggi layar penuh di lanskap dengan rasio asli, bezel HD potret & lanskap, AMD FSR 3.1 (Super Quality 80%), penguncian otomatis pengaturan bentrok, BIOS terintegrasi, optimasi AVX2/NEON, serta multipemain Lokal, LAN, Internet, dan Lokal via Internet.

## 日本語 (JA)
- **STORM GBCA 2.10.0:** 滲み・色ずれゼロの鮮明映像、横向きフルハイト表示 (元アスペクト比維持)、縦横高精細スタジオベゼル、AMD FSR 3.1 (Super Quality 80%)、競合設定の相互ロック、BIOS内蔵、AVX2/NEON最適化、ローカル・LAN・インターネット・インターネット経由ローカルマルチプレイに対応しました。

## 한국어 (KO)
- **STORM GBCA 2.10.0:** 흐림 및 색상 왜곡 없는 선명한 화질, 원본 비율 유지 가로 전체 높이, 가로/세로 고해상도 베젤, AMD FSR 3.1 (Super Quality 80%), 충돌 설정 상호 잠금, BIOS 내장, AVX2/NEON 최적화, 로컬/LAN/인터넷/인터넷 경유 로컬 멀티플레이를 지원합니다.

## 简体中文 (ZH-Hans)
- **STORM GBCA 2.10.0:** 清晰无模糊、无偏色画面输出，横屏全高保持原始比例，横竖屏高分辨率边框，AMD FSR 3.1（80% 超级质量），冲突设置自动互斥锁定，内置 BIOS，AVX2/NEON 性能优化，以及本地、局域网、互联网与互联网联机隧道多人模式。

## हिन्दी (HI)
- **STORM GBCA 2.10.0:** बिना धुंधलापन व रंग बदलाव के स्पष्ट वीडियो, मूल अनुपात में पूर्ण ऊंचाई लैंडस्केप, पोर्ट्रेट/लैंडस्केप HD बेज़ेल, AMD FSR 3.1 (Super Quality 80%), परस्पर विरोधी सेटिंग लॉक, एम्बेडेड BIOS, AVX2/NEON सुधार और लोकल, LAN, इंटरनेट व इंटरनेट-द्वारा-लोकल मल्टीप्लेयर।

---

# STORM GBCA 2.9.9

## Русский (RU)
- **Плавный оверлей геймпада:** добавлено плавное затухание сенсорных кнопок при подключении физического геймпада с сохранением горячих клавиш.

## English (EN)
- **Smooth Gamepad Overlay:** added smooth fade transition when hiding virtual buttons on physical gamepad connection while preserving hotkeys.

## Español (ES)
- **STORM GBCA 2.9.9:** Actualizacion de estabilidad, ocultacion suave de controles con gamepad y escalado de resolucion real.

## Français (FR)
- **STORM GBCA 2.9.9:** Mise a jour de stabilite, masquage fluide de l'overlay avec manette et mise a l'echelle de resolution.

## Deutsch (DE)
- **STORM GBCA 2.9.9:** Stabilitaetsupdate mit sanftem Controller-Overlay-Fade und echter Aufloesungsskalierung.

## Italiano (IT)
- **STORM GBCA 2.9.9:** Aggiornamento stabilita con dissolvenza fluida dell'overlay con gamepad e scaling reale della risoluzione.

## Português (PT)
- **STORM GBCA 2.9.9:** Atualizacao de estabilidade com ocultacao suave do overlay com controle e escala de resolucao real.

## Bahasa Indonesia (ID)
- **STORM GBCA 2.9.9:** Pembaruan stabilitas dengan transisi sembunyi kontrol halus saat gamepad terhubung dan skala resolusi penuh.

## 日本語 (JA)
- **STORM GBCA 2.9.9:** 映像描画の安定化、ゲームパッド接続時のオーバーレイ滑らかフェード、解像度スケーリング動作を改善しました。

## 한국어 (KO)
- **STORM GBCA 2.9.9:** 영상 갱신 안정화, 게임패드 연결 시 오버레이 부드러운 페이드 및 해상도 스케일링 동작을 개선했습니다.

## 简体中文 (ZH)
- **STORM GBCA 2.9.9:** 修复画面刷新与渲染问题，新增手柄连接平滑淡出并完善全平台分辨率缩放功能。

## हिन्दी (HI)
- **STORM GBCA 2.9.9:** वीडियो रेंडरिंग स्थिरता, गेमपैड कनेक्ट होने पर स्मूद ओवरले फेड और पूर्ण रिज़ॉल्यूशन स्केलिंग में सुधार।
# STORM GBCA 2.9.8

## Русский (RU)
- **Устранено падение FPS при смене портретного/альбомного режима:** исправлена пересборка Vulkan swapchain и librashader на каждом кадре из-за VK_SUBOPTIMAL_KHR, изолирован счётчик FPS и вынесен рендер 3D-скинов/безелов из UI-потока.
- **Закреплена благодарность master1274 (4PDA), обложки и кнопки:** закреплён master1274 (4PDA) первым в благодарностях, добавлены резервные обложки Pokemon Mini и увеличены сенсорные кнопки в dp.

## English (EN)
- **Eliminated Portrait/Landscape FPS Drop:** fixed per-frame Vulkan swapchain and librashader rebuilds triggered by rotated VK_SUBOPTIMAL_KHR, isolated the FPS badge, and moved 3D skin/bezel composition off the UI thread.
- **Pinned Credit for master1274 (4PDA), Covers & Controls:** pinned master1274 (4PDA) first in Credits, added Pokemon Mini boxart index, and switched control sizes to finger-friendly dp clamping.

## Español (ES)
- **STORM GBCA 2.9.8:** Credito prioritario a master1274 (4PDA) y Actualizacion de rendimiento, portadas de STORM GAMES WORLD, rotacion de pantalla, botones comodos y nombres completos de plataformas.

## Français (FR)
- **STORM GBCA 2.9.8:** Remerciements prioritaires a master1274 (4PDA) et Mise a jour des performances, jaquettes STORM GAMES WORLD, rotation de l'ecran, boutons tactiles agrandis et noms complets des plateformes.

## Deutsch (DE)
- **STORM GBCA 2.9.8:** Danksagung an master1274 (4PDA) angepinnt; Leistungsverbesserungen, STORM GAMES WORLD Cover, stabiler Bildschirm-Drehungs-Viewport, groessere Tasten und vollstaendige Plattformnamen.

## Italiano (IT)
- **STORM GBCA 2.9.8:** Ringraziamento a master1274 (4PDA) in primo piano; Miglioramenti delle prestazioni, copertine STORM GAMES WORLD, rotazione schermo stabile, tasti piu comodi e nomi completi delle piattaforme.

## Português (PT)
- **STORM GBCA 2.9.8:** Destaque para master1274 (4PDA) nos creditos; Melhorias de desempenho, capas STORM GAMES WORLD, rotacao de tela estavel, botoes maiores e nomes completos das plataformas.

## Bahasa Indonesia (ID)
- **STORM GBCA 2.9.8:** Penghargaan tersemat untuk master1274 (4PDA); Pembaruan performa, sampul STORM GAMES WORLD, rotasi layar stabil, ukuran tombol nyaman, dan nama platform lengkap.

## 日本語 (JA)
- **STORM GBCA 2.9.8:** クレジットに master1274 (4PDA) を固定追加。パフォーマンス改善、STORM GAMES WORLDカバー表示修正、画面回転時のビューポート安定化、ボタンサイズ最適化、プラットフォーム正式名称統一。

## 한국어 (KO)
- **STORM GBCA 2.9.8:** 크레딧에 master1274 (4PDA) 고정 추가. 성능 최적화, STORM GAMES WORLD 커버 표시 수정, 화면 회전 뷰포트 안정화, 버튼 크기 개선 및 정식 플랫폼 명칭 적용.

## 简体中文 (ZH)
- **STORM GBCA 2.9.8:** 致谢名单置顶 master1274 (4PDA)；性能优化、STORM GAMES WORLD封面加载修复、横竖屏旋转视口同步修复、触控按键尺寸优化以及完整平台名称统一。

## हिन्दी (HI)
- **STORM GBCA 2.9.8:** श्रेय में master1274 (4PDA) पिन किया गया; प्रदर्शन सुधार, STORM GAMES WORLD कवर लोडिंग, स्क्रीन रोटेशन व्यूपोर्ट फिक्स, बड़े टच बटन और पूर्ण प्लेटफ़ॉर्म नाम।
# STORM GBCA 2.9.7

## Русский (RU)
- расширены 3D-скины Pokemon Mini и всех 5 платформ (52 скина), улучшены оверлеи, скрыта по умолчанию кнопка перевода с единой иконкой.

## English (EN)
- expanded Pokemon Mini and 5-platform 3D skins (52 total), refined non-overlapping overlays, and unified hidden-by-default Translate button.

## Español (ES)
- Correcciones de plataformas, >=10 skins 3D por sistema, overlays sin solapamiento, perfiles STORM COMPILER unificados y botón de traducción oculto por defecto.

## Français (FR)
- Correctifs par plateforme, >=10 habillages 3D par système, overlays sans chevauchement, profils STORM COMPILER unifiés et bouton Traduire masqué par défaut.

## Deutsch (DE)
- Plattform-Korrekturen, >=10 3D-Skins pro System, überlappungsfreie Overlays, einheitliche STORM COMPILER Profile und standardmäßig ausgeblendete Übersetzen-Taste.

## Italiano (IT)
- Correzioni per piattaforma, >=10 skin 3D per sistema, overlay senza sovrapposizioni, profili STORM COMPILER unificati e tasto Traduci nascosto di default.

## Português (PT)
- Correções de plataforma, >=10 skins 3D por sistema, overlays sem sobreposição, perfis STORM COMPILER unificados e botão Traduzir oculto por padrão.

## Bahasa Indonesia (ID)
- Perbaikan platform, >=10 skin 3D per sistem, overlay tanpa tumpang tindih, profil STORM COMPILER terpadu, dan tombol Terjemahkan tersembunyi bawaan.

## 日本語 (JA)
- 各プラットフォーム修正、システム毎10種以上の3Dスキン、重なりのないオーバーレイ、統一STORM COMPILERプロファイル、翻訳ボタン標準非表示化を実装。

## 한국어 (KO)
- 플랫폼별 수정, 시스템당 10개 이상 3D 스킨, 겹침 없는 오버레이, 통합 STORM COMPILER 프로필 및 번역 버튼 기본 숨김 적용.

## 简体中文 (ZH)
- 各平台修复、每系统至少10款3D外观、无重叠按键布局、统一STORM COMPILER配置及默认隐藏翻译按钮。

## हिन्दी (HI)
- प्लेटफॉर्म सुधार, प्रति सिस्टम >=10 3D स्किन, बिना ओवरलैप ओवरले, एकीकृत STORM COMPILER प्रोफाइल और डिफ़ॉल्ट रूप से छिपा अनुवाद बटन।

---

# STORM GBCA 2.9.5

## Русский (RU)
- **Плавное ускорение звука (WSOLA) при быстрой перемотке вперед (1.03x-4.0x):** встроенный стерео WSOLA time-scaler сохраняет высоту тона и полностью устраняет треск переполнения буфера при ускорении; при скорости выше 4.0x или приглушении звук плавно затухает за 128 сэмплов.
- **Чистое приглушение и сброс аудио при перемотке назад:** при удерживании или шаге перемотки назад звук плавно уходит в тишину со сбросом кольцевого буфера DSP и Oboe/WinMM без остаточных щелчков и треска.

## English (EN)
- **Smooth WSOLA Fast-Forward Audio (1.03x-4.0x):** stereo pitch-preserving WSOLA time-stretcher keeps fast-forward audio smooth without ring-buffer crackle, while speeds above 4.0x or mute fade cleanly over 128 frames.
- **Clean Rewind Mute & Buffer Flush:** holding or stepping rewind applies a smooth 128-frame anti-pop fade-out and flushes stale DSP and Oboe/WinMM audio rings.

## Español (ES)
- **Audio suave WSOLA en avance rápido (1.03x-4.0x):** el escalador temporal estéreo WSOLA conserva el tono sin chasquidos y atenúa suavemente el sonido por encima de 4.0x.
- **Silencio limpio en rebobinado:** al retroceder, el audio se atenúa en 128 fotogramas y vacía los búferes residuales.

## Français (FR)
- **Audio fluide WSOLA en avance rapide (1.03x-4.0x) :** compression temporelle stéréo préservant la hauteur sans saturation et fondu doux au-delà de 4.0x.
- **Coupure propre au rembobinage :** fondu anti-clic de 128 trames et purge immédiate des tampons audio DSP et Oboe/WinMM.

## Deutsch (DE)
- **Weiches WSOLA-Audio im Schnellvorlauf (1.03x-4.0x):** tonhöhenerhaltendes Stereo-WSOLA ohne Pufferknacken sowie sanftes Ausblenden über 4.0x.
- **Saubere Stummschaltung beim Zurückspulen:** 128-Frame-Anti-Pop-Fade und vollständiges Leeren der Audiopuffer.

## Italiano (IT)
- **Audio fluido WSOLA in avanzamento rapido (1.03x-4.0x):** time-stretching stereo che preserva l'intonazione senza crepitii e dissolvenza dolce oltre 4.0x.
- **Silenziamento pulito nel riavvolgimento:** fade-out anti-click su 128 frame e svuotamento dei buffer audio.

## Português (Brasil) (PT-BR)
- **Áudio suave WSOLA em avanço rápido (1.03x-4.0x):** compressão temporal estéreo com preservação de tom sem estalos e atenuação suave acima de 4.0x.
- **Silenciamento limpo no retrocesso:** fade anti-clique de 128 quadros e limpeza imediata dos buffers de áudio.

## Bahasa Indonesia (ID)
- **Audio WSOLA Halus saat Maju Cepat (1.03x-4.0x):** penyesuaian tempo stereo yang menjaga nada tanpa suara pecah, serta fade halus di atas 4.0x.
- **Senyap Bersih saat Putar Balik:** fade-out 128 frame anti-letupan dan pengosongan ring buffer audio.

## 日本語 (JA)
- **早送り時の滑らかなWSOLA音声 (1.03x-4.0x):** ステレオWSOLAタイムストレッチにより音程を保ったまま音割れなく再生し、4.0x超やミュート時は128フレームで滑らかにフェードアウトします。
- **巻き戻し時のクリーンなミュートとバッファ消去:** 巻き戻し時にアンチポップフェードとリングバッファのフラッシュを行い、ノイズを防止します。

## 한국어 (KO)
- **배속 재생 시 부드러운 WSOLA 오디오 (1.03x-4.0x):** 스테레오 WSOLA 타임 스트레처로 음높이를 유지하며 끊김 없이 재생하고 4.0x 초과 시 128프레임으로 부드럽게 페이드아웃합니다.
- **되감기 시 깔끔한 음소거 및 버퍼 비우기:** 안티팝 페이드와 DSP/Oboe/WinMM 링 버퍼 초기화로 잡음을 제거합니다.

## 简体中文 (ZH-Hans)
- **快进平滑 WSOLA 音频 (1.03x-4.0x):** 立体声 WSOLA 变速不变调算法消除缓冲区溢出杂音，超过 4.0x 时自动进行 128 帧平滑淡出。
- **倒带静音与缓冲区清理:** 倒带时自动执行防爆音淡出并清空音频环形缓冲区。

## हिन्दी (HI)
- **फ़ास्ट-फ़ॉरवर्ड में स्मूथ WSOLA ऑडियो (1.03x-4.0x):** स्टीरियो WSOLA टाइम-स्केलर पिच बनाए रखते हुए बिना क्रैकल के ऑडियो चलाता है और 4.0x से अधिक गति पर स्मूथ फ़ेड-आउट करता है।
- **रिवाइंड में साफ़ म्यूट और बफ़र फ़्लश:** रिवाइंड के दौरान 128-फ़्रेम एंटी-पॉप फ़ेड और ऑडियो रिंग बफ़र क्लीयर किया जाता है।
---

# STORM GBCA 2.9.4

## Русский (RU)
- **100% локализация обновлений (12 языков):** окно проверки обновлений, статусы загрузки и примечания к выпуску полностью переведены на все 12 поддерживаемых языков без пропусков и англицизмов.
- **Улучшения платформы и каталога SGW:** автораспознавание 6 платформ включая GB Studio, динамический счётчик SGW и паритет тем с STORM DS.

## English (EN)
- **100% Update UI & Release Notes Localization (12 Languages):** update checker dialogs, channel/mirror labels, and release notes are fully localized across all 12 supported languages.
- **Platform & SGW Store Enhancements:** 6-platform auto-discovery incl. GB Studio hints, dynamic SGW counters, and STORM DS UI parity.

## Español (ES)
- **Localización completa de actualizaciones (12 idiomas):** el cuadro de diálogo de actualizaciones, las fuentes de descarga y las notas de la versión están traducidos a los 12 idiomas compatibles.
- **Estabilidad y catálogo STORM GAMES WORLD:** mejoras en la detección automática de plataformas, actualización de contadores y coherencia visual.

## Français (FR)
- **Localisation complète des mises à jour (12 langues) :** la fenêtre de mise à jour, les sources de téléchargement et les notes de version couvrent désormais les 12 langues prises en charge.
- **Améliorations système et catalogue SGW :** détection automatique des plateformes et synchronisation fiable avec STORM GAMES WORLD.

## Deutsch (DE)
- **100 % Lokalisierung des Update-Dialogs (12 Sprachen):** Update-Prüfung, Download-Quellen und Versionshinweise sind vollständig in alle 12 unterstützten Sprachen übersetzt.
- **Plattform- und SGW-Katalogverbesserungen:** optimierte automatische Plattform-Erkennung und einheitliche UI-Darstellung.

## Italiano (IT)
- **Localizzazione completa degli aggiornamenti (12 lingue):** finestra di aggiornamento, selettori sorgente e note di rilascio tradotti in tutte le 12 lingue supportate.
- **Miglioramenti piattaforma e catalogo SGW:** rilevamento automatico migliorato e contatori sincronizzati con STORM GAMES WORLD.

## Português (Brasil) (PT-BR)
- **Localização total de atualizações (12 idiomas):** diálogo de atualização, canais e notas de lançamento completamente traduzidos nos 12 idiomas suportados.
- **Melhorias de plataforma e catálogo SGW:** detecção automática aprimorada e interface unificada no padrão STORM.

## Bahasa Indonesia (ID)
- **Lokalisasi penuh jendela pembaruan (12 bahasa):** dialog pemeriksaan pembaruan, sumber unduhan, dan catatan rilis diterjemahkan penuh untuk seluruh 12 bahasa.
- **Peningkatan platform & katalog SGW:** deteksi platform otomatis yang lebih akurat serta sinkronisasi katalog STORM GAMES WORLD.

## 日本語 (JA)
- **アップデート画面とリリースノートの12言語完全対応:** アプリ内更新ダイアログ、更新通知、リリースノートを対応する全12言語へ完全に翻訳しました。
- **プラットフォーム検出とSGWストア改善:** 自動プラットフォーム検出とSTORM GAMES WORLD連携の安定性を強化しました。

## 한국어 (KO)
- **업데이트 화면 및 릴리스 노트 12개 언어 100% 현지화:** 앱 내 업데이트 대화상자, 다운로드 소스 및 버전 안내를 지원되는 12개 언어 전체로 번역했습니다.
- **플랫폼 자동 감지 및 SGW 카탈로그 개선:** 자동 인식 정확도와 STORM GAMES WORLD 동기화 일관성을 강화했습니다.

## 简体中文 (ZH-Hans)
- **更新界面与发布说明 12 种语言 100% 本地化:** 应用内更新弹窗、更新源选择及版本说明已完整翻译并覆盖全部 12 种支持语言。
- **平台识别与 SGW 商店改进:** 优化自动平台识别与 STORM GAMES WORLD 目录计数同步。

## हिन्दी (HI)
- **अपडेट विंडो और रिलीज नोट्स का 12 भाषाओं में 100% अनुवाद:** ऐप अपडेट संवाद, स्रोत चयन और संस्करण विवरण सभी 12 समर्थित भाषाओं में पूरी तरह अनूदित किए गए हैं।
- **प्लेटफ़ॉर्म पहचान और SGW सुधार:** ऑटो-डिटेक्शन और STORM GAMES WORLD कैटलॉग सिंक को और बेहतर बनाया गया है।
---

# STORM GBCA 2.7.0

## Русский (RU)
- **Обновлённый оверлей по умолчанию (`TB`/`TA` над `B`/`A`) и уменьшенный экран в горизонтали (Android и Windows):** турбо-кнопки `TB` и `TA` размещены прямо над `B` и `A` как на классических 4-кнопочных геймпадах без наложения, а экран в горизонтальном режиме по умолчанию слегка уменьшен (`62% x 86%`), чтобы кнопки управления не налезали на игру. В портретном виде без 3D-корпуса экран перенесён в верхнюю половину.
- **Системные безелы с автоподстройкой под ориентацию и импорт PNG (Android и Windows):** добавлены 6 тематических вариантов безелов под каждую из 6 консолей (`Арт консоли` в стиле боковых артов RetroArch, `Картридж Ретро`, `Студийная рамка`, `Кибер Аркада`, `Тёмный металл`, `Ретро 90-х`) и импорт пользовательских PNG/JPG/WebP безелов с автоадаптацией под горизонтальный и вертикальный экран.
- **Полная поддержка шейдеров RetroArch (`.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`), включая `dot.glsl` (Android и Windows):** добавлен встроенный `dot.glsl` (`dot.slangp`) и 6 популярных шейдеров RetroArch (`lcd-grid-v2`, `zfast-lcd`, `crt-geom`, `crt-lottes`, `pixellate`, `sabr-v3`), транспайлер `RetroArchGlslToSlangConverter` для `librashader` на Android и GPU-движок `RetroArchSkslShaderEngine` на Windows.

## English (EN)
- **Redesigned Default Overlay (`TB`/`TA` Directly Above `B`/`A`) & Non-Overlapping Landscape Screen (Android & Windows):** `TB` and `TA` sit cleanly in a classic 4-button quad directly above `B` and `A`; default landscape viewport without a 3D shell is slightly scaled down (`62% x 86%`) so touch controls and thumbs never overlap gameplay, while portrait sits cleanly in the upper viewport.
- **Per-System Auto-Adapting Bezels + Custom PNG Import (Android & Windows):** added 6 distinct bezel artworks per system (`Hardware Art` with RetroArch-style console/controller side pillars, `Cartridge Art`, `Studio Frame`, `Cyber Arcade`, `Museum Dark`, `Retro 90s`) plus custom PNG/JPG/WebP import with automatic landscape (side-art pillars) and portrait (top/bottom banner) adaptation.
- **Full RetroArch Shader Support (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`) on Android & Windows:** bundled classic `dot.glsl` (`dot.slangp`) plus `lcd-grid-v2`, `zfast-lcd`, `crt-geom`, `crt-lottes`, `pixellate`, and `sabr-v3`; added `RetroArchGlslToSlangConverter` for `librashader` (Android Vulkan/GLES3) and `RetroArchSkslShaderEngine` (Windows SkSL) with full `.glsl`/`.glslp`/`.slang`/`.slangp`/`.zip` import.

## Deutsch (DE)
- **Neues Standard-Overlay (`TB`/`TA` über `B`/`A`) & kompaktere Querformat-Ansicht:** Klassisches 4-Tasten-Layout ohne Überlappung mit dem Spielbildschirm.
- **System-Bezels mit Auto-Anpassung & PNG-Import (Android & Windows):** 6 Themen pro Konsole plus benutzerdefinierte PNG-Bezels für Hoch- und Querformat.
- **Volle RetroArch-Shader-Unterstützung (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Auf Android (Vulkan/GLES3) und Windows (SkSL).

## Français (FR)
- **Nouvelle disposition par défaut (`TB`/`TA` au-dessus de `B`/`A`) et écran ajusté en paysage :** Commandes ergonomiques sans chevauchement sur l'image du jeu.
- **Bezels multi-variantes par système avec import PNG :** 6 styles dédiés par console avec adaptation portrait/paysage automatique.
- **Compatibilité complète des shaders RetroArch (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`) :** Exécution native sur Android et Windows.

## Español (ES)
- **Nuevo overlay por defecto (`TB`/`TA` sobre `B`/`A`) y pantalla ajustada en horizontal:** Botones clásicos en cuadrante sin tapar el área de juego.
- **Marcos Bezel por consola con autoajuste e importación PNG:** 6 variantes artísticas por sistema y soporte para PNG de RetroArch / Bezel Project.
- **Soporte completo de shaders RetroArch (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Motor completo en Android y Windows.

## Italiano (IT)
- **Nuovo overlay predefinito (`TB`/`TA` sopra `B`/`A`) e schermo leggermente ridotto in orizzontale:** Layout classico a 4 pulsanti senza sovrapposizioni.
- **Bezel multi-variante per console e importazione PNG:** 6 stili per sistema con adattamento automatico verticale/orizzontale.
- **Supporto completo shader RetroArch (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Su Android e Windows.

## Português (Brasil) (PT-BR)
- **Novo overlay padrão (`TB`/`TA` acima de `B`/`A`) e tela ajustada na horizontal:** Botões ergonômicos sem cobrir o jogo.
- **Bezels por console com adaptação automática e importação PNG:** 6 estilos temáticos por sistema para paisagem e retrato.
- **Suporte completo a shaders RetroArch (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Android e Windows.

## 日本語 (JA)
- **標準オーバーレイ刷新 (`TB`/`TA` を `B`/`A` の真上に配置) と横画面サイズ微調整:** クラシック4ボタン配置と操作・画面の非重なりを実現。
- **機種別ベゼル (6種類 + PNG インポート / 縦横自動対応):** Android / Windows 両対応。
- **RetroArch シェーダー完全対応 (`dot.glsl` / `.glsl` / `.glslp` / `.slang` / `.slangp` / `.zip`):** Android (`librashader`) と Windows (`SkSL`) に対応。

## 简体中文 (ZH-Hans)
- **全新默认手柄布局 (`TB`/`TA` 位于 `B`/`A` 正上方) 与横屏尺寸微调:** 经典四键布局且按键不再遮挡游戏画面。
- **各平台专属边框 (6 种风格 + PNG 导入，横竖屏自适应):** 完整支持 Android 与 Windows。
- **完整支持 RetroArch 着色器 (`dot.glsl`、`.glsl`、`.glslp`、`.slang`、`.slangp`、`.zip`):** 双端均提供完整转换与执行引擎。

## हिन्दी (HI)
- **नया डिफ़ॉल्ट ओवरले (`TB`/`TA` सीधे `B`/`A` के ऊपर) और लैंडस्केप स्क्रीन आकार समायोजन:** बिना ओवरलैप क्लासिक गेमपैड अनुभव।
- **हर सिस्टम के लिए 6 बेज़ेल स्टाइल + PNG आयात (ऑटो-अडैप्ट):** Android और Windows दोनों पर।
- **पूर्ण RetroArch शेडर समर्थन (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Android और Windows पर उपलब्ध।

## 한국어 (KO)
- **기본 오버레이 개편 (`TB`/`TA`를 `B`/`A` 바로 위에 배치) 및 가로 화면 크기 조정:** 클래식 4버튼 배치와 화면 가림 방지.
- **콘솔별 6종 베젤 & PNG 가져오기 (가로/세로 자동 맞춤):** Android 및 Windows 지원.
- **RetroArch 셰이더 완벽 지원 (`dot.glsl`, `.glsl`, `.glslp`, `.slang`, `.slangp`, `.zip`):** Android 및 Windows 지원.

---

# STORM GBCA 2.6.0

## Русский (RU)
- **3D-корпус консоли выключен по умолчанию + переключатель в настройках (Android и Windows):** добавлена явная настройка `3D-корпус консоли` (по умолчанию выключена). Когда опция отключена, 3D-рамка не рисуется, а экран занимает всё доступное пространство; корпус отображается только при явном включении пользователем.
- **Настройки экрана и редактор раскладки без перекрытий (Android):** переработан `LayoutEditorActivity`: верхняя панель и нижняя кнопка `Назад` вынесены за пределы холста в фиксированные панели `Column`, превью экрана изолировано (`clipToBounds`), а панель геометрии `Экран` открывается в отдельном модальном окне `StormDsDialogScaffold` с сеткой `2x2` и без наложения на кнопки, поля, стики и сам экран.
- **Поддержка правого аналогового стика геймпада (Android и Windows):** мастер настройки геймпада теперь перехватывает оси правого стика (`AXIS_Z`, `AXIS_RZ`, `AXIS_RX`, `AXIS_RY`), триггеры и крестовину. На Windows правый стик (`sThumbRX`/`sThumbRY`) поддерживает гибкое переназначение по всем 4 направлениям (по умолчанию влево: плавная непрерывная перемотка назад, вправо: ускорение).
- **Кнопки Турбо / автоогонь (Android и Windows):** добавлены физические действия `Турбо A/B/L/R` (на геймпаде XInput кнопки `X`/`Y` по умолчанию работают как `Турбо A`/`B`), отдельные экранные кнопки `TA`/`TB` с настройкой положения и ползунок частоты автоогня `5-30 Гц`.

## English (EN)
- **3D Console Shell Off by Default + Toggle (Android & Windows):** added an explicit `3D console shell` master toggle (OFF by default). When disabled, the 3D frame is omitted and the viewport uses full unobstructed screen geometry; the chassis renders only when turned ON.
- **Zero-Overlap Screen Settings & Layout Editor (Android):** refactored `LayoutEditorActivity` into a docked `Column` chrome architecture (`Surface` top bar, docked live-test strip, clipped `BoxWithConstraints` canvas, portrait bottom back bar) with `StormDsDialogScaffold` (`2x2` grids, full-width sliders) so settings never overlap action buttons, fields, or the screen preview.
- **Gamepad Right Analog Stick Support (Android & Windows):** physical gamepad capture now binds right-stick axes (`AXIS_Z`, `AXIS_RZ`, `AXIS_RX`, `AXIS_RY`), triggers, and hat axes alongside keys, with smooth continuous Rewind while held. On Windows, `sThumbRX`/`sThumbRY` map across all 4 directions (`Rewind` left, `FastForward` right by default).
- **Turbo Autofire Buttons (Android & Windows):** added `Turbo A/B/L/R` physical bindings (`X`/`Y` on XInput controllers map to `Turbo A`/`B` by default), toggleable on-screen `TA`/`TB` buttons, and a `5-30 Hz` autofire rate slider.

## Deutsch (DE)
- **3D-Konsolengehäuse standardmäßig deaktiviert + Schalter (Android & Windows):** Neuer Hauptschalter für das 3D-Gehäuse (standardmäßig AUS); es wird nur noch nach expliziter Aktivierung gerendert.
- **Bildschirmeinstellungen ohne Überlappung (Android):** Überarbeiteter Layout-Editor mit angedockten Leisten und eigenem `2x2`-Modaldialog ohne Verdecken von Tasten oder Feldern.
- **Unterstützung des rechten Analog-Sticks & Turbo-Tasten (Android & Windows):** Achsenbindung (`AXIS_Z`, `AXIS_RZ`, `AXIS_RX`, `AXIS_RY` / `sThumbRX`, `sThumbRY`) inklusive stufenlosem Zurückspulen sowie physische und virtuelle `TA`/`TB`-Turbotasten (`5-30 Hz`).

## Français (FR)
- **Coque 3D désactivée par défaut + interrupteur (Android & Windows) :** l'habillage 3D est désormais coupé par défaut et ne s'affiche que lorsqu'il est activé.
- **Paramètres d'écran sans chevauchement (Android) :** éditeur de disposition repensé avec barres ancrées et fenêtre modale `2x2` dédiée pour éviter toute superposition.
- **Stick analogique droit et boutons Turbo (Android & Windows) :** capture et prise en charge du stick droit (dont rembobinage continu) et ajout des boutons `Turbo A/B/L/R` + boutons tactiles `TA`/`TB` (`5-30 Hz`).

## Español (ES)
- **Carcasa 3D desactivada por defecto + interruptor (Android y Windows):** el marco 3D está desactivado por defecto y solo se renderiza al activarlo.
- **Ajustes de pantalla sin superposiciones (Android):** editor de diseño con barras acopladas y diálogo modal `2x2` independiente sin tapar botones ni campos.
- **Soporte para stick analógico derecho y botones Turbo (Android y Windows):** detección de ejes del stick derecho (con rebobinado continuo) y botones físicos y táctiles `TA`/`TB` (`5-30 Hz`).

## Italiano (IT)
- **Scocca 3D disattivata di default + selettore (Android e Windows):** il telaio 3D è spento per impostazione predefinita e appare solo se abilitato.
- **Impostazioni schermo senza sovrapposizioni (Android):** editor layout con barre ancorate e finestra modale `2x2` separata che non copre pulsanti o campi.
- **Supporto stick analogico destro e pulsanti Turbo (Android e Windows):** mappatura assi stick destro (incluso riavvolgimento continuo) e pulsanti `Turbo A/B/L/R` + `TA`/`TB` su schermo (`5-30 Hz`).

## Português (Brasil) (PT-BR)
- **Carcaça 3D desativada por padrão + botão de ativação (Android e Windows):** o chassi 3D vem desligado por padrão e só aparece quando ativado.
- **Ajustes de tela sem sobreposição (Android):** editor de layout com barras fixas e janela modal `2x2` dedicada sem cobrir botões ou campos.
- **Suporte ao analógico direito e botões Turbo (Android e Windows):** captura dos eixos do analógico direito (incluindo retrocesso contínuo) e botões físicos/virtuais `TA`/`TB` (`5-30 Hz`).

## 日本語 (JA)
- **3D本体シェルを初期設定オフ + 切替スイッチ追加 (Android / Windows):** 3Dフレームは初期状態でオフになり、有効化した場合のみ表示されます。
- **画面設定の重なりを解消 (Android):** ドッキングツールバーと専用の `2x2` モーダル設定ウィンドウにより、ボタンや項目・画面プレビューの重なりを完全に防止しました。
- **右アナログスティックとターボボタンに対応 (Android / Windows):** 右スティック入力（連続巻き戻し等）の割り当てと、物理/画面上の `TA`/`TB` ターボボタン（`5-30 Hz`）を追加しました。

## 简体中文 (ZH-Hans)
- **默认关闭 3D 主机外壳 + 独立开关（Android 与 Windows）：** 新增 3D 外壳主开关且默认关闭，仅在用户手动开启时渲染。
- **屏幕设置与布局编辑器零遮挡（Android）：** 重构为固定停靠顶栏/底栏与独立 `2x2` 模态设置窗口，彻底避免按钮、滑块或屏幕预览重叠。
- **支持右摇杆映射与连发 Turbo 按钮（Android 与 Windows）：** 支持捕获与响应右摇杆轴（含按住连续倒带），并新增物理 `Turbo A/B/L/R` 与屏幕 `TA`/`TB` 连发按钮（`5-30 Hz`）。

## हिन्दी (HI)
- **3D कंसोल शेल डिफ़ॉल्ट रूप से बंद + टॉगल (Android और Windows):** 3D फ्रेम डिफ़ॉल्ट बंद है और केवल सक्षम करने पर दिखता है।
- **बिना ओवरलैप स्क्रीन सेटिंग्स (Android):** डॉक किए गए बार और अलग `2x2` मोडल पैनल के साथ कोई भी बटन या फ़ील्ड एक-दूसरे को नहीं ढकता।
- **राइट एनालॉग स्टिक और टर्बो बटन (Android और Windows):** दाईं स्टिक (निरंतर रिवाइंड सहित) और `Turbo A/B/L/R` व ऑन-स्क्रीन `TA`/`TB` बटन (`5-30 Hz`) जोड़े गए।

## 한국어 (KO)
- **3D 본체 셸 기본 꺼짐 + 전환 스위치 (Android / Windows):** 3D 프레임은 기본적으로 꺼져 있으며 사용자가 켤 때만 표시됩니다.
- **겹침 없는 화면 설정 및 레이아웃 편집기 (Android):** 고정 상/하단 바와 전용 `2x2` 모달을 적용해 버튼, 입력 필드, 화면 미리보기가 겹치지 않습니다.
- **오른쪽 아날로그 스틱 및 터보 버튼 지원 (Android / Windows):** 오른쪽 스틱 축 인식(연속 되감기 포함)과 물리 `Turbo A/B/L/R`, 화면 `TA`/`TB` 터보 버튼(`5-30 Hz`)을 추가했습니다.

---

# STORM GBCA 2.5.0

## Русский (RU)
- **Все 6 поддерживаемых платформ в STORM GAMES WORLD (Android и Windows):** добавлены загрузка, фильтрация и живые счётчики для всех систем с полными официальными названиями: `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` и `GB Studio` (на Windows все 6 чипов платформ всегда видны без автоскрытия и сокращений), а также поддержка форматов `.min` и `.pocket` при установке и обновлении ROM.
- **Компактные диалоги подтверждения 1:1 как в STORM DS (Android):** окно `Выход` и `Сброс` в меню паузы переведено на точную компактную карточку `PauseConfirmationModal` (`330dp`, без растяжения на `85%` экрана и лишней нижней кнопки назад); диалоги сброса настроек, сброса статистики/конфигурации игры, выхода из RetroAchievements, предупреждения Hardcore, удаления/предупреждения Vulkan-драйвера и импорта сохранений переведены на компактный `StormDsCompactConfirmDialog`; вспомогательные модальные окна обтекают содержимое по высоте (`fillHeight = false`).
- **Синхронизация ядра и ресурсов:** версия `2.5.0` обновлена во всех модулях Android, нативном `STORM CORE` / `STORM COMPILER` и Windows x64, сохранив Vulkan по умолчанию (`OpenGL / Vulkan`) и канонические коды регионов (`USA`, `EUR`, `JPN`, `RUS`, `WW`).

## English (EN)
- **All 6 Supported Platforms in STORM GAMES WORLD (Android & Windows):** added catalog fetching, filtering, live counts, and `.min`/`.pocket` ROM handling for every supported system using full official names: `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket`, and `GB Studio` (Windows now keeps all 6 platform chips permanently visible).
- **Compact 1:1 STORM DS Confirmation Dialogs (Android):** in-game Exit and Reset prompts now use the exact compact `PauseConfirmationModal` (`330dp` width, content-wrapped height, no 85% blank panel or redundant bottom back button); Settings reset, game stats/config reset, RetroAchievements sign-out, Hardcore warning, Vulkan driver delete/warning, and save import confirmations now use `StormDsCompactConfirmDialog`, and compact input/sort/sensor/slider dialogs wrap height cleanly (`fillHeight = false`).
- **Unified Version & Parity Sync:** bumped all Android, native `STORM CORE` / `STORM COMPILER`, and Windows x64 targets to `2.5.0` while preserving Vulkan-by-default and canonical uppercase region badges.

## Deutsch (DE)
- **STORM GAMES WORLD mit allen 6 Plattformen (Android & Windows):** Vollständige Plattformnamen und Filter für `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` und `GB Studio` inklusive Live-Zählern und `.min`/`.pocket`-Unterstützung.
- **Kompakte Bestätigungsdialoge wie in STORM DS (Android):** Beenden-/Reset-Bestätigung im Pausenmenü sowie alle Zurücksetzen-, Lösch-, Import- und RetroAchievements-Warnungen nutzen nun kompakte zentrierte Karten statt 85%-Vollhöhe.
- **Version 2.5.0:** Synchronisiert über Android, natives `STORM CORE` / `STORM COMPILER` und Windows x64.

## Español (ES)
- **STORM GAMES WORLD con las 6 plataformas (Android y Windows):** filtros y contadores en vivo con nombres completos para `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` y `GB Studio`, además de soporte `.min` y `.pocket`.
- **Diálogos de confirmación compactos como en STORM DS (Android):** las ventanas de Salir, Reiniciar, Restablecer y confirmaciones ahora se ajustan de forma compacta al contenido (`PauseConfirmationModal` y `StormDsCompactConfirmDialog`).
- **Versión 2.5.0:** sincronizada en Android, núcleo nativo `STORM CORE` / `STORM COMPILER` y Windows x64.

## Français (FR)
- **STORM GAMES WORLD avec les 6 plateformes (Android et Windows) :** filtres et compteurs en direct avec noms complets (`Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket`, `GB Studio`) et prise en charge `.min`/`.pocket`.
- **Boîtes de confirmation compactes 1:1 comme dans STORM DS (Android) :** Quitter, Réinitialiser et les confirmations s'affichent désormais dans des fenêtres compactes adaptées au contenu (`PauseConfirmationModal`, `StormDsCompactConfirmDialog`).
- **Version 2.5.0 :** synchronisée sur Android, le cœur natif `STORM CORE` / `STORM COMPILER` et Windows x64.

## Italiano (IT)
- **STORM GAMES WORLD con tutte le 6 piattaforme (Android e Windows):** filtri e conteggi in tempo reale con nomi completi per `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` e `GB Studio`, oltre al supporto `.min` e `.pocket`.
- **Finestre di conferma compatte come in STORM DS (Android):** Esci, Ripristina e tutte le finestre di conferma ora adottano un layout compatto centrato (`PauseConfirmationModal` e `StormDsCompactConfirmDialog`).
- **Versione 2.5.0:** aggiornata su Android, core nativo `STORM CORE` / `STORM COMPILER` e Windows x64.

## Português (Brasil) (PT-BR)
- **STORM GAMES WORLD com todas as 6 plataformas (Android e Windows):** filtros completos e contadores ao vivo para `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` e `GB Studio`, com suporte `.min` e `.pocket`.
- **Diálogos de confirmação compactos como no STORM DS (Android):** Sair, Reiniciar, Redefinir e demais confirmações agora usam cartões compactos centralizados (`PauseConfirmationModal` e `StormDsCompactConfirmDialog`).
- **Versão 2.5.0:** sincronizada entre Android, núcleo nativo `STORM CORE` / `STORM COMPILER` e Windows x64.

## 日本語 (JA)
- **STORM GAMES WORLD で全 6 プラットフォームに対応 (Android / Windows):** `Nintendo Game Boy`、`Nintendo Game Boy Color`、`Nintendo Game Boy Advance`、`Nintendo Pokemon Mini`、`Analogue Pocket`、`GB Studio` の正式名称フィルター・件数表示・`.min`/`.pocket` ROM 取得に対応しました。
- **STORM DS 準拠のコンパクト確認ダイアログ (Android):** ポーズメニューの終了・リセット確認や設定リセット・RA サインアウト・Vulkan 確認ダイアログを中身に合わせたコンパクト表示へ統一しました。
- **バージョン 2.5.0:** Android・ネイティブ `STORM CORE` / `STORM COMPILER`・Windows x64 を統一更新しました。

## 简体中文 (ZH-Hans)
- **STORM GAMES WORLD 完整支持全部 6 大平台（Android 与 Windows）：** 新增并始终展示完整名称过滤与实时计数：`Nintendo Game Boy`、`Nintendo Game Boy Color`、`Nintendo Game Boy Advance`、`Nintendo Pokemon Mini`、`Analogue Pocket` 与 `GB Studio`，并支持 `.min` / `.pocket` ROM 下载。
- **与 STORM DS 一致的紧凑型确认弹窗（Android）：** 暂停菜单退出/重置及各项重置、注销、驱动确认与存档导入弹窗现均采用紧凑居中卡片样式，不再拉伸至 85% 屏幕高度。
- **版本 2.5.0：** 同步更新 Android、原生 `STORM CORE` / `STORM COMPILER` 与 Windows x64。

## हिन्दी (HI)
- **STORM GAMES WORLD में सभी 6 प्लेटफॉर्म (Android और Windows):** `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket` और `GB Studio` के पूरे नाम फ़िल्टर, लाइव गिनती और `.min`/`.pocket` समर्थन जोड़ा गया है।
- **STORM DS जैसे कॉम्पैक्ट पुष्टिकरण डायलॉग (Android):** पॉज़ मेनू Exit/Reset और सभी रीसेट/चेतावनी विंडो अब कॉम्पैक्ट आकार में दिखाई देती हैं।
- **संस्करण 2.5.0:** Android, नेटिव `STORM CORE` / `STORM COMPILER` और Windows x64 में अपडेट किया गया।

## 한국어 (KO)
- **STORM GAMES WORLD 전체 6개 플랫폼 지원 (Android / Windows):** `Nintendo Game Boy`, `Nintendo Game Boy Color`, `Nintendo Game Boy Advance`, `Nintendo Pokemon Mini`, `Analogue Pocket`, `GB Studio` 전체 이름 필터와 실시간 개수, `.min`/`.pocket` ROM 지원을 추가했습니다.
- **STORM DS와 동일한 컴팩트 확인 대화상자 (Android):** 일시 정지 메뉴 종료/재설정 및 모든 초기화, 로그아웃, 드라이버 경고 대화상자가 내용 크기에 맞춘 컴팩트 카드로 표시됩니다.
- **버전 2.5.0:** Android, 네이티브 `STORM CORE` / `STORM COMPILER`, Windows x64 전체 동기화 업데이트.

---

# STORM GBCA 2.3.0

## Русский
- **Единое оптимизированное ядро STORM GBCA:** все поддерживаемые платформы (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket и GB Studio) теперь работают на едином аппаратно-ускоренном движке **STORM GBCA** с автоматическим выбором тракта эмуляции без лишних пунктов переключения ядер в интерфейсе (благодарности авторам открытых компонентов сохранены в разделе «О программе и авторы»).
- **Глубокая нативная оптимизация и точность таймингов:** lock-free / wait-free кольцевой аудиобуфер SPSC на 65536 фреймов с замкнутым DRC и специализированными DSP-фильтрами времени компиляции, O(1) буфер перемотки назад, 32K RGB555 LUT цветокоррекции и ускоренный целочисленный апскейлер, агрессивные флаги оптимизации `-O3`/`/O2`, динамическая частота кадров (`59.7275 Гц` / `72 Гц`) на Android и защита опроса GB Printer от лишних аллокаций.
- **Дедупликация и перегруппировка настроек (Android и Windows):** параметры `Цветокоррекция`, `Палитра (28 палитр DMG)`, `Эффект LCD (гостинг)`, `Рамки Super Game Boy` и `Палитра Pokemon Mini` перенесены в `Видео и графика`, 24 карточки в разделе `Управление` на Android компактно сведены в сетку систем `2x3` + 4 карточки, убраны дублирующие и пустые карточки.
- **Адаптивная верхняя панель для компактных экранов (Android):** заголовок `STORM GBCA` гибко подстраивается под узкие экраны (`<400dp`/`<350dp`) без наезда на кнопки и обрезки, иконка `Мультиплеер` по умолчанию скрыта с верхней панели и включается отдельным переключателем в настройках `Мультиплеер` (а также всегда доступна через меню `...`).

## English
- **Unified Optimized STORM GBCA Core:** all supported platforms (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket, and GB Studio) now run under a single unified **STORM GBCA** engine with automatic hardware pipeline routing and no manual core pickers cluttering menus (open-source attributions remain dedicated to About & Credits and THIRD_PARTY_LICENSES.md).
- **Deep Native & Frame-Pacing Optimizations:** lock-free wait-free 65536-frame SPSC audio ring buffer with closed-loop DRC and compile-time specialized DSP filters, O(1) amortized rewind eviction, 32K RGB555 color-correction LUT and fast integer upscaler paths, `-O3`/`/O2` native compiler tuning, dynamic FPS frame pacing (`59.7275 Hz` / `72 Hz`) on Android, and zero-allocation GB Printer polling guard.
- **Deduplicated & Reorganized Settings (Android & Windows):** `Color Correction`, `28 DMG Palettes`, `LCD Ghosting`, `Super Game Boy Borders`, and `Pokemon Mini LCD Palette` now live cleanly inside `Video & Graphics`; the 24-card Controls list on Android is compacted into a `2x3` system selector + 4 focused cards; duplicate skin rows and empty library cards are removed.
- **Responsive TopAppBar for Small Screens (Android):** prevents title clipping and icon overlap on compact widths (`<400dp`/`<350dp`) with flexible ellipsis title sizing, hiding the `Multiplayer` icon from the TopAppBar by default with a dedicated toggle in `Multiplayer` settings plus `...` overflow menu access.

## Deutsch
- **Einheitlicher optimierter STORM GBCA-Kern:** Alle Systeme (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket und GB Studio) laufen nun unter der einheitlichen **STORM GBCA**-Engine mit automatischem Hardware-Routing ohne verwirrende Kern-Auswahlmenüs (Danksagungen bleiben in Über & Danksagungen).
- **Tiefe native & Frame-Pacing-Optimierungen:** Lock-free SPSC-Audioringpuffer (65536 Frames) mit Closed-Loop-DRC und spezialisierten DSP-Filtern, O(1) Rewind-Verwaltung, 32K RGB555-Farb-LUT und schneller Integer-Upscaler, `-O3`/`/O2`-Compiler-Tuning, dynamisches FPS-Pacing (`59.7275 Hz` / `72 Hz`) unter Android und allokationsfreier GB-Printer-Guard.
- **Bereinigte & neu gruppierte Einstellungen (Android & Windows):** `Farbkorrektur`, `28 DMG-Paletten`, `LCD-Ghosting`, `Super Game Boy-Rahmen` und `Pokemon Mini-LCD-Palette` befinden sich jetzt unter `Video & Grafik`; die 24 Steuerungskarten unter Android wurden auf einen kompakten `2x3`-Systemwähler + 4 Karten reduziert.
- **Responsive TopAppBar für kleine Bildschirme (Android):** Verhindert Titel-Abschneiden und Überlappungen auf schmalen Displays (`<400dp`/`<350dp`), blendet das Multiplayer-Symbol standardmäßig aus (umschaltbar unter `Multiplayer`) und hält es im `...`-Menü jederzeit bereit.

## Español
- **Núcleo unificado y optimizado STORM GBCA:** todas las plataformas (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket y GB Studio) funcionan ahora bajo un único motor **STORM GBCA** con enrutamiento automático de hardware y sin selectores manuales de núcleo (los créditos permanecen en Acerca de y licencias).
- **Optimizaciones nativas profundas y ritmo de fotogramas:** búfer circular SPSC de audio sin bloqueos de 65536 fotogramas con DRC de lazo cerrado y filtros DSP especializados en compilación, expulsión de rebobinado O(1), LUT RGB555 de 32K y rutas rápidas del escalador entero, optimización `-O3`/`/O2`, FPS dinámicos (`59.7275 Hz` / `72 Hz`) en Android y sondeo de GB Printer sin asignaciones innecesarias.
- **Ajustes deduplicados y reorganizados (Android y Windows):** `Corrección de color`, `28 paletas DMG`, `Ghosting LCD`, `Bordes Super Game Boy` y `Paleta Pokemon Mini` se agruparon en `Vídeo y gráficos`; la lista de 24 tarjetas de Controles en Android se compactó en un selector de sistema `2x3` + 4 tarjetas.
- **Barra superior adaptativa para pantallas pequeñas (Android):** evita cortes de título y solapamiento de iconos en pantallas estrechas (`<400dp`/`<350dp`), ocultando por defecto el acceso directo de Multijugador (configurable en ajustes de `Multijugador` y accesible desde el menú `...`).

## Français
- **Cœur unifié et optimisé STORM GBCA :** toutes les consoles (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket et GB Studio) s'exécutent désormais sur un moteur unique **STORM GBCA** avec routage matériel automatique, sans menus de sélection de cœur superflus (les mentions légales restent dédiées aux Crédits).
- **Optimisations natives avancées et cadence d'images :** tampon audio circulaire SPSC sans verrou de 65536 trames avec DRC en boucle fermée et filtres DSP spécialisés à la compilation, éviction de rembobinage en O(1), LUT RGB555 32K et chemins rapides de mise à l'échelle entière, compilation `-O3`/`/O2`, cadence FPS dynamique (`59.7275 Hz` / `72 Hz`) sur Android et garde d'interrogation GB Printer sans allocation.
- **Paramètres dédupliqués et réorganisés (Android et Windows) :** `Correction des couleurs`, `28 palettes DMG`, `Rémanence LCD`, `Bordures Super Game Boy` et `Palette Pokemon Mini` sont regroupés dans `Vidéo et graphismes` ; la liste de 24 cartes Contrôles sous Android est condensée en un sélecteur `2x3` + 4 cartes.
- **Barre supérieure adaptative pour petits écrans (Android) :** supprime la troncature du titre et les chevauchements d'icônes sur écrans étroits (`<400dp`/`<350dp`), en masquant par défaut l'icône Multijoueur (activable dans `Multijoueur` et disponible via `...`).

## Bahasa Indonesia
- **Inti Tunggal Teroptimasi STORM GBCA:** seluruh sistem (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket, dan GB Studio) kini berjalan pada satu mesin terpadu **STORM GBCA** dengan perutean perangkat keras otomatis tanpa menu pemilih inti yang rumit (atribusi tetap ada di Tentang & Kredit).
- **Optimasi Native Mendalam & Sinkronisasi Frame:** ring buffer audio SPSC lock-free 65536-frame dengan DRC loop tertutup dan filter DSP terkompilasi, pembersihan rewind O(1), LUT koreksi warna RGB555 32K dan jalur cepat upscaler integer, flag kompilasi `-O3`/`/O2`, pacing FPS dinamis (`59.7275 Hz` / `72 Hz`) di Android, serta guard polling GB Printer nol-alokasi.
- **Pengaturan Bebas Duplikasi & Tertata Ulang (Android & Windows):** `Koreksi Warna`, `28 Palet DMG`, `Ghosting LCD`, `Bingkai Super Game Boy`, dan `Palet Pokemon Mini` dipindahkan ke `Video & Grafis`; 24 kartu Kontrol di Android diringkas menjadi pemilih sistem `2x3` + 4 kartu utama.
- **TopAppBar Responsif untuk Layar Kecil (Android):** mencegah judul terpotong dan ikon bertumpuk pada layar sempit (`<400dp`/`<350dp`), menyembunyikan ikon Multiplayer secara default (dapat diaktifkan di pengaturan `Multiplayer` dan tetap tersedia di menu `...`).

## Italiano
- **Core unificato e ottimizzato STORM GBCA:** tutte le piattaforme supportate (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket e GB Studio) girano ora su un unico motore **STORM GBCA** con instradamento hardware automatico, eliminando i selettori manuali del core (i riconoscimenti restano dedicati a Crediti e Licenze).
- **Ottimizzazioni native profonde e frame-pacing:** buffer circolare audio SPSC lock-free da 65536 frame con DRC a ciclo chiuso e filtri DSP specializzati in compilazione, gestione rewind O(1), LUT RGB555 32K per correzione colore e percorsi rapidi dell'upscaler intero, flag `-O3`/`/O2`, frame pacing FPS dinamico (`59.7275 Hz` / `72 Hz`) su Android e guardia polling GB Printer a zero allocazioni.
- **Impostazioni deduplicate e riorganizzate (Android e Windows):** `Correzione colore`, `28 tavolozze DMG`, `Ghosting LCD`, `Bordi Super Game Boy` e `Tavolozza Pokemon Mini` sono ora raggruppati in `Video e grafica`; le 24 schede dei Controlli su Android sono compattate in un selettore `2x3` + 4 schede essenziali.
- **Barra superiore reattiva per schermi piccoli (Android):** evita troncamenti del titolo e sovrapposizioni delle icone su display stretti (`<400dp`/`<350dp`), nascondendo di default l'icona Multigiocatore (attivabile nelle impostazioni `Multigiocatore` e accessibile dal menu `...`).

## 日本語
- **統合最適化コア「STORM GBCA」:** GB / GBC / Super Game Boy / GBA / Nintendo Pokemon Mini / Analogue Pocket / GB Studio の全プラットフォームを単一の統合エンジン **STORM GBCA** に一本化し、ハードウェア自動ルーティングによってメニュー内の不要なコア選択項目を整理しました（オープンソース表記はクレジット欄に維持）。
- **徹底したネイティブ最適化とフレームペーシング:** ロックフリー・ウェイトフリー 65536 フレーム SPSC オーディオリングバッファ（クローズドループ DRC・コンパイル時特化 DSP フィルタ搭載）、O(1) リワインド削除、32K RGB555 色補正 LUT と高速整数アップスケーラ、`-O3`/`/O2` 最適化、Android 動的 FPS ペーシング（`59.7275 Hz` / `72 Hz`）、GB Printer ポーリングのゼロアロケーション化を実装しました。
- **設定項目の重複解消と再編成（Android / Windows）:** 「色補正」「28 種の DMG パレット」「LCD 残像」「Super Game Boy フレーム」「Pokemon Mini パレット」を「ビデオとグラフィック」へ統合し、Android の 24 枚あった操作設定カードを `2x3` システム切替＋4 カードへ圧縮しました。
- **小型画面向けレスポンシブ TopAppBar（Android）:** 狭幅画面（`<400dp`/`<350dp`）でのタイトル切れやアイコン重なりを解消し、「マルチプレイ」ボタンを初期状態で非表示にして設定のトグルまたは `...` メニューから利用できるようにしました。

## Português
- **Núcleo Unificado e Otimizado STORM GBCA:** todas as plataformas suportadas (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket e GB Studio) agora rodam em um único motor **STORM GBCA** com roteamento automático de hardware, removendo seletores manuais de núcleo dos menus (os créditos permanecem em Sobre e Créditos).
- **Otimizações Nativas Profundas e Ritmo de Quadros:** ring buffer SPSC de áudio lock-free de 65536 quadros com DRC em malha fechada e filtros DSP especializados em compilação, remoção de retrocesso em O(1), LUT RGB555 de 32K para correção de cor e caminhos rápidos no upscaler inteiro, flags `-O3`/`/O2`, FPS dinâmico (`59.7275 Hz` / `72 Hz`) no Android e guarda sem alocações para GB Printer.
- **Configurações Deduplicadas e Reorganizadas (Android e Windows):** `Correção de Cor`, `28 Paletas DMG`, `Ghosting LCD`, `Bordas Super Game Boy` e `Paleta Pokemon Mini` foram movidos para `Vídeo e Gráficos`; a lista de 24 cartões de Controles no Android foi compactada em um seletor `2x3` + 4 cartões.
- **Barra Superior Responsiva para Telas Pequenas (Android):** evita corte do título e sobreposição de ícones em telas estreitas (`<400dp`/`<350dp`), ocultando o atalho de Multiplayer por padrão com opção dedicada nas configurações de `Multiplayer` e acesso pelo menu `...`.

## 简体中文
- **统一优化内核 STORM GBCA：** 所有受支持的平台（GB、GBC、Super Game Boy、GBA、Nintendo Pokemon Mini、Analogue Pocket 与 GB Studio）现已整合至单一高速引擎 **STORM GBCA**，自动匹配硬件管线并移除菜单中冗余的内核切换选项（开源致谢仍完整保留于“关于与致谢”）。
- **深度原生优化与帧步调控制：** 无锁无等待 65536 帧 SPSC 音频环形缓冲区（闭环 DRC 与编译期特化 DSP 滤波器）、O(1) 时光倒流淘汰机制、32K RGB555 色彩校正查找表与快速整数缩放路径、`-O3`/`/O2` 编译器级优化、Android 动态帧率同步（`59.7275 Hz` / `72 Hz`）以及零内存分配 GB Printer 轮询保护。
- **设置项去重与重组（Android 与 Windows）：** 将“色彩校正”、“28 种 DMG 调色板”、“LCD 残影”、“Super Game Boy 边框”与“Pokemon Mini 调色板”统一归入“视频与图像”；将 Android 端 24 张控制器卡片精简为 `2x3` 系统选择器与 4 张核心卡片。
- **小屏自适应顶栏 TopAppBar（Android）：** 修复窄屏（`<400dp`/`<350dp`）下标题截断与按钮重叠问题，默认隐藏顶栏联机图标并在“联机设置”提供显示开关及 `...` 溢出菜单入口。

## 한국어
- **통합 최적화 코어 STORM GBCA:** 지원되는 모든 기종(GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket, GB Studio)이 단일 통합 **STORM GBCA** 엔진에서 자동 하드웨어 라우팅으로 동작하며 불필요한 코어 선택 메뉴를 제거했습니다(오픈소스 크레딧은 정보 및 크레딧에 그대로 유지).
- **심층 네이티브 최적화 및 프레임 페이싱:** 잠금 없는 65536프레임 SPSC 오디오 링 버퍼(폐루프 DRC 및 컴파일 타임 특화 DSP 필터), O(1) 되감기 정리, 32K RGB555 색 보정 LUT 및 고속 정수 업스케일러 경로, `-O3`/`/O2` 컴파일러 최적화, Android 동적 FPS 페이싱(`59.7275 Hz` / `72 Hz`), 제로 할당 GB Printer 폴링 가드를 적용했습니다.
- **설정 중복 제거 및 재구성 (Android 및 Windows):** `색상 보정`, `28종 DMG 팔레트`, `LCD 잔상`, `Super Game Boy 테두리`, `Pokemon Mini 팔레트`를 `비디오 및 그래픽`으로 통합하고 Android 컨트롤 24개 카드를 `2x3` 시스템 선택기 + 4개 카드로 압축했습니다.
- **소형 화면용 반응형 TopAppBar (Android):** 좁은 화면(`<400dp`/`<350dp`)에서 제목 잘림과 아이콘 겹침을 방지하고 `멀티플레이` 아이콘을 기본 숨김 처리하여 `멀티플레이` 설정 토글과 `...` 메뉴로 편리하게 사용할 수 있습니다.

## हिन्दी
- **एकीकृत अनुकूलित STORM GBCA कोर:** सभी समर्थित प्लेटफॉर्म (GB, GBC, Super Game Boy, GBA, Nintendo Pokemon Mini, Analogue Pocket और GB Studio) अब स्वचालित हार्डवेयर रूटिंग के साथ एकल **STORM GBCA** इंजन पर चलते हैं और मेनू से अनावश्यक कोर चयनकर्ता हटा दिए गए हैं (ओपन-सोर्स श्रेय 'हमारे बारे में और श्रेय' में सुरक्षित हैं)।
- **गहन नेटिव अनुकूलन और फ़्रेम-पेसिंग:** क्लोज़्ड-लूप DRC और कंपाइल-टाइम विशेष DSP फ़िल्टर के साथ लॉक-फ़्री 65536-फ़्रेम SPSC ऑडियो रिंग बफ़र, O(1) रिवाइंड निकासी, 32K RGB555 रंग सुधार LUT और तेज़ इंटेजर अपस्केलर पथ, `-O3`/`/O2` कंपाइलर ट्यूनिंग, Android पर डायनामिक FPS पेसिंग (`59.7275 Hz` / `72 Hz`) तथा शून्य-आवंटन GB Printer पोलिंग गार्ड।
- **डुप्लिकेट हटाना और सेटिंग्स का पुनर्गठन (Android और Windows):** `रंग सुधार`, `28 DMG पैलेट`, `LCD घोस्टिंग`, `Super Game Boy बॉर्डर` और `Pokemon Mini पैलेट` को `वीडियो और ग्राफ़िक्स` में समूहीकृत किया गया; Android पर 24 नियंत्रण कार्ड को कॉम्पैक्ट `2x3` सिस्टम चयनकर्ता + 4 कार्ड में बदला गया।
- **छोटी स्क्रीन के लिए उत्तरदायी TopAppBar (Android):** संकीर्ण स्क्रीन (`<400dp`/`<350dp`) पर शीर्षक कटने और आइकन ओवरलैप को रोकता है, तथा डिफ़ॉल्ट रूप से `मल्टीप्लेयर` आइकन छिपाकर `मल्टीप्लेयर` सेटिंग्स में टॉगल और `...` ओवरफ़्लो मेनू प्रदान करता है।

---

# STORM GBCA 2.2.0

## Русский
- **1:1 диалоги настроек и встроенные ползунки как в STORM DS (Android):** `StormDsDialogScaffold` переведён на полную 85% панель (`fillMaxHeight(0.85f)`) с корректным фоном (`0.82f` / `0.65f`), исключено схлопывание коротких списков (например `1x..4x Нативное`) к нижнему краю, все диалоги выбора отображают текущее значение в подзаголовке, добавлен диалог выбора акцента с цветными маркерами, встроенные ползунки `Slider` в карточках `StormDsSeekBarPreferenceCard`, центрированная оболочка `StormUpdateDialogCardShell` для обновлений и перевод всех 13 оставшихся диалогов паузы, RAM Finder, редактора раскладки, импорта сохранений, Vulkan-драйверов и поиска на `StormDsDialogScaffold`.
- **100% единые названия настроек как в STORM DS во всех 11 языках (Android и Windows):** унифицированы названия всех разделов, категорий и опций (`Система и BIOS`, `Видео и графика`, `Звуковые настройки`, `Управление и геймпады`, `Папки и список игр`, `Сохранения`, `Основные`, `О программе и благодарности`, `Внутреннее разрешение`, `%dx Нативное`, `Графический рендерер`, `Фильтрация текстур`, `Резкость FSR RCAS`, `Включить звук`, `Громкость`, `Задержка звука`, `Тема оформления`, `Акцентный цвет темы`, `Стиль карточек игр`, `Язык приложения`) на Android и Windows (`GbcaLoc.cs`).

## English
- **1:1 STORM DS Dialog Scaffolds & Inline SeekBars (Android):** `StormDsDialogScaffold` now fills the canonical 85% sheet height (`fillMaxHeight(0.85f)`) with matching backdrop scrim (`0.82f` / `0.65f`) so compact lists like `1x..4x Native` never collapse to the bottom edge; every choice dialog shows its active selection in the header subtitle, `Accents` uses a color-swatch choice dialog, `StormDsSeekBarPreferenceCard` renders an inline `Slider`, updates use centered `StormUpdateDialogCardShell`, and all 13 remaining pause, RAM Finder, layout editor, save import, Vulkan driver, and settings search dialogs run inside `StormDsDialogScaffold`.
- **100% Unified STORM DS Naming Across All 11 Languages (Android & Windows):** aligned every section, category, option, full theme label, internal resolution (`%dx Native`), and `Enable sound` switch across all 11 Android `strings.xml` locales and Windows `GbcaLoc.cs`.

## Deutsch
- **1:1 STORM DS Dialog-Panels & Inline-Schieberegler (Android):** `StormDsDialogScaffold` nutzt nun die volle 85%-Höhe (`fillMaxHeight(0.85f)`), sodass kurze Auswahldialoge wie `1x..4x Nativ` nicht mehr an den unteren Rand schrumpfen; alle Auswahldialoge zeigen den aktiven Wert im Untertitel, `StormDsSeekBarPreferenceCard` bietet einen direkten `Slider`, Updates nutzen `StormUpdateDialogCardShell` und alle 13 weiteren Pause-, RAM-Finder-, Layout-Editor-, Vulkan- und Suchdialoge verwenden `StormDsDialogScaffold`.
- **100% einheitliche STORM DS Bezeichnungen in allen 11 Sprachen (Android & Windows):** alle Kategorien, Einstellungen, Themennamen, `Interne Auflösung` (`%dx Nativ`) und `Ton aktivieren` wurden in Android (`values*`) und Windows (`GbcaLoc.cs`) vereinheitlicht.

## Español
- **Diálogos y controles deslizantes 1:1 STORM DS (Android):** `StormDsDialogScaffold` ahora ocupa el 85% de altura (`fillMaxHeight(0.85f)`), evitando que selectores cortos como `1x..4x Nativo` se colapsen en la parte inferior; cada diálogo de selección muestra el valor activo en el subtítulo, `StormDsSeekBarPreferenceCard` incluye `Slider` integrado, las actualizaciones usan `StormUpdateDialogCardShell` y los 13 diálogos restantes de pausa, buscador RAM, editor de diseño, Vulkan y búsqueda usan `StormDsDialogScaffold`.
- **Nomenclatura STORM DS 100% unificada en los 11 idiomas (Android y Windows):** unificados todos los títulos de secciones, categorías, resolución interna (`%dx Nativo`), `Activar sonido`, temas y acentos en Android (`values*`) y Windows (`GbcaLoc.cs`).

## Français
- **Boîtes de dialogue 85% et curseurs intégrés 1:1 STORM DS (Android) :** `StormDsDialogScaffold` occupe désormais la hauteur canonique de 85% (`fillMaxHeight(0.85f)`), empêchant les listes courtes comme `1x..4x Natif` de s'écraser en bas de l'écran ; chaque sélecteur affiche la valeur active en sous-titre, `StormDsSeekBarPreferenceCard` intègre un `Slider`, les mises à jour utilisent `StormUpdateDialogCardShell` et les 13 autres dialogues (pause, RAM Finder, éditeur de disposition, Vulkan, recherche) utilisent `StormDsDialogScaffold`.
- **Dénominations STORM DS 100% unifiées dans les 11 langues (Android et Windows) :** harmonisation complète des sections, catégories, options, noms de thèmes, `Résolution interne` (`%dx Natif`) et `Activer le son` sur Android (`values*`) et Windows (`GbcaLoc.cs`).

## Bahasa Indonesia
- **Dialog 85% & Slider Inline 1:1 STORM DS (Android):** `StormDsDialogScaffold` kini memakai tinggi penuh 85% (`fillMaxHeight(0.85f)`) sehingga daftar singkat seperti `1x..4x Native` tidak menyusut ke bagian bawah layar; setiap dialog pilihan menampilkan nilai aktif pada subjudul, `StormDsSeekBarPreferenceCard` memiliki `Slider` langsung, pembaruan memakai `StormUpdateDialogCardShell`, serta seluruh 13 dialog jeda, RAM Finder, editor tata letak, Vulkan, dan pencarian beralih ke `StormDsDialogScaffold`.
- **Penamaan STORM DS 100% Seragam di 11 Bahasa (Android & Windows):** seluruh judul bagian, kategori, resolusi internal (`%dx Native`), tema, aksen, dan tombol `Enable sound` diselaraskan di Android (`values*`) dan Windows (`GbcaLoc.cs`).

## Italiano
- **Finestre di dialogo 85% e cursori inline 1:1 STORM DS (Android):** `StormDsDialogScaffold` utilizza ora l'altezza canonica dell'85% (`fillMaxHeight(0.85f)`), evitando che elenchi brevi come `Nativa 1x..4x` si schiaccino in basso; ogni selettore mostra il valore attivo nel sottotitolo, `StormDsSeekBarPreferenceCard` integra uno `Slider`, gli aggiornamenti usano `StormUpdateDialogCardShell` e tutti i 13 dialoghi rimanenti (pausa, RAM Finder, editor layout, Vulkan, ricerca) usano `StormDsDialogScaffold`.
- **Nomenclatura STORM DS 100% unificata in tutte le 11 lingue (Android e Windows):** allineati titoli di sezioni, categorie, risoluzioni (`Nativa %dx`), `Attiva audio`, temi e colori accento in Android (`values*`) e Windows (`GbcaLoc.cs`).

## 日本語
- **STORM DS 1:1 の 85% ダイアログ＆インラインスライダー (Android):** `StormDsDialogScaffold` が正規の `fillMaxHeight(0.85f)` で表示されるようになり、`1x..4x ネイティブ` などの短い選択肢が画面下部に縮む問題を解消しました。すべての選択ダイアログに現在値のサブタイトルを表示し、`StormDsSeekBarPreferenceCard` にインライン `Slider` を実装し、更新画面は `StormUpdateDialogCardShell`、その他 13 個の一時停止・RAM 検索・レイアウト編集・Vulkan・設定検索ダイアログを `StormDsDialogScaffold` に統一しました。
- **全 11 言語で STORM DS 準拠の名称を 100% 統一 (Android・Windows):** Android (`values*`) と Windows (`GbcaLoc.cs`) の全カテゴリ、解像度 (`%dx ネイティブ`)、`サウンドを有効化`、テーマ、アクセント表記を完全統一しました。

## Português
- **Diálogos 85% e controles deslizantes integrados 1:1 STORM DS (Android):** `StormDsDialogScaffold` agora utiliza altura canônica de 85% (`fillMaxHeight(0.85f)`), impedindo que listas curtas como `1x..4x Nativo` encolham para a parte inferior; cada diálogo de escolha exibe o valor atual no subtítulo, `StormDsSeekBarPreferenceCard` inclui `Slider` inline, as atualizações usam `StormUpdateDialogCardShell` e todos os 13 diálogos restantes (pausa, RAM Finder, editor de layout, Vulkan, busca) usam `StormDsDialogScaffold`.
- **Nomenclatura STORM DS 100% unificada nos 11 idiomas (Android e Windows):** alinhados todos os títulos de seções, categorias, `Resolução interna` (`%dx Nativo`), `Ativar som`, temas e cores de destaque no Android (`values*`) e Windows (`GbcaLoc.cs`).

## 简体中文
- **1:1 STORM DS 的 85% 高度弹窗与内联滑块（Android）：** `StormDsDialogScaffold` 现已采用标准 85% 高度（`fillMaxHeight(0.85f)`），彻底解决 `1x..4x 原生` 等短列表收缩到屏幕底部的问题；所有选择弹窗均在副标题显示当前选中项，`StormDsSeekBarPreferenceCard` 内嵌即时 `Slider`，更新界面采用居中 `StormUpdateDialogCardShell`，其余 13 个暂停、内存修改、布局编辑、Vulkan 与设置搜索弹窗全部统一至 `StormDsDialogScaffold`。
- **11 种语言全面统一 STORM DS 命名（Android 与 Windows）：** 在 Android（`values*`）与 Windows（`GbcaLoc.cs`）中 100% 对齐所有分组、设置项、`内部分辨率`（`%dx 原生`）、`启用声音`、主题与强调色名称。

## 한국어
- **STORM DS 1:1 85% 대화상자 및 인라인 슬라이더 (Android):** `StormDsDialogScaffold`에 표준 `fillMaxHeight(0.85f)` 높이를 적용하여 `1x..4x 네이티브` 같은 짧은 목록이 화면 하단으로 찌그러지는 현상을 해결했습니다. 모든 선택 대화상자 부제목에 현재 값을 표시하고, `StormDsSeekBarPreferenceCard`에 인라인 `Slider`를 추가했으며, 업데이트는 `StormUpdateDialogCardShell`로, 나머지 13개 일시정지/RAM 검색/레이아웃 편집/Vulkan/설정 검색 대화상자는 모두 `StormDsDialogScaffold`로 통합했습니다.
- **11개 언어 전체 STORM DS 명칭 100% 통일 (Android 및 Windows):** Android(`values*`)와 Windows(`GbcaLoc.cs`) 전반의 모든 섹션, 카테고리, `내부 해상도` (`%dx 네이티브`), `사운드 활성화`, 테마 및 강조 색상 명칭을 완전히 통일했습니다.

## हिन्दी
- **1:1 STORM DS 85% डायलॉग और इनलाइन स्लाइडर (Android):** `StormDsDialogScaffold` अब मानक `fillMaxHeight(0.85f)` ऊंचाई का उपयोग करता है, जिससे `1x..4x नेटिव` जैसी छोटी सूचियां नीचे नहीं सिकुड़तीं; हर चयन डायलॉग उपशीर्षक में सक्रिय मान दिखाता है, `StormDsSeekBarPreferenceCard` में इनलाइन `Slider` जोड़ा गया है, अपडेट `StormUpdateDialogCardShell` का उपयोग करते हैं और शेष सभी 13 पॉज़, RAM खोज, लेआउट संपादक, Vulkan और खोज डायलॉग `StormDsDialogScaffold` पर एकीकृत किए गए हैं।
- **सभी 11 भाषाओं में 100% एकीकृत STORM DS नामकरण (Android और Windows):** Android (`values*`) और Windows (`GbcaLoc.cs`) में सभी अनुभाग, श्रेणियां, `आंतरिक रिज़ॉल्यूशन` (`%dx नेटिव`), `ध्वनि सक्षम करें`, थीम और एक्सेंट रंग नाम पूरी तरह एकसमान किए गए।

---

# STORM GBCA 2.1.0

## Русский
- **1:1 редизайн главного экрана, панели настроек и диалогов под эталон STORM DS (Android):** изменён порядок кнопок верхней панели (`Мультиплеер -> STORM GAMES WORLD`), `StormBottomBackBar` очищен от лишнего разделителя (`showDivider = false`), настройки переведены на единые карточки `StormDsPreferenceCard`, переключатели `StormDsSwitch` / `SwitchCompat` и диалоги `StormDsDialogScaffold`, добавлены живой поиск по настройкам и обновлённый раздел «О приложении и авторы».
- **RetroAchievements 1:1 STORM DS (Android и Windows):** добавлены двойные карточки прогресса `Обычный (Softcore)` и `Хардкор (2x очки)`, обновлённая карточка профиля и детализации достижения (`RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay`), диалоги входа и диагностики подключения.
- **Мультиплеер 1:1 и единая сетка сохранений 4:3:** добавлен оверлей `MultiplayerHubOverlay` на Android, раздел `NetplayView` и четвёртая пилюля состояния связи в заголовке окна `CustomTitleBar` на Windows, единый порядок вкладок `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, сетка выбора 11 языков `4x11`, сетка сохранений `4:3`, а также обновлённый экран деталей ROM (`RomDetails`: центрированная обложка, фильтры категорий конфигурации и читы в фирменной палитре Pink-Magenta).
- **Синхронизация 11-язычной локализации:** добавлены все недостающие строки на Android (`values*` для 11 локалей) и Windows (`GbcaLoc.cs`) с полным паритетом ключей во всех 11 языках.

## English
- **1:1 STORM DS Redesign of TopBar, Settings & Dialogs (Android):** aligned TopBar icon order (`Multiplayer -> STORM GAMES WORLD`) without `SystemUpdate` clutter, defaulted `StormBottomBackBar` to `showDivider = false`, unified Settings with `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, live settings search, and refreshed About & Credits.
- **RetroAchievements 1:1 STORM DS Parity (Android & Windows):** added dual `Softcore` and `Hardcore (2x pts)` metric cards, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay`, and streamlined login & connection diagnostics dialogs.
- **Multiplayer 1:1, 4:3 SaveStates & Windows Parity:** introduced `MultiplayerHubOverlay` on Android, `NetplayView` plus the 4th link-status pill in `CustomTitleBar` on Windows, canonical DS navigation tab order (`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`), `4x11` language picker grid, `4:3` save state grid, and refreshed `RomDetails` (centered hero box art, config category filter chips, Pink-Magenta cheats).
- **11-Language Localization Sync:** added all new Android (`values*`) and Windows (`GbcaLoc.cs`) keys across all 11 languages (`en`, `ru`, `de`, `fr`, `es`, `it`, `pt-BR`, `ja`, `zh-Hans`, `ko`, `hi`) with 100% key parity.

## Deutsch
- **1:1 STORM DS Redesign für TopBar, Einstellungen & Dialoge (Android):** TopBar-Reihenfolge (`Multiplayer -> STORM GAMES WORLD`) ohne `SystemUpdate`-Ballast, `StormBottomBackBar` mit `showDivider = false`, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, Live-Suche und überarbeitete Über- & Credits-Ansicht.
- **RetroAchievements 1:1 STORM DS (Android & Windows):** Dual-Metrikkarten für `Softcore` und `Hardcore (2x Pkt.)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay` sowie Login- und Verbindungsdiagnose-Dialoge.
- **Multiplayer 1:1, 4:3 SaveStates & Windows-Parität:** `MultiplayerHubOverlay` auf Android, `NetplayView` + 4. Link-Status-Pill in `CustomTitleBar` auf Windows, DS-Tab-Reihenfolge (`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`), `4x11`-Sprachgitter, `4:3`-Spielstände und aktualisiertes `RomDetails` mit Kategoriefiltern und Pink-Magenta-Cheats.
- **11-Sprachen-Synchronisierung:** vollständige Parität aller neuen Schlüssel in Android (`values*`) und Windows (`GbcaLoc.cs`) für alle 11 Sprachen.

## Español
- **Rediseño 1:1 STORM DS de barra superior, ajustes y diálogos (Android):** orden `Multijugador -> STORM GAMES WORLD`, `StormBottomBackBar` con `showDivider = false`, tarjetas `StormDsPreferenceCard`, interruptores `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, búsqueda en ajustes y sección Acerca de renovada.
- **RetroAchievements 1:1 STORM DS (Android y Windows):** tarjetas duales `Softcore` y `Hardcore (2x pts)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay` y diálogos de inicio de sesión y diagnóstico.
- **Multijugador 1:1, estados 4:3 y paridad en Windows:** `MultiplayerHubOverlay` en Android, `NetplayView` y cuarta píldora de enlace en `CustomTitleBar` en Windows, orden de pestañas `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, cuadrícula de idiomas `4x11`, estados `4:3` y `RomDetails` renovado con filtros y trucos Pink-Magenta.
- **Sincronización de 11 idiomas:** paridad total de claves nuevas en Android (`values*`) y Windows (`GbcaLoc.cs`) en los 11 idiomas.

## Français
- **Refonte 1:1 STORM DS de la barre supérieure, des paramètres et des dialogues (Android) :** ordre `Multijoueur -> STORM GAMES WORLD`, `StormBottomBackBar` avec `showDivider = false`, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, recherche en direct dans les paramètres et section À propos / Crédits.
- **RetroAchievements 1:1 STORM DS (Android et Windows) :** doubles cartes `Softcore` et `Hardcore (2x pts)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay` et dialogues de connexion et diagnostic.
- **Multijoueur 1:1, sauvegardes d'état 4:3 et parité Windows :** `MultiplayerHubOverlay` sur Android, `NetplayView` et 4e pilule d'état dans `CustomTitleBar` sur Windows, ordre d'onglets `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, grille de langues `4x11`, grille d'états `4:3` et `RomDetails` repensé.
- **Synchronisation des 11 langues :** parité complète de toutes les nouvelles clés sur Android (`values*`) et Windows (`GbcaLoc.cs`).

## Bahasa Indonesia
- **Desain Ulang 1:1 STORM DS untuk TopBar, Pengaturan & Dialog (Android):** urutan `Multiplayer -> STORM GAMES WORLD`, `StormBottomBackBar` default `showDivider = false`, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, pencarian pengaturan, serta Tentang & Kredit yang diperbarui.
- **RetroAchievements 1:1 STORM DS (Android & Windows):** kartu metrik ganda `Softcore` dan `Hardcore (2x pts)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay`, serta dialog login dan diagnostik koneksi.
- **Multiplayer 1:1, SaveState 4:3 & Paritas Windows:** `MultiplayerHubOverlay` di Android, `NetplayView` + pil status ke-4 di `CustomTitleBar` Windows, urutan tab DS (`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`), grid bahasa `4x11`, grid save `4:3`, dan `RomDetails` baru.
- **Sinkronisasi 11 Bahasa:** paritas penuh untuk seluruh kunci baru di Android (`values*`) dan Windows (`GbcaLoc.cs`) pada 11 bahasa.

## Italiano
- **Redesign 1:1 STORM DS di TopBar, Impostazioni e Dialoghi (Android):** ordine `Multiplayer -> STORM GAMES WORLD`, `StormBottomBackBar` con `showDivider = false`, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, ricerca impostazioni e sezione Informazioni / Crediti rinnovata.
- **RetroAchievements 1:1 STORM DS (Android e Windows):** doppie schede `Softcore` e `Hardcore (2x pt)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay` e dialoghi di accesso e diagnostica.
- **Multiplayer 1:1, SaveState 4:3 e parità Windows:** `MultiplayerHubOverlay` su Android, `NetplayView` e 4a pillola di collegamento in `CustomTitleBar` su Windows, ordine schede `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, griglia lingue `4x11`, griglia salvataggi `4:3` e `RomDetails` rinnovato.
- **Sincronizzazione 11 lingue:** parità completa delle nuove chiavi su Android (`values*`) e Windows (`GbcaLoc.cs`) in tutte le 11 lingue.

## 日本語
- **STORM DS 1:1 リデザイン (Android TopBar・設定・ダイアログ):** 上部バーのアイコン順を `マルチプレイ -> STORM GAMES WORLD` に統一し、`StormBottomBackBar` は `showDivider = false` を既定化、`StormDsPreferenceCard`・`StormDsSwitch` / `SwitchCompat`・`StormDsDialogScaffold`・設定検索・クレジット画面を刷新しました。
- **RetroAchievements 1:1 STORM DS 対応 (Android・Windows):** `ソフトコア` と `ハードコア (2倍ポイント)` のデュアルカード、`RetroAchievementsProfileCard`、`WatermelonAchievementCard`、`AchievementDetailOverlay`、ログイン・接続診断ダイアログを実装しました。
- **マルチプレイ 1:1・4:3 ステート・Windows パリティ:** Android の `MultiplayerHubOverlay`、Windows の `NetplayView` と `CustomTitleBar` 第4通信ステータスバッジ、DS タブ順 (`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`)、`4x11` 言語グリッド、`4:3` ステート一覧、刷新された `RomDetails` を追加しました。
- **11言語ローカライズ同期:** Android (`values*`) と Windows (`GbcaLoc.cs`) の全11言語で不足キーを 100% 補完しました。

## Português
- **Redesign 1:1 STORM DS de TopBar, Configurações e Diálogos (Android):** ordem `Multiplayer -> STORM GAMES WORLD`, `StormBottomBackBar` com `showDivider = false`, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, busca nas configurações e tela Sobre / Créditos renovada.
- **RetroAchievements 1:1 STORM DS (Android e Windows):** cartões duplos `Softcore` e `Hardcore (2x pts)`, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay` e diálogos de login e diagnóstico.
- **Multiplayer 1:1, SaveStates 4:3 e paridade Windows:** `MultiplayerHubOverlay` no Android, `NetplayView` e 4a pílula de conexão na `CustomTitleBar` no Windows, ordem de abas `Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`, grade de idiomas `4x11`, grade `4:3` de saves e `RomDetails` atualizado.
- **Sincronização em 11 idiomas:** paridade total de todas as novas chaves no Android (`values*`) e Windows (`GbcaLoc.cs`).

## 简体中文
- **1:1 对齐 STORM DS 的顶栏、设置与弹窗重设计（Android）：** 将顶栏调整为 `联机 -> STORM GAMES WORLD`，`StormBottomBackBar` 默认 `showDivider = false`，统一采用 `StormDsPreferenceCard`、`StormDsSwitch` / `SwitchCompat`、`StormDsDialogScaffold`，并完善设置搜索与关于/致谢页面。
- **RetroAchievements 1:1 STORM DS 对齐（Android 与 Windows）：** 新增 `软核 (Softcore)` 与 `硬核 (2倍积分)` 双指标卡片、`RetroAchievementsProfileCard`、`WatermelonAchievementCard`、`AchievementDetailOverlay` 以及登录和连接诊断弹窗。
- **联机 1:1、4:3 即时存档与 Windows 对齐：** 新增 Android `MultiplayerHubOverlay`、Windows `NetplayView` 与 `CustomTitleBar` 第 4 枚联机状态胶囊、DS 导航顺序（`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`）、`4x11` 语言选择网格、`4:3` 即时存档网格以及重构的 `RomDetails`（居中封面、分类筛选与粉紫配色金手指）。
- **11 种语言本地化同步：** 在 Android（`values*`）与 Windows（`GbcaLoc.cs`）中补齐所有 11 种语言的新增键值。

## 한국어
- **STORM DS 1:1 상단 바, 설정 및 대화상자 리디자인 (Android):** 상단 바 아이콘 순서를 `멀티플레이 -> STORM GAMES WORLD`로 정렬하고 `StormBottomBackBar` 기본값을 `showDivider = false`로 변경했으며, `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, 설정 검색 및 정보/크레딧 화면을 통합했습니다.
- **RetroAchievements 1:1 STORM DS 패리티 (Android 및 Windows):** `소프트코어` / `하드코어 (2배 점수)` 듀얼 카드, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay`, 로그인 및 연결 진단 대화상자를 추가했습니다.
- **멀티플레이 1:1, 4:3 상태 저장 및 Windows 패리티:** Android `MultiplayerHubOverlay`, Windows `NetplayView` 및 `CustomTitleBar` 4번째 연결 상태 알약, DS 탭 순서(`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`), `4x11` 언어 그리드, `4:3` 상태 저장 그리드 및 개편된 `RomDetails`를 적용했습니다.
- **11개 언어 현지화 동기화:** Android(`values*`)와 Windows(`GbcaLoc.cs`) 전 11개 언어의 신규 키를 100% 동기화했습니다.

## हिन्दी
- **STORM DS 1:1 टॉपबार, सेटिंग्स और डायलॉग रीडिज़ाइन (Android):** टॉपबार क्रम (`मल्टीप्लेयर -> STORM GAMES WORLD`) को एकीकृत किया गया, `StormBottomBackBar` डिफ़ॉल्ट `showDivider = false` हुआ, तथा `StormDsPreferenceCard`, `StormDsSwitch` / `SwitchCompat`, `StormDsDialogScaffold`, सेटिंग्स खोज और अबाउट/क्रेडिट्स अपडेट किए गए।
- **RetroAchievements 1:1 STORM DS पैरिटी (Android और Windows):** डुअल `सॉफ्टकोर` और `हार्डकोर (2x अंक)` कार्ड, `RetroAchievementsProfileCard`, `WatermelonAchievementCard`, `AchievementDetailOverlay`, तथा लॉगिन व कनेक्शन निदान डायलॉग जोड़े गए।
- **मल्टीप्लेयर 1:1, 4:3 सेव स्टेट और Windows पैरिटी:** Android पर `MultiplayerHubOverlay`, Windows पर `NetplayView` और `CustomTitleBar` में चौथा लिंक स्टेटस पिल, DS टैब क्रम (`Achievements -> Netplay -> Catalog -> SkinsAndOverlays -> Settings`), `4x11` भाषा ग्रिड, `4:3` सेव स्टेट ग्रिड और नया `RomDetails` जोड़ा गया।
- **11 भाषाओं का पूर्ण सिंक:** Android (`values*`) और Windows (`GbcaLoc.cs`) में सभी 11 भाषाओं के नए कीज़ 100% जोड़े गए।

---

# STORM GBCA 2.0.0

## Русский
- **Нативная поддержка Nintendo Pokemon Mini (`.min`):** интегрировано ядро **PokeMini** (GPL-3.0) со встроенным **FreeBIOS**, экраном `96x64 @ 72 Гц`, 14 палитрами LCD, EEPROM-сохранениями, поддержкой кнопок **`C` / `Power` / `Shake` (датчик встряски)** в оверлее, меню паузы и на геймпаде, а также достижениями **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Нативная поддержка Analogue Pocket (`.pocket`) и GB Studio:** добавлен аппаратный режим **Analogue Pocket** в **SameBoy** с перестановкой битов регистров `0xFF4E` LCDC и `0xFF41` STAT, а также автоопределение ROM-движка **GB Studio** (`.gb` / `.gbc` / `.pocket`) с выделенным пространством профилей и фильтров.
- **14 новых 3D-корпусов консолей (всего 54) и 5 новых стилей кнопок (всего 19):** добавлены 4 модели **Pokemon Mini**, 6 моделей **Analogue Pocket**, 4 модели **GB Studio** и 5 новых стилей виртуальных кнопок (`PM Wooper Blue`, `PM Chikorita Leaf`, `Pocket Minimal Black`, `Pocket Smoked Glass`, `GBS Studio Cyan`).
- **Полный 1:1 паритет UI со STORM DS на Android и Windows + 11-язычная локализация:** выровнены настройки, разделы сохранений, поиск настроек, статистика игрока, случайная игра, счётчик FPS, интерполяция и задержка звука, редактор раскладки с тестом нажатий и все 11 языков интерфейса.

## English
- **Native Nintendo Pokemon Mini (`.min`) Support:** integrated vendored **PokeMini** (GPL-3.0) with built-in **FreeBIOS**, native `96x64 @ 72 Hz` LCD, 14 LCD palettes, EEPROM saves, **`C` / `Power` / `Shake` shock sensor** controls across touch overlay, pause menu and physical input, plus **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Native Analogue Pocket (`.pocket`) & GB Studio Support:** added native `.pocket` hardware mode in **SameBoy** with bit-reversed `0xFF4E` LCDC and `0xFF41` STAT register remapping, plus automatic **GB Studio** ROM engine detection (`.gb` / `.gbc` / `.pocket`) with dedicated profiles and library filters.
- **14 New 3D Console Skins (54 Total) & 5 New Button Styles (19 Total):** added 4 **Pokemon Mini** skins, 6 **Analogue Pocket** skins, 4 **GB Studio** skins, and 5 matching overlay button styles (`PM Wooper Blue`, `PM Chikorita Leaf`, `Pocket Minimal Black`, `Pocket Smoked Glass`, `GBS Studio Cyan`).
- **1:1 UI/Menu/Inspector/Window Parity with STORM DS & Complete 11-Language Localization:** unified settings search, Save Files & Auto-Save, audio latency/interpolation, FPS counter & position, Reset All, Copy Diagnostics, Player Statistics, Random Game, layout editor Live Test & Snap Grid, and complete 11-language Android & Windows translations.

## Deutsch
- **Native Unterstützung für Nintendo Pokemon Mini (`.min`):** integrierter **PokeMini**-Kern (GPL-3.0) mit eingebautem **FreeBIOS**, `96x64 @ 72 Hz`-Display, 14 LCD-Paletten, EEPROM-Speicherständen, **`C` / `Power` / `Shake`-Erschütterungssensor** und **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Native Unterstützung für Analogue Pocket (`.pocket`) & GB Studio:** `.pocket`-Hardwaremodus in **SameBoy** mit Bit-Remapping für `0xFF4E` LCDC und `0xFF41` STAT sowie automatische **GB Studio**-ROM-Erkennung mit eigenen Profilen und Filtern.
- **14 neue 3D-Konsolen-Skins (insgesamt 54) & 5 neue Button-Stile (insgesamt 19):** 4 Pokemon Mini-, 6 Analogue Pocket- und 4 GB Studio-Gehäuse sowie 5 passende Overlay-Stile.
- **1:1 UI-/Menü-/Inspektor-/Fenster-Parität zu STORM DS & vollständige 11-Sprachen-Lokalisierung:** einheitliche Einstellungen, Suche, Spielstand-Optionen, FPS-Anzeige, Diagnose-Export, Spielerstatistik und vollständige Übersetzungen auf Android und Windows.

## Español
- **Soporte nativo de Nintendo Pokemon Mini (`.min`):** núcleo **PokeMini** (GPL-3.0) integrado con **FreeBIOS**, pantalla `96x64 @ 72 Hz`, 14 paletas LCD, guardado EEPROM, controles **`C` / `Power` / `Shake` (sensor de agitación)** y **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Soporte nativo de Analogue Pocket (`.pocket`) y GB Studio:** modo de hardware `.pocket` en **SameBoy** con remapeo de bits `0xFF4E` LCDC y `0xFF41` STAT, junto con detección automática de ROMs **GB Studio** (`.gb` / `.gbc` / `.pocket`) y espacio de trabajo dedicado.
- **14 nuevas carcasas 3D (54 en total) y 5 estilos de botones (19 en total):** 4 modelos de Pokemon Mini, 6 de Analogue Pocket, 4 de GB Studio y 5 estilos táctiles dedicados.
- **Paridad 1:1 de interfaz, menús, biblioteca e inspector con STORM DS y localización en 11 idiomas:** búsqueda de ajustes, autoguardado, latencia/interpolación de audio, contador FPS, estadísticas, juego aleatorio y traducción completa en Android y Windows.

## Français
- **Prise en charge native de Nintendo Pokemon Mini (`.min`) :** cœur **PokeMini** (GPL-3.0) avec **FreeBIOS** intégré, écran `96x64 @ 72 Hz`, 14 palettes LCD, sauvegardes EEPROM, commandes **`C` / `Power` / `Shake` (capteur de secousse)** et **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Prise en charge native d'Analogue Pocket (`.pocket`) et GB Studio :** mode matériel `.pocket` dans **SameBoy** avec remappage des registres `0xFF4E` LCDC et `0xFF41` STAT, plus détection automatique des ROM **GB Studio** (`.gb` / `.gbc` / `.pocket`).
- **14 nouveaux skins 3D de consoles (54 au total) et 5 styles de boutons (19 au total) :** 4 skins Pokemon Mini, 6 Analogue Pocket, 4 GB Studio et 5 thèmes de boutons associés.
- **Parité 1:1 d'interface, menus, bibliothèque, inspecteur et fenêtres avec STORM DS + localisation complète en 11 langues :** recherche dans les paramètres, sauvegardes auto, compteur FPS, statistiques joueur, jeu aléatoire et traduction intégrale sur Android et Windows.

## Bahasa Indonesia
- **Dukungan Native Nintendo Pokemon Mini (`.min`):** inti **PokeMini** (GPL-3.0) dengan **FreeBIOS** bawaan, layar `96x64 @ 72 Hz`, 14 palet LCD, penyimpanan EEPROM, kontrol **`C` / `Power` / `Shake` (sensor guncangan)**, dan **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Dukungan Native Analogue Pocket (`.pocket`) & GB Studio:** mode perangkat keras `.pocket` di **SameBoy** dengan pemetaan ulang bit `0xFF4E` LCDC & `0xFF41` STAT, serta deteksi ROM **GB Studio** (`.gb` / `.gbc` / `.pocket`) dengan profil khusus.
- **14 Skin 3D Konsol Baru (Total 54) & 5 Gaya Tombol Baru (Total 19):** 4 model Pokemon Mini, 6 Analogue Pocket, 4 GB Studio, serta 5 gaya tombol overlay baru.
- **Paritas UI/Menu/Pengaturan/Pustaka/Inspektor 1:1 dengan STORM DS & Lokalisasi Penuh 11 Bahasa:** pencarian pengaturan, autosave, latensi/interpolasi audio, penghitung FPS, statistik pemain, dan terjemahan lengkap di Android & Windows.

## Italiano
- **Supporto nativo Nintendo Pokemon Mini (`.min`):** core **PokeMini** (GPL-3.0) integrato con **FreeBIOS**, schermo `96x64 @ 72 Hz`, 14 tavolozze LCD, salvataggi EEPROM, comandi **`C` / `Power` / `Shake` (sensore di movimento)** e **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Supporto nativo Analogue Pocket (`.pocket`) e GB Studio:** modalità hardware `.pocket` in **SameBoy** con rimappatura dei bit `0xFF4E` LCDC e `0xFF41` STAT, oltre al rilevamento automatico delle ROM **GB Studio** (`.gb` / `.gbc` / `.pocket`).
- **14 nuove skin 3D per console (54 totali) e 5 nuovi stili di pulsanti (19 totali):** 4 modelli Pokemon Mini, 6 Analogue Pocket, 4 GB Studio e 5 stili overlay dedicati.
- **Parità 1:1 UI/menu/impostazioni/libreria/ispettore con STORM DS e localizzazione completa in 11 lingue:** ricerca impostazioni, salvataggio automatico, contatore FPS, statistiche giocatore, gioco casuale e traduzione completa su Android e Windows.

## 日本語
- **Nintendo Pokemon Mini (`.min`) ネイティブ対応:** **PokeMini** (GPL-3.0) コアと内蔵 **FreeBIOS** を統合し、`96x64 @ 72 Hz` 画面、14種類の LCD パレット、EEPROM セーブ、**`C` / `Power` / `Shake` (振動センサー)** 操作、**RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)** に対応しました。
- **Analogue Pocket (`.pocket`) & GB Studio ネイティブ対応:** **SameBoy** に `0xFF4E` LCDC / `0xFF41` STAT ビット再配置を含む `.pocket` ハードウェアモードを実装し、**GB Studio** ROM (`.gb` / `.gbc` / `.pocket`) の自動判別と専用プロファイルを追加しました。
- **14種類の 3D コンソールスキン追加 (全54種) & 5種類のボタンスタイル追加 (全19種):** Pokemon Mini 4種、Analogue Pocket 6種、GB Studio 4種の 3D スキンと、5種類のオーバーレイボタンスタイルを追加しました。
- **STORM DS との 1:1 UI・メニュー・設定・ライブラリ・インスペクタ完全パリティと 11言語フルローカライズ:** 設定検索、自動セーブ、FPS カウンター、プレイヤー統計、ランダム起動、レイアウトテストを含め Android と Windows で 11言語を 100% 統一しました。

## Português
- **Suporte nativo a Nintendo Pokemon Mini (`.min`):** núcleo **PokeMini** (GPL-3.0) integrado com **FreeBIOS**, tela `96x64 @ 72 Hz`, 14 paletas LCD, saves EEPROM, controles **`C` / `Power` / `Shake` (sensor de agitação)** e **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**.
- **Suporte nativo a Analogue Pocket (`.pocket`) e GB Studio:** modo de hardware `.pocket` no **SameBoy** com remapeamento de bits `0xFF4E` LCDC e `0xFF41` STAT, além de detecção automática de ROMs **GB Studio** (`.gb` / `.gbc` / `.pocket`).
- **14 novas skins 3D de consoles (54 no total) e 5 novos estilos de botões (19 no total):** 4 modelos Pokemon Mini, 6 Analogue Pocket, 4 GB Studio e 5 estilos de overlay dedicados.
- **Paridade 1:1 de interface, menus, biblioteca, inspetor e janelas com o STORM DS + localização completa em 11 idiomas:** busca nas configurações, salvamento automático, contador FPS, estatísticas do jogador, jogo aleatório e tradução integral no Android e Windows.

## 简体中文
- **原生支持 Nintendo Pokemon Mini (`.min`):** 集成 **PokeMini**（GPL-3.0）核心与内置 **FreeBIOS**，支持 `96x64 @ 72 Hz` 屏幕、14 种 LCD 调色板、EEPROM 存档、**`C` / `Power` / `Shake`（摇晃传感器）** 按键映射与 **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**。
- **原生支持 Analogue Pocket (`.pocket`) 与 GB Studio:** 在 **SameBoy** 中实现包含 `0xFF4E` LCDC 与 `0xFF41` STAT 位重映射的 `.pocket` 硬件模式，并加入 **GB Studio** ROM（`.gb` / `.gbc` / `.pocket`）自动识别与专属配置空间。
- **新增 14 款 3D 主机外壳（共 54 款）与 5 款虚拟按键样式（共 19 款）:** 包含 4 款 Pokemon Mini、6 款 Analogue Pocket、4 款 GB Studio 外壳以及 5 款配套按键皮肤。
- **与 STORM DS 实现 1:1 界面/菜单/设置/游戏库/检查器/窗口对齐及 11 种语言全量本地化:** 在 Android 与 Windows 上全面统一设置搜索、自动存档、FPS 计数器、玩家统计、随机游戏、布局实时测试及 11 种语言翻译。

## 한국어
- **Nintendo Pokemon Mini (`.min`) 네이티브 지원:** 내장 **FreeBIOS**가 포함된 **PokeMini** (GPL-3.0) 코어를 통합하여 `96x64 @ 72 Hz` 화면, 14종 LCD 팔레트, EEPROM 저장, **`C` / `Power` / `Shake`(흔들기 센서)** 조작 및 **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)**를 지원합니다.
- **Analogue Pocket (`.pocket`) 및 GB Studio 네이티브 지원:** **SameBoy**에 `0xFF4E` LCDC 및 `0xFF41` STAT 비트 재매핑이 포함된 `.pocket` 하드웨어 모드를 추가하고, **GB Studio** ROM(`.gb` / `.gbc` / `.pocket`) 자동 감지 및 전용 프로필을 제공합니다.
- **신규 3D 콘솔 스킨 14종(총 54종) 및 버튼 스타일 5종(총 19종) 추가:** Pokemon Mini 4종, Analogue Pocket 6종, GB Studio 4종 스킨과 5종의 오버레이 버튼 스타일을 추가했습니다.
- **STORM DS와의 1:1 UI/메뉴/설정/라이브러리/인스펙터 패리티 및 11개 언어 완전 현지화:** 설정 검색, 자동 저장, FPS 카운터, 플레이어 통계, 무작위 실행, 레이아웃 실시간 테스트를 포함한 Android 및 Windows 11개 언어 번역을 100% 완성했습니다.

## हिन्दी
- **नेटिव Nintendo Pokemon Mini (`.min`) समर्थन:** अंतर्निहित **FreeBIOS**, `96x64 @ 72 Hz` स्क्रीन, 14 LCD पैलेट, EEPROM सेव, **`C` / `Power` / `Shake` (शेक सेंसर)** नियंत्रण और **RetroAchievements (`RC_CONSOLE_POKEMON_MINI`)** के साथ **PokeMini** (GPL-3.0) कोर जोड़ा गया।
- **नेटिव Analogue Pocket (`.pocket`) और GB Studio समर्थन:** **SameBoy** में `0xFF4E` LCDC और `0xFF41` STAT बिट रीमैपिंग के साथ `.pocket` हार्डवेयर मोड तथा **GB Studio** ROM (`.gb` / `.gbc` / `.pocket`) का स्वचालित पहचान व समर्पित प्रोफ़ाइल जोड़ा गया।
- **14 नए 3D कंसोल स्किन (कुल 54) और 5 नए बटन स्टाइल (कुल 19):** 4 Pokemon Mini, 6 Analogue Pocket, 4 GB Studio स्किन और 5 मैचिंग ओवरले बटन स्टाइल जोड़े गए।
- **STORM DS के साथ 1:1 UI/मेनू/सेटिंग्स/लाइब्रेरी/इंस्पेक्टर पैरिटी और 11 भाषाओं का पूर्ण अनुवाद:** सेटिंग्स खोज, ऑटो-सेव, FPS काउंटर, खिलाड़ी आंकड़े, रैंडम गेम, लेआउट लाइव टेस्ट और Android व Windows पर सभी 11 भाषाओं का पूर्ण अनुवाद लागू किया गया।

---

# STORM GBCA 1.9.9

## Русский
- **100% полная локализация на 11 языков на Android, Windows и в установщике (`ru`, `en`, `de`, `fr`, `es`, `it`, `pt`, `ja`, `zh`, `ko`, `hi`):** добавлен полноценный перевод интерфейса Android на **хинди (`values-b+hi/strings.xml`, `locales_config.xml`)**, исправлены все оставшиеся непереведённые строки, ошибки форматирования и 2-язычные перечисления скинов, кнопок, акцентов, тем и шейдеров.
- **Устранение всех захардкоженных строк UI и сервисов:** переведены все экраны паузы, мультиплеера, RetroAchievements, поиска читов в RAM, настроек, центра драйверов Vulkan, Bento-карточек, инспектора картриджа, статусной строки, студии 3D-корпусов, уведомлений и сетевых ошибок.
- **Мгновенное живое переключение языка на Windows:** все экраны, вкладки, меню паузы, карточки, заголовки и диалоги подписаны на `GbcaLoc.LanguageChanged` и `AuroraLocalizationService.LanguageChanged` с правильным склонением счётчика игр на всех 11 языках.
- **Полная локализация установщика Windows:** переведены заголовок окна, сообщения об ошибках и все 13 акцентных цветов в списке выбора во всех 11 языках.

## English
- **100% Full 11-Language Localization Across Android, Windows & Installer (`ru`, `en`, `de`, `fr`, `es`, `it`, `pt`, `ja`, `zh`, `ko`, `hi`):** added full Hindi (`values-b+hi/strings.xml`, `locales_config.xml`) support on Android, eliminated all remaining English/Russian leaks, and refactored all bilingual enums (console skins, button styles, accents, themes, shaders) to full localized string resources.
- **Zero Hardcoded UI or Service Strings:** localized every screen, pause menu, multiplayer setup, RetroAchievements view, RAM cheat finder, Bento cards, cartridge inspector, status bar, 3D Skin Studio, and backend network/error messages across Android and Windows.
- **Instant Live Language Switching on Windows:** wired `GbcaLoc.LanguageChanged` and `AuroraLocalizationService.LanguageChanged` across all Windows views, overlays, and modals, with locale-aware game count pluralization across all 11 languages.
- **Full Windows Installer Localization:** localized the installer window title, error messages, and all 13 accent color names across all 11 languages.

## Deutsch
- **100% vollständige Lokalisierung in 11 Sprachen für Android, Windows und Installer:** vollständige Hindi-Unterstützung (`values-b+hi`) auf Android hinzugefügt, alle zweisprachigen Enums und hartkodierten Texte in UI, Pause-Menü, RetroAchievements, Vulkan-Hub und Core-Diensten lokalisiert sowie sofortige Sprachumschaltung unter Windows aktiviert.

## Español
- **Localización 100% completa en 11 idiomas en Android, Windows y el instalador:** soporte completo para hindi (`values-b+hi`) en Android, eliminación de todas las cadenas fijas en menús, pausa, RetroAchievements, Bento, multijugador y servicios, con cambio de idioma en vivo en todas las vistas de Windows.

## Français
- **Localisation complète à 100% en 11 langues sur Android, Windows et l'installateur :** ajout complet du hindi (`values-b+hi`) sur Android, traduction de toutes les chaînes codées en dur (skins, styles, pause, RetroAchievements, services) et actualisation instantanée sur tout Windows.

## Bahasa Indonesia
- **Lokalisasi Penuh 100% untuk 11 Bahasa di Android, Windows & Pemasang:** menambahkan dukungan penuh bahasa Hindi (`values-b+hi`), menghapus seluruh teks UI maupun layanan yang sebelumnya hardcoded, dan menyinkronkan pergantian bahasa secara langsung di seluruh tampilan Windows.

## Italiano
- **Localizzazione completa al 100% in 11 lingue su Android, Windows e Installer:** supporto completo in hindi (`values-b+hi`) su Android, rimozione di tutte le stringhe fisse in menu, pausa, RetroAchievements e servizi, con aggiornamento immediato della lingua su tutto Windows.

## 日本語
- **Android・Windows・インストーラー全画面の 11言語 100% 完全ローカライズ:** Android にヒンディー語 (`values-b+hi` / `locales_config.xml`) を追加し、スキン・ボタン・ポーズ画面・RetroAchievements・Vulkan ハブ・各種エラーを含むすべてのハードコード文字列を完全翻訳しました。Windows でも言語切替が全画面に即時反映されます。

## Português
- **Localização 100% completa em 11 idiomas no Android, Windows e Instalador:** suporte completo a hindi (`values-b+hi`) no Android, remoção de todos os textos fixos em menus, pausa, RetroAchievements, Bento e serviços, e atualização instantânea de idioma em todo o Windows.

## 简体中文
- **Android、Windows 与安装程序实现 11 种语言 100% 全量本地化:** 为 Android 新增完整的印地语支持 (`values-b+hi` 与 `locales_config.xml`)，消除界面、暂停菜单、RetroAchievements、Bento 卡片与后台服务中的硬编码文本，并实现 Windows 全界面实时切换语言。

## 한국어
- **Android, Windows 및 설치 프로그램 전체 11개 언어 100% 완전 현지화:** Android 힌디어(`values-b+hi`) 지원 추가, 스킨·버튼·일시정지·RetroAchievements·Bento·백엔드 오류 등 모든 하드코딩 문자열 제거 및 Windows 전 화면 실시간 언어 전환을 적용했습니다.

## हिन्दी
- **Android, Windows और इंस्टॉलर में 11 भाषाओं का 100% पूर्ण अनुवाद:** Android में पूर्ण हिन्दी (`values-b+hi`, `locales_config.xml`) समर्थन जोड़ा गया, सभी हार्डकोडेड UI व सेवा संदेश हटाए गए, और Windows के हर स्क्रीन पर लाइव भाषा बदलाव लागू किया गया।

---

# STORM GBCA 1.9.8

## Русский
- **1:1 паритет окна обновлений и автообновление со STORM GAMES WORLD:** диалоги `StormUpdateDialog`, `StormUpdateProgressDialog`, `StormUpdateInfoDialog` и Windows-модал `StormUpdateModal` полностью приведены к эталону STORM DS (переключатель `GitHub` / `STORM GAMES WORLD` под списком изменений, 4-чанк параллельная загрузка на Windows, автоматический переход на резервное зеркало на Android и честное отображение ошибок/актуальной версии).
- **Единый выбор графического движка и 1:1 пресеты качества FSR:** добавлены карточки `StormPreferenceCardRow` + `StormSettingsChoiceDialog` для выбора рендерера, а пресеты FSR унифицированы на Android и Windows в шкале STORM DS (`Ультра качество (3.0x)`, `Качество (2.5x)`, `Баланс (2.0x)`, `Производительность (1.5x)`).
- **Полноценный 2.5D-движок глубины 3D во всех рендерерах:** добавлен выбор режима 3D-глубины (`Отключён`, `Гироскопический 3D-параллакс (окно в глубину)`, `Стереоскопический 3D-анаглиф (красный / голубой)`, `Стереоскопический 3D горизонтальная стереопара (XR / VR)`) и интенсивности (`25% / 50% / 75% / 100%`) с шейдерами GLES 3.2, Vulkan, датчиками гироскопа Android и SkSL-пайплайном Windows.
- **1:1 Центр драйверов Vulkan как в STORM DS:** расширен каталог до 15 репозиториев (`balemuni`, `amaral`, `winnative`, `ak_turnip`, `vauzi_710`), добавлена телеметрия GPU/DRM (`Версия:` / `Автор:` / статус ядра Panfrost), кнопка очистки кэша шейдеров рядом с `Импорт ZIP`, динамические фильтры `Adreno 8xx` / `Adreno 710/720`, карточки совместимости Mali/Non-Adreno и раскрываемые заметки релиза.

## English
- **1:1 STORM DS Update Dialog & Live STORM GAMES WORLD Auto-Updating:** aligned Android (`StormUpdateDialog`, `StormUpdateProgressDialog`, `StormUpdateInfoDialog`) and Windows (`StormUpdateModal` + 4-chunk parallel `AuroraDualMirrorUpdater`) to STORM DS with the GitHub / STORM GAMES WORLD source selector below the changelog, fallback mirror retries, and honest up-to-date/error states.
- **Unified Graphics Engine & 1:1 FSR Quality Presets:** added `StormPreferenceCardRow` + `StormSettingsChoiceDialog` renderer picker on Android and unified FSR quality scale (`Ultra Quality (3.0x)`, `Quality (2.5x)`, `Balanced (2.0x)`, `Performance (1.5x)`) across Android GLES/Vulkan and Windows Skia.
- **Full 2.5D 3D Depth Engine Across Android & Windows:** implemented `3D depth mode` (`Off`, `Gyroscopic 3D parallax (window depth)`, `Stereoscopic 3D anaglyph (red / cyan)`, `Stereoscopic 3D side-by-side (XR / VR glasses)`) and intensity (`25% / 50% / 75% / 100%`) using GLES 3.2 fragment shaders, Vulkan CPU depth pipeline, Android rotation sensors, and Windows SkSL shaders.
- **1:1 Vulkan Driver Hub Matching STORM DS:** expanded catalog to 15 repositories (`balemuni`, `amaral`, `winnative`, `ak_turnip`, `vauzi_710`), added GPU telemetry pills (`Version:` / `Author:` / Panfrost status), side-by-side `Import ZIP` and `Clear shader cache`, dynamic `Adreno 8xx` / `Adreno 710/720` category chips, Mali/Non-Adreno compatibility cards, and expandable release notes.

## Deutsch
- **1:1 STORM DS Update-Dialog & STORM GAMES WORLD Auto-Updater:** `StormUpdateDialog` / `StormUpdateModal` im STORM-DS-Design mit GitHub-/SGW-Umschalter, 4-Chunk-Download unter Windows und automatischem Spiegel-Fallback.
- **Grafik-Engine & 1:1 FSR-Qualitätsstufen:** `StormPreferenceCardRow` + `StormSettingsChoiceDialog` sowie einheitliche FSR-Skala (`Ultra-Qualität (3.0x)` bis `Leistung (1.5x)`).
- **2.5D-Tiefen-Engine (Android & Windows):** Modi für Gyroskop-3D-Parallaxe, Anaglyph (Rot/Cyan) und Side-by-Side (XR/VR) mit Intensität `25%..100%` in GLES 3.2, Vulkan und Windows SkSL.
- **1:1 Vulkan-Treiberzentrum:** 15 Repositories, `Adreno 8xx` / `Adreno 710/720`-Filter, Button zum Leeren des Shader-Caches und erweiterbare Versionshinweise.

## Español
- **Diálogo de actualización 1:1 STORM DS y actualización desde STORM GAMES WORLD:** selector GitHub / STORM GAMES WORLD debajo de novedades, descarga paralela en 4 partes en Windows y reintento en espejo alternativo en Android.
- **Motor gráfico y preajustes FSR 1:1:** selector de motor y escala unificada `Ultra Calidad (3.0x)`, `Calidad (2.5x)`, `Equilibrado (2.0x)`, `Rendimiento (1.5x)`.
- **Motor 2.5D de profundidad 3D:** modos de paralaje giroscópico, anaglifo rojo/cian y lado a lado XR/VR (`25%..100%`) en GLES 3.2, Vulkan y Windows SkSL.
- **Centro de controladores Vulkan 1:1:** 15 repositorios, botón de limpieza de caché de shaders, filtros `Adreno 8xx` / `Adreno 710/720` y notas desplegables.

## Français
- **Fenêtre de mise à jour 1:1 STORM DS et mise à jour auto STORM GAMES WORLD :** sélecteur GitHub / STORM GAMES WORLD sous les nouveautés, téléchargement parallèle en 4 flux sous Windows et bascule automatique de miroir sous Android.
- **Moteur graphique et préréglages FSR 1:1 :** sélecteur dédié et échelle unifiée `Ultra Qualité (3.0x)` à `Performances (1.5x)`.
- **Moteur de profondeur 3D 2.5D :** parallaxe gyroscopique, anaglyphe rouge/cyan et côte à côte XR/VR (`25%..100%`) sous GLES 3.2, Vulkan et Windows SkSL.
- **Centre des pilotes Vulkan 1:1 :** 15 dépôts, vidage du cache de shaders, filtres `Adreno 8xx` / `Adreno 710/720` et notes de version dépliables.

## Bahasa Indonesia
- **Dialog Pembaruan 1:1 STORM DS & Auto-Update STORM GAMES WORLD:** pemilih sumber GitHub / STORM GAMES WORLD, unduhan paralel 4-chunk di Windows, dan mirror cadangan otomatis di Android.
- **Mesin Grafis & Preset Kualitas FSR 1:1:** pemilih renderer terpadu dan skala FSR `Ultra Quality (3.0x)` hingga `Performance (1.5x)`.
- **Mesin Kedalaman 3D 2.5D:** mode paralaks giroskopik, anaglif merah/sian, dan side-by-side XR/VR (`25%..100%`) di GLES 3.2, Vulkan, dan Windows SkSL.
- **Pusat Driver Vulkan 1:1:** 15 repositori, hapus cache shader, filter `Adreno 8xx` / `Adreno 710/720`, dan catatan rilis yang dapat dibuka.

## Italiano
- **Finestra di aggiornamento 1:1 STORM DS e aggiornamento auto STORM GAMES WORLD:** selettore GitHub / STORM GAMES WORLD sotto le novità, download parallelo a 4 blocchi su Windows e mirror di riserva su Android.
- **Motore grafico e preset qualità FSR 1:1:** selettore dedicato e scala FSR unificata `Ultra Qualità (3.0x)` - `Prestazioni (1.5x)`.
- **Motore di profondità 3D 2.5D:** parallasse giroscopica, anaglifo rosso/ciano e affiancato XR/VR (`25%..100%`) su GLES 3.2, Vulkan e Windows SkSL.
- **Centro driver Vulkan 1:1:** 15 repository, pulizia cache shader, filtri `Adreno 8xx` / `Adreno 710/720` e note di rilascio espandibili.

## 日本語
- **STORM DS 1:1 アップデート画面と STORM GAMES WORLD 自動更新:** 更新内容の下に GitHub / STORM GAMES WORLD 切替を配置し、Windows 4分割並列ダウンロードと Android ミラー自動フォールバックを実装しました。
- **グラフィックエンジン選択と FSR 品質プリセット 1:1 統一:** 統一ピッカー UI と STORM DS 基準の FSR プリセット（`ウルトラ品質 (3.0x)` - `パフォーマンス (1.5x)`）に対応しました。
- **2.5D 3D 深度エンジン (GLES 3.2 / Vulkan / Windows SkSL):** ジャイロ 3D パララックス、赤/シアン・アナグリフ、XR/VR サイドバイサイド（強度 `25%..100%`）を追加しました。
- **STORM DS 1:1 Vulkan ドライバーハブ:** 15リポジトリ対応、シェーダーキャッシュ削除、`Adreno 8xx` / `Adreno 710/720` フィルタ、展開可能なリリースノートを実装しました。

## Português
- **Diálogo de atualização 1:1 STORM DS e auto-atualização do STORM GAMES WORLD:** seletor GitHub / STORM GAMES WORLD, download paralelo em 4 partes no Windows e fallback de espelho no Android.
- **Motor gráfico e predefinições FSR 1:1:** seletor unificado e escala FSR padrão STORM DS (`Ultra Qualidade (3.0x)` a `Desempenho (1.5x)`).
- **Motor de profundidade 3D 2.5D:** paralaxe giroscópica, anáglifo vermelho/ciano e lado a lado XR/VR (`25%..100%`) em GLES 3.2, Vulkan e Windows SkSL.
- **Central de drivers Vulkan 1:1:** 15 repositórios, limpeza do cache de shaders, filtros `Adreno 8xx` / `Adreno 710/720` e notas expansíveis.

## 简体中文
- **1:1 复刻 STORM DS 更新弹窗与 STORM GAMES WORLD 自动更新:** 新增 GitHub / STORM GAMES WORLD 切换器、Windows 四分片并行下载以及 Android 自动镜像重试。
- **图形引擎选择器与 1:1 FSR 质量预设:** 统一 `极高质量 (3.0x)` 至 `性能 (1.5x)` FSR 预设与模态选择弹窗。
- **跨平台 2.5D 3D 景深引擎:** 在 GLES 3.2、Vulkan 与 Windows SkSL 中新增陀螺仪 3D 视差、红青立体滤镜和 XR/VR 左右并排模式（强度 `25%..100%`）。
- **1:1 STORM DS Vulkan 驱动中心:** 扩展至 15 个驱动仓库，新增清除着色器缓存、`Adreno 8xx` / `Adreno 710/720` 分类标签和可展开更新日志。

## 한국어
- **STORM DS 1:1 업데이트 창 및 STORM GAMES WORLD 자동 업데이트:** GitHub / STORM GAMES WORLD 전환기, Windows 4분할 병렬 다운로드, Android 자동 미러 폴백을 적용했습니다.
- **그래픽 엔진 및 FSR 품질 프리셋 1:1 통일:** 통합 선택 다이얼로그와 STORM DS 기준 프리셋(`울트라 품질 (3.0x)` - `성능 (1.5x)`)을 적용했습니다.
- **Android 및 Windows 2.5D 3D 깊이 엔진:** GLES 3.2, Vulkan, Windows SkSL에서 자이로 3D 시차, 적/청록 애너글리프, XR/VR 나란히 보기(`25%..100%`)를 지원합니다.
- **STORM DS 1:1 Vulkan 드라이버 허브:** 15개 저장소, 셰이더 캐시 삭제, `Adreno 8xx` / `Adreno 710/720` 필터, 접이식 릴리스 노트를 추가했습니다.

## हिन्दी
- **STORM DS 1:1 अपडेट विंडो और STORM GAMES WORLD ऑटो-अपडेट:** GitHub / STORM GAMES WORLD स्विच, Windows पर 4-भाग समानांतर डाउनलोड और Android पर मिरर फ़ॉलबैक जोड़ा गया।
- **ग्राफ़िक्स इंजन और 1:1 FSR प्रीसेट:** एकसमान रेंडरर चयनकर्ता और STORM DS FSR स्केल (`3.0x` से `1.5x`)।
- **2.5D 3D डेप्थ इंजन:** GLES 3.2, Vulkan और Windows SkSL में जायरो 3D पैरालैक्स, एनाग्लिफ़ (लाल/सियान) और XR/VR साइड-बाय-साइड मोड (`25%..100%`)।
- **1:1 Vulkan ड्राइवर हब:** 15 रिपॉजिटरी, शेडर कैश साफ़ करने का बटन, `Adreno 8xx` / `Adreno 710/720` फ़िल्टर और रिलीज़ नोट्स।

---

# STORM GBCA 1.9.7

## Русский
- **Полное устранение нижней системной панели Android во всех окнах и диалогах:** исправлено поведение окон Compose `Dialog` (`StormModalDialog`, `FullScreenCoverDialog`, `VulkanDriverManagerSheet`) и меню `DropdownMenu` - добавлены защитные эффекты `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` и `StormActivityImmersiveGuard()`, повторно скрывающие системную панель при показе, смене фокуса и закрытии клавиатуры; все сырые `AlertDialog` переведены на `StormModalDialog`.
- **Единое фиксированное положение кнопки «Назад» как в STORM DS:** `UnifiedBackButton` (`44.dp`, отступ снизу `16.dp`) жёстко закреплена по центру снизу в одной координате на всех экранах, в меню паузы, редакторе раскладки и во всех модальных окнах вместо смещения вместе с высотой карточки; удалены дублирующиеся внутренние кнопки возврата.

## English
- **Complete Elimination of Android System Navigation Bar Across All Windows & Dialogs:** added `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()`, and `StormActivityImmersiveGuard()` across every Activity, `Dialog`, and `DropdownMenu` so the Android system navigation bar never appears during modals, focus changes, or after closing the on-screen keyboard; replaced all raw `AlertDialog` instances with `StormModalDialog`.
- **Unified Fixed Bottom-Center Back Button Matching STORM DS:** pinned `UnifiedBackButton` (`44.dp`, `16.dp` bottom inset) at the exact same bottom-center coordinate across every screen, pause overlay, layout editor, and modal dialog without floating with card height, and removed all duplicate internal back buttons.

## Deutsch
- **System-Navigationsleiste in allen Android-Fenstern und Dialogen vollständig ausgeblendet:** `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` und `StormActivityImmersiveGuard()` sorgen dafür, dass die Systemleiste bei Dialogen, Fokuswechseln und nach dem Schließen der Tastatur unsichtbar bleibt; alle `AlertDialog`-Fenster wurden durch `StormModalDialog` ersetzt.
- **Einheitlich fixierte Zurück-Schaltfläche wie in STORM DS:** `UnifiedBackButton` (`44.dp`, `16.dp` unterer Abstand) ist auf allen Bildschirmen, Overlays und Modalen fest unten mittig verankert, ohne mit der Kartenhöhe zu wandern oder doppelt zu erscheinen.

## Español
- **Eliminación total de la barra de navegación del sistema Android en todas las ventanas y diálogos:** se añadieron `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` y `StormActivityImmersiveGuard()` en cada Activity, `Dialog` y `DropdownMenu` para ocultar siempre los botones del sistema, y se reemplazaron todos los `AlertDialog` por `StormModalDialog`.
- **Posición fija idéntica del botón Atrás igual que en STORM DS:** `UnifiedBackButton` (`44.dp`, margen inferior `16.dp`) queda anclado en el centro inferior exacto en todas las pantallas, pausa, editor de diseño y diálogos sin desplazarse con el contenido ni duplicarse.

## Français
- **Suppression complète de la barre de navigation système Android dans toutes les fenêtres et boîtes de dialogue :** ajout de `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` et `StormActivityImmersiveGuard()` sur toutes les activités, `Dialog` et `DropdownMenu`, avec remplacement de tous les `AlertDialog` par `StormModalDialog`.
- **Bouton Retour fixé au même emplacement qu'avec STORM DS :** `UnifiedBackButton` (`44.dp`, marge inférieure `16.dp`) reste ancré exactement au centre en bas sur chaque écran, superposition et boîte de dialogue, sans décalage vertical ni doublon.

## Bahasa Indonesia
- **Penghapusan Total Bilah Navigasi Sistem Android di Semua Jendela & Dialog:** menambahkan `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()`, dan `StormActivityImmersiveGuard()` di setiap Activity, `Dialog`, dan `DropdownMenu`, serta mengganti seluruh `AlertDialog` dengan `StormModalDialog`.
- **Posisi Tetap Tombol Kembali Sama Persis dengan STORM DS:** `UnifiedBackButton` (`44.dp`, jarak bawah `16.dp`) dikunci pada titik tengah bawah yang sama di semua layar, menu jeda, editor tata letak, dan dialog modal tanpa bergeser maupun duplikat.

## Italiano
- **Rimozione completa della barra di navigazione di sistema Android in tutte le finestre e finestre di dialogo:** aggiunti `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` e `StormActivityImmersiveGuard()` per ogni Activity, `Dialog` e `DropdownMenu`, sostituendo tutti gli `AlertDialog` con `StormModalDialog`.
- **Pulsante Indietro fisso nella stessa posizione di STORM DS:** `UnifiedBackButton` (`44.dp`, margine inferiore `16.dp`) rimane ancorato esattamente in basso al centro su ogni schermata, overlay e finestra modale senza spostamenti verticali né duplicati.

## 日本語
- **全ウィンドウ・ダイアログでの Android システムナビゲーションバー完全非表示化:** すべての Activity・`Dialog`・`DropdownMenu` に `StormDialogImmersiveEffect()`、`StormPopupImmersiveEffect()`、`StormActivityImmersiveGuard()` を適用し、フォーカス切替やキーボード終了後も含めシステムバーが表示されないようにし、`AlertDialog` をすべて `StormModalDialog` に統一しました。
- **STORM DS と同一の固定「戻る」ボタン配置:** `UnifiedBackButton`（`44.dp`、下余白 `16.dp`）を全画面・ポーズ画面・レイアウトエディタ・各種モーダルで画面下部中央の同一座標に固定し、二重配置を解消しました。

## Português
- **Eliminação total da barra de navegação do sistema Android em todas as janelas e diálogos:** adicionados `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` e `StormActivityImmersiveGuard()` em todas as Activities, `Dialog` e `DropdownMenu`, além de substituir todos os `AlertDialog` por `StormModalDialog`.
- **Botão Voltar fixo no mesmo ponto igual ao STORM DS:** `UnifiedBackButton` (`44.dp`, margem inferior `16.dp`) permanece fixado exatamente no centro inferior em todas as telas, menus e diálogos sem oscilar com a altura do cartão nem duplicar botões.

## 简体中文
- **在所有窗口、弹窗与菜单中彻底隐藏 Android 系统导航栏:** 为所有 Activity、`Dialog` 与 `DropdownMenu` 加入 `StormDialogImmersiveEffect()`、`StormPopupImmersiveEffect()` 与 `StormActivityImmersiveGuard()`，防止弹窗、切换焦点或收起键盘时系统栏弹出，并将全部原生 `AlertDialog` 替换为 `StormModalDialog`。
- **与 STORM DS 完全一致的固定底部居中返回按钮:** `UnifiedBackButton`（`44.dp`、底部边距 `16.dp`）在所有界面、暂停菜单、布局编辑器和弹窗中始终锁定在底部中央同一坐标，不再随卡片高度上下移动或重复出现。

## 한국어
- **모든 창, 대화상자, 팝업 메뉴에서 Android 시스템 탐색 모음 완전 제거:** 모든 Activity, `Dialog`, `DropdownMenu`에 `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()`, `StormActivityImmersiveGuard()`를 적용하여 포커스 전환이나 키보드 종료 후에도 시스템 모음이 나타나지 않도록 하고 모든 `AlertDialog`를 `StormModalDialog`로 교체했습니다.
- **STORM DS와 동일한 고정 하단 중앙 뒤로 버튼 위치:** `UnifiedBackButton`(`44.dp`, 하단 여백 `16.dp`)을 모든 화면, 일시정지 오버레이, 레이아웃 편집기 및 모달 대화상자의 하단 중앙 동일 좌표에 고정하고 중복 버튼을 제거했습니다.

## हिन्दी
- **सभी विंडो, डायलॉग और पॉपअप में Android सिस्टम नेविगेशन बार को पूरी तरह हटाना:** प्रत्येक Activity, `Dialog` और `DropdownMenu` में `StormDialogImmersiveEffect()`, `StormPopupImmersiveEffect()` और `StormActivityImmersiveGuard()` जोड़े गए और सभी `AlertDialog` को `StormModalDialog` से बदला गया।
- **STORM DS जैसा एकसमान स्थिर निचला बैक बटन:** `UnifiedBackButton` (`44.dp`, निचला मार्जिन `16.dp`) अब हर स्क्रीन, पॉज़ मेनू, लेआउट एडिटर और मॉडल डायलॉग में नीचे बीच में एक ही स्थान पर स्थिर रहता है।

---

# STORM GBCA 1.9.6

## Русский
- **Полноценные релизы на STORM GAMES WORLD и автообновление с сайта:** исправлен парсер `/api/programs/releases` в клиенте автообновлений Windows (`AuroraDualMirrorUpdater.cs`) и Android (`StormUpdateMirrorClient.kt`, нормализация относительных и локальных URL, фильтрация предрелизов), чтобы оба приложения видели и скачивали обновления напрямую с `https://stormgamesworld.ru/programs?repo=STORM_GBCA`.
- **Читаемые локализованные типы переводов как в STORM DS:** исправлена функция `formatTranslationType()` на экране `STORM GAMES WORLD` для кодов `TEXT_AND_TEXTURES`, `TEXT_ONLY`, `TEXT_AND_VOICE`, `FULL` / `TEXT_TEXTURES_VOICE`, `VOICE_ONLY` и `SUBTITLES` - вместо сырого `TEXT_AND_TEXTURES 100%` теперь выводится локализованное `Текст и текстуры · 100%` (и аналогично на всех 10 языках).

## English
- **Full STORM GAMES WORLD Releases & Website Auto-Updates:** fixed `/api/programs/releases` parsing in Windows (`AuroraDualMirrorUpdater.cs`) and Android (`StormUpdateMirrorClient.kt`) updaters with URL normalization and prerelease filtering so both clients detect and download updates directly from STORM GAMES WORLD.
- **Localized Translation Types matching STORM DS:** updated `formatTranslationType()` in Android `StormGamesWorldScreen.kt` so `TEXT_AND_TEXTURES`, `TEXT_ONLY`, `TEXT_AND_VOICE`, `FULL`, `VOICE_ONLY`, and `SUBTITLES` display localized strings (`Text & Textures`, etc.) instead of raw enum codes.

## Deutsch
- **Vollständige STORM GAMES WORLD-Releases & Auto-Updates von der Website:** Parser für `/api/programs/releases` in Windows (`AuroraDualMirrorUpdater.cs`) und Android (`StormUpdateMirrorClient.kt`) korrigiert, damit Updates direkt über `stormgamesworld.ru` erkannt und geladen werden.
- **Lokalisierte Übersetzungstypen wie in STORM DS:** `formatTranslationType()` in Android übersetzt nun `TEXT_AND_TEXTURES`, `TEXT_ONLY`, `TEXT_AND_VOICE`, `FULL`, `VOICE_ONLY` und `SUBTITLES` sauber in die aktive Sprache (`Text und Texturen` usw.).

## Español
- **Lanzamientos completos en STORM GAMES WORLD y actualizaciones desde la web:** corregido el análisis de `/api/programs/releases` en Windows (`AuroraDualMirrorUpdater.cs`) y Android (`StormUpdateMirrorClient.kt`) para detectar y descargar actualizaciones directamente desde el portal.
- **Tipos de traducción localizados como en STORM DS:** `formatTranslationType()` ahora muestra `Texto y texturas` y el resto de tipos localizados en lugar de cadenas sin procesar como `TEXT_AND_TEXTURES`.

## Français
- **Versions complètes sur STORM GAMES WORLD et mise à jour depuis le site :** correction de l'analyse `/api/programs/releases` dans les modules de mise à jour Windows (`AuroraDualMirrorUpdater.cs`) et Android (`StormUpdateMirrorClient.kt`).
- **Types de traduction localisés façon STORM DS :** `formatTranslationType()` affiche désormais `Texte et textures`, `Texte uniquement`, etc. au lieu de `TEXT_AND_TEXTURES`.

## Bahasa Indonesia
- **Rilis Penuh di STORM GAMES WORLD & Pembaruan Otomatis dari Situs:** memperbaiki parser `/api/programs/releases` di pembaru Windows (`AuroraDualMirrorUpdater.cs`) dan Android (`StormUpdateMirrorClient.kt`) untuk mengunduh langsung dari situs.
- **Jenis Terjemahan Terlokalisasi seperti di STORM DS:** `formatTranslationType()` kini menampilkan label terjemahan yang rapi (`Teks & Tekstur`, dll.) alih-alih kode mentah `TEXT_AND_TEXTURES`.

## Italiano
- **Rilasci completi su STORM GAMES WORLD e aggiornamenti automatici dal sito:** corretto il parser `/api/programs/releases` negli updater Windows (`AuroraDualMirrorUpdater.cs`) e Android (`StormUpdateMirrorClient.kt`).
- **Tipi di traduzione localizzati come in STORM DS:** `formatTranslationType()` ora mostra correttamente `Testo e texture` e gli altri tipi tradotti anziché `TEXT_AND_TEXTURES`.

## 日本語
- **STORM GAMES WORLD への正式リリース掲載とサイト経由の自動アップデート:** Windows (`AuroraDualMirrorUpdater.cs`) と Android (`StormUpdateMirrorClient.kt`) の `/api/programs/releases` 解析およびダウンロード URL 正規化を修正しました。
- **STORM DS 準拠の翻訳種別ローカライズ:** `formatTranslationType()` を修正し、`TEXT_AND_TEXTURES` などの生コードではなくシステム言語の表記（「テキストとテクスチャ」等）を表示するようにしました。

## Português
- **Lançamentos completos no STORM GAMES WORLD e atualização pelo site:** corrigido o parser de `/api/programs/releases` nos atualizadores Windows (`AuroraDualMirrorUpdater.cs`) e Android (`StormUpdateMirrorClient.kt`).
- **Tipos de tradução localizados como no STORM DS:** `formatTranslationType()` agora exibe rótulos traduzidos (`Texto e texturas`, etc.) no lugar de `TEXT_AND_TEXTURES`.

## 简体中文
- **完善 STORM GAMES WORLD 版本发布与网站自动更新:** 修复 Windows (`AuroraDualMirrorUpdater.cs`) 与 Android (`StormUpdateMirrorClient.kt`) 更新器对 `/api/programs/releases` 的解析及下载地址规范化，实现从官网直接检测并下载更新。
- **与 STORM DS 一致的本地化翻译类型显示:** 修复 Android 端 `formatTranslationType()`，将 `TEXT_AND_TEXTURES` 等字段完整本地化为「文本和贴图」等对应语言文本。

## 한국어
- **STORM GAMES WORLD 정식 릴리스 게시 및 웹사이트 자동 업데이트:** Windows(`AuroraDualMirrorUpdater.cs`) 및 Android(`StormUpdateMirrorClient.kt`) 업데이터의 `/api/programs/releases` 파싱과 URL 정규화를 수정했습니다.
- **STORM DS와 동일한 번역 유형 현지화:** Android `formatTranslationType()`을 수정해 `TEXT_AND_TEXTURES` 같은 원시 코드 대신 시스템 언어로 현지화된 문구(`텍스트 및 텍스처` 등)를 표시합니다.

## हिन्दी
- **STORM GAMES WORLD पर पूर्ण रिलीज़ और वेबसाइट से ऑटो-अपडेट:** Windows (`AuroraDualMirrorUpdater.cs`) और Android (`StormUpdateMirrorClient.kt`) अपडेटर में `/api/programs/releases` पार्सिंग और डाउनलोड URL को ठीक किया गया।
- **STORM DS के समान स्थानीयकृत अनुवाद प्रकार:** `formatTranslationType()` को अपडेट किया गया ताकि कच्चे `TEXT_AND_TEXTURES` कोड के बजाय सिस्टम भाषा में सही लेबल दिखे।

---

# STORM GBCA 1.9.5

## Русский
- **Бейджи и фильтры MOD по стандарту STORM DS 9.0.1 (Android и Windows):** добавлено извлечение MOD-тегов (`[MOD - M. RUS]`, `[MOD - 60FPS]`, `[MOD - D-Pad Controls]` и др.), плашки `StormCoverModPill` на карточках сетки и `64.dp` обложках списка, а также отдельный ряд чипов быстрого фильтра `Все MOD (N)` + по каждому тегу под основной панелью фильтров.
- **Удалён лишний отступ от нижней системной панели во всех окнах Android:** исправлен `stormBottomSystemBarInsets()` и убрано резервирование скрытой навигационной панели в библиотеке, настройках, диалогах, карточке игры, паузе и наэкранном управлении при сохранении верхнего отступа статус-бара и выреза.
- **Единое отображение AMD FSR и режимов качества на Android и Windows:** унифицированы подписи фильтров `AMD FSR 1 (EASU + RCAS)` / `AMD FSR 3 (Temporal + RCAS)`, 4 пресета качества (`67% - 1.5x`, `59% - 1.7x`, `50% - 2.0x`, `33% - 3.0x`), резкость `AMD FSR RCAS`, генерация кадров `(60 -> 120 FPS)` и информационный баннер активного режима во всех локализациях; в настройках скинов на Windows убран вывод сырых имён enum.
- **Исправлено определение установленных игр и обновлений в STORM GAMES WORLD:** исправлено сопоставление локальных ROM `[MOD - M. RUS]` / `[RUS]` без явного текста `STORM TEAM` в имени файла и ROM Game Boy без указанного региона, добавлены дедупликация каталога и постраничное чтение `/api/games`, нормализация апострофов и проверка MD5/размера при сканировании, а также JUnit4-тесты.

## English
- **STORM DS 9.0.1 MOD Badges & Quick Filter Row (Android & Windows):** added `RomModTagExtractor` (`[MOD - M. RUS]`, `[MOD - 60FPS]`, etc.), emerald/amber `StormCoverModPill` cover badges, redesigned grid/list badges with `64.dp` list cover art, and a dynamic `All MODs (N)` quick filter row directly under the main filter chips.
- **Removed Unnecessary Bottom System Bar Inset Across All Android Screens:** fixed `stormBottomSystemBarInsets()` and removed hidden navigation bar padding across Library, Settings, Game Details, Pause Menu, dialogs, and virtual gamepad overlays while preserving top status-bar and cutout clearance.
- **100% Uniform AMD FSR & Quality Mode Labels (Android & Windows):** unified `AMD FSR 1 (EASU + RCAS)`, `AMD FSR 3 (Temporal + RCAS)`, all 4 quality presets (`67% - 1.5x`, `59% - 1.7x`, `50% - 2.0x`, `33% - 3.0x`), `AMD FSR RCAS` sharpness, `Frame Generation (60 -> 120 FPS)`, and active status banners across all 10 Android locales and 11 Windows languages.
- **Fixed STORM GAMES WORLD Installed & Update Detection:** fixed matching for pre-existing translated ROMs (`[MOD - M. RUS]`/`[RUS]`) without `STORM TEAM` in filename and regionless GB ROMs, ported catalog deduplication and paginated `/api/games` fetching, added apostrophe normalization, size/MD5 rescan validation, and JUnit4 unit tests while keeping strict original vs. translation track isolation.

## Deutsch
- **MOD-Badges & Schnellfilterleiste wie in STORM DS 9.0.1 (Android & Windows):** `RomModTagExtractor` für `[MOD - M. RUS]` u. a., smaragdgrüne/bernsteinfarbene `StormCoverModPill`-Cover-Badges, `64.dp`-Listencover sowie eine dynamische `Alle MODs (N)`-Filterzeile hinzugefügt.
- **Unnötigen unteren Systemleisten-Abstand auf allen Android-Fenstern entfernt:** `stormBottomSystemBarInsets()` bereinigt, sodass bei ausgeblendeter Navigationsleiste kein leerer Rand mehr entsteht, während oberer Statusleisten- und Cutout-Schutz erhalten bleibt.
- **Einheitliche AMD FSR- & Qualitätsmodus-Anzeige (Android & Windows):** Bezeichnungen für `AMD FSR 1/3`, alle 4 Qualitätsstufen (`67% - 1.5x` bis `33% - 3.0x`), `AMD FSR RCAS`-Schärfe, Frame-Generierung `(60 -> 120 FPS)` und Statusbanner über alle Sprachen vereinheitlicht.
- **Erkennung installierter Spiele & Updates in STORM GAMES WORLD korrigiert:** Erkennung vorhandener `[MOD - M. RUS]`/`[RUS]`-ROMs und GB-ROMs ohne Regions-Tag behoben, Katalog-Deduplizierung, paginierten Abruf und JUnit4-Tests ergänzt.

## Español
- **Insignias MOD y barra de filtros rápidos estilo STORM DS 9.0.1 (Android y Windows):** se añadieron `RomModTagExtractor`, las etiquetas `StormCoverModPill`, carátulas de lista de `64.dp` y una fila dinámica de chips `Todos los MOD (N)`.
- **Eliminado el margen inferior innecesario de la barra del sistema en Android:** `stormBottomSystemBarInsets()` ya no reserva espacio vacío cuando la barra de navegación está oculta en ninguna ventana ni diálogo.
- **Textos uniformes de AMD FSR y modos de calidad en todas las pantallas:** unificados `AMD FSR 1/3`, los 4 preajustes (`67% - 1.5x` a `33% - 3.0x`), nitidez `AMD FSR RCAS`, generación de fotogramas y el banner de estado activo en Android y Windows.
- **Detección corregida de juegos instalados y actualizaciones en STORM GAMES WORLD:** corregida la coincidencia de ROMs `[MOD - M. RUS]`/`[RUS]` y ROMs GB sin etiqueta de región, con deduplicación del catálogo y pruebas JUnit4.

## Français
- **Badges MOD et barre de filtres rapides façon STORM DS 9.0.1 (Android et Windows) :** ajout de `RomModTagExtractor`, des pastilles `StormCoverModPill`, des pochettes de liste `64.dp` et de la ligne de filtres `Tous les MOD (N)`.
- **Suppression de la marge inférieure inutile sur toutes les fenêtres Android :** correction de `stormBottomSystemBarInsets()` pour éliminer la bande vide en bas de l'écran en mode plein écran immersif.
- **Affichage uniforme d'AMD FSR et des modes de qualité :** harmonisation d'`AMD FSR 1/3`, des 4 préréglages (`67% - 1.5x` à `33% - 3.0x`), de la netteté `AMD FSR RCAS`, de la génération d'images et de la bannière de statut sur Android et Windows.
- **Détection corrigée des jeux installés et mises à jour STORM GAMES WORLD :** détection fiable des ROMs `[MOD - M. RUS]`/`[RUS]` et des ROMs GB sans région explicite, déduplication du catalogue, pagination API et tests JUnit4.

## Bahasa Indonesia
- **Lencana MOD & Bar Filter Cepat Gaya STORM DS 9.0.1 (Android & Windows):** menambahkan `RomModTagExtractor`, lencana sampul `StormCoverModPill`, sampul daftar `64.dp`, dan baris chip `Semua MOD (N)` di bawah filter utama.
- **Menghapus Jarak Panel Sistem Bawah yang Tidak Perlu di Semua Layar Android:** memperbaiki `stormBottomSystemBarInsets()` agar tidak menyisakan ruang kosong di bagian bawah saat mode layar penuh aktif.
- **Tampilan AMD FSR & Mode Kualitas Seragam di Semua Menu:** menyeragamkan label `AMD FSR 1/3`, 4 preset kualitas (`67% - 1.5x` hingga `33% - 3.0x`), ketajaman `AMD FSR RCAS`, dan Frame Generation di Android maupun Windows.
- **Perbaikan Deteksi Game Terpasang & Pembaruan STORM GAMES WORLD:** memperbaiki pencocokan ROM `[MOD - M. RUS]`/`[RUS]` serta ROM GB tanpa tag wilayah, menambahkan deduplikasi katalog dan uji unit JUnit4.

## Italiano
- **Badge MOD e barra filtri rapidi stile STORM DS 9.0.1 (Android e Windows):** aggiunti `RomModTagExtractor`, pillole copertina `StormCoverModPill`, copertine elenco da `64.dp` e riga filtri `Tutti i MOD (N)`.
- **Rimosso lo spazio inferiore inutile della barra di sistema in tutte le finestre Android:** corretto `stormBottomSystemBarInsets()` mantenendo intatta la protezione superiore per status bar e cutout.
- **Etichette AMD FSR e modalità qualità uniformi ovunque:** allineati `AMD FSR 1/3`, i 4 preset (`67% - 1.5x` - `33% - 3.0x`), nitidezza `AMD FSR RCAS`, generazione fotogrammi e banner di stato su Android e Windows.
- **Risolto il rilevamento dei giochi installati e degli aggiornamenti su STORM GAMES WORLD:** corretto il matching per ROM `[MOD - M. RUS]`/`[RUS]` e ROM GB senza tag regione, con deduplicazione catalogo e test JUnit4.

## 日本語
- **STORM DS 9.0.1 準拠の MOD バッジとフィルター行を追加 (Android / Windows):** `RomModTagExtractor`、`StormCoverModPill`、`64.dp` リストカバー、`すべてのMOD (N)` フィルターチップを実装しました。
- **全 Android 画面の下部システムバー余白を削除:** `stormBottomSystemBarInsets()` を修正し、没入型フルスクリーン時の不要な下部余白を撤廃しました。
- **AMD FSR と品質モード表記の全画面統一:** `AMD FSR 1/3`、4種類の品質プリセット (`67% - 1.5x` 〜 `33% - 3.0x`)、`AMD FSR RCAS` シャープネス、フレーム生成およびステータス表示を Android / Windows の全言語で統一しました。
- **STORM GAMES WORLD の所持ゲーム・アップデート判定を修正:** `[MOD - M. RUS]` / `[RUS]` ROM やリージョンタグ無し GB ROM の照合、カタログ重複排除、API ページングおよび JUnit4 テストを追加しました。

## Português
- **Emblemas MOD e filtros rápidos no padrão STORM DS 9.0.1 (Android e Windows):** adicionados `RomModTagExtractor`, emblemas `StormCoverModPill`, capas de `64.dp` na lista e linha de chips `Todos os MODs (N)`.
- **Removido o espaçamento inferior desnecessário da barra do sistema no Android:** corrigido `stormBottomSystemBarInsets()` em todas as telas, diálogos e controles na tela mantendo a proteção superior.
- **Exibição uniforme do AMD FSR e modos de qualidade (Android e Windows):** padronizados `AMD FSR 1/3`, os 4 presets (`67% - 1.5x` a `33% - 3.0x`), nitidez `AMD FSR RCAS` e geração de quadros em todos os idiomas.
- **Detecção corrigida de jogos instalados e atualizações no STORM GAMES WORLD:** corrigida a correspondência para ROMs `[MOD - M. RUS]`/`[RUS]` e ROMs GB sem tag de região, com deduplicação do catálogo e testes JUnit4.

## 简体中文
- **同步 STORM DS 9.0.1 MOD 徽章与快速筛选栏 (Android 与 Windows):** 新增 `RomModTagExtractor`、`StormCoverModPill` 封面徽章、`64.dp` 列表封面以及位于主筛选栏下方的 `全部 MOD (N)` 筛选芯片行。
- **移除全部 Android 窗口底部多余系统栏留白:** 修复 `stormBottomSystemBarInsets()`，在保留顶部状态栏与刘海避让的同时消除全屏模式下的底部黑边留白。
- **统一 Android 与 Windows 的 AMD FSR 及画质模式说明:** 在全部语言中统一 `AMD FSR 1/3`、4 档画质预设 (`67% - 1.5x` 至 `33% - 3.0x`)、`AMD FSR RCAS` 锐化与帧生成标签及状态横幅。
- **修复 STORM GAMES WORLD 已安装游戏与更新识别:** 修复 `[MOD - M. RUS]`/`[RUS]` 汉化/俄化 ROM 与无地区标识 GB ROM 的匹配问题，补充目录去重、分页加载与 JUnit4 单元测试。

## 한국어
- **STORM DS 9.0.1 스타일 MOD 배지 및 필터 행 추가 (Android 및 Windows):** `RomModTagExtractor`, `StormCoverModPill` 커버 배지, `64.dp` 목록 커버 및 `모든 MOD (N)` 빠른 필터 행을 추가했습니다.
- **모든 Android 창 하단의 불필요한 시스템 바 여백 제거:** `stormBottomSystemBarInsets()`를 수정하여 상단 상태 바 및 노치 보호는 유지하면서 하단 빈 여백을 제거했습니다.
- **모든 화면의 AMD FSR 및 품질 모드 표기 통합:** Android 및 Windows 전 언어에서 `AMD FSR 1/3`, 4가지 품질 프리셋(`67% - 1.5x` ~ `33% - 3.0x`), `AMD FSR RCAS` 선명도, 프레임 생성 및 상태 배너를 통일했습니다.
- **STORM GAMES WORLD 보유 게임 및 업데이트 감지 수정:** `[MOD - M. RUS]`/`[RUS]` ROM과 지역 태그가 없는 GB ROM 매칭을 수정하고, 카탈로그 중복 제거, 페이지네이션 및 JUnit4 테스트를 추가했습니다.

## हिन्दी
- **STORM DS 9.0.1 शैली MOD बैज और फ़िल्टर पंक्ति (Android और Windows):** `RomModTagExtractor`, `StormCoverModPill` कवर बैज, `64.dp` सूची कवर और `सभी MOD (N)` क्विक फ़िल्टर चिप्स जोड़े गए।
- **सभी Android विंडो से नीचे का अनावश्यक सिस्टम बार स्पेस हटाया गया:** `stormBottomSystemBarInsets()` को ठीक करके ऊपरी स्टेटस बार और कटआउट सुरक्षा बनाए रखते हुए नीचे का खाली अंतराल समाप्त किया गया।
- **हर जगह समान AMD FSR और क्वालिटी मोड जानकारी:** Android और Windows की सभी भाषाओं में `AMD FSR 1/3`, 4 क्वालिटी प्रीसेट (`67% - 1.5x` से `33% - 3.0x`), `AMD FSR RCAS` शार्पनेस और फ़्रेम जनरेशन लेबल एकसमान किए गए।
- **STORM GAMES WORLD इंस्टॉल गेम और अपडेट पहचान ठीक की गई:** `[MOD - M. RUS]`/`[RUS]` ROM और बिना रीजन टैग वाले GB ROM की मिलान समस्या ठीक की गई, साथ ही कैटलॉग डीडुप्लिकेशन और JUnit4 यूनिट टेस्ट जोड़े गए।

---

# STORM GBCA 1.9.4

## Русский
- **Полный 1:1 визуальный паритет главного экрана со STORM DS:** приведены к эталону `STORM DS` карточка быстрого продолжения `QuickResumeBannerCard` в портретном и альбомном режимах, полка недавних игр, контрастные бейджи и плашки платформ `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`) и единая цветовая иерархия всех 9 тем.
- **Обновлённые карточки сетки и строки списка ROM:** карточки переведены на пропорции `512:458`, чистую обложку без перекрытия текста при загруженном арте, верхний правый стек из звезды избранного, циановой версии и золотого бейджа `RA`; строки списка получили `54.dp` обложку с угловыми иконками, правый стек цветных пилюль `StormColorPill` и кнопку прямого перехода в карточку игры.
- **Новый экран информации об игре с 5 вкладками (`RomDetailsActivity`):** добавлены компактная шапка с кнопкой быстрого запуска, вкладки `Обзор` (`HeroShowcaseCard`, `Play`, `Сохранения`, `Обложка`, `Избранное` и технический паспорт), `Конфигурация` (своё имя, выбор ядра `mGBA`/`SameBoy`, мягкие патчи, сброс статистики), `Читы` (полное управление локальными чит-кодами), `Достижения` (список и фильтры RetroAchievements) и `Офлайн` (очередь синхронизации).
- **Полноэкранный просмотр и экспорт обложек (`FullScreenCoverDialog`):** масштабирование щипком и двойным нажатием, сохранение обложки в `PNG`/`JPG`/`WEBP` в `Pictures/STORM_GBCA`, выбор и сброс пользовательской обложки, а также экспорт и импорт `.sav` из меню долгого нажатия и карточки игры.
- **Меню долгого нажатия по игре и витрина STORM GAMES WORLD в стиле STORM DS:** переработано контекстное меню (`32.dp` иконки в скруглённых контейнерах и 3 структурированных блока), а карточки и панель деталей в `STORM GAMES WORLD` полностью выровнены по пропорциям и цветным плашкам `STORM DS`.

## English
- **Full 1:1 STORM DS Visual Parity on Main Screen:** aligned `QuickResumeBannerCard` across portrait and landscape shelves, recent games shelf styling, high-contrast solid `StormCoverPlatformPill` platform badges (`GBA`, `GBC`, `GB`, `SGB`), and exact text/surface contrast hierarchy across all 9 themes.
- **Updated ROM Grid Cards & List Rows:** switched grid cards to `512:458` box-art aspect ratio, clean artwork without dark bottom text overlays when cover art is loaded, and top-right star, cyan version, and gold `RA` stack; updated list rows with `54.dp` corner-badged covers, stacked `StormColorPill` metadata, and direct `MoreVert` entry to Game Details.
- **New 5-Tab Game Details Screen (`RomDetailsActivity`):** added compact quick-launch top bar, `Overview` tab (`HeroShowcaseCard`, `Play`, `Saves`, `Cover`, `Favorites`, and collapsible tech passport), `Configuration` tab (custom display title, per-ROM `mGBA`/`SameBoy` override, soft patches, stats reset), `Cheats` tab, `Achievements` tab (RetroAchievements progress & filters), and `Offline` sync queue tab.
- **Full-Screen Cover Viewer & Save File Management (`FullScreenCoverDialog`):** added pinch-to-zoom cover viewer with `PNG`/`JPG`/`WEBP` export to `Pictures/STORM_GBCA`, custom cover picker/reset, and direct `.sav` export and validated import from both the long-press context menu and Game Details.
- **STORM DS-Style Context Menu & STORM GAMES WORLD Polish:** reworked `RomContextDialog` into 3 bordered groups with `32.dp` rounded icon tiles and aligned `STORM GAMES WORLD` cover aspect ratio and platform pill styling with `STORM DS`.

## Deutsch
- **Vollständige 1:1-UI-Parität des Hauptbildschirms mit STORM DS:** `QuickResumeBannerCard` für Hoch- und Querformat, die Leiste „Weiterspielen“, kontraststarke `StormCoverPlatformPill`-Plattform-Badges (`GBA`, `GBC`, `GB`, `SGB`) und die Farbhierarchie aller 9 Designs wurden exakt an `STORM DS` angeglichen.
- **Überarbeitete ROM-Karten & Listenansicht:** Rasterkarten nutzen jetzt das `512:458`-Cover-Format ohne störenden Textbalken bei geladenem Cover sowie Stern, cyanfarbene Version und goldenes `RA`-Abzeichen oben rechts; Listeneinträge bieten `54.dp`-Cover, gestapelte `StormColorPill`-Metadaten und direkten Zugriff auf die Spieldetails.
- **Neuer Bildschirm für Spieldetails mit 5 Tabs (`RomDetailsActivity`):** Übersicht (`HeroShowcaseCard`, Spielen, Speicherstände, Cover, Favoriten, technischer Pass), Konfiguration (eigener Name, Kern-Auswahl `mGBA`/`SameBoy`, Soft-Patch, Statistik-Reset), Cheats, RetroAchievements-Erfolge mit Filtern und Offline-Warteschlange.
- **Vollbild-Cover-Betrachter & `.sav`-Verwaltung (`FullScreenCoverDialog`):** Zoom per Geste/Doppeltipp, Export als `PNG`/`JPG`/`WEBP` nach `Pictures/STORM_GBCA`, eigenes Cover wählen/zurücksetzen sowie `.sav`-Export und -Import direkt im Kontextmenü und in den Spieldetails.
- **Kontextmenü & STORM GAMES WORLD im STORM DS-Look:** `RomContextDialog` mit 3 gerahmten Gruppen und `32.dp`-Icon-Feldern neu aufgebaut; Seitenverhältnis und Plattform-Pills in `STORM GAMES WORLD` exakt an `STORM DS` angepasst.

## Español
- **Paridad visual 1:1 con STORM DS en la pantalla principal:** tarjeta `QuickResumeBannerCard` en vertical y horizontal, estante de juego reciente, insignias sólidas `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`) y jerarquía exacta de contraste en los 9 temas.
- **Tarjetas y filas ROM actualizadas:** proporción `512:458` en cuadrícula con carátula limpia sin banda oscura inferior cuando hay imagen cargada, pila superior derecha (favorito, versión cian, trofeo `RA`) y filas de lista con carátula de `54.dp`, píldoras `StormColorPill` y botón directo a Detalles del juego.
- **Nueva pantalla de detalles del juego con 5 pestañas (`RomDetailsActivity`):** barra superior compacta y pestañas `Resumen` (`HeroShowcaseCard`, Jugar, Guardados, Carátula, Favoritos y ficha técnica), `Configuración` (nombre personalizado, núcleo `mGBA`/`SameBoy`, parches, reinicio de estadísticas), `Trucos`, `Logros` (RetroAchievements) y `Sin conexión`.
- **Visor de carátula a pantalla completa y gestión `.sav` (`FullScreenCoverDialog`):** zoom táctil, guardado en `PNG`/`JPG`/`WEBP` en `Pictures/STORM_GBCA`, carátula personalizada y exportación/importación `.sav` desde menú largo y Detalles.
- **Menú contextual y STORM GAMES WORLD estilo STORM DS:** menú `RomContextDialog` en 3 bloques con cajas de iconos de `32.dp` y ajuste de proporciones e insignias en `STORM GAMES WORLD`.

## Français
- **Parité visuelle 1:1 avec STORM DS sur l'écran principal :** ajout de `QuickResumeBannerCard` en portrait et paysage, étagère de reprise, pastilles `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`) et hiérarchie de contraste alignée sur les 9 thèmes.
- **Cartes en grille et lignes de liste ROM refondues :** format `512:458` avec jaquette épurée sans bande sombre lorsque l'image est chargée, pile en haut à droite (favori, version cyan, trophée `RA`) et lignes de liste avec jaquette `54.dp`, pastilles `StormColorPill` et accès direct aux détails du jeu.
- **Nouvel écran Détails du jeu à 5 onglets (`RomDetailsActivity`) :** barre supérieure compacte et onglets `Aperçu` (`HeroShowcaseCard`, Jouer, Sauvegardes, Pochette, Favoris, passeport technique), `Configuration` (titre personnalisé, cœur `mGBA`/`SameBoy`, patchs, réinitialisation stats), `Codes`, `Succès` (RetroAchievements) et `Hors ligne`.
- **Visionneuse de jaquette plein écran et gestion `.sav` (`FullScreenCoverDialog`) :** zoom par pincement, export `PNG`/`JPG`/`WEBP` vers `Pictures/STORM_GBCA`, jaquette personnalisée et partage/import `.sav` depuis le menu contextuel et les Détails.
- **Menu contextuel et STORM GAMES WORLD façon STORM DS :** `RomContextDialog` réorganisé en 3 groupes encadrés avec icônes `32.dp` et alignement complet des ratios et pastilles de `STORM GAMES WORLD`.

## Bahasa Indonesia
- **Kesetaraan Visual 1:1 dengan STORM DS di Layar Utama:** menyelaraskan `QuickResumeBannerCard` di mode potret & lanskap, rak lanjutkan bermain, lencana platform `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`), dan kontras di seluruh 9 tema.
- **Kartu Grid & Baris Daftar ROM Baru:** rasio sampul `512:458` yang bersih tanpa bilah teks gelap saat gambar sampul dimuat, tumpukan bintang favorit, versi cyan, dan `RA` emas di kanan atas, serta baris daftar dengan sampul `54.dp` dan tombol langsung ke Detail Game.
- **Layar Detail Game 5 Tab Baru (`RomDetailsActivity`):** bilah atas ringkas plus tab `Ringkasan` (`HeroShowcaseCard`, Main, Save, Sampul, Favorit, paspor teknis), `Konfigurasi` (judul kustom, inti `mGBA`/`SameBoy`, patch, reset statistik), `Cheat`, `Pencapaian` (RetroAchievements), dan antrean sinkronisasi `Offline`.
- **Penampil Sampul Layar Penuh & Pengelola `.sav` (`FullScreenCoverDialog`):** zoom sentuh, ekspor gambar `PNG`/`JPG`/`WEBP` ke `Pictures/STORM_GBCA`, ganti/reset sampul kustom, serta ekspor/impor `.sav` langsung dari menu tekan lama dan Detail Game.
- **Menu Konteks & STORM GAMES WORLD Gaya STORM DS:** `RomContextDialog` ditata ulang dalam 3 grup berbingkai dengan kotak ikon `32.dp`, serta rasio dan lencana `STORM GAMES WORLD` disamakan penuh dengan `STORM DS`.

## Italiano
- **Parità visiva 1:1 con STORM DS nella schermata principale:** allineati `QuickResumeBannerCard` in verticale e orizzontale, ripiano Continua a giocare, badge solidi `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`) e gerarchia cromatica su tutti i 9 temi.
- **Schede griglia e righe elenco ROM rinnovate:** proporzioni `512:458` con copertina pulita senza barra scura inferiore a immagine caricata, pila in alto a destra (preferiti, versione ciano, trofeo `RA`) e righe elenco con copertina `54.dp`, pillole `StormColorPill` e apertura diretta dei Dettagli gioco.
- **Nuova schermata Dettagli gioco a 5 schede (`RomDetailsActivity`):** barra compatta con avvio rapido e schede `Panoramica` (`HeroShowcaseCard`, Gioca, Salvataggi, Copertina, Preferiti, passaporto tecnico), `Configurazione` (nome personalizzato, core `mGBA`/`SameBoy`, patch, reset statistiche), `Trucchi`, `Obiettivi` (RetroAchievements) e `Offline`.
- **Visualizzatore copertina a schermo intero e gestione `.sav` (`FullScreenCoverDialog`):** pinch-to-zoom, esportazione `PNG`/`JPG`/`WEBP` in `Pictures/STORM_GBCA`, scelta/ripristino copertina personalizzata ed esportazione/importazione `.sav` dal menu contestuale e dai Dettagli.
- **Menu contestuale e STORM GAMES WORLD stile STORM DS:** `RomContextDialog` riorganizzato in 3 gruppi con riquadri icona da `32.dp` e allineamento di proporzioni e pillole piattaforma in `STORM GAMES WORLD`.

## 日本語
- **メイン画面の STORM DS 完全 1:1 ビジュアル統一:** 縦向き・横向き両対応の `QuickResumeBannerCard`、最近遊んだゲーム棚、高コントラストな `StormCoverPlatformPill`（`GBA`, `GBC`, `GB`, `SGB`）、全9テーマの配色階層を `STORM DS` と統一しました。
- **ROM グリッドカードとリスト行の刷新:** ボックスアートを読み込んだカードは `512:458` 比率で下部の黒い文字帯を出さず綺麗にアートワークを表示し、右上にお気に入り星・シアン版数・金色 `RA` バッジを配置。リスト行は `54.dp` カバーと `StormColorPill`、詳細画面への直接ボタンを備えます。
- **5タブ対応ゲーム詳細画面 (`RomDetailsActivity`) を新設:** クイック起動バー付きトップバーに加え、「概要」「設定」「チート」「実績 (RetroAchievements)」「オフライン同期キュー」の5タブを実装しました。
- **フルスクリーンカバー表示と `.sav` 管理 (`FullScreenCoverDialog`):** ピンチ拡大縮小、`PNG`/`JPG`/`WEBP` での `Pictures/STORM_GBCA` への保存、カスタムカバー変更/初期化、長押しメニューおよび詳細画面からの `.sav` エクスポート・インポートに対応しました。
- **コンテキストメニューと STORM GAMES WORLD の STORM DS 準拠仕上げ:** `32.dp` 角丸アイコンボックス付き3グループ構成の `RomContextDialog` を実装し、`STORM GAMES WORLD` のカバー比率とプラットフォームピルも `STORM DS` と統一しました。

## Português
- **Paridade visual 1:1 com STORM DS na tela inicial:** cartão `QuickResumeBannerCard` em retrato e paisagem, prateleira de jogos recentes, emblemas sólidos `StormCoverPlatformPill` (`GBA`, `GBC`, `GB`, `SGB`) e hierarquia de contraste em todos os 9 temas.
- **Cartões de grade e linhas da lista ROM atualizados:** proporção `512:458` com capa limpa sem tarja escura ao carregar a arte, pilha no canto superior direito (favorito, versão ciano, troféu `RA`) e linhas de lista com capa `54.dp`, pílulas `StormColorPill` e acesso direto aos Detalhes do jogo.
- **Nova tela de Detalhes do jogo com 5 abas (`RomDetailsActivity`):** barra superior compacta e abas `Visão geral` (`HeroShowcaseCard`, Jogar, Saves, Capa, Favoritos e ficha técnica), `Configuração` (título personalizado, núcleo `mGBA`/`SameBoy`, patches, zerar estatísticas), `Trapaças`, `Conquistas` (RetroAchievements) e `Offline`.
- **Visualizador de capa em tela cheia e saves `.sav` (`FullScreenCoverDialog`):** zoom por pinça, salvar em `PNG`/`JPG`/`WEBP` em `Pictures/STORM_GBCA`, capa personalizada e exportar/importar `.sav` pelo menu de toque longo e Detalhes.
- **Menu de contexto e STORM GAMES WORLD no padrão STORM DS:** `RomContextDialog` reestruturado em 3 grupos com caixas de ícone de `32.dp` e proporções/emblemas de plataforma do `STORM GAMES WORLD` idênticos ao `STORM DS`.

## 简体中文
- **主界面与 STORM DS 1:1 视觉对齐:** 在竖屏与横屏下统一接入 `QuickResumeBannerCard` 快速继续卡片、最近游玩列表、高对比度 `StormCoverPlatformPill` 平台徽章（`GBA`、`GBC`、`GB`、`SGB`）以及全部 9 套主题的文字与背景对比层级。
- **焕新 ROM 网格卡片与列表行:** 网格卡片采用 `512:458` 比例，加载封面后保持画面纯净无底部黑条遮挡，右上角纵向排列收藏星标、青色版本号与金色 `RA` 徽章；列表行配备 `54.dp` 带角标封面、`StormColorPill` 彩色标签及直达游戏详情按钮。
- **全新 5 标签页游戏详情界面 (`RomDetailsActivity`):** 顶部配备快捷启动栏，内含 `概览`（`HeroShowcaseCard`、启动、存档、封面、收藏与技术护照）、`配置`（自定义名称、`mGBA`/`SameBoy` 核心覆写、软补丁、重置统计）、`作弊码`、`成就`（RetroAchievements 进度与筛选）和 `离线队列` 五大标签页。
- **全屏封面查看器与 `.sav` 存档管理 (`FullScreenCoverDialog`):** 支持双指缩放与双击放大，可保存 `PNG`/`JPG`/`WEBP` 至 `Pictures/STORM_GBCA`，支持更换/重置自定义封面，并在长按菜单与详情页直接导出或校验导入 `.sav` 存档。
- **STORM DS 风格长按菜单与 STORM GAMES WORLD 细节统一:** `RomContextDialog` 重构为带 `32.dp` 圆角图标底框的三组卡片结构，同时将 `STORM GAMES WORLD` 的封面比例与平台角标统一至 `STORM DS` 规范。

## 한국어
- **메인 화면과 STORM DS 1:1 완벽 시각 동기화:** 세로·가로 모드 모두에서 `QuickResumeBannerCard` 빠른 이어하기 카드, 최근 플레이 선반, 고대비 `StormCoverPlatformPill` 플랫폼 배지(`GBA`, `GBC`, `GB`, `SGB`), 9개 테마의 명암 계층을 `STORM DS`와 1:1로 맞췄습니다.
- **개편된 ROM 그리드 카드 및 목록 행:** 표지가 로드된 그리드 카드는 하단 검은 텍스트 바 없이 `512:458` 비율의 깔끔한 아트워크를 유지하며 우측 상단에 즐겨찾기 별·청록 버전·금색 `RA` 배지를 배치했고, 목록 행은 `54.dp` 코너 배지 표지와 `StormColorPill` 정보, 상세 화면 바로가기 버튼을 제공합니다.
- **새로운 5탭 게임 상세 화면 (`RomDetailsActivity`):** 빠른 실행 상단 바 및 `개요`(`HeroShowcaseCard`, 실행, 세이브, 커버, 즐겨찾기, 기술 여권), `설정`(사용자 이름, `mGBA`/`SameBoy` 코어, 패치, 통계 초기화), `치트`, `업적`(RetroAchievements), `오프라인` 대기열 탭을 추가했습니다.
- **전체 화면 커버 뷰어 및 `.sav` 관리 (`FullScreenCoverDialog`):** 핀치 줌 확대·축소, `Pictures/STORM_GBCA` 폴더에 `PNG`/`JPG`/`WEBP` 저장, 사용자 지정 커버 선택/초기화, 길게 누르기 메뉴와 상세 화면에서 `.sav` 내보내기 및 검증 가져오기를 지원합니다.
- **STORM DS 스타일 컨텍스트 메뉴 및 STORM GAMES WORLD 정밀 마감:** `32.dp` 둥근 아이콘 박스가 적용된 3개 그룹형 `RomContextDialog`와 `STORM GAMES WORLD` 커버 비율·플랫폼 배지를 `STORM DS` 규격에 맞게 통일했습니다.

## हिन्दी
- **मुख्य स्क्रीन का STORM DS के साथ 1:1 विज़ुअल सामंजस्य:** पोर्ट्रेट और लैंडस्केप में `QuickResumeBannerCard`, हाल ही में खेले गए गेम्स शेल्फ़, उच्च-कंट्रास्ट `StormCoverPlatformPill` बैज (`GBA`, `GBC`, `GB`, `SGB`) और सभी 9 थीम का रंग पदानुक्रम `STORM DS` जैसा बनाया गया।
- **नए ROM ग्रिड कार्ड और लिस्ट पंक्तियाँ:** `512:458` अनुपात में कवर लोड होने पर बिना नीचे काली पट्टी के साफ कवर आर्ट, शीर्ष-दाएँ में पसंदीदा तारा, सियान संस्करण और गोल्ड `RA` बैज; लिस्ट पंक्तियों में `54.dp` कवर, `StormColorPill` मेटाडेटा और गेम विवरण का सीधा बटन जोड़ा गया।
- **5-टैब वाली नई गेम विवरण स्क्रीन (`RomDetailsActivity`):** क्विक-लॉन्च टॉप बार और `सारांश` (`HeroShowcaseCard`, प्ले, सेव, कवर, पसंदीदा, तकनीकी पासपोर्ट), `कॉन्फ़िगरेशन` (कस्टम नाम, `mGBA`/`SameBoy` कोर, सॉफ्ट पैच, आँकड़े रीसेट), `चीट्स`, `उपलब्धियाँ` (RetroAchievements) और `ऑफ़लाइन` सिंक कतार टैब जोड़े गए।
- **फ़ुल-स्क्रीन कवर व्यूअर और `.sav` प्रबंधन (`FullScreenCoverDialog`):** पिंच-टू-ज़ूम, `Pictures/STORM_GBCA` में `PNG`/`JPG`/`WEBP` सेव, कस्टम कवर चुनना/रीसेट करना और लॉन्ग-प्रेस मेनू व विवरण से `.sav` एक्सपोर्ट/इम्पोर्ट जोड़ा गया।
- **STORM DS-शैली संदर्भ मेनू और STORM GAMES WORLD पॉलिश:** `32.dp` गोलाकार आइकन बॉक्स वाले 3-समूह `RomContextDialog` और `STORM GAMES WORLD` के कवर अनुपात व प्लेटफ़ॉर्म पिल `STORM DS` के अनुरूप किए गए।

---

# STORM GBCA 1.9.3

## Русский
- **Единые системные отступы и круглая кнопка «Назад» по центру снизу во всех окнах:** унифицирован безопасный отступ от верхней системной панели и выреза камеры (`stormTopSystemBarPadding`) и нижняя круглая кнопка «Назад» (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) во всех экранах, всех 11 страницах Настроек, Редакторе раскладки, Паузе (портрет и ландшафт) и во всех диалогах.
- **STORM GAMES WORLD в точном стиле STORM DS с региональными обложками и строгой изоляцией веток:** реализованы 2-колоночный сплит (и раскрываемая карточка деталей в портрете) с обложками по региону, цветными пилюлями `StormBadgePills`, счётчиками `(N)` во всех 5 вкладках, фильтрами по статусу/региону, сортировкой, копируемым `ID` и некликабельной кнопкой «Установлена»; жестко запрещено кросс-обновление оригинала на русификатор (`STORM TEAM -> STORM TEAM`, оригинал -> только оригинал).
- **Плашка обновления, долгое нажатие по игре и системные уведомления Android:** верхняя центральная плашка обновления на карточке/строке ROM и переработанное контекстное меню + окно технической информации (`RomTechnicalInfoDialog`) приведены к эталону `STORM DS`, добавлены системные уведомления Android об обновлениях (`UpdateNotificationHelper` / `channel_app_updates`) и раздел обновлений в Настройках («О программе») по образцу `STORM 3DS` (Проверка, Автопроверка, Стабильный/Бета канал, Авто / STORM GAMES WORLD / GitHub).
- **Единый каталог STORM GAMES WORLD (паритет со STORM DS / STORM 3DS / STORM SATURN):** полные названия вкладок систем (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Переводы`, `Обновления`), выровненная 7-строчная таблица метаданных, локализованные типы переводов и обложки, точно подобранные под регион каждой игры.
- **Точный статус «Установлено» / «Обновление» для каждой версии:** сравнение выполняется строго по установленному на устройстве региону, изданию и номеру версии без ложной отметки всех вариантов игры, включая точное сравнение версий перевода (например, `1.4` -> `1.5`).
- **Чистая замена ROM при обновлении:** старый файл удаляется (без переименования), а новый ROM сохраняется под оригинальным именем файла с сервера с полным сохранением сейвов, состояний, скриншотов, обложек и статистики игры.
- **Главный экран библиотеки в стиле STORM DS:** информационные бейджи включены по умолчанию (регион, платформа, перевод RUS, RA, аппаратные модули, обновления) и добавлен правый индекс быстрого перехода по символам (`#`), цифрам (`0-9`) и буквам (`A-Z`, `А-Я`).
- **Глобальная блокировка ориентации экрана:** добавлена настройка ориентации (`Авто`, `Всегда вертикально`, `Всегда горизонтально`), которая мгновенно применяется ко всему приложению Android и ко всем играм.

## English
- **Unified System Bar Insets & Bottom-Center Circular Back Button Across All Windows:** standardized top status-bar and cutout clearance (`stormTopSystemBarPadding`) and bottom-center circular Back navigation (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) across all screens, all 11 Settings pages, Layout Editor, Pause Menu (portrait and landscape), and every dialog.
- **STORM DS-Identical STORM GAMES WORLD with Regional Covers & Strict Track Isolation:** added responsive master-detail split/collapsible panel with region-matched box art, `StormBadgePills`, live `(N)` counts on all 5 tabs, status and region filters, sorting, copyable `ID`, and non-clickable Installed badge; strictly isolated update tracks so unmodified originals only update to originals and `STORM TEAM` translations only update within `STORM TEAM`.
- **ROM Update Badge, Long-Tap Game Info & Android OS Update Notifications:** aligned top-center ROM update badge, reworked long-tap context menu + Technical Info dialog (`RomTechnicalInfoDialog`) to match `STORM DS`, added native Android OS update notifications (`UpdateNotificationHelper` / `channel_app_updates`), and unified the Settings -> About Updates section with `STORM 3DS` (Check Now, Auto-Check, Stable/Beta channel, Auto / STORM GAMES WORLD / GitHub).
- **Unified STORM GAMES WORLD Catalog (STORM DS / STORM 3DS / STORM SATURN Parity):** full system-named tabs (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Translations`, `Updates`), aligned 7-row metadata table, localized translation types, and region-matched game covers.
- **Accurate Per-Version Installed / Update Status:** matches only the exact region, edition, and version installed on the device instead of marking all game variants, including exact translation version comparison (e.g. `1.4` -> `1.5`).
- **Clean ROM Update Replacement:** deletes the old file (never renames it) and saves the new ROM under its original server filename without renaming, preserving saves, save states, screenshots, covers, and play stats.
- **STORM DS-Style Main Library Screen:** informational badges are enabled by default (region, platform, RUS translation, RA, hardware, updates), paired with a right-side quick-jump index for symbols (`#`), digits (`0-9`), and letters (`A-Z`, `А-Я`).
- **Global Screen Orientation Lock:** added a global orientation setting (`Auto`, `Always vertical`, `Always horizontal`) applied immediately across the entire Android app and all games.

## Deutsch
- **Einheitliche Systemleisten-Abstande & runde Zuruck-Taste unten mittig in allen Fenstern:** standardisierter Abstand zu Statusleiste und Kamera-Cutout (`stormTopSystemBarPadding`) sowie runde Zuruck-Taste unten mittig (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) auf allen Bildschirmen, allen 11 Einstellungsseiten, im Layout-Editor, Pause-Menu (Hoch-/Querformat) und in allen Dialogen.
- **STORM GAMES WORLD im exakten STORM DS-Look mit Regionscovern & strikter Update-Trennung:** Master-Detail-Ansicht mit regionalen Covern, `StormBadgePills`, Live-Zahlern `(N)` auf allen 5 Tabs, Status-/Regionsfiltern, Sortierung, kopierbarer `ID` und nicht klickbarem Installiert-Button; Originale aktualisieren nur auf Originale und `STORM TEAM`-Ubersetzungen nur auf `STORM TEAM`.
- **ROM-Update-Badge, Langdruck-Spielinfo & Android-Systembenachrichtigungen:** oberes mittiges ROM-Update-Badge, uberarbeitetes Kontextmenu + Technisches Info-Fenster im `STORM DS`-Stil, native Android-Update-Benachrichtigungen (`UpdateNotificationHelper` / `channel_app_updates`) sowie der Update-Bereich unter Einstellungen -> Uber (`STORM 3DS`-Paritat: Prufen, Auto-Prufung, Stabil/Beta, Auto / STORM GAMES WORLD / GitHub).
- **Einheitlicher STORM GAMES WORLD-Katalog (Paritat zu STORM DS / STORM 3DS / STORM SATURN):** vollstandige System-Tabnamen (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Übersetzungen`, `Updates`), exakt ausgerichtete 7-zeilige Metadaten, lokalisierte Übersetzungstypen und zur Region passende Spielcover.
- **Präziser Installations- und Update-Status pro Version:** prüft exakt die auf dem Gerät installierte Region, Edition und Version statt pauschal alle Spielvarianten zu markieren, inklusive exaktem Vergleich von Übersetzungsversionen (z. B. `1.4` -> `1.5`).
- **Sauberer ROM-Austausch bei Updates:** löscht die alte Datei (ohne Umbenennung) und speichert das neue ROM unter seinem originalen Server-Dateinamen, wobei Spielstände, Save States, Screenshots, Cover und Spielstatistiken vollständig erhalten bleiben.
- **Hauptbibliothek im STORM DS-Stil:** Informations-Badges sind standardmäßig aktiviert (Region, Plattform, RUS-Übersetzung, RA, Hardware, Updates) und werden durch einen rechtsseitigen Schnellzugriffsindex für Symbole (`#`), Ziffern (`0-9`) und Buchstaben (`A-Z`, `А-Я`) ergänzt.
- **Globale Bildschirmausrichtungssperre:** neue Ausrichtungseinstellung (`Automatisch`, `Immer vertikal`, `Immer horizontal`), die sofort für die gesamte Android-App und alle Spiele übernommen wird.

## Español
- **Márgenes uniformes de barra del sistema y botón circular Atrás inferior centrado en todas las ventanas:** espacio superior unificado respecto a la barra de estado y recorte de cámara (`stormTopSystemBarPadding`) y botón circular Atrás inferior (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) en todas las pantallas, las 11 páginas de Ajustes, Editor de diseño, Menú de pausa (vertical y horizontal) y todos los diálogos.
- **STORM GAMES WORLD idéntico a STORM DS con carátulas regionales y aislamiento estricto de versiones:** panel maestro-detalle con carátulas por región, `StormBadgePills`, contadores `(N)` en las 5 pestañas, filtros de estado y región, ordenación, `ID` copiable y botón Instalado no pulsable; los originales solo se actualizan a originales y las traducciones `STORM TEAM` solo dentro de `STORM TEAM`.
- **Etiqueta de actualización ROM, ficha técnica tras toque largo y notificaciones del sistema Android:** insignia superior centrada de actualización ROM, menú contextual y ventana técnica (`RomTechnicalInfoDialog`) al estilo `STORM DS`, notificaciones nativas Android (`UpdateNotificationHelper` / `channel_app_updates`) y sección de actualizaciones unificada con `STORM 3DS` en Ajustes -> Acerca de (Comprobar, Automática, Estable/Beta, Auto / STORM GAMES WORLD / GitHub).
- **Catálogo unificado STORM GAMES WORLD (paridad con STORM DS / STORM 3DS / STORM SATURN):** pestañas con nombres completos de sistema (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Traducciones`, `Actualizaciones`), tabla alineada de 7 filas de metadatos, tipos de traducción localizados y carátulas acordes a cada región.
- **Estado preciso de Instalado / Actualización por versión:** compara exactamente la región, edición y versión instaladas en el dispositivo sin marcar todas las variantes del juego, incluyendo comparación exacta de versiones de traducción (por ejemplo, `1.4` -> `1.5`).
- **Reemplazo limpio de ROM al actualizar:** elimina el archivo anterior (sin renombrarlo) y guarda la nueva ROM con su nombre original del servidor sin cambios, conservando partidas guardadas, estados, capturas, carátulas y estadísticas de juego.
- **Biblioteca principal al estilo STORM DS:** las insignias informativas vienen activadas por defecto (región, plataforma, traducción RUS, RA, hardware, actualizaciones) junto con un índice lateral derecho de salto rápido para símbolos (`#`), dígitos (`0-9`) y letras (`A-Z`, `А-Я`).
- **Bloqueo global de orientación de pantalla:** nueva opción de orientación (`Automático`, `Siempre vertical`, `Siempre horizontal`) aplicada de inmediato a toda la aplicación Android y a todos los juegos.

## Français
- **Marges uniformes des barres système et bouton Retour circulaire centré en bas dans toutes les fenêtres :** espacement supérieur unifié pour la barre d'état et l'encoche (`stormTopSystemBarPadding`) et bouton circulaire Retour en bas au centre (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) sur tous les écrans, les 11 pages Paramètres, l'Éditeur de disposition, le Menu pause (portrait et paysage) et tous les dialogues.
- **STORM GAMES WORLD identique à STORM DS avec jaquettes régionales et isolation stricte des mises à jour :** vue maître-détail avec jaquettes par région, `StormBadgePills`, compteurs `(N)` sur les 5 onglets, filtres de statut et de région, tri, `ID` copiable et bouton Installé non cliquable ; les ROM originales ne se mettent à jour que vers des originales et les traductions `STORM TEAM` uniquement au sein de `STORM TEAM`.
- **Pastille de mise à jour ROM, infos jeu par appui long et notifications système Android :** pastille centrée en haut sur les cartes/lignes ROM, menu contextuel et fiche technique (`RomTechnicalInfoDialog`) alignés sur `STORM DS`, notifications natives Android (`UpdateNotificationHelper` / `channel_app_updates`) et section Mises à jour unifiée avec `STORM 3DS` dans Paramètres -> À propos (Vérifier, Auto, Canal Stable/Bêta, Auto / STORM GAMES WORLD / GitHub).
- **Catalogue unifié STORM GAMES WORLD (parité avec STORM DS / STORM 3DS / STORM SATURN) :** onglets complets par système (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Traductions`, `Mises à jour`), métadonnées alignées sur 7 lignes, types de traduction localisés et jaquettes adaptées à chaque région.
- **Statut Installé / Mise à jour précis par version :** vérifie uniquement la région, l'édition et la version exactes installées sur l'appareil au lieu de marquer toutes les variantes du jeu, avec comparaison exacte des versions de traduction (par ex. `1.4` -> `1.5`).
- **Remplacement propre des ROM lors des mises à jour :** supprime l'ancien fichier (sans jamais le renommer) et enregistre la nouvelle ROM sous son nom d'origine du serveur, tout en préservant sauvegardes, états, captures d'écran, jaquettes et statistiques de jeu.
- **Écran principal de bibliothèque façon STORM DS :** les badges informatifs sont activés par défaut (région, plateforme, traduction RUS, RA, matériel, mises à jour) avec un index latéral droit d'accès rapide pour les symboles (`#`), les chiffres (`0-9`) et les lettres (`A-Z`, `А-Я`).
- **Verrouillage global de l'orientation d'écran :** nouveau réglage d'orientation (`Automatique`, `Toujours vertical`, `Toujours horizontal`) appliqué immédiatement à toute l'application Android et à tous les jeux.

## Bahasa Indonesia
- **Inset Bar Sistem Terpadu & Tombol Kembali Bulat di Tengah Bawah di Semua Jendela:** jarak aman seragam dari bilah status dan cutout kamera (`stormTopSystemBarPadding`) serta tombol kembali bulat tengah bawah (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) di semua layar, 11 halaman Pengaturan, Editor Tata Letak, Menu Jeda (potret & lanskap), dan semua dialog.
- **STORM GAMES WORLD Persis STORM DS dengan Sampul Wilayah & Isolasi Update Ketat:** tampilan master-detail dengan sampul sesuai wilayah, `StormBadgePills`, penghitung `(N)` pada semua 5 tab, filter status & wilayah, penyortiran, salin `ID`, dan status Terpasang non-klik; ROM asli hanya memperbarui ke ROM asli dan terjemahan `STORM TEAM` hanya ke `STORM TEAM`.
- **Lencana Update ROM, Info Game Tekan Lama & Notifikasi Sistem Android:** lencana update ROM di tengah atas kartu/baris, menu konteks tekan lama & dialog info teknis (`RomTechnicalInfoDialog`) setara `STORM DS`, notifikasi pembaruan OS Android (`UpdateNotificationHelper` / `channel_app_updates`), dan bagian Pembaruan di Pengaturan -> Tentang setara `STORM 3DS` (Periksa, Otomatis, Kanal Stabil/Beta, Auto / STORM GAMES WORLD / GitHub).
- **Katalog Terpadu STORM GAMES WORLD (setara dengan STORM DS / STORM 3DS / STORM SATURN):** tab dengan nama sistem lengkap (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Terjemahan`, `Pembaruan`), tabel metadata 7 baris yang sejajar rapi, jenis terjemahan yang dilokalkan, serta sampul game yang sesuai dengan wilayahnya.
- **Status Terpasang / Pembaruan Akurat per Versi:** hanya mencocokkan wilayah, edisi, dan versi persis yang terpasang di perangkat alih-alih menandai semua varian game, termasuk perbandingan versi terjemahan yang akurat (misalnya `1.4` -> `1.5`).
- **Penggantian ROM yang Bersih saat Pembaruan:** menghapus file lama (tidak pernah mengganti namanya) dan menyimpan ROM baru menggunakan nama file asli dari server tanpa perubahan, sambil mempertahankan save, save state, tangkapan layar, sampul, dan statistik bermain.
- **Layar Utama Pustaka Bergaya STORM DS:** lencana informasi aktif secara bawaan (wilayah, platform, terjemahan RUS, RA, perangkat keras, pembaruan) dan dilengkapi indeks lompat cepat di sisi kanan untuk simbol (`#`), angka (`0-9`), dan huruf (`A-Z`, `А-Я`).
- **Kunci Orientasi Layar Global:** pengaturan orientasi (`Otomatis`, `Selalu vertikal`, `Selalu horizontal`) yang langsung diterapkan ke seluruh aplikasi Android dan semua game.

## Italiano
- **Margini uniformi dalla barra di sistema e pulsante Indietro circolare centrato in basso in tutte le finestre:** spaziatura superiore unificata per barra di stato e notch (`stormTopSystemBarPadding`) e pulsante circolare Indietro centrato in basso (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) su tutte le schermate, tutte le 11 pagine Impostazioni, Editor layout, Menu pausa (verticale e orizzontale) e tutti i dialoghi.
- **STORM GAMES WORLD identico a STORM DS con copertine regionali e isolamento rigoroso degli aggiornamenti:** vista master-dettaglio con copertine per regione, `StormBadgePills`, contatori `(N)` su tutte le 5 schede, filtri stato/regione, ordinamento, `ID` copiabile e stato Installato non cliccabile; gli originali si aggiornano solo verso originali e le traduzioni `STORM TEAM` solo verso `STORM TEAM`.
- **Badge aggiornamento ROM, info gioco alla pressione prolungata e notifiche OS Android:** badge aggiornamento al centro in alto su card e righe ROM, menu contestuale e scheda tecnica (`RomTechnicalInfoDialog`) allineati a `STORM DS`, notifiche di sistema Android (`UpdateNotificationHelper` / `channel_app_updates`) e sezione Aggiornamenti unificata con `STORM 3DS` in Impostazioni -> Informazioni (Controlla, Auto, Canale Stabile/Beta, Auto / STORM GAMES WORLD / GitHub).
- **Catalogo unificato STORM GAMES WORLD (parità con STORM DS / STORM 3DS / STORM SATURN):** schede con nomi completi dei sistemi (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Traduzioni`, `Aggiornamenti`), tabella metadati allineata su 7 righe, tipi di traduzione localizzati e copertine abbinate alla regione.
- **Stato Installato / Aggiornamento accurato per singola versione:** verifica esclusivamente la regione, l'edizione e la versione esatte installate sul dispositivo anziché contrassegnare tutte le varianti del gioco, incluso il confronto esatto delle versioni di traduzione (es. `1.4` -> `1.5`).
- **Sostituzione pulita della ROM in aggiornamento:** elimina il vecchio file (senza rinominarlo) e salva la nuova ROM con il nome file originale del server, preservando salvataggi, stati di salvataggio, screenshot, copertine e statistiche di gioco.
- **Schermata principale della libreria in stile STORM DS:** badge informativi attivi per impostazione predefinita (regione, piattaforma, traduzione RUS, RA, hardware, aggiornamenti) e indice rapido laterale destro per simboli (`#`), cifre (`0-9`) e lettere (`A-Z`, `А-Я`).
- **Blocco globale dell'orientamento dello schermo:** impostazione di orientamento (`Automatico`, `Sempre verticale`, `Sempre orizzontale`) applicata immediatamente a tutta l'app Android e a tutti i giochi.

## 日本語
- **全ウィンドウでのシステムバー余白統一と下部中央の丸型戻るボタン:** すべての画面、設定の11ページ、レイアウトエディタ、ポーズメニュー（縦向き・横向き）、各種ダイアログに、上部ステータスバー/ノッチ回避余白（`stormTopSystemBarPadding`）と下部中央の丸型戻るボタン（`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`）を統一適用しました。
- **地域別カバー対応 STORM DS 完全準拠の STORM GAMES WORLD と厳密な更新分離:** リージョン別ボックスアート付きマスター・ディテール表示、`StormBadgePills`、全5タブの件数 `(N)`、ステータス・リージョンフィルター、並び替え、`ID` コピー、非クリック「インストール済み」表示を実装。オリジナル ROM はオリジナルのみ、`STORM TEAM` 翻訳は `STORM TEAM` 内のみで更新する厳格なトラック分離を追加しました。
- **ROM 更新バッジ、長押しゲーム技術情報、Android OS 更新通知:** カード/行上中央の更新バッジ、長押しメニューと技術情報ダイアログ（`RomTechnicalInfoDialog`）を `STORM DS` と統一し、Android 標準アップデート通知（`UpdateNotificationHelper` / `channel_app_updates`）および設定「このアプリについて」内の `STORM 3DS` 準拠アップデート欄（今すぐ確認、自動確認、安定版/ベータ版、自動 / STORM GAMES WORLD / GitHub）を追加しました。
- **統合版 STORM GAMES WORLD カタログ（STORM DS / STORM 3DS / STORM SATURN と完全同等）:** 正式なシステム名のタブ（`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `翻訳`, `アップデート`）、整列された7行のメタデータ表、ローカライズ済み翻訳種別、各リージョンに一致するゲームカバーに対応しました。
- **バージョンごとの正確な「インストール済み / アップデート」判定:** すべてのバリエーションを一括マークするのではなく、端末にインストールされているリージョン・エディション・バージョンのみに一致させ、翻訳バージョン比較（例: `1.4` -> `1.5`）も厳密に行います。
- **アップデート時のクリーンな ROM 置き換え:** 古いファイルを（リネームせず）削除し、新しい ROM をサーバー上の元のファイル名のまま保存します。セーブデータ、ステートセーブ、スクリーンショット、カバー、プレイ統計はすべて保持されます。
- **STORM DS スタイルのメインライブラリ画面:** 情報バッジ（リージョン、プラットフォーム、RUS翻訳、RA、ハードウェア、アップデート）をデフォルトで有効化し、右端に記号（`#`）、数字（`0-9`）、文字（`A-Z`, `А-Я`）のクイックジャンプ索引を追加しました。
- **グローバル画面向き固定設定:** Android アプリ全体およびすべてのゲームに即時適用される画面向き設定（`自動`, `常に縦向き`, `常に横向き`）を追加しました。

## Português
- **Margens uniformes das barras do sistema e botão circular Voltar centralizado embaixo em todas as janelas:** espaçamento superior unificado da barra de status e recorte da câmera (`stormTopSystemBarPadding`) e botão circular Voltar inferior centralizado (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) em todas as telas, todas as 11 páginas de Configurações, Editor de layout, Menu de pausa (retrato e paisagem) e todos os diálogos.
- **STORM GAMES WORLD idêntico ao STORM DS com capas regionais e isolamento estrito de atualizações:** painel mestre-detalhe com capas por região, `StormBadgePills`, contadores `(N)` nas 5 abas, filtros de status/região, ordenação, `ID` copiável e botão Instalado não clicável; originais atualizam apenas para originais e traduções `STORM TEAM` apenas dentro da `STORM TEAM`.
- **Emblema de atualização ROM, info técnica por toque longo e notificações do sistema Android:** emblema superior centralizado de atualização nos cartões/linhas ROM, menu de contexto e janela técnica (`RomTechnicalInfoDialog`) no padrão `STORM DS`, notificações nativas Android (`UpdateNotificationHelper` / `channel_app_updates`) e seção Atualizações alinhada ao `STORM 3DS` em Configurações -> Sobre (Verificar, Automático, Canal Estável/Beta, Auto / STORM GAMES WORLD / GitHub).
- **Catálogo unificado STORM GAMES WORLD (paridade com STORM DS / STORM 3DS / STORM SATURN):** abas com nomes completos dos sistemas (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `Traduções`, `Atualizações`), tabela alinhada de 7 linhas de metadados, tipos de tradução localizados e capas correspondentes à região de cada jogo.
- **Status preciso de Instalado / Atualização por versão:** corresponde apenas à região, edição e versão exatas instaladas no dispositivo em vez de marcar todas as variantes do jogo, incluindo comparação exata de versões de tradução (ex.: `1.4` -> `1.5`).
- **Substituição limpa de ROM na atualização:** exclui o arquivo antigo (sem renomear) e salva a nova ROM com o nome original do servidor sem alterações, preservando saves, save states, capturas de tela, capas e estatísticas de jogo.
- **Tela principal da biblioteca no estilo STORM DS:** emblemas informativos ativados por padrão (região, plataforma, tradução RUS, RA, hardware, atualizações) e índice lateral direito de salto rápido para símbolos (`#`), dígitos (`0-9`) e letras (`A-Z`, `А-Я`).
- **Bloqueio global de orientação da tela:** nova configuração de orientação (`Automático`, `Sempre vertical`, `Sempre horizontal`) aplicada imediatamente em todo o aplicativo Android e em todos os jogos.

## 简体中文
- **全窗口统一系统状态栏边距与底部居中圆形返回按钮:** 为所有界面、全部 11 个设置页面、布局编辑器、暂停菜单（竖屏与横屏）及全部弹窗统一添加顶部状态栏/挖孔安全边距（`stormTopSystemBarPadding`）与底部居中圆形返回按钮（`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`）。
- **与 STORM DS 一致的 STORM GAMES WORLD 界面、分地区封面与严格更新分支隔离:** 实现支持分地区封面的双栏主从视图/可折叠详情卡、`StormBadgePills` 徽章、全部 5 个标签页 `(N)` 计数、状态与地区筛选、排序、可复制 `ID` 以及不可点击“已安装”状态；严格禁止跨分支更新（原版仅升级原版，`STORM TEAM` 汉化仅升级 `STORM TEAM` 汉化）。
- **ROM 更新角标、长按游戏技术信息与 Android 系统通知:** ROM 卡片/列表项顶部居中更新角标、长按上下文菜单与技术详情弹窗（`RomTechnicalInfoDialog`）全面对齐 `STORM DS`，新增 Android 原生更新通知（`UpdateNotificationHelper` / `channel_app_updates`），并将“设置 -> 关于”更新栏统一为 `STORM 3DS` 风格（立即检查、自动检查、稳定/测试通道、自动 / STORM GAMES WORLD / GitHub）。
- **统一版 STORM GAMES WORLD 目录（与 STORM DS / STORM 3DS / STORM SATURN 完全对齐）：** 采用完整系统名称标签页（`Game Boy`、`Game Boy Color`、`Game Boy Advance`、`汉化`、`更新`）、整齐对齐的 7 行元数据表、本地化翻译类型以及严格匹配游戏区域的封面。
- **精确到具体版本的“已安装 / 更新”状态：** 仅精确匹配设备上已安装的区域、版本和发行版，不再误标同一游戏的其他变体，并支持准确的翻译版本比较（例如 `1.4` -> `1.5`）。
- **更新时纯净替换 ROM：** 直接删除旧文件（绝不重命名），并以服务器原始文件名保存新 ROM，完整保留存档、即时存档、截图、封面及游玩统计数据。
- **STORM DS 风格主游戏库界面：** 默认开启信息徽章（区域、平台、RUS 汉化、RA、硬件外设、更新），并在右侧新增支持符号（`#`）、数字（`0-9`）和字母（`A-Z`、`А-Я`）的快速跳转索引栏。
- **全局屏幕方向锁定设置：** 新增屏幕方向选项（`自动`、`始终竖屏`、`始终横屏`），可立即应用到整个 Android 应用及所有游戏中。

## 한국어
- **모든 창 상단 시스템 바 여백 통일 및 하단 중앙 원형 뒤로가기 버튼 적용:** 모든 화면, 11개 설정 페이지 전체, 레이아웃 편집기, 일시정지 메뉴(세로/가로) 및 모든 대화상자에 상단 상태바·컷아웃 안전 여백(`stormTopSystemBarPadding`)과 하단 중앙 원형 뒤로가기 버튼(`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`)을 일괄 적용했습니다.
- **지역별 표지 지원 STORM DS 동일 규격 STORM GAMES WORLD 및 엄격한 업데이트 트랙 분리:** 지역별 표지가 포함된 마스터-디테일 분할/접이식 상세 카드, `StormBadgePills`, 5개 전체 탭 `(N)` 카운트, 상태·지역 필터, 정렬, 복사 가능한 `ID`, 비클릭 설치됨 버튼을 구현했으며 원본 ROM은 원본으로만, `STORM TEAM` 번역은 `STORM TEAM` 내에서만 업데이트되도록 엄격히 분리했습니다.
- **ROM 업데이트 배지, 길게 누르기 게임 기술 정보 및 Android OS 업데이트 알림:** 상단 중앙 ROM 업데이트 배지 및 `STORM DS` 규격 컨텍스트 메뉴·기술 정보 창(`RomTechnicalInfoDialog`) 적용, Android 시스템 업데이트 알림(`UpdateNotificationHelper` / `channel_app_updates`) 추가, 설정 -> 정보의 업데이트 섹션을 `STORM 3DS` 규격(지금 확인, 자동 확인, 안정/베타 채널, 자동 / STORM GAMES WORLD / GitHub)으로 통합했습니다.
- **통합 STORM GAMES WORLD 카탈로그(STORM DS / STORM 3DS / STORM SATURN과 100% 동일 규격):** 전체 시스템 이름 탭(`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `번역`, `업데이트`), 정돈된 7행 메타데이터 표, 현지화된 번역 유형, 각 지역에 일치하는 게임 표지를 제공합니다.
- **버전별 정확한 설치됨 / 업데이트 상태 판별:** 게임의 모든 변형을 표시하지 않고 기기에 설치된 정확한 지역, 에디션 및 버전만 일치시키며 번역 버전 비교(예: `1.4` -> `1.5`)도 정확히 처리합니다.
- **업데이트 시 깔끔한 ROM 교체:** 기존 파일을(이름 변경 없이) 삭제하고 새 ROM을 서버 원본 파일명 그대로 저장하며, 세이브, 상태 저장, 스크린샷, 표지 및 플레이 통계를 온전히 유지합니다.
- **STORM DS 스타일 메인 라이브러리 화면:** 정보 배지(지역, 플랫폼, RUS 번역, RA, 하드웨어, 업데이트)를 기본으로 활성화하고, 오른쪽에 기호(`#`), 숫자(`0-9`), 문자(`A-Z`, `А-Я`) 빠른 이동 색인을 추가했습니다.
- **전역 화면 방향 고정 설정:** 전체 Android 앱과 모든 게임에 즉시 적용되는 화면 방향 설정(`자동`, `항상 세로`, `항상 가로`)을 추가했습니다.

## हिन्दी
- **सभी विंडो में एकसमान सिस्टम बार इनसेट और नीचे बीच में गोल बैक बटन:** सभी स्क्रीन, सभी 11 सेटिंग्स पेज, लेआउट एडिटर, पॉज़ मेनू (पोर्ट्रेट व लैंडस्केप) और सभी डायलॉग में शीर्ष स्टेटस-बार/कटआउट स्पेसिंग (`stormTopSystemBarPadding`) और नीचे बीच में गोल बैक बटन (`UnifiedBackButton` / `StormBottomBackBar` / `StormModalDialog`) जोड़ा गया।
- **क्षेत्रीय कवर के साथ STORM DS-समान STORM GAMES WORLD और सख्त अपडेट ट्रैक अलगाव:** क्षेत्रीय कवर सहित मास्टर-डिटेल व्यू, `StormBadgePills`, सभी 5 टैब पर लाइव `(N)` गिनती, स्थिति व क्षेत्र फ़िल्टर, सॉर्टिंग, कॉपी योग्य `ID` और गैर-क्लिक करने योग्य इंस्टॉल स्थिति जोड़ी गई; मूल ROM केवल मूल संस्करण में और `STORM TEAM` अनुवाद केवल `STORM TEAM` में अपडेट होगा।
- **ROM अपडेट बैज, लॉन्ग-टैप गेम तकनीकी जानकारी और Android OS अपडेट सूचनाएं:** कार्ड/पंक्ति के शीर्ष-केंद्र में अपडेट बैज, `STORM DS` जैसा संदर्भ मेनू व तकनीकी जानकारी डायलॉग (`RomTechnicalInfoDialog`), मूल Android अपडेट सूचनाएं (`UpdateNotificationHelper` / `channel_app_updates`) और सेटिंग्स -> परिचय में `STORM 3DS` जैसा अपडेट अनुभाग (अभी जांचें, स्वतः जांच, स्थिर/बीटा चैनल, ऑटो / STORM GAMES WORLD / GitHub) जोड़ा गया।
- **एकीकृत STORM GAMES WORLD कैटलॉग (STORM DS / STORM 3DS / STORM SATURN के समतुल्य):** पूर्ण सिस्टम नाम वाले टैब (`Game Boy`, `Game Boy Color`, `Game Boy Advance`, `अनुवाद`, `अपडेट`), संरेखित 7-पंक्ति मेटाडेटा तालिका, स्थानीयकृत अनुवाद प्रकार और क्षेत्र-मेल खाने वाले गेम कवर जोड़े गए।
- **प्रति-संस्करण सटीक इंस्टॉल / अपडेट स्थिति:** गेम के सभी वेरिएंट चिह्नित करने के बजाय डिवाइस पर इंस्टॉल किए गए सटीक क्षेत्र, संस्करण और एडिशन का मिलान करता है, जिसमें अनुवाद संस्करण की सटीक तुलना (जैसे `1.4` -> `1.5`) शामिल है।
- **अपडेट पर स्वच्छ ROM प्रतिस्थापन:** पुरानी फ़ाइल को (बिना नाम बदले) हटाता है और नए ROM को सर्वर के मूल फ़ाइल नाम से सहेजता है, जिससे सेव, सेव स्टेट, स्क्रीनशॉट, कवर और प्ले आँकड़े पूरी तरह सुरक्षित रहते हैं।
- **STORM DS-शैली मुख्य लाइब्रेरी स्क्रीन:** सूचना बैज डिफ़ॉल्ट रूप से सक्षम किए गए हैं (क्षेत्र, प्लेटफ़ॉर्म, RUS अनुवाद, RA, हार्डवेयर, अपडेट) और चिह्नों (`#`), अंकों (`0-9`) तथा अक्षरों (`A-Z`, `А-Я`) के लिए दाईं ओर त्वरित-जंप सूचकांक जोड़ा गया है।
- **ग्लोबल स्क्रीन ओरिएंटेशन लॉक सेटिंग:** `ऑटो`, `हमेशा वर्टिकल`, `हमेशा हॉरिज़ॉन्टल` विकल्प जोड़े गए हैं, जो पूरे Android ऐप और सभी गेम्स पर तुरंत लागू होते हैं।

---

# STORM GBCA 1.9.2

## Русский
- **Исправление шага кадрового буфера GB / GBC (mGBA):** исправлен шаг строки кадрового буфера `160x144` (`256 -> 160`), вызывавший горизонтальные полосы и артефакты изображения в играх Game Boy и Game Boy Color на Android и Windows.
- **Чистая портретная и альбомная раскладка без наложений (`layoutVersion = 5`):** устранено наложение верхних быстрых кнопок на 3D-рамку консоли (GB / GBC / GBA) в портретном режиме, удалена центральная верхняя кнопка Меню над экраном в альбомном режиме (перенесена на левое боковое поле) и добавлена автоматическая миграция сохраненных раскладок (`layoutVersion = 5`).
- **Обновленный виртуальный D-Pad:** переработана геометрия виртуальной крестовины D-Pad с единой монолитной формой креста и плавными физическими 3D-анимациями нажатия и наклона, полностью согласованными с остальными элементами управления.
- **Обновление STORM GAMES WORLD на Android и Windows:** каталог приведен к единому эталону STORM DS (вкладки `GB`, `GBC`, `GBA`, `Переводы`, `Обновления`, иконка и счетчик в заголовке, баннер обновлений, бейджи на карточках ROM), добавлена полная таблица выровненных метаданных (`Название игры`, `Регион`, `Версия`, `Кодовое имя`, `Title ID`, `Переводчик`, `Версия перевода`) и полные сведения `/translations` команды STORM TEAM (тип, прогресс, примечания и список исправлений).
- **Движок загрузки без HTTP 404 (с VPN и без VPN):** добавлена многоступенчатая цепочка резервных URL (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), умный DNS-резерв (`87.255.6.63`) с сохранением TLS SNI, принудительный `HTTP/1.1` и докачка через `Range`, а также удалено нерабочее резервное зеркало.
- **Взаимоблокировки видео, AMD FSR и производительности (Windows):** добавлен живой статус-баннер FSR/Frame Gen/шейдеров `.slangp`, быстрое переключение профиля оптимизации, сброс `.slangp` и явная блокировка несовместимых параметров FSR 3 / генерации кадров и слайдеров в настройках и меню паузы.

## English
- **mGBA GB / GBC Framebuffer Stride Fix:** fixed the `160x144` framebuffer row stride (`256 -> 160`) that caused horizontal striping artifacts in Game Boy and Game Boy Color games on Android and Windows.
- **Clean Portrait & Landscape Control Layout (`layoutVersion = 5`):** fixed default portrait top quick-button overlap over the 3D console bezel (GB / GBC / GBA), removed the center-top landscape Menu button above the screen (cleanly moved to the left side margin), and added automatic `layoutVersion = 5` layout migration.
- **Monolithic 3D Virtual D-Pad:** reworked the virtual D-Pad with unified monolithic cross geometry and smooth physical 3D rocker press and tilt animations matching all other controls.
- **STORM GAMES WORLD Overhaul (Android & Windows):** rebuilt STORM GAMES WORLD to match STORM DS (`GB`, `GBC`, `GBA`, `Translations`, `Updates` tabs, header icon and badge, update banner, per-ROM badges), featuring full aligned metadata (Game Title, Region, Version, Code Name, Title ID, Translator, Translation Version) and complete STORM TEAM `/translations` details.
- **Zero-404 Download & Smart DNS Failover Engine:** eliminated HTTP 404 download and update errors with and without VPN via a multi-URL fallback chain (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), Smart DNS failover (`87.255.6.63`), HTTP/1.1 with `Range` resume, and removal of the dead fallback mirror.
- **Video, AMD FSR & Performance Mutual Interlocks (Windows):** added a live FSR/Frame Gen/`.slangp` shader status banner, 1-click profile/shader reset actions, and explicit control-level locking for incompatible FSR 3, Frame Generation, and FSR tuning controls in Settings and Pause menu.

## Deutsch
- **Behebung des mGBA GB / GBC Framebuffer-Strides:** der Zeilenabstand für `160x144` (`256 -> 160`) wurde korrigiert, um horizontale Streifenbildung in Game-Boy- und Game-Boy-Color-Spielen auf Android und Windows zu beseitigen.
- **Sauberes Hoch- und Querformat-Layout (`layoutVersion = 5`):** Überlappung der oberen Schnellschaltflächen über dem 3D-Konsolenrahmen (GB / GBC / GBA) im Hochformat behoben, die mittlere obere Menü-Schaltfläche im Querformat entfernt (sauber an den linken Seitenrand verlegt) und automatische `layoutVersion = 5`-Migration ergänzt.
- **Monolithisches virtuelles 3D-Steuerkreuz:** virtuelles D-Pad mit einheitlicher Kreuzgeometrie und flüssigen physischen 3D-Kipp- und Druckanimationen passend zu allen anderen Tasten neu gestaltet.
- **Neugestaltung von STORM GAMES WORLD (Android & Windows):** an den STORM DS Standard angeglichen (Tabs `GB`, `GBC`, `GBA`, `Übersetzungen`, `Updates`, Header-Symbol und Zähler, Update-Banner, ROM-Badges) inklusive vollständig ausgerichteter Metadaten (Spieltitel, Region, Version, Codename, Title ID, Übersetzer, Übersetzungsversion) und allen STORM TEAM `/translations`-Details.
- **Zero-404-Download- und Smart-DNS-Failover-Engine:** HTTP-404-Fehler mit und ohne VPN behoben durch mehrstufige Fallback-URLs (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), Smart-DNS-Failover (`87.255.6.63`), HTTP/1.1 mit `Range`-Fortsetzung und Entfernung des ausgefallenen Spiegels.
- **Gegenseitige Sperren für Video, AMD FSR & Leistung (Windows):** Live-Statusbanner für FSR/Frame Gen/`.slangp`-Shader, Ein-Klick-Umschaltung bzw. Shader-Reset sowie klare Deaktivierung inkompatibler FSR-3-, Frame-Generation- und FSR-Regler in den Einstellungen und im Pausenmenü hinzugefügt.

## Français
- **Correction du stride framebuffer GB / GBC (mGBA) :** correction du pas de ligne `160x144` (`256 -> 160`) qui provoquait des rayures horizontales dans les jeux Game Boy et Game Boy Color sur Android et Windows.
- **Disposition portrait et paysage épurée (`layoutVersion = 5`) :** correction du chevauchement des boutons rapides supérieurs sur le cadre 3D (GB / GBC / GBA) en portrait, suppression du bouton Menu centré en haut en paysage (déplacé proprement sur la marge latérale gauche) et migration automatique `layoutVersion = 5`.
- **Croix directionnelle virtuelle 3D monolithique :** refonte du D-Pad virtuel avec une géométrie en croix unifiée et des animations physiques 3D fluides de pression et d'inclinaison alignées sur les autres commandes.
- **Refonte de STORM GAMES WORLD (Android & Windows) :** alignement sur STORM DS (onglets `GB`, `GBC`, `GBA`, `Traductions`, `Mises à jour`, icône et badge d'en-tête, bannière de mise à jour, badges ROM), avec toutes les métadonnées alignées (Titre, Région, Version, Nom de code, Title ID, Traducteur, Version de traduction) et les détails complets STORM TEAM `/translations`.
- **Moteur de téléchargement sans erreur 404 avec basculement DNS :** résolution des erreurs HTTP 404 avec ou sans VPN via une chaîne d'URL de secours (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), basculement Smart DNS (`87.255.6.63`), HTTP/1.1 avec reprise `Range` et suppression du miroir inactif.
- **Verrouillages mutuels Vidéo, AMD FSR et Performances (Windows) :** ajout d'une bannière d'état en direct FSR/Frame Gen/shaders `.slangp`, d'actions de réinitialisation en un clic et du verrouillage explicite des options FSR 3, génération d'images et réglages FSR incompatibles dans les paramètres et le menu pause.

## Español
- **Corrección de stride del framebuffer GB / GBC (mGBA):** corregido el salto de línea `160x144` (`256 -> 160`) que causaba franjas horizontales en juegos de Game Boy y Game Boy Color en Android y Windows.
- **Diseño vertical y horizontal limpio (`layoutVersion = 5`):** corregida la superposición de los botones rápidos superiores sobre el bisel 3D (GB / GBC / GBA) en vertical, eliminado el botón superior central de Menú en horizontal (movido limpiamente al margen izquierdo) y añadida migración automática `layoutVersion = 5`.
- **Cruceta virtual 3D monolítica:** rediseño del D-Pad virtual con geometría de cruz unificada y animaciones físicas 3D suaves de pulsación e inclinación a juego con el resto de controles.
- **Renovación de STORM GAMES WORLD (Android y Windows):** alineado con STORM DS (pestañas `GB`, `GBC`, `GBA`, `Traducciones`, `Actualizaciones`, icono y distintivo en cabecera, banner de actualizaciones, etiquetas por ROM), con tabla completa de metadatos alineados (Nombre del juego, Región, Versión, Nombre en clave, Title ID, Traductor, Versión de traducción) y detalles completos de STORM TEAM `/translations`.
- **Motor de descargas sin HTTP 404 y Smart DNS:** eliminados los errores HTTP 404 con y sin VPN mediante cadena multi-URL (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), conmutación Smart DNS (`87.255.6.63`), HTTP/1.1 con reanudación `Range` y eliminación del espejo caído.
- **Bloqueos mutuos de Vídeo, AMD FSR y Rendimiento (Windows):** añadido banner de estado en vivo de FSR/Frame Gen/shaders `.slangp`, botones de cambio o reinicio en un clic y bloqueo explícito de controles incompatibles de FSR 3, generación de fotogramas y ajustes FSR en Ajustes y menú de pausa.

## Italiano
- **Correzione dello stride framebuffer GB / GBC (mGBA):** corretto lo stride di riga `160x144` (`256 -> 160`) che causava bande orizzontali nei giochi Game Boy e Game Boy Color su Android e Windows.
- **Layout verticale e orizzontale pulito (`layoutVersion = 5`):** risolta la sovrapposizione dei pulsanti rapidi superiori sulla cornice 3D (GB / GBC / GBA) in verticale, rimosso il pulsante Menu centrale sopra lo schermo in orizzontale (spostato nel margine laterale sinistro) e aggiunta la migrazione automatica `layoutVersion = 5`.
- **D-Pad virtuale 3D monolitico:** riprogettato il D-Pad virtuale con geometria a croce unificata e animazioni fisiche 3D fluide di pressione e inclinazione coerenti con tutti gli altri controlli.
- **Rinnovamento di STORM GAMES WORLD (Android e Windows):** allineato a STORM DS (schede `GB`, `GBC`, `GBA`, `Traduzioni`, `Aggiornamenti`, icona e badge nell'intestazione, banner aggiornamenti, badge per ROM), con metadati completi allineati (Titolo, Regione, Versione, Nome in codice, Title ID, Traduttore, Versione traduzione) e dettagli completi STORM TEAM `/translations`.
- **Motore di download Zero-404 e Smart DNS failover:** risolti gli errori HTTP 404 con e senza VPN tramite catena multi-URL (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), failover Smart DNS (`87.255.6.63`), HTTP/1.1 con ripresa `Range` e rimozione del mirror inattivo.
- **Blocchi reciproci Video, AMD FSR e Prestazioni (Windows):** aggiunto banner di stato live per FSR/Frame Gen/shader `.slangp`, pulsanti rapidi di cambio profilo/reset shader e blocco esplicito dei controlli incompatibili per FSR 3, generazione fotogrammi e parametri FSR nelle Impostazioni e nel menu di pausa.

## Português
- **Correção do stride de framebuffer GB / GBC (mGBA):** corrigido o passo de linha `160x144` (`256 -> 160`) que causava listras horizontais em jogos de Game Boy e Game Boy Color no Android e Windows.
- **Layout retrato e paisagem limpo (`layoutVersion = 5`):** corrigida a sobreposição dos botões rápidos superiores sobre a moldura 3D (GB / GBC / GBA) em retrato, removido o botão Menu superior central em paisagem (movido para a margem lateral esquerda) e adicionada migração automática `layoutVersion = 5`.
- **D-Pad virtual 3D monolítico:** D-Pad virtual reformulado com geometria de cruz unificada e animações físicas 3D suaves de pressão e inclinação consistentes com todos os demais controles.
- **Reformulação do STORM GAMES WORLD (Android e Windows):** alinhado ao STORM DS (abas `GB`, `GBC`, `GBA`, `Traduções`, `Atualizações`, ícone e emblema no cabeçalho, banner de atualizações, emblemas por ROM), com tabela completa de metadados alinhados (Nome do jogo, Região, Versão, Codinome, Title ID, Tradutor, Versão da tradução) e detalhes completos de `/translations` da STORM TEAM.
- **Motor de download Zero-404 com Smart DNS:** corrigidos os erros HTTP 404 com e sem VPN via cadeia de fallback multi-URL (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), failover Smart DNS (`87.255.6.63`), HTTP/1.1 com retomada `Range` e remoção do espelho inativo.
- **Bloqueios mútuos de Vídeo, AMD FSR e Desempenho (Windows):** adicionado banner de status ao vivo para FSR/Frame Gen/shaders `.slangp`, botões rápidos de troca/redefinição e bloqueio explícito de controles incompatíveis de FSR 3, geração de quadros e ajustes FSR nas Configurações e no menu de pausa.

## 日本語
- **mGBA GB / GBC フレームバッファのストライド修正:** Android と Windows の Game Boy / Game Boy Color で横縞ノイズの原因となっていた `160x144` フレームバッファの行ストライド (`256 -> 160`) を修正しました。
- **縦画面と横画面のクリーンなレイアウト (`layoutVersion = 5`):** 縦画面で上部のクイックボタンが 3D 本体ベゼル (GB / GBC / GBA) に重なる問題を修正し、横画面の画面上中央のメニューボタンを削除して左サイド余白へ移動、さらに `layoutVersion = 5` による自動レイアウト移行を実装しました。
- **一体型 3D 仮想十字キー (D-Pad):** 継ぎ目のない一体型の十字ジオメトリと、他のボタンと統一された滑らかな物理 3D ロッカー押し込み・傾きアニメーションで仮想 D-Pad を再構築しました。
- **STORM GAMES WORLD の全面刷新 (Android & Windows):** STORM DS に合わせた UI (`GB`, `GBC`, `GBA`, `翻訳`, `更新` タブ、ヘッダーアイコンとバッジ、更新バナー、ROM カードバッジ) と、整列された全メタデータ (ゲームタイトル、リージョン、バージョン、コードネーム、Title ID、翻訳者、翻訳バージョン) および STORM TEAM `/translations` 詳細表示を実装しました。
- **Zero-404 ダウンロードと Smart DNS フェイルオーバー:** 複数 URL フォールバックチェーン (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`)、Smart DNS (`87.255.6.63`)、HTTP/1.1 + `Range` レジューム対応、および停止ミラーの削除により、VPN の有無を問わず HTTP 404 エラーを解消しました。
- **ビデオ / AMD FSR / パフォーマンスの相互ロック (Windows):** FSR・フレーム生成・`.slangp` シェーダーのライブステータスバナー、ワンクリック切替/リセットボタン、設定およびポーズメニューでの非互換な FSR 3・フレーム生成・FSR 調整項目の明確なロックを追加しました。

## 简体中文
- **修复 mGBA GB / GBC 帧缓冲步幅:** 修复了 `160x144` 帧缓冲行步幅 (`256 -> 160`) 导致的 Android 与 Windows 端 Game Boy 和 Game Boy Color 游戏横纹花屏问题。
- **清爽的竖屏与横屏布局 (`layoutVersion = 5`):** 修复竖屏顶部快捷按键遮挡 3D 机身边框 (GB / GBC / GBA) 的问题，移除横屏画面正上方居中的菜单按钮 (已整洁移至左侧边距)，并支持 `layoutVersion = 5` 自动布局迁移。
- **一体化 3D 虚拟十字键 (D-Pad):** 重构虚拟十字键为统一整体十字几何造型，并匹配其余按键的物理 3D 按压与倾斜摇杆动画。
- **全面升级 STORM GAMES WORLD (Android 与 Windows):** 对齐 STORM DS 标准 (`GB`、`GBC`、`GBA`、`汉化`、`更新` 标签页，顶栏图标与角标，更新横幅，ROM 卡片角标)，提供完整对齐的元数据表 (游戏名称、地区、版本、代号、Title ID、汉化组、汉化版本) 及 STORM TEAM `/translations` 完整发布详情。
- **零 404 下载与智能 DNS 容灾引擎:** 通过多 URL 回退链 (`/uploads/translations/releases/...`、`/dl/{releaseId}`、`/dl/game/{id}`、`/api/games/{id}/download`)、智能 DNS 容灾 (`87.255.6.63`)、HTTP/1.1 + `Range` 断点续传并移除失效镜像，彻底解决开启或关闭 VPN 时的 HTTP 404 下载与更新失败。
- **视频、AMD FSR 与性能互斥锁定 (Windows):** 在设置和暂停菜单中新增 FSR/帧生成/`.slangp` 着色器实时状态横幅、一键切换配置与重置着色器按钮，并对不兼容的 FSR 3、帧生成及 FSR 调节项提供明确禁用锁定与原因提示。

## 한국어
- **mGBA GB / GBC 프레임버퍼 스트라이드 수정:** Android 및 Windows에서 Game Boy / Game Boy Color 게임 화면에 가로 줄무늬를 유발하던 `160x144` 프레임버퍼 행 스트라이드(`256 -> 160`)를 수정했습니다.
- **깔끔한 세로/가로 레이아웃 (`layoutVersion = 5`):** 세로 모드에서 상단 빠른 버튼이 3D 콘솔 베젤(GB / GBC / GBA)과 겹치던 문제를 수정하고, 가로 모드 화면 상단 중앙의 메뉴 버튼을 제거해 왼쪽 여백으로 깔끔하게 이동했으며 `layoutVersion = 5` 자동 마이그레이션을 추가했습니다.
- **일체형 3D 가상 D-Pad:** 끊김 없는 단일 십자형 지오메트리와 다른 컨트롤과 통일된 부드러운 물리 3D 로커 누름/기울기 애니메이션으로 가상 D-Pad를 재설계했습니다.
- **STORM GAMES WORLD 전면 개편 (Android & Windows):** STORM DS 기준에 맞춰 `GB`, `GBC`, `GBA`, `번역`, `업데이트` 탭, 헤더 아이콘 및 배지, 업데이트 배너, ROM별 배지를 통합하고 정렬된 전체 메타데이터(게임 제목, 지역, 버전, 코드명, Title ID, 번역팀, 번역 버전)와 STORM TEAM `/translations` 상세 정보를 제공합니다.
- **Zero-404 다운로드 및 Smart DNS 페일오버 엔진:** 다중 URL 폴백 체인(`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), Smart DNS 페일오버(`87.255.6.63`), HTTP/1.1 및 `Range` 이어받기, 비활성 미러 제거를 통해 VPN 사용 여부와 무관하게 HTTP 404 오류를 해결했습니다.
- **비디오, AMD FSR 및 성능 상호 잠금 (Windows):** 설정 및 일시 정지 메뉴에 FSR/프레임 생성/`.slangp` 셰이더 실시간 상태 배너, 원클릭 전환/초기화 버튼, 호환되지 않는 FSR 3·프레임 생성·FSR 세부 옵션의 명확한 잠금 표시를 추가했습니다.

## हिन्दी
- **mGBA GB / GBC फ्रेमबफ़र स्ट्राइड सुधार:** Android और Windows पर Game Boy तथा Game Boy Color गेम्स में क्षैतिज धारियां पैदा करने वाले `160x144` फ्रेमबफ़र पंक्ति स्ट्राइड (`256 -> 160`) को ठीक किया गया।
- **साफ़ पोर्ट्रेट और लैंडस्केप लेआउट (`layoutVersion = 5`):** पोर्ट्रेट मोड में 3D कंसोल बेज़ल (GB / GBC / GBA) के ऊपर शीर्ष त्वरित बटनों का ओवरलैप ठीक किया गया, लैंडस्केप स्क्रीन के ऊपर बीच वाला मेनू बटन हटाकर बाएं किनारे पर व्यवस्थित किया गया और स्वचालित `layoutVersion = 5` माइग्रेशन जोड़ा गया।
- **एकीकृत 3D वर्चुअल D-Pad:** अन्य सभी नियंत्रणों के अनुरूप एकल मोनोलिथिक क्रॉस ज्यामिति और सहज भौतिक 3D रॉकर प्रेस/झुकाव एनीमेशन के साथ वर्चुअल D-Pad को पुनः डिज़ाइन किया गया।
- **STORM GAMES WORLD का पुनर्निर्माण (Android और Windows):** STORM DS के अनुरूप (`GB`, `GBC`, `GBA`, `अनुवाद`, `अपडेट` टैब, हेडर आइकन और बैज, अपडेट बैनर, प्रति-ROM बैज), पूर्ण संरेखित मेटाडेटा (गेम का नाम, क्षेत्र, संस्करण, कोड नाम, Title ID, अनुवादक, अनुवाद संस्करण) और STORM TEAM `/translations` के पूर्ण विवरण जोड़े गए।
- **Zero-404 डाउनलोड और स्मार्ट DNS फ़ेलओवर इंजन:** मल्टी-URL फ़ॉलबैक श्रृंखला (`/uploads/translations/releases/...`, `/dl/{releaseId}`, `/dl/game/{id}`, `/api/games/{id}/download`), स्मार्ट DNS फ़ेलओवर (`87.255.6.63`), `Range` रिज़्यूम के साथ HTTP/1.1 और बंद मिरर को हटाकर VPN के साथ और बिना VPN दोनों स्थितियों में HTTP 404 त्रुटियां समाप्त की गईं।
- **वीडियो, AMD FSR और प्रदर्शन पारस्परिक लॉक (Windows):** सेटिंग्स और पॉज़ मेनू में लाइव FSR/फ़्रेम जनरेशन/`.slangp` शेडर स्थिति बैनर, 1-क्लिक प्रोफ़ाइल/शेडर रीसेट बटन और असंगत FSR 3, फ़्रेम जनरेशन व FSR नियंत्रणों के लिए स्पष्ट लॉक जोड़े गए।
