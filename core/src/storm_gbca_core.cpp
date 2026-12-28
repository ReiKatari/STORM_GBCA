#include "storm_gbca_core.h"
#include "storm_internal.hpp"
#include "storm_multiplayer.hpp"
#include "storm_sameboy_bridge.h"
#include "storm_pokemini_bridge.h"

extern "C" {
#include <mgba/core/core.h>
#include <mgba/core/config.h>
#include <mgba/core/cheats.h>
#include <mgba/core/interface.h>
#include <mgba/core/log.h>
#include <mgba/core/serialize.h>
#include <mgba/gb/interface.h>
#include <mgba/gba/interface.h>
#include <mgba/internal/gb/gb.h>
#include <mgba/internal/gb/memory.h>
#include <mgba/internal/gba/gba.h>
#include <mgba/internal/gba/audio.h>
#include <mgba/internal/gba/memory.h>
#include <mgba-util/audio-buffer.h>
#include <mgba-util/vfs.h>
#include <mgba-util/hash.h>
#include <mgba-util/md5.h>
#include <mgba-util/crc32.h>
#include "rc_hash.h"
}

#include <algorithm>
#include <atomic>
#include <chrono>
#include <cctype>
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <ctime>
#include <mutex>
#include <string>
#include <vector>

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#endif

