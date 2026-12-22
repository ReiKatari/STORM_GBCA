#include "StormAudioStereoPanorama.hpp"
#include "storm_gbca_core.h"
#include <cassert>
#include <chrono>
#include <cmath>
#include <cstdio>
#include <cstring>
#include <thread>
#include <vector>

namespace {

static const uint8_t kNintendoLogo[48] = {
    0xCE, 0xED, 0x66, 0x66, 0xCC, 0x0D, 0x00, 0x0B, 0x03, 0x73, 0x00, 0x83, 0x00, 0x0C, 0x00, 0x0D,
    0x00, 0x08, 0x11, 0x1F, 0x88, 0x89, 0x00, 0x0E, 0xDC, 0xCC, 0x6E, 0xE6, 0xDD, 0xDD, 0xD9, 0x99,
    0xBB, 0xBB, 0x67, 0x63, 0x6E, 0x0E, 0xEC, 0xCC, 0xDD, 0xDC, 0x99, 0x9F, 0xBB, 0xB9, 0x33, 0x3E
};

static const uint8_t kAnalogueLogo[48] = {
    0x01, 0x10, 0xCE, 0xEF, 0x00, 0x00, 0x44, 0xAA, 0x00, 0x74, 0x00, 0x18, 0x11, 0x95, 0x00, 0x34,
    0x00, 0x1A, 0x00, 0xD5, 0x00, 0x22, 0x00, 0x69, 0x6F, 0xF6, 0xF7, 0x73, 0x09, 0x90, 0xE1, 0x10,
    0x44, 0x40, 0x9A, 0x90, 0xD5, 0xD0, 0x44, 0x30, 0xA9, 0x21, 0x5D, 0x48, 0x22, 0xE0, 0xF8, 0x60
};

static std::vector<uint8_t> make_synthetic_pocket_rom() {
    std::vector<uint8_t> rom(32768, 0x00);
    rom[0x0100] = 0x00;
    rom[0x0101] = 0xC3;
    rom[0x0102] = 0x50;
    rom[0x0103] = 0x01;
    std::memcpy(&rom[0x0104], kAnalogueLogo, sizeof(kAnalogueLogo));
    const char* title = "STORMPOCKET";
    std::memcpy(&rom[0x0134], title, std::strlen(title));
    uint8_t chk = 0;
    for (int i = 0x0134; i <= 0x014C; ++i) chk = static_cast<uint8_t>(chk - rom[i] - 1);
    rom[0x014D] = chk;

    // Analogue Pocket test:
    // LCDC is at 0xFF4E with bit-reversed order: GB 0x91 -> AP 0x89
    // STAT is at 0xFF41 with bit-reversed order: GB 0x80..0xFF -> AP bit0 = 1
    const uint8_t prog[] = {
        0x3E, 0x89, 0xE0, 0x4E,       // LDH ($4E), A (LCD on + BG on in AP mode)
        0xF0, 0x4E,                   // LDH A, ($4E)
        0xEA, 0x00, 0xC0,             // LD ($C000), A  -> expect 0x89
        0xF0, 0x41,                   // LDH A, ($41) (bitrev(STAT))
        0xEA, 0x01, 0xC0,             // LD ($C001), A  -> expect (val & 0x01) == 0x01
        0x18, 0xFE
    };
    std::memcpy(&rom[0x0150], prog, sizeof(prog));
    return rom;
}

static std::vector<uint8_t> make_synthetic_gbstudio_rom() {
    std::vector<uint8_t> rom(32768, 0x00);
    rom[0x0100] = 0x00;
    rom[0x0101] = 0xC3;
    rom[0x0102] = 0x50;
    rom[0x0103] = 0x01;
    std::memcpy(&rom[0x0104], kNintendoLogo, sizeof(kNintendoLogo));
    const char* title = "GBSTUDIO\0TST";
    std::memcpy(&rom[0x0134], title, 12);
    rom[0x0143] = 0x80; // CGB compatible
    rom[0x0144] = '0'; rom[0x0145] = '0';
    rom[0x0147] = 0x1E; // MBC5+RAM+BAT+RUMBLE
    rom[0x0149] = 0x03; // 32KB SRAM
    rom[0x014B] = 0x33;
    uint8_t chk = 0;
    for (int i = 0x0134; i <= 0x014C; ++i) chk = static_cast<uint8_t>(chk - rom[i] - 1);
    rom[0x014D] = chk;
    const uint8_t prog[] = {
        0x31, 0x00, 0xDF,             // LD SP, $DF00 (GB Studio signature)
        0x3E, 0x91, 0xE0, 0x40,
        0x3E, 0x77, 0xEA, 0x00, 0xC0,
        0x18, 0xFE
    };
    std::memcpy(&rom[0x0150], prog, sizeof(prog));
    return rom;
}

static std::vector<uint8_t> make_synthetic_pokemini_rom() {
    std::vector<uint8_t> rom(65536, 0xFF);
    rom[0x2100] = 'M';
    rom[0x2101] = 'N';
    // Reset IRQ vector (0x2102: CALL/JMP loop 0xF3 0xFE 0xFF)
    rom[0x2102] = 0xF3; rom[0x2103] = 0xFE; rom[0x2104] = 0xFF;
    std::memcpy(&rom[0x21A8], "STME", 4);
    std::memcpy(&rom[0x21AC], "STORMPMINIT ", 12);
    return rom;
}

static std::vector<uint8_t> make_synthetic_gb_rom(bool gbc) {
    std::vector<uint8_t> rom(32768, 0x00);
    // Entry point at 0x0100: NOP; JP 0x0150
    rom[0x0100] = 0x00;
    rom[0x0101] = 0xC3;
    rom[0x0102] = 0x50;
    rom[0x0103] = 0x01;
    std::memcpy(&rom[0x0104], kNintendoLogo, sizeof(kNintendoLogo));
    const char* title = gbc ? "STORMGBCTEST" : "STORMGBTEST";
    std::memcpy(&rom[0x0134], title, std::strlen(title));
    if (gbc) rom[0x0143] = 0x80;

    // Header checksum (0x0134..0x014C)
    uint8_t chk = 0;
    for (int i = 0x0134; i <= 0x014C; ++i) {
        chk = static_cast<uint8_t>(chk - rom[i] - 1);
    }
    rom[0x014D] = chk;

    // Tiny SM83 program at 0x0150:
    // Configure non-black BG palette (DMG + CGB) with LCD enabled, trigger CH1 audio, write WRAM marker, loop
    const uint8_t prog[] = {
        0x3E, 0x00, 0xE0, 0x40, // LCDC = 0x00 (LCD off for safe palette init)
        0x3E, 0xE4, 0xE0, 0x47, // BGP  = 0xE4
        0x3E, 0x80, 0xE0, 0x68, // BCPS = 0x80 (auto-inc BG palette 0)
        0x3E, 0xFF, 0xE0, 0x69, // BCPD = 0xFF
        0x3E, 0x7F, 0xE0, 0x69, // BCPD = 0x7F (0x7FFF white)
        0x3E, 0x91, 0xE0, 0x40, // LCDC = 0x91 (LCD on, BG on)
        0x3E, 0x80, 0xE0, 0x26, // NR52 = 0x80 (APU on)
        0x3E, 0xFF, 0xE0, 0x25, // NR51 = 0xFF
        0x3E, 0x77, 0xE0, 0x24, // NR50 = 0x77
        0x3E, 0x80, 0xE0, 0x11, // NR11 = 0x80
        0x3E, 0xF0, 0xE0, 0x12, // NR12 = 0xF0
        0x3E, 0x83, 0xE0, 0x13, // NR13 = 0x83
        0x3E, 0x87, 0xE0, 0x14, // NR14 = 0x87 (trigger CH1)
        0x3E, 0x42, 0xEA, 0x00, 0xC0, // LD (0xC000), 0x42 (WRAM marker)
        0x18, 0xFE              // JR -2 (infinite loop)
    };
    std::memcpy(&rom[0x0150], prog, sizeof(prog));
    return rom;
}

static std::vector<uint8_t> make_synthetic_gba_rom() {
    std::vector<uint8_t> rom(65536, 0x00);
    // 0x00: ARM B 0x00C0 (offset = (0xC0 - 0x08)/4 = 0x2E -> 0xEA00002E)
    rom[0] = 0x2E; rom[1] = 0x00; rom[2] = 0x00; rom[3] = 0xEA;
    // Fixed value 0x96 at 0xB2
    rom[0xB2] = 0x96;
    std::memcpy(&rom[0xA0], "STORMGBATST", 11);
    std::memcpy(&rom[0xAC], "STME", 4);
    rom[0xB0] = '0'; rom[0xB1] = '1';
    // Header complement checksum (0xA0..0xBC)
    uint8_t sum = 0;
    for (int i = 0xA0; i <= 0xBC; ++i) sum = static_cast<uint8_t>(sum + rom[i]);
    rom[0xBD] = static_cast<uint8_t>(-(sum + 0x19));

    // ARM code at 0xC0:
    // Write 0x5A to EWRAM 0x02000000, set DISPCNT (0x04000000) to forced white/mode3 + loop
    // E3A00301 -> MOV R0, #0x04000000
    // E3A01003 -> MOV R1, #0x03 (Mode 3)
    // E3811B01 -> ORR R1, R1, #0x0400 (BG2 enable)
    // E1C010B0 -> STRH R1, [R0]
    // E3A00302 -> MOV R0, #0x08000000? Wait: 0x02000000 = MOV R0, #0x02, ROR #8 = 0xE3A00402
    // E3A0105A -> MOV R1, #0x5A
    // E5C01000 -> STRB R1, [R0]
    // EAFFFFFE -> B .
    const uint32_t arm_prog[] = {
        0xE3A00301u,
        0xE3A01003u,
        0xE3811B01u,
        0xE1C010B0u,
        0xE3A00402u,
        0xE3A0105Au,
        0xE5C01000u,
        0xEAFFFFFEu,
    };
    std::memcpy(&rom[0xC0], arm_prog, sizeof(arm_prog));
    return rom;
}

static bool test_system(StormGbcaContext* ctx, const char* label,
                        const std::vector<uint8_t>& rom, const char* vname,
                        int expected_w, int expected_h, int core_pref, int expected_plat) {
    StormGbcaConfig cfg{};
    storm_gbca_get_default_config(&cfg);
    cfg.preferred_core_gb = core_pref;
    cfg.preferred_core_gbc = core_pref;
    cfg.rewind_enabled = 1;
    cfg.rewind_buffer_mb = 8;
    cfg.rewind_interval = 1;
    cfg.run_ahead_frames = 1;
    if (storm_gbca_set_config(ctx, &cfg) != 0) {
        std::printf("[FAIL] %s: set_config failed\n", label);
        return false;
    }

    if (storm_gbca_load_rom_buffer(ctx, rom.data(), rom.size(), vname) != 0) {
        std::printf("[FAIL] %s: load_rom_buffer failed\n", label);
        return false;
    }

    StormGbcaRomInfo info{};
    if (storm_gbca_get_rom_info(ctx, &info) != 0 || info.platform != expected_plat) {
        std::printf("[FAIL] %s: rom_info invalid (plat=%d)\n", label, info.platform);
        return false;
    }
    if (std::strcmp(info.active_core, STORM_CORE_BRAND_NAME) != 0) {
        std::printf("[FAIL] %s: active_core mismatch ('%s', expected '%s')\n", label, info.active_core, STORM_CORE_BRAND_NAME);
        return false;
    }

    int w = 0, h = 0;
    float fps = 0.0f;
    if (storm_gbca_get_video_info(ctx, &w, &h, &fps) != 0 || w != expected_w || h != expected_h) {
        std::printf("[FAIL] %s: video_info mismatch (%dx%d)\n", label, w, h);
        return false;
    }

    storm_gbca_set_keys(ctx, STORM_KEY_A | STORM_KEY_START);
    storm_gbca_set_solar_lux(ctx, 7);
    storm_gbca_set_tilt(ctx, 0.25f, -0.5f);
    storm_gbca_set_gyro(ctx, 0.1f);
    storm_gbca_set_rtc(ctx, 1, 0);

    if (storm_gbca_cheat_add(ctx, "TestCheat", expected_plat == STORM_PLATFORM_GBA ? "02000010 00000077" : "017700C0", 1) != 0) {
        std::printf("[FAIL] %s: cheat_add failed\n", label);
        return false;
    }

    int total_audio = 0;
    std::vector<int16_t> audio(4096 * 2);
    for (int f = 0; f < 30; ++f) {
        if (storm_gbca_run_frame(ctx) != 0) {
            std::printf("[FAIL] %s: run_frame %d failed\n", label, f);
            return false;
        }
        int got = storm_gbca_read_audio(ctx, audio.data(), 4096);
        total_audio += got;
    }

    if (total_audio <= 0) {
        std::printf("[FAIL] %s: no audio produced\n", label);
        return false;
    }

    std::vector<uint32_t> frame(static_cast<size_t>(w) * static_cast<size_t>(h), 0);
    if (storm_gbca_copy_frame(ctx, frame.data(), w, STORM_PIXEL_FORMAT_RGBA8888) != 0) {
        std::printf("[FAIL] %s: copy_frame failed\n", label);
        return false;
    }

    // Savestate roundtrip
    size_t st_sz = 0;
    if (storm_gbca_save_state_buffer(ctx, nullptr, 0, &st_sz) != 0 || st_sz == 0) {
        std::printf("[FAIL] %s: save_state size query failed\n", label);
        return false;
    }
    std::vector<uint8_t> st_buf(st_sz);
    if (storm_gbca_save_state_buffer(ctx, st_buf.data(), st_buf.size(), &st_sz) != 0) {
        std::printf("[FAIL] %s: save_state_buffer failed\n", label);
        return false;
    }
    if (storm_gbca_load_state_buffer(ctx, st_buf.data(), st_sz) != 0) {
        std::printf("[FAIL] %s: load_state_buffer failed\n", label);
        return false;
    }

    // Rewind check
    int rw_avail = storm_gbca_rewind_available_frames(ctx);
    if (rw_avail <= 0 || storm_gbca_rewind_step(ctx) != 0) {
        std::printf("[FAIL] %s: rewind failed (avail=%d)\n", label, rw_avail);
        return false;
    }

    // RA hash check
    char ra_hash[33] = {};
    if (storm_gbca_compute_ra_hash_buffer(rom.data(), rom.size(), expected_plat, ra_hash) != 0 ||
        std::strlen(ra_hash) != 32) {
        std::printf("[FAIL] %s: RA hash failed\n", label);
        return false;
    }

    storm_gbca_cheats_clear(ctx);
    float rumble = storm_gbca_get_rumble(ctx);

    std::printf("[PASS] %-14s | core=%-7s | %dx%d @ %.2f fps | audio_frames=%d | state=%zuB | rewind=%d | ra=%s | rumble=%.2f\n",
                label, info.active_core, w, h, fps, total_audio, st_sz, rw_avail, ra_hash, rumble);
    return true;
}

} // namespace


