# Multi-License Architecture & Core Separation - STORM GBCA

**Version:** 2.13.17
**Original Wrapper & UI License:** MPL-2.0 (Mozilla Public License Version 2.0)
**Bundled Emulation Cores:** GPL-3.0 (PokeMini), MPL-2.0 (mGBA), MIT / Expat (SameBoy)

---

## 1. License Separation Notice

STORM GBCA is structured with explicit separation between original STORM TEAM application/wrapper code and third-party emulation cores:

1. **Original STORM TEAM Code (`app/`, `core/src/`, `core/include/`, `windows/`)**:
   - Android Jetpack Compose UI, Kotlin runtime bridges, native C++ JNI/audio/shader wrapper layers, and the Rust/WebView2 Windows desktop client are original works licensed under **MPL-2.0** (see [LICENSE](LICENSE)).
2. **Third-Party Emulation Cores (`core/third_party/`)**:
   - Upstream emulation cores remain governed by their respective upstream licenses listed below.
3. **Combined Binary Distributions**:
   - Original STORM GBCA wrapper, Kotlin/Compose UI, and Rust desktop host source files are licensed under MPL-2.0. Combined binary distributions linking PokeMini (GPL-3.0) honor GPL-3.0 terms as a whole, while MPL-2.0 and MIT source modules retain their respective permissive/weak-copyleft licenses.

---

## 2. Emulation Cores in This Repository

| Core / Engine | Upstream License | Source Directory | Upstream Repository |
| --- | --- | --- | --- |
| PokeMini (`libretro-pokemini`) | **GPL-3.0** | `core/third_party/pokemini` | https://github.com/libretro/PokeMini |
| mGBA | **MPL-2.0** | `core/third_party/mgba` | https://github.com/mgba-emu/mgba |
| SameBoy | **Expat / MIT** | `core/third_party/sameboy` | https://github.com/LIJI32/SameBoy |

---

## 3. Additional Components & Assets

- Hardware bezel packs and RetroArch shader presets are documented in [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
- Complete source code for all copyleft and third-party cores is shipped intact under `core/third_party/`.
- STORM GBCA is 100% free software with zero advertisements, zero subscriptions, and zero telemetry.