namespace {

static FILE* storm_fopen_utf8(const char* path, const char* mode) {
    if (!path || !path[0] || !mode) return nullptr;
#ifdef _WIN32
    int wlen = MultiByteToWideChar(CP_UTF8, 0, path, -1, nullptr, 0);
    int mlen = MultiByteToWideChar(CP_UTF8, 0, mode, -1, nullptr, 0);
    if (wlen > 0 && mlen > 0) {
        std::wstring wpath(static_cast<size_t>(wlen), L'\0');
        std::wstring wmode(static_cast<size_t>(mlen), L'\0');
        MultiByteToWideChar(CP_UTF8, 0, path, -1, &wpath[0], wlen);
        MultiByteToWideChar(CP_UTF8, 0, mode, -1, &wmode[0], mlen);
        FILE* f = _wfopen(wpath.c_str(), wmode.c_str());
        if (f) return f;
    }
#endif
    return std::fopen(path, mode);
}

static std::string to_lower_ext(const char* path) {
    if (!path) return {};
    std::string s(path);
    auto dot = s.rfind('.');
    if (dot == std::string::npos) return {};
    std::string ext = s.substr(dot);
    for (char& c : ext) c = static_cast<char>(std::tolower(static_cast<unsigned char>(c)));
    return ext;
}

static bool read_file_bytes(const char* path, std::vector<uint8_t>& out) {
    if (!path || !path[0]) return false;
    FILE* f = storm_fopen_utf8(path, "rb");
    if (!f) return false;
    std::fseek(f, 0, SEEK_END);
    long sz = std::ftell(f);
    if (sz <= 0) {
        std::fclose(f);
        return false;
    }
    std::fseek(f, 0, SEEK_SET);
    out.resize(static_cast<size_t>(sz));
    size_t got = std::fread(out.data(), 1, out.size(), f);
    std::fclose(f);
    out.resize(got);
    return got > 0;
}

static bool write_file_bytes(const char* path, const void* data, size_t size) {
    if (!path || !path[0] || !data) return false;
    FILE* f = storm_fopen_utf8(path, "wb");
    if (!f) return false;
    size_t wrote = std::fwrite(data, 1, size, f);
    std::fclose(f);
    return wrote == size;
}

static bool load_rom_from_path_or_archive(const char* path, std::vector<uint8_t>& out, std::string& out_name) {
    std::string ext = to_lower_ext(path);
    if (ext == ".zip" || ext == ".7z") {
#if defined(ENABLE_VFS) && defined(ENABLE_DIRECTORIES)
        auto try_open_archive = [&](const char* archive_path) -> bool {
            struct VDir* dir = VDirOpenArchive(archive_path);
            if (!dir) return false;
            bool ok = false;
            for (struct VDirEntry* ent = dir->listNext(dir); ent; ent = dir->listNext(dir)) {
                const char* ename = ent->name(ent);
                std::string eext = to_lower_ext(ename);
                if (eext == ".gba" || eext == ".gb" || eext == ".gbc" || eext == ".sgb" ||
                    eext == ".min" || eext == ".pocket" || eext == ".bin") {
                    struct VFile* vf = dir->openFile(dir, ename, O_RDONLY);
                    if (vf) {
                        ssize_t sz = vf->size(vf);
                        if (sz > 0) {
                            out.resize(static_cast<size_t>(sz));
                            ssize_t rd = vf->read(vf, out.data(), out.size());
                            vf->close(vf);
                            if (rd > 0) {
                                out.resize(static_cast<size_t>(rd));
                                out_name = ename;
                                ok = true;
                                break;
                            }
                        } else {
                            vf->close(vf);
                        }
                    }
                }
            }
            dir->close(dir);
            return ok;
        };

        if (try_open_archive(path)) return true;

#ifdef _WIN32
        // Fallback for Unicode/Cyrillic archive paths on Windows via temporary ASCII path
        std::vector<uint8_t> raw_arch;
        if (read_file_bytes(path, raw_arch)) {
            char tmp_dir[MAX_PATH] = {};
            if (GetTempPathA(MAX_PATH, tmp_dir) > 0) {
                static std::atomic<uint32_t> tmp_seq{0};
                uint32_t seq = tmp_seq.fetch_add(1, std::memory_order_relaxed);
                std::string tmp_path = std::string(tmp_dir) + "storm_gbca_arch_" +
                    std::to_string(GetCurrentProcessId()) + "_" + std::to_string(seq) + ext;
                FILE* tf = std::fopen(tmp_path.c_str(), "wb");
                if (tf) {
                    size_t wr = std::fwrite(raw_arch.data(), 1, raw_arch.size(), tf);
                    std::fclose(tf);
                    bool ok = (wr == raw_arch.size()) && try_open_archive(tmp_path.c_str());
                    std::remove(tmp_path.c_str());
                    if (ok) return true;
                }
            }
        }
#endif
#endif
        return false;
    }
    if (read_file_bytes(path, out)) {
        out_name = path;
        return true;
    }
    return false;
}

static const uint8_t kAnaloguePocketLogo[48] = {
    0x01, 0x10, 0xCE, 0xEF, 0x00, 0x00, 0x44, 0xAA, 0x00, 0x74, 0x00, 0x18, 0x11, 0x95, 0x00, 0x34,
    0x00, 0x1A, 0x00, 0xD5, 0x00, 0x22, 0x00, 0x69, 0x6F, 0xF6, 0xF7, 0x73, 0x09, 0x90, 0xE1, 0x10,
    0x44, 0x40, 0x9A, 0x90, 0xD5, 0xD0, 0x44, 0x30, 0xA9, 0x21, 0x5D, 0x48, 0x22, 0xE0, 0xF8, 0x60
};

static const uint8_t kNintendoLogoHeader[48] = {
    0xCE, 0xED, 0x66, 0x66, 0xCC, 0x0D, 0x00, 0x0B, 0x03, 0x73, 0x00, 0x83, 0x00, 0x0C, 0x00, 0x0D,
    0x00, 0x08, 0x11, 0x1F, 0x88, 0x89, 0x00, 0x0E, 0xDC, 0xCC, 0x6E, 0xE6, 0xDD, 0xDD, 0xD9, 0x99,
    0xBB, 0xBB, 0x67, 0x63, 0x6E, 0x0E, 0xEC, 0xCC, 0xDD, 0xDC, 0x99, 0x9F, 0xBB, 0xB9, 0x33, 0x3E
};

static bool is_analogue_pocket_header(const uint8_t* data, size_t size) {
    return size >= 0x150 && std::memcmp(data + 0x0104, kAnaloguePocketLogo, sizeof(kAnaloguePocketLogo)) == 0;
}

static bool is_pokemon_mini_header(const uint8_t* data, size_t size) {
    return size > 0x21B8 && data[0x2100] == 'M' && data[0x2101] == 'N';
}

static int detect_platform_from_buffer(const uint8_t* data, size_t size, const char* name_hint) {
    std::string ext = to_lower_ext(name_hint);
    if (ext == ".min" || is_pokemon_mini_header(data, size)) return STORM_PLATFORM_POKEMON_MINI;
    if (ext == ".pocket" || is_analogue_pocket_header(data, size)) {
        if (size >= 0x150 && (data[0x143] & 0x80)) return STORM_PLATFORM_GBC;
        return STORM_PLATFORM_GB;
    }
    if (ext == ".gba") return STORM_PLATFORM_GBA;

    // Check GBA header: ARM branch at 0x00 (byte 3 == 0xEA) and fixed 0x96 at 0xB2
    if (size >= 0xC0 && data[0xB2] == 0x96 && data[3] == 0xEA) {
        return STORM_PLATFORM_GBA;
    }

    if (ext == ".gbc") return STORM_PLATFORM_GBC;
    if (ext == ".sgb") return STORM_PLATFORM_SGB;

    // Check GB/GBC header at 0x104..0x14F
    if (size >= 0x150) {
        uint8_t cgb_flag = data[0x143];
        uint8_t sgb_flag = data[0x146];
        if (cgb_flag & 0x80) return STORM_PLATFORM_GBC;
        if (sgb_flag == 0x03 && data[0x14B] == 0x33) return STORM_PLATFORM_SGB;
        return STORM_PLATFORM_GB;
    }

    if (ext == ".gb") return STORM_PLATFORM_GB;
    return STORM_PLATFORM_NONE;
}

static void fill_rom_info_from_buffer(const uint8_t* data, size_t size, const char* name_hint,
                                        const char* core_name, StormGbcaRomInfo* out) {
    std::memset(out, 0, sizeof(*out));
    if (!data || size == 0) return;

    int plat = detect_platform_from_buffer(data, size, name_hint);
    out->platform = plat;
    out->rom_size = static_cast<uint32_t>(size);
    out->crc32 = storm::calc_crc32(data, size);

    // Compute MD5 via rcheevos or mGBA hash
    uint8_t md5_raw[16] = {};
    md5Buffer(data, size, md5_raw);
    for (int i = 0; i < 16; ++i) {
        snprintf(out->md5 + i * 2, 3, "%02x", md5_raw[i]);
    }
    out->md5[32] = '\0';

    if (core_name) {
        snprintf(out->active_core, sizeof(out->active_core), "%s", core_name);
    }

    if (plat == STORM_PLATFORM_GBA && size >= 0xC0) {
        size_t tlen = 12;
        for (size_t i = 0; i < tlen; ++i) {
            char c = static_cast<char>(data[0xA0 + i]);
            out->title[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
        }
        out->title[12] = '\0';
        for (size_t i = 0; i < 4; ++i) {
            char c = static_cast<char>(data[0xAC + i]);
            out->game_code[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
        }
        out->game_code[4] = '\0';
        out->maker[0] = static_cast<char>(data[0xB0]);
        out->maker[1] = static_cast<char>(data[0xB1]);
        out->maker[2] = '\0';

        char rc = out->game_code[3];
        if (rc == 'J') snprintf(out->region, sizeof(out->region), "JPN");
        else if (rc == 'E') snprintf(out->region, sizeof(out->region), "USA");
        else if (rc == 'P' || rc == 'D' || rc == 'F' || rc == 'I' || rc == 'S') snprintf(out->region, sizeof(out->region), "EUR");
        else snprintf(out->region, sizeof(out->region), "WW");

        // Detect special hardware from known GBA game codes
        if (std::strncmp(out->game_code, "U3I", 3) == 0 ||
            std::strncmp(out->game_code, "U32", 3) == 0 ||
            std::strncmp(out->game_code, "U33", 3) == 0) {
            out->hw_flags |= STORM_HW_SOLAR | STORM_HW_RTC;
        }
        if (std::strncmp(out->game_code, "RZW", 3) == 0) {
            out->hw_flags |= STORM_HW_GYRO | STORM_HW_RUMBLE;
        }
        if (std::strncmp(out->game_code, "KYG", 3) == 0) {
            out->hw_flags |= STORM_HW_TILT;
        }
        if (std::strncmp(out->game_code, "BPE", 3) == 0 ||
            std::strncmp(out->game_code, "BPR", 3) == 0 ||
            std::strncmp(out->game_code, "BPG", 3) == 0 ||
            std::strncmp(out->game_code, "AXV", 3) == 0 ||
            std::strncmp(out->game_code, "AXP", 3) == 0) {
            out->hw_flags |= STORM_HW_RTC;
        }
        if (std::strncmp(out->game_code, "V49", 3) == 0) {
            out->hw_flags |= STORM_HW_RUMBLE;
        }
    } else if (plat == STORM_PLATFORM_POKEMON_MINI && size >= 0x21B8) {
        for (size_t i = 0; i < 12; ++i) {
            char c = static_cast<char>(data[0x21AC + i]);
            out->title[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
        }
        out->title[12] = '\0';
        for (size_t i = 0; i < 4; ++i) {
            char c = static_cast<char>(data[0x21A8 + i]);
            out->game_code[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
        }
        out->game_code[4] = '\0';
        char rc = out->game_code[3];
        if (rc == 'J') snprintf(out->region, sizeof(out->region), "JPN");
        else if (rc == 'E') snprintf(out->region, sizeof(out->region), "USA");
        else if (rc == 'P') snprintf(out->region, sizeof(out->region), "EUR");
        else snprintf(out->region, sizeof(out->region), "WW");
        out->hw_flags |= STORM_HW_RTC | STORM_HW_RUMBLE | STORM_HW_SHOCK;
    } else if (size >= 0x150) {
        size_t tlen = (data[0x143] & 0x80) ? 11 : 15;
        for (size_t i = 0; i < tlen; ++i) {
            char c = static_cast<char>(data[0x134 + i]);
            out->title[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
        }
        out->title[tlen] = '\0';
        if (data[0x143] & 0x80) {
            out->hw_flags |= STORM_HW_CGB;
            for (size_t i = 0; i < 4; ++i) {
                char c = static_cast<char>(data[0x13F + i]);
                out->game_code[i] = (c >= 0x20 && c < 0x7F) ? c : '\0';
            }
        }
        if (data[0x146] == 0x03 && data[0x14B] == 0x33) {
            out->hw_flags |= STORM_HW_SGB;
        }
        if (to_lower_ext(name_hint) == ".pocket" || is_analogue_pocket_header(data, size)) {
            out->hw_flags |= STORM_HW_ANALOGUE_POCKET;
        }
        uint8_t cart_type = data[0x147];
        if (cart_type == 0x0F || cart_type == 0x10) out->hw_flags |= STORM_HW_RTC;
        if (cart_type == 0x1C || cart_type == 0x1D || cart_type == 0x1E) out->hw_flags |= STORM_HW_RUMBLE;
        if (cart_type == 0x22) out->hw_flags |= STORM_HW_TILT | STORM_HW_RUMBLE;
        snprintf(out->region, sizeof(out->region), data[0x14A] == 0x00 ? "JPN" : "WW");
    }
}

static uint32_t map_storm_keys_to_mgba(uint32_t mask) {
    // mGBA keys match GBA KEYINPUT bits: A=0, B=1, Select=2, Start=3, Right=4, Left=5, Up=6, Down=7, R=8, L=9
    return mask & 0x3FFu;
}

struct StormRotationPeriph {
    struct mRotationSource d;
    float tilt_x = 0.0f;
    float tilt_y = 0.0f;
    float gyro_z = 0.0f;
};

static void rot_sample(struct mRotationSource* s) { (void)s; }
static int32_t rot_read_tilt_x(struct mRotationSource* s) {
    auto* p = reinterpret_cast<StormRotationPeriph*>(s);
    return static_cast<int32_t>(p->tilt_x * 469762048.0f); // scaled to mGBA fixed point range
}
static int32_t rot_read_tilt_y(struct mRotationSource* s) {
    auto* p = reinterpret_cast<StormRotationPeriph*>(s);
    return static_cast<int32_t>(p->tilt_y * 469762048.0f);
}
static int32_t rot_read_gyro_z(struct mRotationSource* s) {
    auto* p = reinterpret_cast<StormRotationPeriph*>(s);
    return static_cast<int32_t>(p->gyro_z * 536870912.0f);
}

struct StormLuminancePeriph {
    struct GBALuminanceSource d;
    int lux_level = 5;
};

static void lum_sample(struct GBALuminanceSource* s) { (void)s; }
static uint8_t lum_read(struct GBALuminanceSource* s) {
    auto* p = reinterpret_cast<StormLuminancePeriph*>(s);
    int idx = std::clamp(p->lux_level, 0, 10);
    if (idx == 0) return 0xFF; // complete darkness in GBA solar sensor = max charge time
    return static_cast<uint8_t>(GBA_LUX_LEVELS[std::min(idx - 1, 9)]);
}

struct StormRumblePeriph {
    struct mRumbleIntegrator d;
    float current_level = 0.0f;
};

static void rumble_cb(struct mRumbleIntegrator* r, float val) {
    auto* p = reinterpret_cast<StormRumblePeriph*>(r);
    p->current_level = val;
}

struct StormRtcPeriph {
    struct mRTCSource d;
    bool use_host = true;
    int64_t fixed_epoch = 0;
};

static void rtc_sample(struct mRTCSource* s) { (void)s; }
static time_t rtc_unix_time(struct mRTCSource* s) {
    auto* p = reinterpret_cast<StormRtcPeriph*>(s);
    if (p->use_host) return std::time(nullptr);
    return static_cast<time_t>(p->fixed_epoch);
}

struct CheatEntry {
    std::string name;
    std::string raw_code;
    int enabled = 1;
    std::vector<storm::NormalizedCheatLine> lines;
};

} // namespace

struct StormGbcaContext {
    mutable std::recursive_mutex core_mu;

    StormGbcaConfig cfg{};
    StormGbcaAudioConfig cached_audio_cfg{};
    StormGbcaRomInfo rom_info{};

    std::vector<uint8_t> rom_data;
    std::string rom_virtual_name;

    bool rom_loaded = false;
    bool using_sameboy = false;
    bool using_pokemini = false;

    // Unified GB/GBC/GBA backend
    struct mCore* mgba = nullptr;
    std::vector<mColor> mgba_fb;
    mutable std::vector<uint32_t> mgba_packed_fb;
    int mgba_w = 240;
    int mgba_h = 160;
    int mgba_stride = 240;
    float mgba_fps = 59.7275f;
    bool mgba_sram_dirty = false;
    std::vector<uint8_t> mgba_last_sram;

    // .pocket hardware sub-pipeline (.pocket bit-reversed regs)
    StormSameboyHandle* sb = nullptr;

    // Nintendo Pokemon Mini hardware sub-pipeline (.min)
    StormPokeminiHandle* pm = nullptr;

    // Peripherals
    StormRotationPeriph rot_periph{};
    StormLuminancePeriph lum_periph{};
    StormRumblePeriph rumble_periph{};
    StormRtcPeriph rtc_periph{};

    // Input & execution
    std::atomic<uint32_t> key_mask{0};
    std::atomic<uint32_t> key_mask_p2{0};
    std::atomic<float> fast_forward{1.0f};
    float rewind_speed_acc = 0.0f;

    // Audio / Video / Rewind / Cheats / Upscaling / RAM Search (1.1.0)
    storm::VideoPostProcessor video_pp;
    storm::AudioDsp audio_dsp;
    storm::RewindRingBuffer rewind;
    storm::MemSearchSession mem_search;
    std::vector<CheatEntry> cheats;
    std::vector<uint8_t> runahead_state;
    std::vector<uint32_t> runahead_fb;
    int runahead_fb_w = 0;
    int runahead_fb_h = 0;
    bool has_runahead_fb = false;
    std::vector<uint8_t> scratch_state;
    std::vector<int16_t> scratch_audio;
    int upscale_scale = 1;
    int upscale_mode = STORM_UPSCALE_NONE;
    std::vector<uint32_t> pp_rgba_buf;
    std::vector<uint32_t> upscaled_rgba_buf;
    int cpu_overclock_pct = 100;
    int frame_skip = 0;
    int frame_skip_counter = 0;
    int optimization_profile = STORM_OPT_BALANCED;
    bool user_rewind_custom = false;
    storm::MultiplayerManager mp;
    storm::StormCompiler compiler;
    uint32_t compiler_perf_sample_ctr = 0;
    bool hardcore_mode = false;
    storm::StormRaState* ra_state = nullptr;
    storm::StormNetplayTransport netplay{};
    uint32_t netplay_frame_ctr = 0;
    uint32_t netplay_last_sent_mask = 0xFFFFFFFFu;
    uint32_t netplay_remote_masks[4] = {0, 0, 0, 0};
    storm::StormTripleBuffer<std::vector<uint32_t>> b2_triple_buf{};
};

namespace {

static void init_peripherals(StormGbcaContext* ctx) {
    ctx->rot_periph.d.sample = rot_sample;
    ctx->rot_periph.d.readTiltX = rot_read_tilt_x;
    ctx->rot_periph.d.readTiltY = rot_read_tilt_y;
    ctx->rot_periph.d.readGyroZ = rot_read_gyro_z;

    ctx->lum_periph.d.sample = lum_sample;
    ctx->lum_periph.d.readLuminance = lum_read;

    mRumbleIntegratorInit(&ctx->rumble_periph.d);
    ctx->rumble_periph.d.setRumble = rumble_cb;
    ctx->rumble_periph.current_level = 0.0f;

    ctx->rtc_periph.d.sample = rtc_sample;
    ctx->rtc_periph.d.unixTime = rtc_unix_time;
    ctx->rtc_periph.d.serialize = nullptr;
    ctx->rtc_periph.d.deserialize = nullptr;
}

static StormGbcaAudioConfig make_audio_cfg(const StormGbcaConfig& c) {
    StormGbcaAudioConfig ac{};
    ac.highpass_mode = c.audio_highpass_mode;
    ac.interp_mode = c.audio_interp_mode;
    for (int i = 0; i < 6; ++i) ac.channel_volumes[i] = c.channel_volumes[i];
    ac.master_volume = c.master_volume;
    ac.dynamic_rate_control = c.dynamic_rate_control;
    ac.drc_max_skew = c.drc_max_skew;
    ac.target_sample_rate = 48000;
    ac.audio_latency_ms = (c.audio_latency_ms > 0) ? c.audio_latency_ms : 48;
    ac.audio_stereo_panorama = std::clamp(c.audio_stereo_panorama, 0, 12);
    return ac;
}

static void sync_mgba_video_buffer(StormGbcaContext* ctx) {
    if (!ctx || !ctx->mgba) return;
    struct mCore* core = ctx->mgba;
    unsigned bw = 0, bh = 0;
    core->baseVideoSize(core, &bw, &bh);
    unsigned cw = bw, ch = bh;
    core->currentVideoSize(core, &cw, &ch);
    if (cw == 0) cw = bw;
    if (ch == 0) ch = bh;
    const unsigned max_w = std::max(bw, cw);
    const unsigned max_h = std::max(bh, ch);
    const size_t needed = static_cast<size_t>(max_w) * static_cast<size_t>(max_h);
    if (ctx->mgba_fb.size() < needed) {
        ctx->mgba_fb.assign(needed, 0);
    }
    ctx->mgba_w = static_cast<int>(cw);
    ctx->mgba_h = static_cast<int>(ch);
    ctx->mgba_stride = static_cast<int>(cw);
    core->setVideoBuffer(core, ctx->mgba_fb.data(), cw);
}

static const uint32_t* get_packed_mgba_frame(const StormGbcaContext* ctx, int* out_w, int* out_h) {
    if (!ctx || !ctx->mgba) return nullptr;
    unsigned w = static_cast<unsigned>(ctx->mgba_w);
    unsigned h = static_cast<unsigned>(ctx->mgba_h);
    ctx->mgba->currentVideoSize(ctx->mgba, &w, &h);
    const int iw = static_cast<int>(w);
    const int ih = static_cast<int>(h);
    if (out_w) *out_w = iw;
    if (out_h) *out_h = ih;
    if (iw <= 0 || ih <= 0) return nullptr;

    const int stride = (ctx->mgba_stride > 0) ? ctx->mgba_stride : iw;
    const size_t required = static_cast<size_t>(ih - 1) * static_cast<size_t>(stride) + static_cast<size_t>(iw);
    if (ctx->mgba_fb.size() < required) {
        return nullptr;
    }
    if (stride == iw) {
        return reinterpret_cast<const uint32_t*>(ctx->mgba_fb.data());
    }
    ctx->mgba_packed_fb.resize(static_cast<size_t>(iw) * static_cast<size_t>(ih));
    const uint32_t* src = reinterpret_cast<const uint32_t*>(ctx->mgba_fb.data());
    for (int y = 0; y < ih; ++y) {
        std::memcpy(ctx->mgba_packed_fb.data() + static_cast<size_t>(y) * static_cast<size_t>(iw),
                    src + static_cast<size_t>(y) * static_cast<size_t>(stride),
                    static_cast<size_t>(iw) * sizeof(uint32_t));
    }
    return ctx->mgba_packed_fb.data();
}

static void apply_mgba_config(StormGbcaContext* ctx) {
    if (!ctx->mgba) return;
    struct mCore* core = ctx->mgba;
    const int plat = ctx->rom_loaded
        ? ctx->rom_info.platform
        : detect_platform_from_buffer(ctx->rom_data.data(), ctx->rom_data.size(), ctx->rom_virtual_name.c_str());
    bool has_platform_bios = false;
    if (plat == STORM_PLATFORM_GBA) has_platform_bios = (ctx->cfg.bios_gba_path[0] != '\0');
    else if (plat == STORM_PLATFORM_GBC) has_platform_bios = (ctx->cfg.bios_gbc_path[0] != '\0');
    else if (plat == STORM_PLATFORM_SGB) has_platform_bios = (ctx->cfg.bios_sgb_path[0] != '\0');
    else if (plat == STORM_PLATFORM_GB)  has_platform_bios = (ctx->cfg.bios_gb_path[0] != '\0');

    core->opts.skipBios = ctx->cfg.skip_bios_intro != 0;
    core->opts.useBios = has_platform_bios;
    core->opts.sampleRate = 48000;
    core->opts.volume = static_cast<int>(std::clamp(ctx->cfg.master_volume, 0.0f, 2.0f) * 256.0f);
    core->opts.mute = false;

    mCoreConfigSetIntValue(&core->config, "sgb.borders", ctx->cfg.sgb_borders ? 1 : 0);
    mCoreConfigSetIntValue(&core->config, "skipBios", ctx->cfg.skip_bios_intro ? 1 : 0);
    mCoreConfigSetIntValue(&core->config, "useBios", has_platform_bios ? 1 : 0);
    mCoreConfigSetValue(&core->config, "idleOptimization", ctx->compiler.idle_opt_policy());

    mCoreConfigSetValue(&core->config, "gba.bios", ctx->cfg.bios_gba_path[0] ? ctx->cfg.bios_gba_path : "");
    mCoreConfigSetValue(&core->config, "gb.bios",  ctx->cfg.bios_gb_path[0]  ? ctx->cfg.bios_gb_path  : "");
    mCoreConfigSetValue(&core->config, "gbc.bios", ctx->cfg.bios_gbc_path[0] ? ctx->cfg.bios_gbc_path : "");
    mCoreConfigSetValue(&core->config, "sgb.bios", ctx->cfg.bios_sgb_path[0] ? ctx->cfg.bios_sgb_path : "");

    if (core->platform(core) == mPLATFORM_GB) {
        uint32_t bg[4], obj0[4], obj1[4];
        storm::get_effective_dmg_palette(ctx->cfg.dmg_palette_index, ctx->cfg.custom_dmg_palette, bg, obj0, obj1);
        for (int i = 0; i < 4; ++i) {
            char key[24];
            snprintf(key, sizeof(key), "gb.pal[%d]", i);
            mCoreConfigSetUIntValue(&core->config, key, bg[i]);
            snprintf(key, sizeof(key), "gb.pal[%d]", i + 4);
            mCoreConfigSetUIntValue(&core->config, key, obj0[i]);
            snprintf(key, sizeof(key), "gb.pal[%d]", i + 8);
            mCoreConfigSetUIntValue(&core->config, key, obj1[i]);
        }
        const char* mname = nullptr;
        switch (ctx->cfg.gb_model) {
            case STORM_GB_MODEL_DMG:  mname = "DMG"; break;
            case STORM_GB_MODEL_MGB:  mname = "MGB"; break;
            case STORM_GB_MODEL_SGB:  mname = "SGB"; break;
            case STORM_GB_MODEL_SGB2: mname = "SGB2"; break;
            case STORM_GB_MODEL_CGB:  mname = "CGB"; break;
            case STORM_GB_MODEL_AGB:  mname = "AGB"; break;
            default: break;
        }
        if (mname) mCoreConfigSetValue(&core->config, "gb.model", mname);
    }

    core->loadConfig(core, &core->config);
    sync_mgba_video_buffer(ctx);

    // Channel enable/disable via mGBA core API (volumes < 0.01 mute channel)
    if (core->enableAudioChannel) {
        for (size_t ch = 0; ch < 6; ++ch) {
            core->enableAudioChannel(core, ch, ctx->cfg.channel_volumes[ch] > 0.01f);
        }
    }
}

static void apply_sameboy_config(StormGbcaContext* ctx) {
    if (!ctx->sb) return;
    storm_sb_set_color_correction(ctx->sb, ctx->cfg.color_correction_mode);
    storm_sb_set_highpass(ctx->sb, ctx->cfg.audio_highpass_mode);
    storm_sb_set_border_mode(ctx->sb, ctx->cfg.sgb_borders);
    for (int ch = 0; ch < 4; ++ch) {
        storm_sb_set_channel_muted(ctx->sb, ch, ctx->cfg.channel_volumes[ch] <= 0.01f ? 1 : 0);
    }
    uint32_t bg[4], obj0[4], obj1[4];
    storm::get_effective_dmg_palette(ctx->cfg.dmg_palette_index, ctx->cfg.custom_dmg_palette, bg, obj0, obj1);
    storm_sb_set_dmg_palette(ctx->sb, bg);
}

static void apply_pokemini_config(StormGbcaContext* ctx) {
    if (!ctx->pm) return;
    storm_pm_set_palette(ctx->pm, ctx->cfg.pokemini_palette_index);
    storm_pm_set_lcd_filter(ctx->pm, ctx->cfg.video_filter);
}

static void rebuild_cheats_on_core(StormGbcaContext* ctx) {
    if (!ctx->rom_loaded) return;
    if (!ctx->using_sameboy && ctx->mgba && ctx->mgba->cheatDevice) {
        struct mCheatDevice* dev = ctx->mgba->cheatDevice(ctx->mgba);
        if (dev) {
            mCheatDeviceClear(dev);
            for (const auto& c : ctx->cheats) {
                if (!c.enabled) continue;
                struct mCheatSet* set = dev->createSet(dev, c.name.c_str());
                if (!set) continue;
                set->enabled = true;
                for (const auto& ln : c.lines) {
                    mCheatAddLine(set, ln.code.c_str(), 0);
                }
                mCheatAddSet(dev, set);
            }
        }
    }
}

static void apply_sameboy_frame_cheats(StormGbcaContext* ctx) {
    if (!ctx->using_sameboy || !ctx->sb) return;
    for (const auto& c : ctx->cheats) {
        if (!c.enabled) continue;
        for (const auto& ln : c.lines) {
            if (ln.is_rom_patch) {
                storm_sb_patch_rom_byte(ctx->sb, ln.addr, static_cast<uint8_t>(ln.val & 0xFFu),
                                        ln.has_cmp ? 1 : 0, ln.cmp);
            } else if (ln.addr <= 0xFFFFu) {
                storm_sb_write_memory_u8(ctx->sb, static_cast<uint16_t>(ln.addr), static_cast<uint8_t>(ln.val & 0xFFu));
            }
        }
    }
}

static void rebind_fastmem(StormGbcaContext* ctx) {
    if (!ctx) return;
    ctx->compiler.fastmem().invalidate();
    if (!ctx->rom_loaded || ctx->using_sameboy || ctx->using_pokemini || !ctx->mgba) {
        return;
    }
    struct mCore* core = ctx->mgba;
    if (core->platform(core) == mPLATFORM_GBA) {
        size_t sz = 0;
        if (void* p = core->getMemoryBlock(core, GBA_REGION_IWRAM, &sz)) ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_0, p, sz);
        if (void* p = core->getMemoryBlock(core, GBA_REGION_EWRAM, &sz)) ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_1, p, sz);
        if (void* p = core->getMemoryBlock(core, GBA_REGION_SRAM, &sz))  ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_2, p, sz);
        if (void* p = core->getMemoryBlock(core, GBA_REGION_VRAM, &sz))  ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_3, p, sz);
        if (void* p = core->getMemoryBlock(core, GBA_REGION_OAM, &sz))   ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_4, p, sz);
    } else {
        size_t sz = 0;
        if (void* p = core->getMemoryBlock(core, GB_REGION_WORKING_RAM_BANK0, &sz)) ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_0, p, sz);
        if (void* p = core->getMemoryBlock(core, GB_REGION_EXTERNAL_RAM, &sz))      ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_1, p, sz);
        if (void* p = core->getMemoryBlock(core, GB_REGION_VRAM, &sz))              ctx->compiler.fastmem().bind(storm::FASTMEM_SLOT_2, p, sz);
    }
}