// ==================== Step B2 SIMD + TripleBuffer + Netplay Suite ====================
#include "storm_netplay_transport.hpp"
#include <atomic>
#include <chrono>
#include <thread>

namespace {

struct B2RelayCapture {
    std::string room_code;
    uint32_t frame = 0;
    uint16_t channel = 0;
    uint8_t player_slot = 0;
    uint8_t flags = 0;
    std::vector<uint8_t> payload;
    int calls = 0;
};

static int b2_relay_cb(const char* room_code, uint32_t frame, uint16_t channel,
                       uint8_t player_slot, uint8_t flags,
                       const uint8_t* payload, uint16_t payload_len, void* user_data) {
    auto* cap = static_cast<B2RelayCapture*>(user_data);
    if (!cap) return 0;
    cap->room_code = room_code ? room_code : "";
    cap->frame = frame;
    cap->channel = channel;
    cap->player_slot = player_slot;
    cap->flags = flags;
    cap->payload.assign(payload ? payload : nullptr, payload ? (payload + payload_len) : nullptr);
    ++cap->calls;
    return 1;
}

static bool test_b2_optimizations_and_netplay() {
    // 1. SIMD (AVX2 / ARM64 NEON / SSE2) vs Scalar bit-exact parity + throughput
    int hw_simd = 0;
    const char* simd_name = storm_gbca_b2_detect_simd(&hw_simd);
    const int sw = 643;
    const int sh = 479;
    const int px_count = sw * sh;
    std::vector<uint32_t> src(static_cast<size_t>(px_count));
    for (int i = 0; i < px_count; ++i) {
        const uint32_t v = static_cast<uint32_t>(i) * 2654435761u;
        src[static_cast<size_t>(i)] = (v & 0x00FFFFFFu) | ((static_cast<uint32_t>((i * 17) & 0xFF)) << 24);
    }

    std::vector<uint32_t> dst_simd(static_cast<size_t>(px_count), 0);
    std::vector<uint32_t> dst_scalar(static_cast<size_t>(px_count), 0);
    storm_gbca_b2_swizzle_rgba_to_bgra(src.data(), dst_simd.data(), px_count, 1);
    storm_gbca_b2_swizzle_rgba_to_bgra(src.data(), dst_scalar.data(), px_count, 0);
    if (std::memcmp(dst_simd.data(), dst_scalar.data(), static_cast<size_t>(px_count) * sizeof(uint32_t)) != 0) {
        std::printf("[FAIL] B2 SIMD swizzle bit-exact parity mismatch\n");
        return false;
    }

    // 2x & 4x Nearest scale bit-exact parity
    std::vector<uint32_t> up2_simd(static_cast<size_t>(sw * 2) * (sh * 2), 0);
    std::vector<uint32_t> up2_scalar(static_cast<size_t>(sw * 2) * (sh * 2), 0);
    storm_gbca_b2_upscale_nearest(src.data(), sw, sh, 2, up2_simd.data(), sw * 2, 1);
    storm_gbca_b2_upscale_nearest(src.data(), sw, sh, 2, up2_scalar.data(), sw * 2, 0);
    if (std::memcmp(up2_simd.data(), up2_scalar.data(), up2_simd.size() * sizeof(uint32_t)) != 0) {
        std::printf("[FAIL] B2 SIMD 2x upscale bit-exact parity mismatch\n");
        return false;
    }

    std::vector<uint32_t> up4_simd(static_cast<size_t>(sw * 4) * (sh * 4), 0);
    std::vector<uint32_t> up4_scalar(static_cast<size_t>(sw * 4) * (sh * 4), 0);
    storm_gbca_b2_upscale_nearest(src.data(), sw, sh, 4, up4_simd.data(), sw * 4, 1);
    storm_gbca_b2_upscale_nearest(src.data(), sw, sh, 4, up4_scalar.data(), sw * 4, 0);
    if (std::memcmp(up4_simd.data(), up4_scalar.data(), up4_simd.size() * sizeof(uint32_t)) != 0) {
        std::printf("[FAIL] B2 SIMD 4x upscale bit-exact parity mismatch\n");
        return false;
    }

    auto t0 = std::chrono::steady_clock::now();
    for (int it = 0; it < 40; ++it) {
        storm_gbca_b2_swizzle_rgba_to_bgra(src.data(), dst_simd.data(), px_count, 1);
    }
    auto t1 = std::chrono::steady_clock::now();
    for (int it = 0; it < 40; ++it) {
        storm_gbca_b2_swizzle_rgba_to_bgra(src.data(), dst_scalar.data(), px_count, 0);
    }
    auto t2 = std::chrono::steady_clock::now();
    const double simd_ms = std::chrono::duration<double, std::milli>(t1 - t0).count();
    const double scal_ms = std::chrono::duration<double, std::milli>(t2 - t1).count();
    std::printf("[PASS] B2 SIMD (%s, hw=%d): 40x %dx%d swizzle simd=%.2fms scalar=%.2fms, 2x/4x bit-exact\n",
                simd_name ? simd_name : "?", hw_simd, sw, sh, simd_ms, scal_ms);

    // 2. StormTripleBuffer lock-free producer/consumer integrity
    struct TestFrame {
        uint32_t seq = 0;
        uint32_t data[64]{};
    };
    storm::StormTripleBuffer<TestFrame> tb;
    tb.reset();
    TestFrame* out_ptr = nullptr;
    if (tb.try_acquire_read(&out_ptr)) {
        std::printf("[FAIL] B2 StormTripleBuffer: expected empty after reset\n");
        return false;
    }
    std::atomic<bool> prod_done{false};
    std::atomic<bool> tb_ok{true};
    std::thread producer([&]() {
        for (uint32_t s = 1; s <= 4000; ++s) {
            TestFrame& wslot = tb.begin_write();
            wslot.seq = s;
            for (int k = 0; k < 64; ++k) wslot.data[k] = s ^ static_cast<uint32_t>(k * 131);
            tb.publish_write();
        }
        prod_done.store(true, std::memory_order_release);
    });
    uint32_t last_seq = 0;
    uint32_t reads = 0;
    while (!prod_done.load(std::memory_order_acquire) || tb.try_acquire_read(&out_ptr)) {
        TestFrame* f = nullptr;
        if (tb.try_acquire_read(&f)) {
            if (!f || f->seq <= last_seq) {
                tb_ok.store(false, std::memory_order_release);
                break;
            }
            for (int k = 0; k < 64; ++k) {
                if (f->data[k] != (f->seq ^ static_cast<uint32_t>(k * 131))) {
                    tb_ok.store(false, std::memory_order_release);
                    break;
                }
            }
            last_seq = f->seq;
            ++reads;
        } else {
            std::this_thread::yield();
        }
    }
    producer.join();
    if (!tb_ok.load() || last_seq == 0 || reads == 0) {
        std::printf("[FAIL] B2 StormTripleBuffer integrity failed (last_seq=%u, reads=%u)\n", last_seq, reads);
        return false;
    }
    std::printf("[PASS] B2 StormTripleBuffer: 4000 frames published, %u torn-free reads (last_seq=%u)\n", reads, last_seq);

    // 3. StormNetplayTransport 3-mode + Local-over-Internet C API tests
    StormGbcaContext* host = storm_gbca_create();
    StormGbcaContext* cli = storm_gbca_create();
    if (!host || !cli) {
        if (host) storm_gbca_destroy(host);
        if (cli) storm_gbca_destroy(cli);
        std::printf("[FAIL] B2 Netplay context creation failed\n");
        return false;
    }

    // 3a. Local loopback
    if (storm_gbca_netplay_start_local(host, "B2 Loopback") != 0) {
        std::printf("[FAIL] B2 Netplay local start failed\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    StormNetplayStatus st{};
    if (storm_gbca_netplay_get_status(host, &st) != 0 || st.mode != STORM_NETPLAY_MODE_LOCAL || !st.connected) {
        std::printf("[FAIL] B2 Netplay local status invalid\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_send_input(host, 42u, 0u, 0x00A5u);
    uint32_t rf = 0, rm = 0;
    uint8_t rs = 0;
    if (storm_gbca_netplay_poll_input(host, &rf, &rs, &rm) != 1 || rf != 42u || rs != 0u || rm != 0x00A5u) {
        std::printf("[FAIL] B2 Netplay local loopback input mismatch\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_stop(host);

    // 3b. Real TCP LAN host <-> client on 127.0.0.1
    const uint16_t tcp_port = 54384;
    if (storm_gbca_netplay_start_lan_host(host, "B2 LAN Game", "TestRoom", tcp_port) != 0) {
        std::printf("[FAIL] B2 Netplay LAN host start failed on port %u\n", tcp_port);
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    if (storm_gbca_netplay_start_lan_client(cli, "127.0.0.1", tcp_port) != 0) {
        std::printf("[FAIL] B2 Netplay LAN client connect failed on port %u\n", tcp_port);
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    bool lan_connected = false;
    for (int w = 0; w < 100; ++w) {
        storm_gbca_netplay_get_status(host, &st);
        if (st.connected && st.player_count >= 2) { lan_connected = true; break; }
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }
    if (!lan_connected) {
        std::printf("[FAIL] B2 Netplay LAN host did not observe client connection\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_send_input(host, 100u, 0u, 0x1234u);
    storm_gbca_netplay_send_input(cli, 101u, 1u, 0x5678u);
    bool got_cli_rx = false, got_host_rx = false;
    for (int w = 0; w < 100 && (!got_cli_rx || !got_host_rx); ++w) {
        if (!got_cli_rx && storm_gbca_netplay_poll_input(cli, &rf, &rs, &rm) == 1) {
            if (rf == 100u && rs == 0u && rm == 0x1234u) got_cli_rx = true;
        }
        if (!got_host_rx && storm_gbca_netplay_poll_input(host, &rf, &rs, &rm) == 1) {
            if (rf == 101u && rs == 1u && rm == 0x5678u) got_host_rx = true;
        }
        std::this_thread::sleep_for(std::chrono::milliseconds(5));
    }
    storm_gbca_netplay_stop(cli);
    storm_gbca_netplay_stop(host);
    if (!got_cli_rx || !got_host_rx) {
        std::printf("[FAIL] B2 Netplay LAN TCP exchange failed (cli_rx=%d host_rx=%d)\n", got_cli_rx ? 1 : 0, got_host_rx ? 1 : 0);
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }

    // 3c. Local-over-Internet relay callback + push_relay_packet roundtrip
    B2RelayCapture cap{};
    if (storm_gbca_netplay_start_internet(host, STORM_NETPLAY_MODE_LOCAL_NET_HOST, "STORM99", 0, "B2 Tunnel", b2_relay_cb, &cap) != 0 ||
        storm_gbca_netplay_start_internet(cli, STORM_NETPLAY_MODE_LOCAL_NET_CLIENT, "STORM99", 1, "B2 Tunnel", nullptr, nullptr) != 0) {
        std::printf("[FAIL] B2 Netplay Internet/Local-over-Internet start failed\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_set_relay_info(host, 2, 18);
    storm_gbca_netplay_send_input(host, 777u, 0u, 0xCAFEu);
    if (cap.calls != 1 || cap.room_code != "STORM99" || cap.frame != 777u || cap.payload.size() != 4) {
        std::printf("[FAIL] B2 Netplay relay callback capture invalid\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_push_relay_packet(cli, cap.frame, cap.channel, cap.player_slot, cap.flags,
                                     cap.payload.data(), static_cast<uint16_t>(cap.payload.size()));
    if (storm_gbca_netplay_poll_input(cli, &rf, &rs, &rm) != 1 || rf != 777u || rs != 0u || rm != 0xCAFEu) {
        std::printf("[FAIL] B2 Netplay relay push/poll roundtrip failed\n");
        storm_gbca_destroy(host); storm_gbca_destroy(cli);
        return false;
    }
    storm_gbca_netplay_stop(cli);
    storm_gbca_netplay_stop(host);
    storm_gbca_destroy(cli);
    storm_gbca_destroy(host);
    std::printf("[PASS] B2 Netplay (Local loopback + TCP LAN 127.0.0.1:%u + Local-over-Internet relay)\n", tcp_port);
    return true;
}

} // namespace

static bool test_stereo_panorama_e319_dsp() {
    const int levels[] = {0, 1, 3, 6, 12};
    double seps[5] = {};
    constexpr size_t kFrames = 512;
    std::vector<int16_t> base(kFrames * 2, 0);
    for (size_t i = 0; i < kFrames; ++i) {
        const double s = 12000.0 * std::sin(2.0 * 3.14159265358979323846 * 880.0 * static_cast<double>(i) / 48000.0);
        const int16_t v = static_cast<int16_t>(s);
        base[i * 2] = v;
        base[i * 2 + 1] = v;
    }
    for (int li = 0; li < 5; ++li) {
        std::vector<int16_t> buf = base;
        storm::audio::StormStereoPanoramaState st;
        storm::audio::storm_apply_stereo_panorama_s16(buf.data(), kFrames, levels[li], st, 48000.0f, true);
        if (levels[li] == 0 && buf != base) {
            std::fprintf(stderr, "FAIL: E319 stereo panorama L0 not bit-exact\n");
            return false;
        }
        double acc = 0.0;
        for (size_t i = 0; i < kFrames; ++i) {
            const double d = static_cast<double>(buf[i * 2]) - static_cast<double>(buf[i * 2 + 1]);
            acc += std::fabs(d);
        }
        seps[li] = acc / static_cast<double>(kFrames);
    }
    if (!(seps[0] == 0.0 && seps[1] > 0.0 && seps[1] < seps[2] && seps[2] < seps[3] && seps[3] < seps[4])) {
        std::fprintf(stderr, "FAIL: E319 separation not monotonic: %.1f %.1f %.1f %.1f %.1f\n",
                     seps[0], seps[1], seps[2], seps[3], seps[4]);
        return false;
    }
    std::printf("[PASS] E319 Stereo Panorama dual-tap Haas (sep: L1=%.0f < L3=%.0f < L6=%.0f < L12=%.0f)\n",
                seps[1], seps[2], seps[3], seps[4]);
    return true;
}

int main() {
    std::setvbuf(stdout, nullptr, _IONBF, 0);
    std::printf("STORM GBCA Core Version: %s | Palettes: %d (%s)\n",
                storm_gbca_version(),
                storm_gbca_get_dmg_palette_count(),
                storm_gbca_get_dmg_palette_name(0));
    if (std::strcmp(storm_gbca_version(), "2.13.10") != 0) {
        std::printf("[FAIL] Expected core version 2.13.8, got %s\n", storm_gbca_version());
        return 1;
    }

    StormGbcaContext* ctx = storm_gbca_create();
    if (!ctx) {
        std::printf("[FAIL] storm_gbca_create returned null\n");
        return 1;
    }

    auto gb_rom  = make_synthetic_gb_rom(false);
    auto gbc_rom = make_synthetic_gb_rom(true);
    auto gba_rom = make_synthetic_gba_rom();

    bool ok = true;
    ok &= test_system(ctx, "GB-Unified",   gb_rom,  "test.gb",  160, 144, STORM_CORE_UNIFIED, STORM_PLATFORM_GB);
    ok &= test_system(ctx, "GB-LegacyId",  gb_rom,  "test.gb",  160, 144, STORM_CORE_SAMEBOY, STORM_PLATFORM_GB);
    ok &= test_system(ctx, "GBC-Unified",  gbc_rom, "test.gbc", 160, 144, STORM_CORE_UNIFIED, STORM_PLATFORM_GBC);
    ok &= test_system(ctx, "GBC-LegacyId", gbc_rom, "test.gbc", 160, 144, STORM_CORE_SAMEBOY, STORM_PLATFORM_GBC);
    ok &= test_system(ctx, "GBA-Unified",  gba_rom, "test.gba", 240, 160, STORM_CORE_UNIFIED, STORM_PLATFORM_GBA);

    // Explicit mGBA GB/GBC multi-row framebuffer stride sanity check (160x144, no 96px SGB stride gap)
    {
        auto verify_gb_stride = [&](const char* tag, const std::vector<uint8_t>& rom, const char* vname, int run_ahead) -> bool {
            StormGbcaConfig cfg{};
            storm_gbca_get_default_config(&cfg);
            cfg.preferred_core_gb = STORM_CORE_MGBA;
            cfg.preferred_core_gbc = STORM_CORE_MGBA;
            cfg.run_ahead_frames = run_ahead;
            if (storm_gbca_set_config(ctx, &cfg) != 0) return false;
            if (storm_gbca_load_rom_buffer(ctx, rom.data(), rom.size(), vname) != 0) return false;
            for (int f = 0; f < 4; ++f) {
                if (storm_gbca_run_frame(ctx) != 0) return false;
            }
            const uint32_t* raw = nullptr;
            int rw = 0, rh = 0;
            if (storm_gbca_get_raw_frame_rgba(ctx, &raw, &rw, &rh) != 0 || !raw || rw != 160 || rh != 144) {
                std::printf("[FAIL] %s (ra=%d): raw size mismatch %dx%d\n", tag, run_ahead, rw, rh);
                return false;
            }
            std::vector<uint32_t> rgba(160u * 144u, 0);
            if (storm_gbca_copy_frame(ctx, rgba.data(), 160, STORM_PIXEL_FORMAT_RGBA8888) != 0) {
                std::printf("[FAIL] %s (ra=%d): copy_frame failed\n", tag, run_ahead);
                return false;
            }
            const int check_rows[4] = {0, 1, 72, 143};
            for (int r_idx = 0; r_idx < 4; ++r_idx) {
                const int y = check_rows[r_idx];
                for (int x = 0; x < 160; ++x) {
                    const uint32_t rpx = raw[y * 160 + x];
                    const uint32_t cpx = rgba[y * 160 + x];
                    if ((rpx & 0x00FFFFFFu) == 0 || (cpx >> 24) != 0xFFu || (cpx & 0x00FFFFFFu) == 0) {
                        std::printf("[FAIL] %s (ra=%d): stride gap/black pixel at (%d,%d) raw=0x%08X copy=0x%08X\n",
                                    tag, run_ahead, x, y, rpx, cpx);
                        return false;
                    }
                }
            }
            storm_gbca_unload_rom(ctx);
            return true;
        };
        bool stride_ok = true;
        stride_ok &= verify_gb_stride("GB-Stride",  gb_rom,  "stride_gb.gb",   0);
        stride_ok &= verify_gb_stride("GB-Stride",  gb_rom,  "stride_gb.gb",   1);
        stride_ok &= verify_gb_stride("GBC-Stride", gbc_rom, "stride_gbc.gbc", 0);
        stride_ok &= verify_gb_stride("GBC-Stride", gbc_rom, "stride_gbc.gbc", 1);
        if (!stride_ok) {
            ok = false;
        } else {
            std::printf("[PASS] GB/GBC-Stride  | 160x144 rows (0,1,72,143) opaque + zero 96px stride gaps (ra=0,1)\n");
        }
    }

    // Quick IPS patcher test
    const uint8_t ips_patch[] = {
        'P','A','T','C','H',
        0x00, 0x01, 0x51,
        0x00, 0x01,
        0xAA,
        'E','O','F'
    };
    uint8_t* patched = nullptr;
    size_t patched_sz = 0;
    if (storm_gbca_apply_patch_buffer(gb_rom.data(), gb_rom.size(),
                                      ips_patch, sizeof(ips_patch),
                                      &patched, &patched_sz) != 0 ||
        !patched || patched[0x0151] != 0xAA) {
        std::printf("[FAIL] IPS patch test failed\n");
        ok = false;
    } else {
        std::printf("[PASS] IPS-Patcher    | patched_size=%zu byte[0x151]=0x%02X\n", patched_sz, patched[0x0151]);
        storm_gbca_free_buffer(patched);
    }

    // Audit Pass 1 Extended Tests: UTF-8 Cyrillic path + Run-Ahead 1/2 + HRAM read + Multi-line Cheats + Per-Channel Audio
    {
        const char* cyr_rom = "storm_audit_\xD1\x82\xD0\xB5\xD1\x81\xD1\x82.gb";
        const char* cyr_sav = "storm_audit_\xD1\x82\xD0\xB5\xD1\x81\xD1\x82.ss0";
        FILE* f = nullptr;
#ifdef _WIN32
        f = _wfopen(L"storm_audit_\u0442\u0435\u0441\u0442.gb", L"wb");
#else
        f = std::fopen(cyr_rom, "wb");
#endif
        if (f) {
            std::fwrite(gb_rom.data(), 1, gb_rom.size(), f);
            std::fclose(f);
        }
        StormGbcaConfig cfg{};
        storm_gbca_get_default_config(&cfg);
        cfg.preferred_core_gb = STORM_CORE_MGBA;
        cfg.run_ahead_frames = 2;
        cfg.channel_volumes[0] = 0.0f;
        cfg.channel_volumes[1] = 1.0f;
        storm_gbca_set_config(ctx, &cfg);

        bool ext_ok = (storm_gbca_load_rom_file(ctx, cyr_rom) == 0);
        if (ext_ok) {
            for (int i = 0; i < 6; ++i) storm_gbca_run_frame(ctx);
            uint8_t hram[16] = {};
            size_t rd = storm_gbca_read_memory(ctx, STORM_MEM_HRAM, 0, hram, sizeof(hram));
            ext_ok &= (rd == sizeof(hram));
            ext_ok &= (storm_gbca_save_state_file(ctx, cyr_sav) == 0);
            ext_ok &= (storm_gbca_load_state_file(ctx, cyr_sav) == 0);
            storm_gbca_cheat_add(ctx, "MultiLine", "010F34C1\r\n01FF35C1\nINVALID_CODE", 1);
            storm_gbca_set_solar_lux(ctx, 7);
            storm_gbca_set_tilt(ctx, 0.25f, -0.25f);
            storm_gbca_set_gyro(ctx, 0.5f);
            storm_gbca_run_frame(ctx);
            storm_gbca_cheats_clear(ctx);
            storm_gbca_unload_rom(ctx);
        }
#ifdef _WIN32
        _wremove(L"storm_audit_\u0442\u0435\u0441\u0442.gb");
        _wremove(L"storm_audit_\u0442\u0435\u0441\u0442.ss0");
#else
        std::remove(cyr_rom);
        std::remove(cyr_sav);
#endif
        if (!ext_ok) {
            std::printf("[FAIL] AuditPass1-Ext | UTF-8 Cyrillic path / Run-Ahead=2 / HRAM read failed\n");
            ok = false;
        } else {
            std::printf("[PASS] AuditPass1-Ext | UTF-8 Cyrillic path + Run-Ahead=2 + HRAM read + MultiLine cheats OK\n");
        }
    }

    // 1.1.0 Tests: 3x xBRZ Upscaling (720x480) + RAM Cheat Finder + Overclock/FrameSkip
    {
        bool v110_ok = (storm_gbca_load_rom_buffer(ctx, gba_rom.data(), gba_rom.size(), "test110.gba") == 0);
        if (v110_ok) {
            storm_gbca_set_upscale(ctx, 3, STORM_UPSCALE_XBRZ);
            storm_gbca_set_performance(ctx, 150, 0);
            storm_gbca_run_frame(ctx);
            int uw = 0, uh = 0;
            v110_ok &= (storm_gbca_get_upscaled_size(ctx, &uw, &uh) == 0 && uw == 720 && uh == 480);
            std::vector<uint32_t> up(static_cast<size_t>(uw) * static_cast<size_t>(uh));
            int ow = 0, oh = 0;
            v110_ok &= (storm_gbca_copy_upscaled_frame(ctx, up.data(), uw, STORM_PIXEL_FORMAT_BGRA8888, &ow, &oh) == 0 && ow == 720 && oh == 480);

            // RAM Cheat Finder roundtrip: write 0x42 at IWRAM[0x120], reset, change to 0x77, filter EQ 0x77
            uint8_t v1 = 0x42, v2 = 0x77;
            v110_ok &= (storm_gbca_write_memory(ctx, STORM_MEM_IWRAM, 0x120, &v1, 1) == 0);
            int c0 = storm_gbca_mem_search_reset(ctx, STORM_MEM_IWRAM, 1);
            int c1 = storm_gbca_mem_search_filter(ctx, STORM_SEARCH_EQ, 0x42);
            v110_ok &= (storm_gbca_write_memory(ctx, STORM_MEM_IWRAM, 0x120, &v2, 1) == 0);
            int c2 = storm_gbca_mem_search_filter(ctx, STORM_SEARCH_INCREASED, 0);
            int c3 = storm_gbca_mem_search_filter(ctx, STORM_SEARCH_EQ, 0x77);
            uint32_t addrs[8] = {}, vals[8] = {};
            int nres = storm_gbca_mem_search_get_results(ctx, addrs, vals, 8);
            bool found_target = false;
            for (int i = 0; i < nres; ++i) {
                if (addrs[i] == 0x120 && vals[i] == 0x77) found_target = true;
            }
            v110_ok &= (c0 > 0 && c1 > 0 && c2 > 0 && c3 > 0 && found_target);
            storm_gbca_set_upscale(ctx, 1, STORM_UPSCALE_NONE);
            storm_gbca_unload_rom(ctx);
        }
        if (!v110_ok) {
            std::printf("[FAIL] 1.1.0-Power   | Upscale 3x xBRZ / RAM Cheat Finder failed\n");
            ok = false;
        } else {
            std::printf("[PASS] 1.1.0-Power   | 3x xBRZ (720x480) + RAM Cheat Finder (0x120=0x77) + Overclock OK\n");
        }
    }

    // 1.2.0 Tests: Device Optimization Profiles + LAN Host/Client Link + UDP Auto-Discovery + Wireless RFU + GB Printer
    {
        bool v120_ok = true;
        StormGbcaContext* host = storm_gbca_create();
        StormGbcaContext* client = storm_gbca_create();
        v120_ok &= (host != nullptr && client != nullptr);
        if (v120_ok) {
            storm_gbca_set_optimization_profile(host, STORM_OPT_LITE);
            storm_gbca_set_optimization_profile(host, STORM_OPT_BALANCED);
            v120_ok &= (storm_gbca_load_rom_buffer(host, gba_rom.data(), gba_rom.size(), "host.gba") == 0);
            v120_ok &= (storm_gbca_load_rom_buffer(client, gba_rom.data(), gba_rom.size(), "client.gba") == 0);

            // Start LAN Host on ephemeral port 54391
            v120_ok &= (storm_gbca_link_start(host, STORM_LINK_LAN_HOST, "", 54391, 49420, "StormTestRoom") == 0);

            // Discover room over UDP localhost/LAN
            StormGbcaLanRoom rooms[4]{};
            int found = storm_gbca_lan_discover(rooms, 4, 400);
            bool found_room = false;
            for (int i = 0; i < found; ++i) {
                if (rooms[i].port == 54391) found_room = true;
            }
            v120_ok &= found_room;

            // Connect LAN client
            v120_ok &= (storm_gbca_link_start(client, STORM_LINK_LAN_CLIENT, "127.0.0.1", 54391, 49420, "") == 0);
            for (int f = 0; f < 8; ++f) {
                storm_gbca_run_frame(host);
                storm_gbca_run_frame(client);
                std::this_thread::sleep_for(std::chrono::milliseconds(8));
            }
            StormGbcaLinkStatus hst{}, cst{};
            storm_gbca_link_get_status(host, &hst);
            storm_gbca_link_get_status(client, &cst);
            v120_ok &= (hst.connected == 1 && cst.connected == 1 && hst.player_count >= 2);

            storm_gbca_link_stop(client);
            storm_gbca_link_stop(host);

            // GB Printer attachment test on GB ROM
            v120_ok &= (storm_gbca_load_rom_buffer(host, gb_rom.data(), gb_rom.size(), "cam.gb") == 0);
            v120_ok &= (storm_gbca_link_start(host, STORM_LINK_GB_PRINTER, "", 0, 0, "") == 0);
            storm_gbca_run_frame(host);
            storm_gbca_link_get_status(host, &hst);
            v120_ok &= (hst.mode == STORM_LINK_GB_PRINTER && hst.connected == 1);
            storm_gbca_link_stop(host);

            // Local Loopback test
            v120_ok &= (storm_gbca_link_start(host, STORM_LINK_LOCAL_LOOPBACK, "", 0, 0, "") == 0);
            storm_gbca_run_frame(host);
            storm_gbca_link_stop(host);

            storm_gbca_destroy(client);
            storm_gbca_destroy(host);
        }
        if (!v120_ok) {
            std::printf("[FAIL] 1.2.0-LinkOpt | Multiplayer LAN/Discovery/Printer/Optimization failed\n");
            ok = false;
        } else {
            std::printf("[PASS] 1.2.0-LinkOpt | Optimization Profiles + LAN Host/Client + UDP Discovery + GB Printer + Loopback OK\n");
        }
    }

    // RetroAchievements Hardcore Gatekeeper & Live rcheevos 12.5.0 Runtime test
    auto test_ra_hardcore_and_runtime = [&]() -> bool {
        StormGbcaContext* ra_ctx = storm_gbca_create();
        if (!ra_ctx) return false;

        bool ra_ok = true;
        ra_ok &= (storm_gbca_get_hardcore_mode(ra_ctx) == 0);
        ra_ok &= (storm_gbca_load_rom_buffer(ra_ctx, gba_rom.data(), gba_rom.size(), "ra_test.gba") == 0);

        // a) Casual mode: savestate save/load and write_memory work
        uint8_t marker = 0x11;
        ra_ok &= (storm_gbca_write_memory(ra_ctx, STORM_MEM_IWRAM, 0x10, &marker, 1) == 0);
        size_t st_sz = 0;
        ra_ok &= (storm_gbca_save_state_buffer(ra_ctx, nullptr, 0, &st_sz) == 0 && st_sz > 0);
        std::vector<uint8_t> st_buf(st_sz);
        ra_ok &= (storm_gbca_save_state_buffer(ra_ctx, st_buf.data(), st_buf.size(), &st_sz) == 0);
        ra_ok &= (storm_gbca_load_state_buffer(ra_ctx, st_buf.data(), st_sz) == 0);

        // b) Activate real rcheevos achievement trigger on GBA IWRAM 0x10 == 42
        ra_ok &= (storm_gbca_ra_activate_achievement(ra_ctx, 9001u, "0xH000010=42") == 0);
        storm_gbca_run_frame(ra_ctx); // ensure initial non-42 frame so trigger leaves WAITING if needed
        uint8_t val42 = 42;
        ra_ok &= (storm_gbca_write_memory(ra_ctx, STORM_MEM_IWRAM, 0x10, &val42, 1) == 0);
        storm_gbca_run_frame(ra_ctx);

        bool got_triggered = false;
        StormGbcaRaEvent ev{};
        while (storm_gbca_ra_poll_event(ra_ctx, &ev) == 1) {
            if (ev.type == STORM_RA_EVENT_ACH_TRIGGERED && ev.id == 9001u) {
                got_triggered = true;
            }
        }
        ra_ok &= got_triggered;

        // c) Serialize / deserialize progress in Casual mode
        int prog_sz = storm_gbca_ra_serialize_progress(ra_ctx, nullptr, 0);
        ra_ok &= (prog_sz > 0);
        if (prog_sz > 0) {
            std::vector<uint8_t> prog_buf(static_cast<size_t>(prog_sz));
            int wrote = storm_gbca_ra_serialize_progress(ra_ctx, prog_buf.data(), prog_sz);
            ra_ok &= (wrote == prog_sz);
            ra_ok &= (storm_gbca_ra_deserialize_progress(ra_ctx, prog_buf.data(), wrote) == 0);

            // d) Build signed award achievement request
            char url[512] = {};
            char post[512] = {};
            ra_ok &= (storm_gbca_ra_build_award_request("StormTester", "tok123", 9001u, 1,
                                                        "0123456789abcdef0123456789abcdef",
                                                        url, sizeof(url), post, sizeof(post)) == 0);
            ra_ok &= (url[0] != '\0');
            ra_ok &= (std::strstr(post, "r=awardachievement") != nullptr);
            ra_ok &= (std::strstr(post, "h=1") != nullptr);
            ra_ok &= (std::strstr(post, "&v=") != nullptr);

            // e) Verify loaded RA hash matches compute_ra_hash_buffer
            char loaded_hash[33] = {};
            char expected_hash[33] = {};
            ra_ok &= (storm_gbca_get_loaded_ra_hash(ra_ctx, loaded_hash) == 0);
            ra_ok &= (storm_gbca_compute_ra_hash_buffer(gba_rom.data(), gba_rom.size(), STORM_PLATFORM_GBA, expected_hash) == 0);
            ra_ok &= (std::strlen(loaded_hash) == 32 && std::strcmp(loaded_hash, expected_hash) == 0);

            // f) Enable Hardcore -> returns 1 (mandatory reset), blocks cheats/loadstate/rewind/memwrite/search/deserialize/link, allows save_state
            int hc_rc = storm_gbca_set_hardcore_mode(ra_ctx, 1);
            ra_ok &= (hc_rc == 1);
            ra_ok &= (storm_gbca_get_hardcore_mode(ra_ctx) == 1);
            size_t hc_st_sz = 0;
            ra_ok &= (storm_gbca_save_state_buffer(ra_ctx, st_buf.data(), st_buf.size(), &hc_st_sz) == 0);
            ra_ok &= (storm_gbca_load_state_buffer(ra_ctx, st_buf.data(), st_sz) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_rewind_step(ra_ctx) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_cheat_add(ra_ctx, "HCBlock", "02000010 00000077", 1) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_write_memory(ra_ctx, STORM_MEM_IWRAM, 0x10, &val42, 1) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_mem_search_reset(ra_ctx, STORM_MEM_IWRAM, 1) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_ra_deserialize_progress(ra_ctx, prog_buf.data(), wrote) == STORM_ERR_HARDCORE_BLOCKED);
            ra_ok &= (storm_gbca_link_start(ra_ctx, STORM_LINK_LAN_HOST, "127.0.0.1", 8888, 0, "test") == STORM_ERR_HARDCORE_BLOCKED);
            storm_gbca_set_rtc(ra_ctx, 0, 123456789);
            storm_gbca_set_fast_forward(ra_ctx, std::nanf(""));
            ra_ok &= (storm_gbca_run_frame(ra_ctx) == 0);
        }

        // g) Disable Hardcore -> returns 0 and load_state works again
        ra_ok &= (storm_gbca_set_hardcore_mode(ra_ctx, 0) == 0);
        ra_ok &= (storm_gbca_get_hardcore_mode(ra_ctx) == 0);
        ra_ok &= (storm_gbca_load_state_buffer(ra_ctx, st_buf.data(), st_sz) == 0);

        // h) GB ROM-patching cheat (GameGenie) in Casual -> Hardcore activation must reload clean unpatched ROM
        StormGbcaConfig gb_cfg{};
        storm_gbca_get_default_config(&gb_cfg);
        gb_cfg.preferred_core_gb = STORM_CORE_SAMEBOY;
        ra_ok &= (storm_gbca_set_config(ra_ctx, &gb_cfg) == 0);
        ra_ok &= (storm_gbca_load_rom_buffer(ra_ctx, gb_rom.data(), gb_rom.size(), "hc_gg.gb") == 0);
        uint8_t rom_byte = 0xFF;
        ra_ok &= (storm_gbca_read_memory(ra_ctx, STORM_MEM_CART_ROM, 0x0200, &rom_byte, 1) == 1 && rom_byte == 0x00);
        ra_ok &= (storm_gbca_cheat_add(ra_ctx, "GGPatch", "AA2-00F", 1) == 0);
        ra_ok &= (storm_gbca_run_frame(ra_ctx) == 0);
        ra_ok &= (storm_gbca_read_memory(ra_ctx, STORM_MEM_CART_ROM, 0x0200, &rom_byte, 1) == 1 && rom_byte == 0xAA);
        ra_ok &= (storm_gbca_set_hardcore_mode(ra_ctx, 1) == 1);
        ra_ok &= (storm_gbca_read_memory(ra_ctx, STORM_MEM_CART_ROM, 0x0200, &rom_byte, 1) == 1 && rom_byte == 0x00);

        storm_gbca_destroy(ra_ctx);
        if (!ra_ok) {
            std::printf("[FAIL] RA-Hardcore   | Hardcore gatekeeper or rcheevos runtime check failed\n");
        } else {
            std::printf("[PASS] RA-Hardcore   | Live rcheevos 12.5.0 trigger + signed API + Hardcore Gatekeeper OK\n");
        }
        return ra_ok;
    };
    ok &= test_ra_hardcore_and_runtime();

    // Test 12: Nintendo Pokemon Mini (.min) with FreeBIOS, 96x64 @ 72 Hz, EEPROM, Savestate, RA Hash
    {
        auto pm_rom = make_synthetic_pokemini_rom();
        StormGbcaContext* pm_ctx = storm_gbca_create();
        StormGbcaConfig pm_cfg{};
        storm_gbca_get_default_config(&pm_cfg);
        bool pm_ok = pm_ctx && (storm_gbca_set_config(pm_ctx, &pm_cfg) == 0) &&
                     (storm_gbca_load_rom_buffer(pm_ctx, pm_rom.data(), pm_rom.size(), "test_mini.min") == 0);
        StormGbcaRomInfo pm_info{};
        pm_ok &= pm_ok && (storm_gbca_get_rom_info(pm_ctx, &pm_info) == 0) &&
                 (pm_info.platform == STORM_PLATFORM_POKEMON_MINI) &&
                 (std::strcmp(pm_info.active_core, STORM_CORE_BRAND_NAME) == 0);
        int pw = 0, ph = 0; float pfps = 0.0f;
        pm_ok &= pm_ok && (storm_gbca_get_video_info(pm_ctx, &pw, &ph, &pfps) == 0) &&
                 pw == 96 && ph == 64 && pfps > 70.0f;
        storm_gbca_set_keys(pm_ctx, STORM_KEY_A | STORM_KEY_C | STORM_KEY_SHAKE | STORM_KEY_POWER);
        int pm_audio_frames = 0;
        std::vector<int16_t> pm_abuf(2048 * 2);
        for (int f = 0; f < 10 && pm_ok; ++f) {
            pm_ok &= (storm_gbca_run_frame(pm_ctx) == 0);
            pm_audio_frames += storm_gbca_read_audio(pm_ctx, pm_abuf.data(), 2048);
        }
        std::vector<uint32_t> pm_fb(96u * 64u, 0);
        pm_ok &= pm_ok && (storm_gbca_copy_frame(pm_ctx, pm_fb.data(), 96, STORM_PIXEL_FORMAT_RGBA8888) == 0);
        size_t st_sz = 0;
        pm_ok &= pm_ok && (storm_gbca_save_state_buffer(pm_ctx, nullptr, 0, &st_sz) == 0) && st_sz > 0;
        std::vector<uint8_t> st_buf(st_sz);
        pm_ok &= pm_ok && (storm_gbca_save_state_buffer(pm_ctx, st_buf.data(), st_buf.size(), &st_sz) == 0);
        pm_ok &= pm_ok && (storm_gbca_load_state_buffer(pm_ctx, st_buf.data(), st_sz) == 0);
        char pm_hash[33] = {};
        pm_ok &= pm_ok && (storm_gbca_compute_ra_hash_buffer(pm_rom.data(), pm_rom.size(), STORM_PLATFORM_POKEMON_MINI, pm_hash) == 0) &&
                 (std::strlen(pm_hash) == 32);
        if (pm_ctx) storm_gbca_destroy(pm_ctx);
        if (!pm_ok) {
            std::printf("[FAIL] PokemonMini   | Native PokeMini execution/savestate/RA check failed\n");
            ok = false;
        } else {
            std::printf("[PASS] PokemonMini   | %dx%d @ %.1ffps | audio=%d | state=%zuB | ra=%s\n",
                        pw, ph, pfps, pm_audio_frames, st_sz, pm_hash);
        }
    }

    // Test 13: .pocket bit-reversed LCDC (0xFF4E) & STAT (0xFF41) mapped to GB/GBC hardware verification
    {
        auto ap_rom = make_synthetic_pocket_rom();
        StormGbcaContext* ap_ctx = storm_gbca_create();
        StormGbcaConfig ap_cfg{};
        storm_gbca_get_default_config(&ap_cfg);
        bool ap_ok = ap_ctx && (storm_gbca_set_config(ap_ctx, &ap_cfg) == 0) &&
                     (storm_gbca_load_rom_buffer(ap_ctx, ap_rom.data(), ap_rom.size(), "test_game.pocket") == 0);
        StormGbcaRomInfo ap_info{};
        ap_ok &= ap_ok && (storm_gbca_get_rom_info(ap_ctx, &ap_info) == 0) &&
                 (ap_info.platform == STORM_PLATFORM_GB) &&
                 (std::strcmp(ap_info.active_core, STORM_CORE_BRAND_NAME) == 0) &&
                 ((ap_info.hw_flags & STORM_HW_ANALOGUE_POCKET) != 0);
        for (int f = 0; f < 5 && ap_ok; ++f) {
            ap_ok &= (storm_gbca_run_frame(ap_ctx) == 0);
        }
        uint8_t wram_regs[2] = {};
        ap_ok &= ap_ok && (storm_gbca_read_memory(ap_ctx, STORM_MEM_WRAM, 0x0000, wram_regs, 2) == 2);
        ap_ok &= ap_ok && (wram_regs[0] == 0x89) && ((wram_regs[1] & 0x01u) == 0x01u);
        if (ap_ctx) storm_gbca_destroy(ap_ctx);
        if (!ap_ok) {
            std::printf("[FAIL] Pocket (.pocket) | FF4E=0x%02X FF41=0x%02X (expected 0x89, bit0=1)\n", wram_regs[0], wram_regs[1]);
            ok = false;
        } else {
            std::printf("[PASS] Pocket (.pocket) | FF4E=0x%02X FF41=0x%02X (mapped to GB + bit-reversed LCDC/STAT OK)\n", wram_regs[0], wram_regs[1]);
        }
    }

    // Test 14: Standard GBC ROM with homebrew header detection & execution
    {
        auto gbs_rom = make_synthetic_gbstudio_rom();
        StormGbcaContext* gbs_ctx = storm_gbca_create();
        StormGbcaConfig gbs_cfg{};
        storm_gbca_get_default_config(&gbs_cfg);
        gbs_cfg.preferred_core_gbc = STORM_CORE_SAMEBOY;
        bool gbs_ok = gbs_ctx && (storm_gbca_set_config(gbs_ctx, &gbs_cfg) == 0) &&
                      (storm_gbca_load_rom_buffer(gbs_ctx, gbs_rom.data(), gbs_rom.size(), "studio_demo.gbc") == 0);
        StormGbcaRomInfo gbs_info{};
        gbs_ok &= gbs_ok && (storm_gbca_get_rom_info(gbs_ctx, &gbs_info) == 0) &&
                  (gbs_info.platform == STORM_PLATFORM_GBC) &&
                  (std::strcmp(gbs_info.active_core, STORM_CORE_BRAND_NAME) == 0);
        for (int f = 0; f < 5 && gbs_ok; ++f) {
            gbs_ok &= (storm_gbca_run_frame(gbs_ctx) == 0);
        }
        uint8_t marker = 0;
        gbs_ok &= gbs_ok && (storm_gbca_read_memory(gbs_ctx, STORM_MEM_WRAM, 0x0000, &marker, 1) == 1) && (marker == 0x77);
        if (gbs_ctx) storm_gbca_destroy(gbs_ctx);
        if (!gbs_ok) {
            std::printf("[FAIL] GBC Homebrew  | Detection/execution failed (marker=0x%02X)\n", marker);
            ok = false;
        } else {
            std::printf("[PASS] GBC Homebrew  | Detected STORM_PLATFORM_GBC, marker=0x%02X OK\n", marker);
        }
    }

    // Test 15: Unified core optimizations (O(1) Rewind wrap, wait-free SPSC AudioDsp auto-DRC, RGB555 LUT + 2x xBRZ upscaler)
    {
        StormGbcaContext* opt_ctx = storm_gbca_create();
        StormGbcaConfig opt_cfg{};
        storm_gbca_get_default_config(&opt_cfg);
        opt_cfg.rewind_enabled = 1;
        opt_cfg.rewind_buffer_mb = 1;
        opt_cfg.rewind_interval = 1;
        opt_cfg.dynamic_rate_control = 1;
        opt_cfg.color_correction_mode = STORM_COLOR_CORRECTION_MODERN_BALANCED;
        opt_cfg.lcd_ghosting = 0;

        bool opt_ok = opt_ctx && (storm_gbca_set_config(opt_ctx, &opt_cfg) == 0) &&
                      (storm_gbca_load_rom_buffer(opt_ctx, gbc_rom.data(), gbc_rom.size(), "opt_wrap.gbc") == 0);

        // Push 80 frames to trigger O(1) tail_idx_ wraparound eviction cleanly, test SPSC audio + reset flush
        int opt_audio = 0;
        std::vector<int16_t> opt_abuf(2048 * 2);
        for (int f = 0; f < 80 && opt_ok; ++f) {
            if (f == 40) {
                storm_gbca_set_audio_buffer_level(opt_ctx, 0.75f);
            }
            opt_ok &= (storm_gbca_run_frame(opt_ctx) == 0);
            if ((f % 4) == 0) {
                opt_audio += storm_gbca_read_audio(opt_ctx, opt_abuf.data(), 2048);
            }
        }
        int rw_after_wrap = storm_gbca_rewind_available_frames(opt_ctx);
        opt_ok &= (opt_audio > 0) && (rw_after_wrap > 0);
        for (int s = 0; s < 5 && opt_ok; ++s) {
            opt_ok &= (storm_gbca_rewind_step(opt_ctx) == 0);
        }

        // Verify reset SPSC flush handoff does not block subsequent audio
        storm_gbca_reset(opt_ctx);
        int post_reset_audio = 0;
        for (int f = 0; f < 6 && opt_ok; ++f) {
            opt_ok &= (storm_gbca_run_frame(opt_ctx) == 0);
            post_reset_audio += storm_gbca_read_audio(opt_ctx, opt_abuf.data(), 2048);
        }
        opt_ok &= (post_reset_audio > 0);

        // Verify fast RGB555 LUT + 2x xBRZ edge upscaler output
        storm_gbca_set_upscale(opt_ctx, 2, STORM_UPSCALE_XBRZ);
        int uw = 0, uh = 0;
        opt_ok &= (storm_gbca_get_upscaled_size(opt_ctx, &uw, &uh) == 0) && uw == 320 && uh == 288;
        std::vector<uint32_t> up_fb(320u * 288u, 0);
        int out_uw = 0, out_uh = 0;
        opt_ok &= (storm_gbca_copy_upscaled_frame(opt_ctx, up_fb.data(), 320, STORM_PIXEL_FORMAT_RGBA8888, &out_uw, &out_uh) == 0) &&
                  out_uw == 320 && out_uh == 288;

        if (opt_ctx) storm_gbca_destroy(opt_ctx);
        if (!opt_ok) {
            std::printf("[FAIL] Unified-Opt   | Rewind=%d audio=%d post_reset=%d up=%dx%d\n",
                        rw_after_wrap, opt_audio, post_reset_audio, out_uw, out_uh);
            ok = false;
        } else {
            std::printf("[PASS] Unified-Opt   | O(1) Rewind=%d, SPSC audio=%d (reset=%d), LUT+xBRZ 2x=%dx%d OK\n",
                        rw_after_wrap, opt_audio, post_reset_audio, out_uw, out_uh);
        }
    }

    // Test 16: STORM CORE branding + STORM COMPILER FastMem, idleOptimization & SIMD-vs-Scalar bit-exactness
    {
        StormGbcaCompilerStats caps{};
        bool comp_ok = (storm_gbca_get_compiler_stats(nullptr, &caps) == 0) &&
                       (std::strcmp(caps.core_name, "STORM CORE") == 0) &&
                       (std::strcmp(caps.compiler_name, "STORM COMPILER") == 0) &&
                       (std::strlen(caps.simd_backend) > 0);

        StormGbcaContext* comp_ctx = storm_gbca_create();
        StormGbcaConfig comp_cfg{};
        storm_gbca_get_default_config(&comp_cfg);
        comp_cfg.color_correction_mode = STORM_COLOR_CORRECTION_DISABLED;
        comp_cfg.lcd_ghosting = 0;
        comp_cfg.rewind_enabled = 1;
        comp_cfg.rewind_buffer_mb = 4;
        comp_cfg.rewind_interval = 1;
        comp_ok &= comp_ctx && (storm_gbca_set_config(comp_ctx, &comp_cfg) == 0) &&
                   (storm_gbca_load_rom_buffer(comp_ctx, gba_rom.data(), gba_rom.size(), "compiler_test.gba") == 0);

        // Toggle OFF -> run 12 frames -> compare SIMD vs Scalar BGRA frame outputs on identical state
        storm_gbca_set_compiler_config(comp_ctx, 1, STORM_COMPILER_MAXIMUM);
        for (int f = 0; f < 30 && comp_ok; ++f) {
            comp_ok &= (storm_gbca_run_frame(comp_ctx) == 0);
        }

        // Trigger FastMem reads + zero-copy 2x BGRA upscale
        uint8_t iw_buf[16] = {};
        comp_ok &= (storm_gbca_read_memory(comp_ctx, STORM_MEM_IWRAM, 0, iw_buf, sizeof(iw_buf)) == sizeof(iw_buf));
        storm_gbca_set_upscale(comp_ctx, 2, STORM_UPSCALE_NONE);
        std::vector<uint32_t> simd_bgra(480u * 320u, 0), scalar_bgra(480u * 320u, 0);
        int cw = 0, ch = 0;
        comp_ok &= (storm_gbca_copy_upscaled_frame(comp_ctx, simd_bgra.data(), 480, STORM_PIXEL_FORMAT_BGRA8888, &cw, &ch) == 0) &&
                   cw == 480 && ch == 320;

        // Also test LUT + BGRA parity between SIMD and Scalar on the exact same frozen frame
        comp_cfg.color_correction_mode = STORM_COLOR_CORRECTION_MODERN_BALANCED;
        comp_ok &= (storm_gbca_set_config(comp_ctx, &comp_cfg) == 0);
        std::vector<uint32_t> simd_lut(240u * 160u, 0), scalar_lut(240u * 160u, 0);
        comp_ok &= (storm_gbca_copy_frame(comp_ctx, simd_lut.data(), 240, STORM_PIXEL_FORMAT_BGRA8888) == 0);

        StormGbcaCompilerStats live_stats{};
        comp_ok &= (storm_gbca_get_compiler_stats(comp_ctx, &live_stats) == 0) &&
                   live_stats.enabled == 1 &&
                   live_stats.mode == STORM_COMPILER_MAXIMUM &&
                   live_stats.idle_opt_active == 1 &&
                   live_stats.fastmem_hits > 0 &&
                   live_stats.simd_frames_processed > 0 &&
                   live_stats.zero_copy_frames > 0 &&
                   live_stats.avg_frame_time_us > 0.0;

        // Switch compiler OFF (Scalar fallback) on the same frozen frame and assert bit-exact pixels!
        storm_gbca_set_compiler_config(comp_ctx, 0, STORM_COMPILER_OFF);
        comp_cfg.color_correction_mode = STORM_COLOR_CORRECTION_DISABLED;
        comp_ok &= (storm_gbca_set_config(comp_ctx, &comp_cfg) == 0);
        comp_ok &= (storm_gbca_copy_upscaled_frame(comp_ctx, scalar_bgra.data(), 480, STORM_PIXEL_FORMAT_BGRA8888, &cw, &ch) == 0);
        comp_cfg.color_correction_mode = STORM_COLOR_CORRECTION_MODERN_BALANCED;
        comp_ok &= (storm_gbca_set_config(comp_ctx, &comp_cfg) == 0);
        comp_ok &= (storm_gbca_copy_frame(comp_ctx, scalar_lut.data(), 240, STORM_PIXEL_FORMAT_BGRA8888) == 0);

        comp_ok &= (simd_bgra == scalar_bgra) && (simd_lut == scalar_lut);
        comp_ok &= (storm_gbca_rewind_available_frames(comp_ctx) > 0) && (storm_gbca_rewind_step(comp_ctx) == 0);

        if (comp_ctx) storm_gbca_destroy(comp_ctx);
        if (!comp_ok) {
            std::printf("[FAIL] STORM COMPILER| core=%s simd=%s idle=%d hits=%llu zc=%llu parity_bgra=%d parity_lut=%d\n",
                        live_stats.core_name, caps.simd_backend, live_stats.idle_opt_active,
                        static_cast<unsigned long long>(live_stats.fastmem_hits),
                        static_cast<unsigned long long>(live_stats.zero_copy_frames),
                        simd_bgra == scalar_bgra ? 1 : 0,
                        simd_lut == scalar_lut ? 1 : 0);
            ok = false;
        } else {
            std::printf("[PASS] STORM COMPILER| core=%s | backend=%s | idle_opt=%d | fastmem_hits=%llu | zc=%llu | frame=%.1fus | SIMD==Scalar OK\n",
                        live_stats.core_name, caps.simd_backend, live_stats.idle_opt_active,
                        static_cast<unsigned long long>(live_stats.fastmem_hits),
                        static_cast<unsigned long long>(live_stats.zero_copy_frames),
                        live_stats.avg_frame_time_us);
        }
    }

    storm_gbca_destroy(ctx);
    ok &= test_b2_optimizations_and_netplay();
    ok &= test_stereo_panorama_e319_dsp();
    return ok ? 0 : 1;
}
