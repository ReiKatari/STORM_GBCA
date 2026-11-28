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