static void unload_active_cores(StormGbcaContext* ctx) {
    ctx->compiler.fastmem().invalidate();
    ctx->mp.stop(ctx->mgba);
    if (ctx->mgba) {
        ctx->mgba->unloadROM(ctx->mgba);
        mCoreConfigDeinit(&ctx->mgba->config);
        ctx->mgba->deinit(ctx->mgba);
        ctx->mgba = nullptr;
    }
    if (ctx->sb) {
        storm_sb_destroy(ctx->sb);
        ctx->sb = nullptr;
    }
    if (ctx->pm) {
        storm_pm_destroy(ctx->pm);
        ctx->pm = nullptr;
    }
    ctx->rom_loaded = false;
    ctx->using_sameboy = false;
    ctx->using_pokemini = false;
    ctx->video_pp.reset();
    ctx->audio_dsp.reset();
    ctx->rewind.reset();
    ctx->mgba_last_sram.clear();
    ctx->mgba_packed_fb.clear();
    ctx->mgba_sram_dirty = false;
}

static int init_core_with_loaded_rom(StormGbcaContext* ctx) {
    if (ctx->rom_data.empty()) return -1;

    int plat = detect_platform_from_buffer(ctx->rom_data.data(), ctx->rom_data.size(),
                                           ctx->rom_virtual_name.c_str());
    if (plat == STORM_PLATFORM_NONE) return -1;

    if (plat == STORM_PLATFORM_POKEMON_MINI) {
        ctx->pm = storm_pm_create(ctx->cfg.bios_min_path, ctx->cfg.pokemini_palette_index, 0);
        if (!ctx->pm) return -1;
        if (storm_pm_load_rom_buffer(ctx->pm, ctx->rom_data.data(), ctx->rom_data.size()) != 0) {
            storm_pm_destroy(ctx->pm);
            ctx->pm = nullptr;
            return -1;
        }
        apply_pokemini_config(ctx);
        ctx->using_pokemini = true;
        ctx->using_sameboy = false;
        ctx->rom_loaded = true;
        fill_rom_info_from_buffer(ctx->rom_data.data(), ctx->rom_data.size(),
                                  ctx->rom_virtual_name.c_str(), STORM_CORE_BRAND_NAME, &ctx->rom_info);
        ctx->compiler.reset_session_stats();
        ctx->compiler.fastmem().invalidate();
        ctx->rewind.configure(ctx->cfg.rewind_enabled != 0 && !ctx->hardcore_mode,
                              ctx->cfg.rewind_buffer_mb,
                              ctx->cfg.rewind_interval);
        ctx->rewind.reset();
        ctx->audio_dsp.reset();
        ctx->video_pp.reset();
        return 0;
    }

    const bool header_is_cgb = (ctx->rom_data.size() >= 0x150) && ((ctx->rom_data[0x143] & 0x80) != 0);
    const bool header_is_sgb = (ctx->rom_data.size() >= 0x150) && (ctx->rom_data[0x146] == 0x03 && ctx->rom_data[0x14B] == 0x33);
    const bool is_pocket = (to_lower_ext(ctx->rom_virtual_name.c_str()) == ".pocket") ||
                           is_analogue_pocket_header(ctx->rom_data.data(), ctx->rom_data.size());

    // Unified STORM CORE pipeline: .pocket bit-reversed hardware uses the Pocket sub-pipeline;
    // all GB/GBC/SGB/GBA run through the unified STORM CORE pipeline.
    const bool want_sameboy = is_pocket;

    if (want_sameboy) {
        int model = ctx->cfg.gb_model;
        if (model == STORM_GB_MODEL_AUTO) {
            if (plat == STORM_PLATFORM_GBC || (is_pocket && header_is_cgb)) {
                model = STORM_GB_MODEL_CGB;
            } else if (plat == STORM_PLATFORM_SGB || (is_pocket && header_is_sgb)) {
                model = STORM_GB_MODEL_SGB;
            } else {
                model = STORM_GB_MODEL_DMG;
            }
        }
        ctx->sb = storm_sb_create(model, ctx->cfg.sgb_borders,
                                  ctx->cfg.bios_gb_path, ctx->cfg.bios_gbc_path,
                                  ctx->cfg.bios_sgb_path, ctx->cfg.skip_bios_intro);
        if (!ctx->sb) return -1;
        if (is_pocket) {
            storm_sb_set_analogue_pocket_mode(ctx->sb, 1);
        }
        if (storm_sb_load_rom_buffer(ctx->sb, ctx->rom_data.data(), ctx->rom_data.size()) != 0) {
            storm_sb_destroy(ctx->sb);
            ctx->sb = nullptr;
            return -1;
        }
        apply_sameboy_config(ctx);
        storm_sb_set_accelerometer(ctx->sb, ctx->rot_periph.tilt_x, ctx->rot_periph.tilt_y);
        ctx->using_sameboy = true;
        ctx->using_pokemini = false;
        ctx->rom_loaded = true;
        fill_rom_info_from_buffer(ctx->rom_data.data(), ctx->rom_data.size(),
                                  ctx->rom_virtual_name.c_str(), STORM_CORE_BRAND_NAME, &ctx->rom_info);
    } else {
        enum mPlatform mp = (plat == STORM_PLATFORM_GBA) ? mPLATFORM_GBA : mPLATFORM_GB;
        struct mCore* core = mCoreCreate(mp);
        if (!core) return -1;
        if (!core->init(core)) {
            core->deinit(core);
            return -1;
        }
        mCoreInitConfig(core, nullptr);
        ctx->mgba = core;

        apply_mgba_config(ctx);

        struct VFile* vf = VFileFromConstMemory(ctx->rom_data.data(), ctx->rom_data.size());
        if (!vf || !core->loadROM(core, vf)) {
            if (vf) vf->close(vf);
            mCoreConfigDeinit(&core->config);
            core->deinit(core);
            ctx->mgba = nullptr;
            return -1;
        }

        sync_mgba_video_buffer(ctx);
        core->setAudioBufferSize(core, 4096);

        core->setPeripheral(core, mPERIPH_ROTATION, &ctx->rot_periph.d);
        core->setPeripheral(core, mPERIPH_RUMBLE, &ctx->rumble_periph.d);
        if (mp == mPLATFORM_GBA) {
            core->setPeripheral(core, mPERIPH_GBA_LUMINANCE, &ctx->lum_periph.d);
        }
        mCoreSetRTC(core, &ctx->rtc_periph.d);

        core->reset(core);

        sync_mgba_video_buffer(ctx);
        int32_t freq = core->frequency(core);
        int32_t fcyc = core->frameCycles(core);
        ctx->mgba_fps = (fcyc > 0) ? (static_cast<float>(freq) / static_cast<float>(fcyc)) : 59.7275f;

        ctx->using_sameboy = false;
        ctx->rom_loaded = true;
        fill_rom_info_from_buffer(ctx->rom_data.data(), ctx->rom_data.size(),
                                  ctx->rom_virtual_name.c_str(), STORM_CORE_BRAND_NAME, &ctx->rom_info);
    }

    ctx->compiler.reset_session_stats();
    rebind_fastmem(ctx);
    ctx->rewind.configure(ctx->cfg.rewind_enabled != 0 && !ctx->hardcore_mode,
                          ctx->cfg.rewind_buffer_mb,
                          ctx->cfg.rewind_interval);
    ctx->rewind.reset();
    ctx->audio_dsp.reset();
    ctx->video_pp.reset();
    rebuild_cheats_on_core(ctx);
    if (!ctx->using_sameboy && ctx->mgba) {
        ctx->mp.on_core_reloaded(ctx->mgba, ctx->rom_info.platform, ctx->rom_info.title);
    }
    return 0;
}

static bool save_raw_state(StormGbcaContext* ctx, std::vector<uint8_t>& out) {
    if (!ctx->rom_loaded) return false;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return false;
        size_t sz = storm_pm_state_size(ctx->pm);
        if (sz == 0) return false;
        out.resize(sz);
        return storm_pm_save_state(ctx->pm, out.data(), sz) == 0;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return false;
        size_t sz = storm_sb_state_size(ctx->sb);
        if (sz == 0) return false;
        out.resize(sz);
        return storm_sb_save_state(ctx->sb, out.data(), sz) == 0;
    } else {
        if (!ctx->mgba) return false;
        size_t sz = ctx->mgba->stateSize(ctx->mgba);
        if (sz == 0) return false;
        out.resize(sz);
        return ctx->mgba->saveState(ctx->mgba, out.data());
    }
}

static bool load_raw_state(StormGbcaContext* ctx, const uint8_t* data, size_t size) {
    if (!ctx->rom_loaded || !data || size == 0) return false;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return false;
        return storm_pm_load_state(ctx->pm, data, size) == 0;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return false;
        size_t expected = storm_sb_state_size(ctx->sb);
        if (size < expected) return false;
        return storm_sb_load_state(ctx->sb, data, expected) == 0;
    } else {
        if (!ctx->mgba) return false;
        size_t expected = ctx->mgba->stateSize(ctx->mgba);
        if (size < expected) return false;
        return ctx->mgba->loadState(ctx->mgba, data);
    }
}

static void reset_netplay_input_bridge(StormGbcaContext* ctx) {
    if (!ctx) return;
    ctx->netplay_frame_ctr = 0;
    ctx->netplay_last_sent_mask = 0xFFFFFFFFu;
    std::memset(ctx->netplay_remote_masks, 0, sizeof(ctx->netplay_remote_masks));
}

static void run_single_core_frame(StormGbcaContext* ctx, bool collect_audio) {
    uint32_t keys_p1 = ctx->key_mask.load(std::memory_order_acquire);
    uint32_t keys_p2 = ctx->key_mask_p2.load(std::memory_order_acquire);
    if (ctx->netplay.is_active()) {
        const storm::StormMpStatus st = ctx->netplay.get_status();
        if (st.mode != storm::STORM_MP_LOCAL && st.connected) {
            const uint8_t my_slot = static_cast<uint8_t>(std::clamp(st.player_slot, 0, 3));
            const uint32_t local_mask = (my_slot == 0) ? keys_p1 : (keys_p1 | keys_p2);
            const uint32_t f = ctx->netplay_frame_ctr++;
            if (local_mask != ctx->netplay_last_sent_mask || (f & 3u) == 0u) {
                ctx->netplay_last_sent_mask = local_mask;
                ctx->netplay.send_input_state(f, my_slot, local_mask);
            }
            uint32_t rf = 0;
            uint8_t rslot = 0;
            uint32_t rmask = 0;
            while (ctx->netplay.poll_remote_input(rf, rslot, rmask)) {
                if (rslot < 4 && rslot != my_slot) {
                    ctx->netplay_remote_masks[rslot] = rmask;
                }
            }
            if (my_slot == 0) {
                keys_p2 |= ctx->netplay_remote_masks[1];
            } else {
                keys_p1 = ctx->netplay_remote_masks[0];
                keys_p2 |= local_mask;
            }
        }
    }
    uint32_t keys = keys_p1 | keys_p2;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return;
        storm_pm_set_keys(ctx->pm, keys);
        storm_pm_run_frame(ctx->pm, collect_audio ? 1 : 0);
        if (collect_audio) {
            ctx->scratch_audio.resize(2048 * 2);
            int got = storm_pm_drain_audio(ctx->pm, ctx->scratch_audio.data(), 2048);
            if (got > 0) {
                ctx->audio_dsp.push_source_frames(ctx->scratch_audio.data(), got,
                                                  44100.0, ctx->cached_audio_cfg);
            }
        }
    } else if (ctx->using_sameboy) {
        if (!ctx->sb) return;
        apply_sameboy_frame_cheats(ctx);
        if (storm_sb_is_sgb(ctx->sb)) {
            storm_sb_set_player_keys(ctx->sb, 0, keys_p1);
            storm_sb_set_player_keys(ctx->sb, 1, keys_p2);
        } else {
            storm_sb_set_keys(ctx->sb, keys);
        }
        storm_sb_run_frame(ctx->sb, collect_audio ? 1 : 0);
        if (collect_audio) {
            ctx->scratch_audio.resize(4096 * 2);
            int got = storm_sb_drain_audio(ctx->sb, ctx->scratch_audio.data(), 4096);
            if (got > 0) {
                ctx->audio_dsp.push_source_frames(ctx->scratch_audio.data(), got,
                                                  48000.0, ctx->cached_audio_cfg);
            }
        }
    } else {
        if (!ctx->mgba) return;
        ctx->mgba->setKeys(ctx->mgba, map_storm_keys_to_mgba(keys));
        ctx->mgba->runFrame(ctx->mgba);
        unsigned cw = static_cast<unsigned>(ctx->mgba_w);
        unsigned ch = static_cast<unsigned>(ctx->mgba_h);
        ctx->mgba->currentVideoSize(ctx->mgba, &cw, &ch);
        if (static_cast<int>(cw) != ctx->mgba_w || static_cast<int>(ch) != ctx->mgba_h) {
            sync_mgba_video_buffer(ctx);
        }
        struct mAudioBuffer* ab = ctx->mgba->getAudioBuffer(ctx->mgba);
        if (ab) {
            size_t avail = mAudioBufferAvailable(ab);
            if (avail > 0) {
                ctx->scratch_audio.resize(avail * 2);
                size_t got = mAudioBufferRead(ab, ctx->scratch_audio.data(), avail);
                if (collect_audio && got > 0) {
                    double src_rate = static_cast<double>(ctx->mgba->audioSampleRate(ctx->mgba));
                    if (src_rate <= 0.0) src_rate = 32768.0;
                    ctx->audio_dsp.push_source_frames(ctx->scratch_audio.data(),
                                                      static_cast<int>(got),
                                                      src_rate,
                                                      ctx->cached_audio_cfg);
                }
            }
        }
    }
}

} // namespace

extern "C" {

STORM_GBCA_API const char* storm_gbca_version(void) {
    return STORM_GBCA_VERSION_STRING;
}

STORM_GBCA_API void storm_gbca_get_default_config(StormGbcaConfig* out_cfg) {
    if (!out_cfg) return;
    std::memset(out_cfg, 0, sizeof(*out_cfg));
    out_cfg->preferred_core_gb = STORM_CORE_MGBA;
    out_cfg->preferred_core_gbc = STORM_CORE_MGBA;
    out_cfg->preferred_core_gba = STORM_CORE_MGBA;
    out_cfg->gb_model = STORM_GB_MODEL_AUTO;
    out_cfg->sgb_borders = 1;
    out_cfg->color_correction_mode = STORM_COLOR_CORRECTION_MODERN_BALANCED;
    out_cfg->dmg_palette_index = 0;
    out_cfg->custom_dmg_palette[0] = 0x9BBC0F;
    out_cfg->custom_dmg_palette[1] = 0x8BAC0F;
    out_cfg->custom_dmg_palette[2] = 0x306230;
    out_cfg->custom_dmg_palette[3] = 0x0F380F;
    out_cfg->lcd_ghosting = 0;
    out_cfg->video_filter = STORM_VIDEO_FILTER_NEAREST;
    out_cfg->audio_highpass_mode = STORM_AUDIO_HIGHPASS_ACCURATE;
    out_cfg->audio_interp_mode = STORM_AUDIO_INTERP_HERMITE;
    for (int i = 0; i < 6; ++i) out_cfg->channel_volumes[i] = 1.0f;
    out_cfg->master_volume = 1.0f;
    out_cfg->run_ahead_frames = 0;
    out_cfg->rewind_enabled = 1;
    out_cfg->rewind_buffer_mb = 16;
    out_cfg->rewind_interval = 1;
    out_cfg->skip_bios_intro = 1;
    out_cfg->dynamic_rate_control = 1;
    out_cfg->drc_max_skew = 0.005f;
    out_cfg->audio_latency_ms = 48;
    out_cfg->audio_stereo_panorama = 0;
}

static void silent_mgba_log(struct mLogger*, int, enum mLogLevel, const char*, va_list) {}
static struct mLogger g_silent_logger = { silent_mgba_log, nullptr };

STORM_GBCA_API StormGbcaContext* storm_gbca_create(void) {
    mLogSetDefaultLogger(&g_silent_logger);
    auto* ctx = new StormGbcaContext();
    storm_gbca_get_default_config(&ctx->cfg);
    ctx->cached_audio_cfg = make_audio_cfg(ctx->cfg);
    ctx->scratch_audio.reserve(4096 * 2);
    init_peripherals(ctx);
    ctx->ra_state = storm::ra_create();
    return ctx;
}

STORM_GBCA_API void storm_gbca_destroy(StormGbcaContext* ctx) {
    if (!ctx) return;
    ctx->netplay.stop();
    {
        std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
        unload_active_cores(ctx);
        storm::ra_destroy(ctx->ra_state);
        ctx->ra_state = nullptr;
    }
    delete ctx;
}

STORM_GBCA_API void storm_gbca_reset(StormGbcaContext* ctx) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return;
    ctx->has_runahead_fb = false;
    if (ctx->using_pokemini) {
        storm_pm_reset(ctx->pm);
    } else if (ctx->using_sameboy) {
        storm_sb_reset(ctx->sb);
    } else if (ctx->mgba) {
        ctx->mgba->reset(ctx->mgba);
        sync_mgba_video_buffer(ctx);
    }
    rebind_fastmem(ctx);
    ctx->rewind.reset();
    ctx->audio_dsp.reset();
    ctx->video_pp.reset();
    storm_gbca_ra_reset(ctx);
}

STORM_GBCA_API int storm_gbca_set_config(StormGbcaContext* ctx, const StormGbcaConfig* cfg) {
    if (!ctx || !cfg) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    bool core_choice_changed =
        (cfg->gb_model != ctx->cfg.gb_model) ||
        (ctx->using_pokemini && std::strncmp(cfg->bios_min_path, ctx->cfg.bios_min_path, sizeof(ctx->cfg.bios_min_path) - 1) != 0);

    ctx->cfg = *cfg;
    ctx->cached_audio_cfg = make_audio_cfg(ctx->cfg);
    ctx->audio_dsp.set_muted(ctx->cfg.master_volume <= 0.001f);
    ctx->audio_dsp.set_audio_latency_ms(ctx->cfg.audio_latency_ms > 0 ? ctx->cfg.audio_latency_ms : 48);
    ctx->audio_dsp.set_stereo_panorama(ctx->cfg.audio_stereo_panorama);
    ctx->cfg.run_ahead_frames = std::clamp(ctx->cfg.run_ahead_frames, 0, 2);
    ctx->cfg.lcd_ghosting = std::clamp(ctx->cfg.lcd_ghosting, 0, 100);
    ctx->user_rewind_custom = (cfg->rewind_buffer_mb != 16 || cfg->rewind_interval != 1);
    ctx->rewind.configure(ctx->cfg.rewind_enabled != 0 && !ctx->hardcore_mode,
                          ctx->cfg.rewind_buffer_mb, ctx->cfg.rewind_interval);

    if (ctx->rom_loaded) {
        if (core_choice_changed) {
            ctx->has_runahead_fb = false;
            ctx->runahead_state.clear();
            std::vector<uint8_t> rom_copy = ctx->rom_data;
            std::string name_copy = ctx->rom_virtual_name;
            unload_active_cores(ctx);
            ctx->rom_data = std::move(rom_copy);
            ctx->rom_virtual_name = std::move(name_copy);
            int rc = init_core_with_loaded_rom(ctx);
            storm_gbca_ra_reset(ctx);
            return rc;
        }
        if (ctx->using_pokemini) apply_pokemini_config(ctx);
        else if (ctx->using_sameboy) apply_sameboy_config(ctx);
        else apply_mgba_config(ctx);
    }
    return 0;
}

STORM_GBCA_API int storm_gbca_set_pokemini_config(StormGbcaContext* ctx, const char* bios_min_path, int palette_index) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    const char* new_bios = bios_min_path ? bios_min_path : "";
    bool bios_changed = std::strncmp(ctx->cfg.bios_min_path, new_bios, sizeof(ctx->cfg.bios_min_path) - 1) != 0;
    snprintf(ctx->cfg.bios_min_path, sizeof(ctx->cfg.bios_min_path), "%s", new_bios);
    ctx->cfg.pokemini_palette_index = palette_index;
    if (ctx->rom_loaded && ctx->using_pokemini) {
        if (bios_changed) {
            std::vector<uint8_t> rom_copy = ctx->rom_data;
            std::string name_copy = ctx->rom_virtual_name;
            unload_active_cores(ctx);
            ctx->rom_data = std::move(rom_copy);
            ctx->rom_virtual_name = std::move(name_copy);
            return init_core_with_loaded_rom(ctx);
        }
        apply_pokemini_config(ctx);
    }
    return 0;
}

STORM_GBCA_API int storm_gbca_set_audio_config(StormGbcaContext* ctx, const StormGbcaAudioConfig* cfg) {
    if (!ctx || !cfg) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->cfg.audio_highpass_mode = cfg->highpass_mode;
    ctx->cfg.audio_interp_mode = cfg->interp_mode;
    for (int i = 0; i < 6; ++i) ctx->cfg.channel_volumes[i] = cfg->channel_volumes[i];
    ctx->cfg.master_volume = cfg->master_volume;
    ctx->cfg.dynamic_rate_control = cfg->dynamic_rate_control;
    ctx->cfg.drc_max_skew = cfg->drc_max_skew;
    if (cfg->audio_latency_ms > 0) ctx->cfg.audio_latency_ms = cfg->audio_latency_ms;
    ctx->cfg.audio_stereo_panorama = std::clamp(cfg->audio_stereo_panorama, 0, 12);
    ctx->cached_audio_cfg = make_audio_cfg(ctx->cfg);
    ctx->audio_dsp.set_muted(ctx->cfg.master_volume <= 0.001f);
    ctx->audio_dsp.set_audio_latency_ms(ctx->cfg.audio_latency_ms);
    ctx->audio_dsp.set_stereo_panorama(ctx->cfg.audio_stereo_panorama);

    if (ctx->rom_loaded) {
        if (ctx->using_pokemini) {
            apply_pokemini_config(ctx);
        } else if (ctx->using_sameboy) {
            apply_sameboy_config(ctx);
        } else if (ctx->mgba) {
            ctx->mgba->opts.volume = static_cast<int>(std::clamp(ctx->cfg.master_volume, 0.0f, 2.0f) * 256.0f);
            ctx->mgba->opts.mute = false;
            if (ctx->mgba->enableAudioChannel) {
                for (size_t ch = 0; ch < 6; ++ch) {
                    ctx->mgba->enableAudioChannel(ctx->mgba, ch, ctx->cfg.channel_volumes[ch] > 0.01f);
                }
            }
        }
    }
    return 0;
}

STORM_GBCA_API int storm_gbca_load_rom_file(StormGbcaContext* ctx, const char* rom_path) {
    if (!ctx || !rom_path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    std::vector<uint8_t> bytes;
    std::string vname;
    if (!load_rom_from_path_or_archive(rom_path, bytes, vname)) return -1;

    ctx->has_runahead_fb = false;
    unload_active_cores(ctx);
    ctx->rom_data = std::move(bytes);
    ctx->rom_virtual_name = std::move(vname);
    return init_core_with_loaded_rom(ctx);
}

STORM_GBCA_API int storm_gbca_load_rom_buffer(StormGbcaContext* ctx, const void* data, size_t size, const char* virtual_name) {
    if (!ctx || !data || size == 0) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->has_runahead_fb = false;
    unload_active_cores(ctx);
    const uint8_t* ptr = static_cast<const uint8_t*>(data);
    ctx->rom_data.assign(ptr, ptr + size);
    ctx->rom_virtual_name = virtual_name ? virtual_name : "";
    return init_core_with_loaded_rom(ctx);
}

STORM_GBCA_API void storm_gbca_unload_rom(StormGbcaContext* ctx) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->has_runahead_fb = false;
    unload_active_cores(ctx);
    storm_gbca_ra_clear_all(ctx);
    ctx->rom_data.clear();
    ctx->rom_virtual_name.clear();
    std::memset(&ctx->rom_info, 0, sizeof(ctx->rom_info));
}

STORM_GBCA_API int storm_gbca_inspect_rom_file(const char* rom_path, StormGbcaRomInfo* out_info) {
    if (!rom_path || !out_info) return -1;
    std::vector<uint8_t> bytes;
    std::string vname;
    if (!load_rom_from_path_or_archive(rom_path, bytes, vname)) return -1;
    fill_rom_info_from_buffer(bytes.data(), bytes.size(), vname.c_str(), "", out_info);
    return out_info->platform == STORM_PLATFORM_NONE ? -1 : 0;
}

STORM_GBCA_API int storm_gbca_inspect_rom_buffer(const void* data, size_t size, const char* virtual_name, StormGbcaRomInfo* out_info) {
    if (!data || size == 0 || !out_info) return -1;
    fill_rom_info_from_buffer(static_cast<const uint8_t*>(data), size, virtual_name, "", out_info);
    return out_info->platform == STORM_PLATFORM_NONE ? -1 : 0;
}

STORM_GBCA_API int storm_gbca_get_rom_info(const StormGbcaContext* ctx, StormGbcaRomInfo* out_info) {
    if (!ctx || !out_info) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    *out_info = ctx->rom_info;
    return 0;
}

STORM_GBCA_API int storm_gbca_apply_patch_file(StormGbcaContext* ctx, const char* patch_path) {
    if (!ctx || !patch_path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    std::vector<uint8_t> patch;
    if (!read_file_bytes(patch_path, patch)) return -1;
    std::vector<uint8_t> patched;
    if (!storm::apply_soft_patch(ctx->rom_data.data(), ctx->rom_data.size(),
                                 patch.data(), patch.size(), patched)) {
        return -1;
    }
    std::string vname = ctx->rom_virtual_name;
    ctx->has_runahead_fb = false;
    unload_active_cores(ctx);
    ctx->rom_data = std::move(patched);
    ctx->rom_virtual_name = std::move(vname);
    return init_core_with_loaded_rom(ctx);
}

STORM_GBCA_API int storm_gbca_apply_patch_buffer(const void* rom_data, size_t rom_size,
                                                 const void* patch_data, size_t patch_size,
                                                 uint8_t** out_patched, size_t* out_size) {
    if (!rom_data || !patch_data || !out_patched || !out_size) return -1;
    std::vector<uint8_t> patched;
    if (!storm::apply_soft_patch(static_cast<const uint8_t*>(rom_data), rom_size,
                                 static_cast<const uint8_t*>(patch_data), patch_size, patched)) {
        return -1;
    }
    uint8_t* buf = static_cast<uint8_t*>(std::malloc(patched.size()));
    if (!buf) return -1;
    std::memcpy(buf, patched.data(), patched.size());
    *out_patched = buf;
    *out_size = patched.size();
    return 0;
}

STORM_GBCA_API void storm_gbca_free_buffer(void* ptr) {
    std::free(ptr);
}

STORM_GBCA_API void storm_gbca_set_keys(StormGbcaContext* ctx, uint32_t mask) {
    if (!ctx) return;
    ctx->key_mask.store(mask, std::memory_order_release);
}

STORM_GBCA_API void storm_gbca_set_player_keys(StormGbcaContext* ctx, int port, uint32_t mask) {
    if (!ctx) return;
    if (port <= 0) {
        ctx->key_mask.store(mask, std::memory_order_release);
    } else if (port == 1) {
        ctx->key_mask_p2.store(mask, std::memory_order_release);
    }
}

STORM_GBCA_API int storm_gbca_run_frame(StormGbcaContext* ctx) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;

    ctx->audio_dsp.set_rewind_active(false);
    const bool sample_timing = ((ctx->compiler_perf_sample_ctr++ & 3u) == 0u);
    std::chrono::steady_clock::time_point t0{};
    if (sample_timing) {
        t0 = std::chrono::steady_clock::now();
    }

    ctx->has_runahead_fb = false;
    bool captured_runahead_state = false;
    const float ff = ctx->fast_forward.load(std::memory_order_acquire);
    const int ahead = (ff > 1.05f) ? 0 : std::clamp(ctx->cfg.run_ahead_frames, 0, 2);
    if (ahead == 0) {
        run_single_core_frame(ctx, true);
    } else {
        // Run 1 real frame, snapshot, run speculative frames,
        // capture speculative video framebuffer cleanly, then restore CPU/RAM state.
        run_single_core_frame(ctx, true);
        if (save_raw_state(ctx, ctx->runahead_state)) {
            captured_runahead_state = true;
            for (int i = 0; i < ahead; ++i) {
                run_single_core_frame(ctx, false);
            }
            const uint32_t* spec_ptr = nullptr;
            int sw = 0, sh = 0;
            if (ctx->using_pokemini && ctx->pm) {
                storm_pm_get_video_size(ctx->pm, &sw, &sh, nullptr);
                spec_ptr = storm_pm_get_pixels(ctx->pm);
            } else if (ctx->using_sameboy && ctx->sb) {
                storm_sb_get_video_size(ctx->sb, &sw, &sh, nullptr);
                spec_ptr = storm_sb_get_pixels(ctx->sb);
            } else if (ctx->mgba) {
                spec_ptr = get_packed_mgba_frame(ctx, &sw, &sh);
            }
            if (spec_ptr && sw > 0 && sh > 0) {
                size_t count = static_cast<size_t>(sw) * static_cast<size_t>(sh);
                ctx->runahead_fb.assign(spec_ptr, spec_ptr + count);
                ctx->runahead_fb_w = sw;
                ctx->runahead_fb_h = sh;
                ctx->has_runahead_fb = true;
            }
            load_raw_state(ctx, ctx->runahead_state.data(), ctx->runahead_state.size());
        }
    }

    if (!ctx->hardcore_mode && ctx->rewind.should_capture_frame()) {
        const bool use_simd = ctx->compiler.simd_active();
        uint64_t scanned_blocks = 0;
        if (captured_runahead_state) {
            ctx->rewind.push_state(ctx->runahead_state.data(), ctx->runahead_state.size(), use_simd, &scanned_blocks);
        } else if (save_raw_state(ctx, ctx->scratch_state)) {
            ctx->rewind.push_state(ctx->scratch_state.data(), ctx->scratch_state.size(), use_simd, &scanned_blocks);
        }
        if (scanned_blocks > 0) {
            ctx->compiler.record_rewind_blocks(scanned_blocks);
        }
    }
    ctx->mp.tick_frame();
    storm::ra_do_frame(ctx->ra_state, ctx);

    if (sample_timing) {
        const auto dt = std::chrono::duration<double, std::micro>(std::chrono::steady_clock::now() - t0).count();
        ctx->compiler.record_frame_time_us(dt);
    }
    return 0;
}

STORM_GBCA_API void storm_gbca_set_fast_forward(StormGbcaContext* ctx, float mult) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!std::isfinite(mult)) mult = 1.0f;
    if (mult <= 0.0f) mult = 16.0f;
    if (ctx->hardcore_mode && mult < 1.0f) mult = 1.0f;
    const float clamped = std::clamp(mult, 0.25f, 16.0f);
    ctx->fast_forward.store(clamped, std::memory_order_release);
    ctx->audio_dsp.set_fast_forward_mult(clamped);
}

STORM_GBCA_API int storm_gbca_get_video_info(const StormGbcaContext* ctx, int* out_w, int* out_h, float* out_fps) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return -1;
        storm_pm_get_video_size(ctx->pm, out_w, out_h, out_fps);
        return 0;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return -1;
        storm_sb_get_video_size(ctx->sb, out_w, out_h, out_fps);
        return 0;
    }
    if (!ctx->mgba) return -1;
    unsigned w = static_cast<unsigned>(ctx->mgba_w);
    unsigned h = static_cast<unsigned>(ctx->mgba_h);
    ctx->mgba->currentVideoSize(ctx->mgba, &w, &h);
    if (out_w) *out_w = static_cast<int>(w);
    if (out_h) *out_h = static_cast<int>(h);
    if (out_fps) *out_fps = ctx->mgba_fps;
    return 0;
}

STORM_GBCA_API int storm_gbca_get_raw_frame_rgba(const StormGbcaContext* ctx, const uint32_t** out_ptr, int* out_w, int* out_h) {
    if (!ctx || !out_ptr) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    if (ctx->has_runahead_fb && !ctx->runahead_fb.empty()) {
        if (out_w) *out_w = ctx->runahead_fb_w;
        if (out_h) *out_h = ctx->runahead_fb_h;
        *out_ptr = ctx->runahead_fb.data();
        return 0;
    }
    if (ctx->using_pokemini) {
        if (!ctx->pm) return -1;
        storm_pm_get_video_size(ctx->pm, out_w, out_h, nullptr);
        *out_ptr = storm_pm_get_pixels(ctx->pm);
        return *out_ptr ? 0 : -1;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return -1;
        storm_sb_get_video_size(ctx->sb, out_w, out_h, nullptr);
        *out_ptr = storm_sb_get_pixels(ctx->sb);
        return *out_ptr ? 0 : -1;
    }
    if (!ctx->mgba) return -1;
    const uint32_t* ptr = get_packed_mgba_frame(ctx, out_w, out_h);
    if (!ptr) return -1;
    *out_ptr = ptr;
    return 0;
}

STORM_GBCA_API int storm_gbca_copy_raw_frame_rgba(const StormGbcaContext* ctx, uint32_t* dst, int max_pixels, int* out_w, int* out_h) {
    if (!ctx || !dst || max_pixels <= 0) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    const uint32_t* raw = nullptr;
    int w = 0, h = 0;
    if (storm_gbca_get_raw_frame_rgba(ctx, &raw, &w, &h) != 0 || !raw || w <= 0 || h <= 0) {
        return -1;
    }
    const size_t total = static_cast<size_t>(w) * static_cast<size_t>(h);
    if (total > static_cast<size_t>(max_pixels)) return -1;
    std::memcpy(dst, raw, total * sizeof(uint32_t));
    if (out_w) *out_w = w;
    if (out_h) *out_h = h;
    return 0;
}

STORM_GBCA_API int storm_gbca_copy_frame(StormGbcaContext* ctx, uint32_t* dst, int dst_stride_px, int pixel_format) {
    if (!ctx || !dst) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    const uint32_t* raw = nullptr;
    int w = 0, h = 0;
    if (storm_gbca_get_raw_frame_rgba(ctx, &raw, &w, &h) != 0 || !raw) return -1;
    const bool is_gba = (ctx->rom_info.platform == STORM_PLATFORM_GBA);
    // SameBoy and PokeMini already apply hardware palettes internally, so only apply LUT for mGBA
    const int cc_mode = (ctx->using_sameboy || ctx->using_pokemini)
        ? STORM_COLOR_CORRECTION_DISABLED
        : ctx->cfg.color_correction_mode;
    const bool use_simd = ctx->compiler.simd_active();
    ctx->video_pp.process_frame(raw, w, h, cc_mode, ctx->cfg.lcd_ghosting,
                                ctx->cfg.video_filter, is_gba, dst, dst_stride_px, pixel_format, use_simd);
    if (use_simd) ctx->compiler.record_simd_frame();
    return 0;
}

STORM_GBCA_API int storm_gbca_read_audio(StormGbcaContext* ctx, int16_t* dst_interleaved, int max_frames) {
    if (!ctx || !dst_interleaved || max_frames <= 0) return 0;
    return ctx->audio_dsp.read_frames(dst_interleaved, max_frames);
}

STORM_GBCA_API void storm_gbca_set_audio_buffer_level(StormGbcaContext* ctx, float fill_ratio) {
    if (!ctx) return;
    ctx->audio_dsp.set_external_fill_ratio(fill_ratio);
}

STORM_GBCA_API void storm_gbca_set_audio_latency_ms(StormGbcaContext* ctx, int latency_ms) {
    if (!ctx) return;
    const int clamped = std::clamp(latency_ms, 6, 192);
    ctx->cfg.audio_latency_ms = clamped;
    ctx->cached_audio_cfg.audio_latency_ms = clamped;
    ctx->audio_dsp.set_audio_latency_ms(clamped);
}

STORM_GBCA_API void storm_gbca_set_audio_stereo_panorama(StormGbcaContext* ctx, int level) {
    if (!ctx) return;
    const int clamped = std::clamp(level, 0, 12);
    ctx->cfg.audio_stereo_panorama = clamped;
    ctx->cached_audio_cfg.audio_stereo_panorama = clamped;
    ctx->audio_dsp.set_stereo_panorama(clamped);
}

STORM_GBCA_API void storm_gbca_set_rewind_active(StormGbcaContext* ctx, int active) {
    if (!ctx) return;
    ctx->audio_dsp.set_rewind_active(active != 0);
    if (active != 0) {
        ctx->audio_dsp.flush_rewind_audio();
    }
}

STORM_GBCA_API void storm_gbca_flush_rewind_audio(StormGbcaContext* ctx) {
    if (!ctx) return;
    ctx->audio_dsp.flush_rewind_audio();
}

STORM_GBCA_API int storm_gbca_save_state_buffer(StormGbcaContext* ctx, void* dst, size_t capacity, size_t* out_size) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    std::vector<uint8_t> tmp;
    if (!save_raw_state(ctx, tmp)) return -1;
    if (out_size) *out_size = tmp.size();
    if (!dst) return 0; // query size mode
    if (capacity < tmp.size()) return -1;
    std::memcpy(dst, tmp.data(), tmp.size());
    return 0;
}

STORM_GBCA_API int storm_gbca_load_state_buffer(StormGbcaContext* ctx, const void* src, size_t size) {
    if (!ctx || !src || size == 0) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    ctx->has_runahead_fb = false;
    bool ok = load_raw_state(ctx, static_cast<const uint8_t*>(src), size);
    if (ok) {
        rebind_fastmem(ctx);
        ctx->audio_dsp.clear_ring();
    }
    return ok ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_save_state_file(StormGbcaContext* ctx, const char* path) {
    if (!ctx || !path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    std::vector<uint8_t> tmp;
    if (!save_raw_state(ctx, tmp)) return -1;
    return write_file_bytes(path, tmp.data(), tmp.size()) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_load_state_file(StormGbcaContext* ctx, const char* path) {
    if (!ctx || !path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    std::vector<uint8_t> tmp;
    if (!read_file_bytes(path, tmp)) return -1;
    ctx->has_runahead_fb = false;
    bool ok = load_raw_state(ctx, tmp.data(), tmp.size());
    if (ok) {
        rebind_fastmem(ctx);
        ctx->audio_dsp.clear_ring();
    }
    return ok ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_save_sram_file(StormGbcaContext* ctx, const char* path) {
    if (!ctx || !path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return -1;
        size_t sz = storm_pm_sram_size();
        if (sz == 0) return 0;
        std::vector<uint8_t> buf(sz);
        if (storm_pm_save_sram_buffer(ctx->pm, buf.data(), buf.size()) != 0) return -1;
        return write_file_bytes(path, buf.data(), buf.size()) ? 0 : -1;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return -1;
        size_t sz = storm_sb_sram_size(ctx->sb);
        if (sz == 0) return 0;
        std::vector<uint8_t> buf(sz);
        if (storm_sb_save_sram_buffer(ctx->sb, buf.data(), buf.size()) != 0) return -1;
        return write_file_bytes(path, buf.data(), buf.size()) ? 0 : -1;
    }
    if (!ctx->mgba) return -1;
    void* sram = nullptr;
    size_t sz = ctx->mgba->savedataClone(ctx->mgba, &sram);
    if (!sram || sz == 0) return -1;
    bool ok = write_file_bytes(path, sram, sz);
    if (ok) {
        ctx->mgba_last_sram.assign(static_cast<uint8_t*>(sram), static_cast<uint8_t*>(sram) + sz);
        ctx->mgba_sram_dirty = false;
    }
    std::free(sram);
    return ok ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_load_sram_file(StormGbcaContext* ctx, const char* path) {
    if (!ctx || !path) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return -1;
        std::vector<uint8_t> buf;
        if (!read_file_bytes(path, buf)) return -1;
        return storm_pm_load_sram_buffer(ctx->pm, buf.data(), buf.size());
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return -1;
        std::vector<uint8_t> buf;
        if (!read_file_bytes(path, buf)) return -1;
        return storm_sb_load_sram_buffer(ctx->sb, buf.data(), buf.size());
    }
    if (!ctx->mgba) return -1;
    std::vector<uint8_t> sram;
    if (!read_file_bytes(path, sram)) return -1;
    bool ok = ctx->mgba->savedataRestore(ctx->mgba, sram.data(), sram.size(), true);
    if (ok) {
        ctx->mgba_last_sram = std::move(sram);
        ctx->mgba_sram_dirty = false;
        rebind_fastmem(ctx);
    }
    return ok ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_is_sram_dirty(const StormGbcaContext* ctx) {
    if (!ctx) return 0;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return 0;
    if (ctx->using_pokemini) {
        return ctx->pm ? storm_pm_is_sram_dirty(ctx->pm) : 0;
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return 0;
        return storm_sb_is_sram_dirty(ctx->sb);
    }
    if (!ctx->mgba) return 0;
    const uint8_t* sram_ptr = nullptr;
    size_t sz = 0;
    if (ctx->mgba->platform(ctx->mgba) == mPLATFORM_GBA) {
        const auto* gba = static_cast<const struct GBA*>(ctx->mgba->board);
        if (gba) {
            sz = GBASavedataSize(&gba->memory.savedata);
            sram_ptr = gba->memory.savedata.data;
        }
    } else {
        const auto* gb = static_cast<const struct GB*>(ctx->mgba->board);
        if (gb) {
            sz = gb->sramSize;
            sram_ptr = gb->memory.sram;
        }
    }
    if (!sram_ptr || sz == 0) {
        return 0;
    }
    if (ctx->mgba_last_sram.empty()) {
        bool all_zero = true;
        bool all_ff = true;
        for (size_t i = 0; i < sz; ++i) {
            uint8_t b = sram_ptr[i];
            if (b != 0x00) all_zero = false;
            if (b != 0xFF) all_ff = false;
            if (!all_zero && !all_ff) return 1;
        }
        return 0;
    }
    bool dirty = (ctx->mgba_last_sram.size() != sz) ||
                 (std::memcmp(ctx->mgba_last_sram.data(), sram_ptr, sz) != 0);
    return dirty ? 1 : 0;
}

STORM_GBCA_API int storm_gbca_rewind_step(StormGbcaContext* ctx) {
    return storm_gbca_rewind_step_speed(ctx, 1.0f);
}

STORM_GBCA_API int storm_gbca_rewind_step_speed(StormGbcaContext* ctx, float speed_mult) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    ctx->audio_dsp.set_rewind_active(true);
    ctx->audio_dsp.flush_rewind_audio();
    const float clamped = std::clamp(speed_mult, 0.02f, 8.0f);
    ctx->rewind_speed_acc += clamped;
    int steps = static_cast<int>(ctx->rewind_speed_acc);
    if (steps <= 0) {
        return (ctx->rewind.available_frames() > 0) ? 1 : -1;
    }
    ctx->rewind_speed_acc -= static_cast<float>(steps);
    bool popped_any = false;
    const bool use_simd = ctx->compiler.simd_active();
    for (int i = 0; i < steps; ++i) {
        if (!ctx->rewind.pop_state(ctx->scratch_state, use_simd)) {
            break;
        }
        popped_any = true;
    }
    if (!popped_any) {
        ctx->rewind_speed_acc = 0.0f;
        return -1;
    }
    ctx->has_runahead_fb = false;
    bool ok = load_raw_state(ctx, ctx->scratch_state.data(), ctx->scratch_state.size());
    if (ok) rebind_fastmem(ctx);
    return ok ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_rewind_available_frames(const StormGbcaContext* ctx) {
    if (!ctx) return 0;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    return ctx->rewind.available_frames();
}

STORM_GBCA_API void storm_gbca_set_solar_lux(StormGbcaContext* ctx, int lux_0_to_10) {
    if (!ctx) return;
    ctx->lum_periph.lux_level = std::clamp(lux_0_to_10, 0, 10);
}

STORM_GBCA_API void storm_gbca_set_tilt(StormGbcaContext* ctx, float x, float y) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->rot_periph.tilt_x = std::clamp(x, -4.0f, 4.0f);
    ctx->rot_periph.tilt_y = std::clamp(y, -4.0f, 4.0f);
    if (ctx->rom_loaded && ctx->using_sameboy && ctx->sb) {
        storm_sb_set_accelerometer(ctx->sb, ctx->rot_periph.tilt_x, ctx->rot_periph.tilt_y);
    }
}

STORM_GBCA_API void storm_gbca_set_gyro(StormGbcaContext* ctx, float z) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->rot_periph.gyro_z = std::clamp(z, -4.0f, 4.0f);
}

STORM_GBCA_API float storm_gbca_get_rumble(const StormGbcaContext* ctx) {
    if (!ctx) return 0.0f;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return 0.0f;
    if (ctx->using_pokemini) {
        return ctx->pm ? storm_pm_get_rumble(ctx->pm) : 0.0f;
    }
    if (ctx->using_sameboy) {
        return ctx->sb ? storm_sb_get_rumble(ctx->sb) : 0.0f;
    }
    return ctx->rumble_periph.current_level;
}

STORM_GBCA_API void storm_gbca_set_rtc(StormGbcaContext* ctx, int use_host, int64_t epoch) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode && !use_host) {
        ctx->rtc_periph.use_host = true;
        return;
    }
    ctx->rtc_periph.use_host = (use_host != 0);
    ctx->rtc_periph.fixed_epoch = epoch;
}

STORM_GBCA_API void storm_gbca_cheats_clear(StormGbcaContext* ctx) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->cheats.clear();
    rebuild_cheats_on_core(ctx);
}

STORM_GBCA_API int storm_gbca_cheat_add(StormGbcaContext* ctx, const char* name, const char* code, int enabled) {
    if (!ctx || !code) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    CheatEntry entry;
    entry.name = name ? name : "Cheat";
    entry.raw_code = code;
    entry.enabled = enabled ? 1 : 0;
    int plat = ctx->rom_loaded ? ctx->rom_info.platform : STORM_PLATFORM_GBA;
    entry.lines = storm::parse_and_normalize_cheat_lines(code, plat);
    if (entry.lines.empty()) return -1;
    ctx->cheats.push_back(std::move(entry));
    rebuild_cheats_on_core(ctx);
    return 0;
}

STORM_GBCA_API size_t storm_gbca_read_memory(const StormGbcaContext* ctx, int region, uint32_t addr, uint8_t* dst, size_t len) {
    if (!ctx || !dst || len == 0) return 0;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return 0;
    if (ctx->using_pokemini) {
        if (!ctx->pm) return 0;
        return storm_pm_read_memory(ctx->pm, region, addr, dst, len);
    }
    if (ctx->using_sameboy) {
        if (!ctx->sb) return 0;
        return storm_sb_read_memory(ctx->sb, region, addr, dst, len);
    }

    if (!ctx->mgba) return 0;
    struct mCore* core = ctx->mgba;
    if (region == STORM_MEM_SYSTEM_BUS) {
        for (size_t i = 0; i < len; ++i) {
            dst[i] = static_cast<uint8_t>(core->busRead8(core, addr + static_cast<uint32_t>(i)));
        }
        return len;
    }

    size_t block_id = 0;
    if (core->platform(core) == mPLATFORM_GBA) {
        switch (region) {
            case STORM_MEM_CART_ROM: block_id = GBA_REGION_ROM0; break;
            case STORM_MEM_CART_RAM: block_id = GBA_REGION_SRAM; break;
            case STORM_MEM_EWRAM:    block_id = GBA_REGION_EWRAM; break;
            case STORM_MEM_IWRAM:
            case STORM_MEM_WRAM:     block_id = GBA_REGION_IWRAM; break;
            case STORM_MEM_VRAM:     block_id = GBA_REGION_VRAM; break;
            case STORM_MEM_OAM:      block_id = GBA_REGION_OAM; break;
            case STORM_MEM_IO:       block_id = GBA_REGION_IO; break;
            default:                 block_id = GBA_REGION_IWRAM; break;
        }
    } else {
        if (region == STORM_MEM_OAM || region == STORM_MEM_IO || region == STORM_MEM_HRAM) {
            uint32_t base = (region == STORM_MEM_OAM) ? GB_BASE_OAM :
                            (region == STORM_MEM_IO)  ? GB_BASE_IO  : GB_BASE_HRAM;
            uint32_t max_sz = (region == STORM_MEM_OAM) ? 0xA0u :
                              (region == STORM_MEM_IO)  ? 0x80u : 0x7Fu;
            if (addr >= max_sz) return 0;
            size_t count = std::min(len, static_cast<size_t>(max_sz - addr));
            for (size_t i = 0; i < count; ++i) {
                dst[i] = static_cast<uint8_t>(core->busRead8(core, base + addr + static_cast<uint32_t>(i)));
            }
            return count;
        }
        switch (region) {
            case STORM_MEM_CART_ROM: block_id = GB_REGION_CART_BANK0; break;
            case STORM_MEM_CART_RAM: block_id = GB_REGION_EXTERNAL_RAM; break;
            case STORM_MEM_WRAM:     block_id = GB_REGION_WORKING_RAM_BANK0; break;
            case STORM_MEM_VRAM:     block_id = GB_REGION_VRAM; break;
            default:                 block_id = GB_REGION_WORKING_RAM_BANK0; break;
        }
    }

    if (ctx->compiler.enabled()) {
        int fast_slot = -1;
        if (core->platform(core) == mPLATFORM_GBA) {
            switch (region) {
                case STORM_MEM_IWRAM:
                case STORM_MEM_WRAM:     fast_slot = storm::FASTMEM_SLOT_0; break;
                case STORM_MEM_EWRAM:    fast_slot = storm::FASTMEM_SLOT_1; break;
                case STORM_MEM_CART_RAM: fast_slot = storm::FASTMEM_SLOT_2; break;
                case STORM_MEM_VRAM:     fast_slot = storm::FASTMEM_SLOT_3; break;
                case STORM_MEM_OAM:      fast_slot = storm::FASTMEM_SLOT_4; break;
                default: break;
            }
        } else {
            switch (region) {
                case STORM_MEM_WRAM:     fast_slot = storm::FASTMEM_SLOT_0; break;
                case STORM_MEM_CART_RAM: fast_slot = storm::FASTMEM_SLOT_1; break;
                case STORM_MEM_VRAM:     fast_slot = storm::FASTMEM_SLOT_2; break;
                default: break;
            }
        }
        size_t copied = 0;
        if (fast_slot >= 0 && ctx->compiler.fastmem().try_read(fast_slot, addr, dst, len, &copied)) {
            return copied;
        }
    }

    size_t blk_size = 0;
    void* ptr = core->getMemoryBlock(core, block_id, &blk_size);
    if (!ptr || addr >= blk_size) return 0;
    size_t avail = blk_size - addr;
    size_t to_copy = std::min(len, avail);
    std::memcpy(dst, static_cast<const uint8_t*>(ptr) + addr, to_copy);
    return to_copy;
}

static uint32_t map_ra_console(int platform, const uint8_t* data = nullptr, size_t size = 0) {
    switch (platform) {
        case STORM_PLATFORM_GB:
        case STORM_PLATFORM_SGB:
            return RC_CONSOLE_GAMEBOY;
        case STORM_PLATFORM_GBC:
            return RC_CONSOLE_GAMEBOY_COLOR;
        case STORM_PLATFORM_GBA:
            return RC_CONSOLE_GAMEBOY_ADVANCE;
        case STORM_PLATFORM_POKEMON_MINI:
            return RC_CONSOLE_POKEMON_MINI;
        default:
            return RC_CONSOLE_UNKNOWN;
    }
}

STORM_GBCA_API int storm_gbca_compute_ra_hash(const char* rom_path, int platform, char* out_hash_33) {
    if (!rom_path || !out_hash_33) return -1;
    std::vector<uint8_t> bytes;
    std::string vname;
    if (!load_rom_from_path_or_archive(rom_path, bytes, vname)) return -1;
    if (platform == STORM_PLATFORM_NONE) {
        platform = detect_platform_from_buffer(bytes.data(), bytes.size(), vname.c_str());
    }
    return storm_gbca_compute_ra_hash_buffer(bytes.data(), bytes.size(), platform, out_hash_33);
}

STORM_GBCA_API int storm_gbca_compute_ra_hash_buffer(const void* data, size_t size, int platform, char* out_hash_33) {
    if (!data || size == 0 || !out_hash_33) return -1;
    const uint8_t* bytes = static_cast<const uint8_t*>(data);
    uint32_t console_id = map_ra_console(platform, bytes, size);
    if (console_id == RC_CONSOLE_UNKNOWN) {
        console_id = map_ra_console(detect_platform_from_buffer(bytes, size, ""), bytes, size);
    }
    if (console_id == RC_CONSOLE_UNKNOWN) return -1;
    return rc_hash_generate_from_buffer(out_hash_33, console_id, bytes, size) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_get_loaded_ra_hash(const StormGbcaContext* ctx, char* out_hash_33) {
    if (!ctx || !out_hash_33) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded || ctx->rom_data.empty()) return -1;
    return storm_gbca_compute_ra_hash_buffer(ctx->rom_data.data(), ctx->rom_data.size(),
                                             ctx->rom_info.platform, out_hash_33);
}

STORM_GBCA_API int storm_gbca_write_memory(StormGbcaContext* ctx, int region, uint32_t addr, const uint8_t* src, size_t len) {
    if (!ctx || !src || len == 0) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    if (ctx->using_pokemini && ctx->pm) {
        uint32_t base = (region == STORM_MEM_WRAM) ? 0x1000u : 0u;
        for (size_t i = 0; i < len; ++i) {
            storm_pm_write_memory_u8(ctx->pm, base + addr + static_cast<uint32_t>(i), src[i]);
        }
        return 0;
    }
    if (ctx->using_sameboy && ctx->sb) {
        uint32_t base = 0;
        switch (region) {
            case STORM_MEM_WRAM:     base = 0xC000u; break;
            case STORM_MEM_CART_RAM: base = 0xA000u; break;
            case STORM_MEM_HRAM:     base = 0xFF80u; break;
            case STORM_MEM_OAM:      base = 0xFE00u; break;
            case STORM_MEM_IO:       base = 0xFF00u; break;
            case STORM_MEM_SYSTEM_BUS: base = 0u; break;
            default: base = 0xC000u; break;
        }
        for (size_t i = 0; i < len; ++i) {
            uint32_t a = base + addr + static_cast<uint32_t>(i);
            if (a <= 0xFFFFu) storm_sb_write_memory_u8(ctx->sb, static_cast<uint16_t>(a), src[i]);
        }
        return 0;
    }
    if (!ctx->mgba) return -1;
    struct mCore* core = ctx->mgba;
    if (region == STORM_MEM_SYSTEM_BUS) {
        for (size_t i = 0; i < len; ++i) {
            core->busWrite8(core, addr + static_cast<uint32_t>(i), static_cast<int8_t>(src[i]));
        }
        return 0;
    }
    size_t block_id = 0;
    if (core->platform(core) == mPLATFORM_GBA) {
        switch (region) {
            case STORM_MEM_CART_RAM: block_id = GBA_REGION_SRAM; break;
            case STORM_MEM_EWRAM:    block_id = GBA_REGION_EWRAM; break;
            case STORM_MEM_IWRAM:
            case STORM_MEM_WRAM:     block_id = GBA_REGION_IWRAM; break;
            case STORM_MEM_VRAM:     block_id = GBA_REGION_VRAM; break;
            case STORM_MEM_OAM:      block_id = GBA_REGION_OAM; break;
            default:                 block_id = GBA_REGION_IWRAM; break;
        }
    } else {
        if (region == STORM_MEM_OAM || region == STORM_MEM_IO || region == STORM_MEM_HRAM) {
            uint32_t base = (region == STORM_MEM_OAM) ? GB_BASE_OAM :
                            (region == STORM_MEM_IO)  ? GB_BASE_IO  : GB_BASE_HRAM;
            for (size_t i = 0; i < len; ++i) {
                core->busWrite8(core, base + addr + static_cast<uint32_t>(i), static_cast<int8_t>(src[i]));
            }
            return 0;
        }
        switch (region) {
            case STORM_MEM_CART_RAM: block_id = GB_REGION_EXTERNAL_RAM; break;
            case STORM_MEM_WRAM:     block_id = GB_REGION_WORKING_RAM_BANK0; break;
            case STORM_MEM_VRAM:     block_id = GB_REGION_VRAM; break;
            default:                 block_id = GB_REGION_WORKING_RAM_BANK0; break;
        }
    }
    size_t blk_size = 0;
    void* ptr = core->getMemoryBlock(core, block_id, &blk_size);
    if (!ptr || addr >= blk_size) return -1;
    size_t to_copy = std::min(len, blk_size - addr);
    std::memcpy(static_cast<uint8_t*>(ptr) + addr, src, to_copy);
    return 0;
}

STORM_GBCA_API void storm_gbca_set_upscale(StormGbcaContext* ctx, int scale_1_to_4, int upscale_mode) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->upscale_scale = std::clamp<int>(scale_1_to_4, 1, 4);
    ctx->upscale_mode = std::clamp<int>(upscale_mode, STORM_UPSCALE_NONE, STORM_UPSCALE_CRT_HD);
}

STORM_GBCA_API int storm_gbca_get_upscaled_size(const StormGbcaContext* ctx, int* out_w, int* out_h) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    int w = 0, h = 0;
    if (storm_gbca_get_video_info(ctx, &w, &h, nullptr) != 0) return -1;
    int s = std::clamp(ctx->upscale_scale, 1, 4);
    if (out_w) *out_w = w * s;
    if (out_h) *out_h = h * s;
    return 0;
}

STORM_GBCA_API int storm_gbca_copy_upscaled_frame(StormGbcaContext* ctx, uint32_t* dst, int dst_stride_px, int pixel_format, int* out_w, int* out_h) {
    if (!ctx || !dst) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded) return -1;
    const uint32_t* raw = nullptr;
    int w = 0, h = 0;
    if (storm_gbca_get_raw_frame_rgba(ctx, &raw, &w, &h) != 0 || !raw || w <= 0 || h <= 0) return -1;
    const int scale = std::clamp(ctx->upscale_scale, 1, 4);
    const bool is_gba = (ctx->rom_info.platform == STORM_PLATFORM_GBA);
    const int cc_mode = (ctx->using_sameboy || ctx->using_pokemini)
        ? STORM_COLOR_CORRECTION_DISABLED
        : ctx->cfg.color_correction_mode;
    const bool use_simd = ctx->compiler.simd_active();

    if (scale <= 1) {
        if (out_w) *out_w = w;
        if (out_h) *out_h = h;
        ctx->video_pp.process_frame(raw, w, h, cc_mode, ctx->cfg.lcd_ghosting,
                                    ctx->cfg.video_filter, is_gba, dst, dst_stride_px, pixel_format, use_simd);
        if (use_simd) ctx->compiler.record_simd_frame();
        return 0;
    }

    const int uw = w * scale;
    const int uh = h * scale;
    if (out_w) *out_w = uw;
    if (out_h) *out_h = uh;

    // Zero-copy bypass when neither Color Correction LUT nor LCD Ghosting is active
    const uint32_t* upscale_src = raw;
    if (cc_mode != STORM_COLOR_CORRECTION_DISABLED || ctx->cfg.lcd_ghosting > 0) {
        ctx->pp_rgba_buf.resize(static_cast<size_t>(w) * static_cast<size_t>(h));
        ctx->video_pp.process_frame(raw, w, h, cc_mode, ctx->cfg.lcd_ghosting,
                                    STORM_VIDEO_FILTER_NEAREST, is_gba,
                                    ctx->pp_rgba_buf.data(), w, STORM_PIXEL_FORMAT_RGBA8888, use_simd);
        upscale_src = ctx->pp_rgba_buf.data();
    } else if (ctx->compiler.enabled() && ctx->compiler.mode() >= STORM_COMPILER_MAXIMUM) {
        ctx->compiler.record_zero_copy_frame();
    }

    storm::upscale_rgba_frame_to(upscale_src, w, h, scale, ctx->upscale_mode,
                                 dst, dst_stride_px, pixel_format, use_simd, ctx->upscaled_rgba_buf);
    if (use_simd) ctx->compiler.record_simd_frame();
    return 0;
}

STORM_GBCA_API void storm_gbca_set_performance(StormGbcaContext* ctx, int cpu_overclock_pct, int frame_skip) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) cpu_overclock_pct = 100;
    ctx->cpu_overclock_pct = std::clamp(cpu_overclock_pct, 50, 400);
    ctx->frame_skip = std::clamp(frame_skip, 0, 4);
    if (!ctx->using_sameboy && ctx->mgba) {
        mCoreConfigSetIntValue(&ctx->mgba->config, "frameskip", ctx->frame_skip);
        ctx->mgba->loadConfig(ctx->mgba, &ctx->mgba->config);
    }
}

static size_t read_region_snapshot(const StormGbcaContext* ctx, int region, std::vector<uint8_t>& buf) {
    size_t expected = 0x8000; // 32 KiB default (GBA IWRAM / GB WRAM)
    if (ctx->rom_info.platform == STORM_PLATFORM_GBA) {
        if (region == STORM_MEM_EWRAM) expected = 0x40000;       // 256 KiB
        else if (region == STORM_MEM_IWRAM || region == STORM_MEM_WRAM) expected = 0x8000;
        else if (region == STORM_MEM_CART_RAM) expected = 0x10000;
    } else if (ctx->rom_info.platform == STORM_PLATFORM_POKEMON_MINI) {
        if (region == STORM_MEM_WRAM) expected = 0x1000;         // 4 KiB PM_RAM
        else if (region == STORM_MEM_CART_RAM) expected = 0x2000; // 8 KiB EEPROM
        else if (region == STORM_MEM_IO) expected = 0x100;
    } else {
        if (region == STORM_MEM_WRAM) expected = 0x2000;         // 8 KiB (CGB bank0+1 via bus or block)
        else if (region == STORM_MEM_CART_RAM) expected = 0x2000;
        else if (region == STORM_MEM_HRAM) expected = 0x7F;
    }
    buf.assign(expected, 0);
    size_t got = storm_gbca_read_memory(ctx, region, 0, buf.data(), buf.size());
    buf.resize(got);
    return got;
}

STORM_GBCA_API int storm_gbca_mem_search_reset(StormGbcaContext* ctx, int region, int value_size_bytes) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded) return -1;
    std::vector<uint8_t> snap;
    size_t got = read_region_snapshot(ctx, region, snap);
    if (got == 0) return 0;
    ctx->mem_search.reset(region, value_size_bytes, snap.data(), snap.size());
    return ctx->mem_search.count();
}

STORM_GBCA_API int storm_gbca_mem_search_filter(StormGbcaContext* ctx, int cmp_op, uint32_t target_value) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode) return STORM_ERR_HARDCORE_BLOCKED;
    if (!ctx->rom_loaded || !ctx->mem_search.initialized()) return -1;
    std::vector<uint8_t> snap;
    size_t got = read_region_snapshot(ctx, ctx->mem_search.region(), snap);
    if (got == 0) return 0;
    return ctx->mem_search.filter(cmp_op, target_value, snap.data(), snap.size());
}

STORM_GBCA_API int storm_gbca_mem_search_get_results(const StormGbcaContext* ctx, uint32_t* out_addrs, uint32_t* out_vals, int max_count) {
    if (!ctx || !out_addrs || !out_vals || max_count <= 0) return 0;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (!ctx->rom_loaded || !ctx->mem_search.initialized()) return 0;
    std::vector<uint8_t> snap;
    read_region_snapshot(ctx, ctx->mem_search.region(), snap);
    return ctx->mem_search.get_results(out_addrs, out_vals, max_count, snap.data(), snap.size());
}

STORM_GBCA_API void storm_gbca_set_optimization_profile(StormGbcaContext* ctx, int profile) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->optimization_profile = std::clamp<int>(profile, STORM_OPT_LITE, STORM_OPT_HIGH_ACCURACY);

    // Tune internal non-destructive hints only; preserve user-configured audio, run-ahead, ghosting, and upscale settings.
    int rw_mb = ctx->cfg.rewind_buffer_mb;
    int rw_interval = ctx->cfg.rewind_interval;
    switch (ctx->optimization_profile) {
        case STORM_OPT_LITE:
            ctx->cfg.drc_max_skew = 0.008f;
            if (!ctx->user_rewind_custom) {
                rw_mb = std::min(rw_mb, 4);
                rw_interval = std::max(rw_interval, 2);
            }
            break;
        case STORM_OPT_BALANCED:
            ctx->cfg.drc_max_skew = 0.005f;
            if (!ctx->user_rewind_custom) {
                if (rw_mb < 8) rw_mb = 12;
                rw_interval = 1;
            }
            break;
        case STORM_OPT_PERFORMANCE:
            ctx->cfg.drc_max_skew = 0.006f;
            if (!ctx->user_rewind_custom) {
                if (rw_mb < 16) rw_mb = 16;
                rw_interval = 1;
            }
            break;
        case STORM_OPT_HIGH_ACCURACY:
            ctx->cfg.drc_max_skew = 0.003f;
            if (!ctx->user_rewind_custom) {
                if (rw_mb < 24) rw_mb = 24;
                rw_interval = 1;
            }
            break;
    }
    ctx->rewind.configure(ctx->cfg.rewind_enabled != 0 && !ctx->hardcore_mode, rw_mb, rw_interval);
}

STORM_GBCA_API void storm_gbca_set_compiler_config(StormGbcaContext* ctx, int enabled, int mode) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->compiler.configure(enabled != 0, mode);
    if (ctx->rom_loaded && !ctx->using_sameboy && !ctx->using_pokemini && ctx->mgba) {
        mCoreConfigSetValue(&ctx->mgba->config, "idleOptimization", ctx->compiler.idle_opt_policy());
        ctx->mgba->loadConfig(ctx->mgba, &ctx->mgba->config);
        rebind_fastmem(ctx);
    }
}

STORM_GBCA_API int storm_gbca_resolve_compiler_mode(int mode) {
    if (mode == STORM_COMPILER_AUTO) {
        bool hw_simd = false;
        storm::StormCompiler::detect_simd_backend(&hw_simd);
        return hw_simd ? STORM_COMPILER_ULTRA : STORM_COMPILER_BALANCED;
    }
    return std::clamp<int>(mode, STORM_COMPILER_COMPATIBILITY, STORM_COMPILER_ULTRA);
}

STORM_GBCA_API int storm_gbca_get_compiler_stats(const StormGbcaContext* ctx, StormGbcaCompilerStats* out_stats) {
    if (!out_stats) return -1;
    if (!ctx) {
        storm::StormCompiler::fill_static_capabilities(out_stats);
        return 0;
    }
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    const bool idle_opt_active = ctx->compiler.enabled() && (!ctx->rom_loaded || (!ctx->using_sameboy && !ctx->using_pokemini && ctx->mgba));
    ctx->compiler.fill_stats(out_stats, idle_opt_active);
    return 0;
}

STORM_GBCA_API int storm_gbca_link_start(StormGbcaContext* ctx, int mode, const char* host_ip,
                                         int port, int clock_port, const char* room_name) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    if (ctx->hardcore_mode && mode != STORM_LINK_NONE && mode != STORM_LINK_GB_PRINTER) {
        return STORM_ERR_HARDCORE_BLOCKED;
    }
    int plat = ctx->rom_loaded ? ctx->rom_info.platform : STORM_PLATFORM_GBA;
    const char* title = ctx->rom_loaded ? ctx->rom_info.title : "STORM GBCA";
    return ctx->mp.start(ctx->mgba, plat, title, mode, host_ip, port, clock_port, room_name);
}

STORM_GBCA_API void storm_gbca_link_stop(StormGbcaContext* ctx) {
    if (!ctx) return;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    ctx->mp.stop(ctx->mgba);
}

STORM_GBCA_API int storm_gbca_link_get_status(const StormGbcaContext* ctx, StormGbcaLinkStatus* out_status) {
    if (!ctx || !out_status) return -1;
    ctx->mp.get_status(out_status);
    return 0;
}

STORM_GBCA_API int storm_gbca_lan_discover(StormGbcaLanRoom* out_rooms, int max_rooms, int timeout_ms) {
    return storm::MultiplayerManager::discover_lan_rooms(out_rooms, max_rooms, timeout_ms);
}

STORM_GBCA_API int storm_gbca_printer_poll_image(StormGbcaContext* ctx, uint32_t* dst_rgba,
                                                 int max_pixels, int* out_w, int* out_h) {
    if (!ctx) return 0;
    return ctx->mp.poll_printer_image(dst_rgba, max_pixels, out_w, out_h);
}

STORM_GBCA_API int storm_gbca_set_hardcore_mode(StormGbcaContext* ctx, int enabled) {
    if (!ctx) return -1;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    bool want = (enabled != 0);
    bool was = ctx->hardcore_mode;
    ctx->hardcore_mode = want;
    if (want) {
        storm_gbca_cheats_clear(ctx);
        ctx->rewind.configure(false, ctx->cfg.rewind_buffer_mb, ctx->cfg.rewind_interval);
        ctx->rewind.reset();
        ctx->rtc_periph.use_host = true;
        float ff = ctx->fast_forward.load(std::memory_order_acquire);
        if (!std::isfinite(ff) || ff < 1.0f) {
            ctx->fast_forward.store(1.0f, std::memory_order_release);
        }
        ctx->cpu_overclock_pct = 100;
        ctx->mem_search = storm::MemSearchSession{};
        int link_mode = ctx->mp.active_mode();
        if (link_mode != STORM_LINK_NONE && link_mode != STORM_LINK_GB_PRINTER) {
            storm_gbca_link_stop(ctx);
        }
        if (!was && ctx->rom_loaded) {
            ctx->has_runahead_fb = false;
            ctx->runahead_state.clear();
            std::vector<uint8_t> rom_copy = ctx->rom_data;
            std::string name_copy = ctx->rom_virtual_name;
            unload_active_cores(ctx);
            ctx->rom_data = std::move(rom_copy);
            ctx->rom_virtual_name = std::move(name_copy);
            if (init_core_with_loaded_rom(ctx) != 0) {
                return -1;
            }
            storm_gbca_ra_reset(ctx);
            return 1;
        }
    } else {
        ctx->rewind.configure(ctx->cfg.rewind_enabled != 0, ctx->cfg.rewind_buffer_mb, ctx->cfg.rewind_interval);
    }
    return 0;
}

STORM_GBCA_API int storm_gbca_get_hardcore_mode(const StormGbcaContext* ctx) {
    if (!ctx) return 0;
    std::lock_guard<std::recursive_mutex> lock(ctx->core_mu);
    return ctx->hardcore_mode ? 1 : 0;
}


/* ==================== Step B2 Netplay & SIMD C API ==================== */

STORM_GBCA_API int storm_gbca_netplay_start_local(StormGbcaContext* ctx, const char* game_title) {
    if (!ctx) return -1;
    reset_netplay_input_bridge(ctx);
    return ctx->netplay.start_local_loopback("STORM GBCA", game_title ? game_title : "") ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_netplay_start_lan_host(StormGbcaContext* ctx, const char* game_title, const char* room_name, uint16_t tcp_port) {
    if (!ctx) return -1;
    reset_netplay_input_bridge(ctx);
    const uint16_t port = (tcp_port == 0) ? 54325 : tcp_port;
    return ctx->netplay.start_lan_host("STORM GBCA", game_title ? game_title : "", room_name ? room_name : "", port) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_netplay_start_lan_client(StormGbcaContext* ctx, const char* host_ip, uint16_t tcp_port) {
    if (!ctx) return -1;
    reset_netplay_input_bridge(ctx);
    const uint16_t port = (tcp_port == 0) ? 54325 : tcp_port;
    return ctx->netplay.start_lan_client(host_ip ? host_ip : "127.0.0.1", port) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_netplay_start_internet(StormGbcaContext* ctx, int mode, const char* room_code, int player_slot,
                                        const char* game_title, StormNetplayRelaySendCallback relay_cb, void* user_data) {
    if (!ctx) return -1;
    reset_netplay_input_bridge(ctx);
    storm::StormNetplayTransport::RelaySendFn fn = nullptr;
    if (relay_cb) {
        fn = [relay_cb, user_data](const std::string& code, const storm::StormMpPacket& pkt) -> bool {
            const uint8_t* ptr = pkt.payload.empty() ? nullptr : pkt.payload.data();
            const uint16_t len = static_cast<uint16_t>(std::min<size_t>(pkt.payload.size(), 60000u));
            return relay_cb(code.c_str(), pkt.frame, pkt.channel, pkt.player_slot, pkt.flags, ptr, len, user_data) != 0;
        };
    }
    return ctx->netplay.start_internet_room(mode, room_code ? room_code : "", player_slot,
                                            "STORM GBCA", game_title ? game_title : "", std::move(fn)) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_netplay_discover_lan(StormNetplayLanRoom* out_rooms, int max_rooms, int timeout_ms) {
    if (!out_rooms || max_rooms <= 0) return 0;
    auto rooms = storm::StormNetplayTransport::discover_lan_rooms(timeout_ms);
    const int n = static_cast<int>(std::min<size_t>(rooms.size(), static_cast<size_t>(max_rooms)));
    for (int i = 0; i < n; ++i) {
        std::memset(&out_rooms[i], 0, sizeof(StormNetplayLanRoom));
        snprintf(out_rooms[i].host_ip, sizeof(out_rooms[i].host_ip), "%s", rooms[i].host_ip.c_str());
        out_rooms[i].port = rooms[i].port;
        snprintf(out_rooms[i].room_name, sizeof(out_rooms[i].room_name), "%s", rooms[i].room_name.c_str());
        snprintf(out_rooms[i].emulator, sizeof(out_rooms[i].emulator), "%s", rooms[i].emulator.c_str());
        snprintf(out_rooms[i].game_title, sizeof(out_rooms[i].game_title), "%s", rooms[i].game_title.c_str());
        out_rooms[i].player_count = rooms[i].player_count;
    }
    return n;
}

STORM_GBCA_API int storm_gbca_netplay_push_relay_packet(StormGbcaContext* ctx, uint32_t frame, uint16_t channel, uint8_t player_slot,
                                           uint8_t flags, const uint8_t* payload, uint16_t payload_len) {
    if (!ctx) return -1;
    storm::StormMpPacket pkt{};
    pkt.frame = frame;
    pkt.channel = channel;
    pkt.player_slot = player_slot;
    pkt.flags = flags;
    if (payload && payload_len > 0) {
        pkt.payload.assign(payload, payload + payload_len);
    }
    ctx->netplay.push_incoming_relay_packet(pkt);
    return 0;
}

STORM_GBCA_API int storm_gbca_netplay_get_status(const StormGbcaContext* ctx, StormNetplayStatus* out_status) {
    if (!ctx || !out_status) return -1;
    storm::StormMpStatus st = ctx->netplay.get_status();
    std::memset(out_status, 0, sizeof(StormNetplayStatus));
    out_status->mode = st.mode;
    out_status->active = st.active ? 1 : 0;
    out_status->connected = st.connected ? 1 : 0;
    out_status->player_slot = st.player_slot;
    out_status->player_count = st.player_count;
    out_status->ping_ms = st.ping_ms;
    out_status->tx_packets = st.tx_packets;
    out_status->rx_packets = st.rx_packets;
    snprintf(out_status->room_code, sizeof(out_status->room_code), "%s", st.room_code.c_str());
    snprintf(out_status->status_text, sizeof(out_status->status_text), "%s", st.status_text.c_str());
    return 0;
}

STORM_GBCA_API void storm_gbca_netplay_stop(StormGbcaContext* ctx) {
    if (!ctx) return;
    ctx->netplay.stop();
    reset_netplay_input_bridge(ctx);
}

STORM_GBCA_API int storm_gbca_netplay_pop_outbound_packet(StormGbcaContext* ctx, uint32_t* out_frame, uint16_t* out_channel,
                                                  uint8_t* out_player_slot, uint8_t* out_flags,
                                                  uint8_t* out_payload, int max_payload_len) {
    if (!ctx) return -1;
    storm::StormMpPacket pkt{};
    if (!ctx->netplay.pop_outbound_packet(pkt)) return 0;
    if (out_frame) *out_frame = pkt.frame;
    if (out_channel) *out_channel = pkt.channel;
    if (out_player_slot) *out_player_slot = pkt.player_slot;
    if (out_flags) *out_flags = pkt.flags;
    const int n = static_cast<int>(pkt.payload.size());
    if (out_payload && max_payload_len > 0 && n > 0) {
        const int copy_n = std::min(n, max_payload_len);
        std::memcpy(out_payload, pkt.payload.data(), static_cast<size_t>(copy_n));
        return copy_n;
    }
    return n;
}

STORM_GBCA_API int storm_gbca_netplay_send_input(StormGbcaContext* ctx, uint32_t frame, uint8_t player_slot, uint32_t pad_mask) {
    if (!ctx) return -1;
    return ctx->netplay.send_input_state(frame, player_slot, pad_mask) ? 0 : -1;
}

STORM_GBCA_API int storm_gbca_netplay_poll_input(StormGbcaContext* ctx, uint32_t* out_frame, uint8_t* out_player_slot, uint32_t* out_pad_mask) {
    if (!ctx) return 0;
    uint32_t f = 0;
    uint8_t s = 0;
    uint32_t m = 0;
    if (!ctx->netplay.poll_remote_input(f, s, m)) return 0;
    if (out_frame) *out_frame = f;
    if (out_player_slot) *out_player_slot = s;
    if (out_pad_mask) *out_pad_mask = m;
    return 1;
}

STORM_GBCA_API int storm_gbca_netplay_set_relay_info(StormGbcaContext* ctx, int player_count, int ping_ms) {
    if (!ctx) return -1;
    ctx->netplay.set_relay_player_count(player_count, ping_ms);
    return 0;
}

STORM_GBCA_API const char* storm_gbca_b2_detect_simd(int* out_hw_simd) {
    bool hw = false;
    const char* name = storm::StormCompiler::detect_simd_backend(&hw);
    if (out_hw_simd) *out_hw_simd = hw ? 1 : 0;
    return name;
}

STORM_GBCA_API void storm_gbca_b2_swizzle_rgba_to_bgra(const uint32_t* src, uint32_t* dst, int count, int use_simd) {
    storm::StormCompiler::swizzle_rgba_to_bgra(src, dst, count, use_simd != 0);
}

STORM_GBCA_API void storm_gbca_b2_upscale_nearest(const uint32_t* src, int sw, int sh, int scale, uint32_t* dst, int dst_stride_px, int use_simd) {
    std::vector<uint32_t> scratch;
    storm::upscale_rgba_frame_to(src, sw, sh, scale, STORM_UPSCALE_NONE, dst, dst_stride_px,
                                 STORM_PIXEL_FORMAT_RGBA8888, use_simd != 0, scratch);
}

} // extern "C"

namespace storm {

StormRaState* ra_state_from_ctx(const StormGbcaContext* ctx) {
    return ctx ? ctx->ra_state : nullptr;
}

std::recursive_mutex& core_mutex_from_ctx(const StormGbcaContext* ctx) {
    return ctx->core_mu;
}

bool is_hardcore_from_ctx(const StormGbcaContext* ctx) {
    return ctx ? ctx->hardcore_mode : false;
}

uint32_t ra_peek_core_memory(const StormGbcaContext* ctx, uint32_t address, uint8_t* buffer, uint32_t num_bytes) {
    if (!ctx || !ctx->rom_loaded || !buffer || num_bytes == 0) return 0;
    std::memset(buffer, 0, num_bytes);

    if (ctx->rom_info.platform == STORM_PLATFORM_GBA) {
        if (!ctx->mgba) return 0;
        if (ctx->compiler.enabled()) {
            const auto& fm = ctx->compiler.fastmem();
            size_t copied = 0;
            if (address <= 0x007FFFu && address + num_bytes <= 0x008000u) {
                fm.try_read(storm::FASTMEM_SLOT_0, address, buffer, num_bytes, &copied);
                return num_bytes;
            }
            if (address >= 0x008000u && address + num_bytes <= 0x048000u) {
                fm.try_read(storm::FASTMEM_SLOT_1, address - 0x008000u, buffer, num_bytes, &copied);
                return num_bytes;
            }
            if (address >= 0x048000u && address + num_bytes <= 0x058000u) {
                fm.try_read(storm::FASTMEM_SLOT_2, address - 0x048000u, buffer, num_bytes, &copied);
                return num_bytes;
            }
            const auto& iw = fm.region(storm::FASTMEM_SLOT_0);
            const auto& ew = fm.region(storm::FASTMEM_SLOT_1);
            const auto& sr = fm.region(storm::FASTMEM_SLOT_2);
            for (uint32_t i = 0; i < num_bytes; ++i) {
                uint32_t addr = address + i;
                if (addr <= 0x007FFFu && iw.ptr && addr < iw.size) buffer[i] = iw.ptr[addr];
                else if (addr >= 0x008000u && addr <= 0x047FFFu && ew.ptr && (addr - 0x008000u) < ew.size) buffer[i] = ew.ptr[addr - 0x008000u];
                else if (addr >= 0x048000u && addr <= 0x057FFFu && sr.ptr && (addr - 0x048000u) < sr.size) buffer[i] = sr.ptr[addr - 0x048000u];
            }
            fm.record_hit();
            return num_bytes;
        }
        struct mCore* core = ctx->mgba;
        size_t iwram_sz = 0, ewram_sz = 0, sram_sz = 0;
        const uint8_t* iwram = static_cast<const uint8_t*>(core->getMemoryBlock(core, GBA_REGION_IWRAM, &iwram_sz));
        const uint8_t* ewram = static_cast<const uint8_t*>(core->getMemoryBlock(core, GBA_REGION_EWRAM, &ewram_sz));
        const uint8_t* sram = static_cast<const uint8_t*>(core->getMemoryBlock(core, GBA_REGION_SRAM, &sram_sz));

        for (uint32_t i = 0; i < num_bytes; ++i) {
            uint32_t addr = address + i;
            if (addr <= 0x007FFFu) {
                if (iwram && addr < iwram_sz) buffer[i] = iwram[addr];
            } else if (addr >= 0x008000u && addr <= 0x047FFFu) {
                uint32_t off = addr - 0x008000u;
                if (ewram && off < ewram_sz) buffer[i] = ewram[off];
            } else if (addr >= 0x048000u && addr <= 0x057FFFu) {
                uint32_t off = addr - 0x048000u;
                if (sram && off < sram_sz) buffer[i] = sram[off];
            }
        }
        return num_bytes;
    }

    if (ctx->rom_info.platform == STORM_PLATFORM_POKEMON_MINI) {
        if (!ctx->pm) return 0;
        for (uint32_t i = 0; i < num_bytes; ++i) {
            uint32_t addr = address + i;
            uint8_t val = 0;
            if (addr <= 0x0FFFu) {
                storm_pm_read_memory(ctx->pm, STORM_MEM_SYSTEM_BUS, addr, &val, 1);
            } else if (addr >= 0x1000u && addr <= 0x1FFFu) {
                storm_pm_read_memory(ctx->pm, STORM_MEM_WRAM, addr - 0x1000u, &val, 1);
            }
            buffer[i] = val;
        }
        return num_bytes;
    }

    // GB / SGB / GBC memory layout matching rcheevos rc_consoleinfo.c
    const bool is_gbc = (ctx->rom_info.platform == STORM_PLATFORM_GBC) ||
                        ((ctx->rom_info.hw_flags & STORM_HW_CGB) != 0);
    if (ctx->using_sameboy && ctx->sb) {
        for (uint32_t i = 0; i < num_bytes; ++i) {
            uint32_t addr = address + i;
            uint8_t val = 0;
            if (addr <= 0x9FFFu || (addr >= 0xFE00u && addr <= 0xFE9Fu) || (addr >= 0xFF00u && addr <= 0xFFFFu)) {
                storm_sb_read_memory(ctx->sb, STORM_MEM_SYSTEM_BUS, addr, &val, 1);
            } else if (addr >= 0xA000u && addr <= 0xBFFFu) {
                if (storm_sb_read_memory(ctx->sb, STORM_MEM_CART_RAM, addr - 0xA000u, &val, 1) == 0) {
                    storm_sb_read_memory(ctx->sb, STORM_MEM_SYSTEM_BUS, addr, &val, 1);
                }
            } else if (addr >= 0xC000u && addr <= 0xDFFFu) {
                storm_sb_read_memory(ctx->sb, STORM_MEM_WRAM, addr - 0xC000u, &val, 1);
            } else if (addr >= 0xE000u && addr <= 0xFDFFu) {
                storm_sb_read_memory(ctx->sb, STORM_MEM_WRAM, addr - 0xE000u, &val, 1);
            } else if (is_gbc && addr >= 0x10000u && addr <= 0x15FFFu) {
                storm_sb_read_memory(ctx->sb, STORM_MEM_WRAM, 0x2000u + (addr - 0x10000u), &val, 1);
            } else if (addr >= 0x16000u && addr <= 0x33FFFu) {
                storm_sb_read_memory(ctx->sb, STORM_MEM_CART_RAM, 0x2000u + (addr - 0x16000u), &val, 1);
            }
            buffer[i] = val;
        }
        return num_bytes;
    }

    if (!ctx->mgba) return 0;
    struct mCore* core = ctx->mgba;
    const uint8_t* wram = nullptr;
    const uint8_t* sram = nullptr;
    size_t wram_sz = 0, sram_sz = 0;
    if (ctx->compiler.enabled()) {
        const auto& fm = ctx->compiler.fastmem();
        size_t copied = 0;
        if (address >= 0xC000u && address + num_bytes <= 0xE000u) {
            fm.try_read(storm::FASTMEM_SLOT_0, address - 0xC000u, buffer, num_bytes, &copied);
            return num_bytes;
        }
        wram = fm.region(storm::FASTMEM_SLOT_0).ptr;
        wram_sz = fm.region(storm::FASTMEM_SLOT_0).size;
        sram = fm.region(storm::FASTMEM_SLOT_1).ptr;
        sram_sz = fm.region(storm::FASTMEM_SLOT_1).size;
        fm.record_hit();
    } else {
        wram = static_cast<const uint8_t*>(core->getMemoryBlock(core, GB_REGION_WORKING_RAM_BANK0, &wram_sz));
        sram = static_cast<const uint8_t*>(core->getMemoryBlock(core, GB_REGION_EXTERNAL_RAM, &sram_sz));
    }

    for (uint32_t i = 0; i < num_bytes; ++i) {
        uint32_t addr = address + i;
        if (addr <= 0x9FFFu || (addr >= 0xFE00u && addr <= 0xFE9Fu) || (addr >= 0xFF00u && addr <= 0xFFFFu)) {
            buffer[i] = static_cast<uint8_t>(core->busRead8(core, addr));
        } else if (addr >= 0xA000u && addr <= 0xBFFFu) {
            uint32_t off = addr - 0xA000u;
            if (sram && off < sram_sz) buffer[i] = sram[off];
            else buffer[i] = static_cast<uint8_t>(core->busRead8(core, addr));
        } else if (addr >= 0xC000u && addr <= 0xDFFFu) {
            uint32_t off = addr - 0xC000u;
            if (wram && off < wram_sz) buffer[i] = wram[off];
        } else if (addr >= 0xE000u && addr <= 0xFDFFu) {
            uint32_t off = addr - 0xE000u;
            if (wram && off < wram_sz) buffer[i] = wram[off];
        } else if (is_gbc && addr >= 0x10000u && addr <= 0x15FFFu) {
            uint32_t off = 0x2000u + (addr - 0x10000u);
            if (wram && off < wram_sz) buffer[i] = wram[off];
        } else if (addr >= 0x16000u && addr <= 0x33FFFu) {
            uint32_t off = 0x2000u + (addr - 0x16000u);
            if (sram && off < sram_sz) buffer[i] = sram[off];
        }
    }
    return num_bytes;
}

} // namespace storm
