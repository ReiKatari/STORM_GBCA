#include "storm_pokemini_bridge.h"
#include "storm_gbca_core.h"

#include "PokeMini.h"
#include "PokeMini_ColorPal.h"
#include "Hardware.h"
#include "Video_x1.h"

#ifndef PMSOUNDBUFF
#define PMSOUNDBUFF 8192
#endif

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define PM_SCREEN_W 96
#define PM_SCREEN_H 64
#define PM_AUDIO_CAP_FRAMES 2048
#define PM_STATE_MAX_BYTES (128 * 1024)

/* Required external symbol referenced by PokeMini.c when built without libretro.c */
retro_log_printf_t log_cb = NULL;

struct StormPokeminiHandle {
    uint32_t pixels[PM_SCREEN_W * PM_SCREEN_H];
    int16_t audio_buf[PM_AUDIO_CAP_FRAMES * 2];
    int audio_frames;
    int palette_index;
    int lcd_mode;
    int lcd_filter;
    uint32_t prev_keys;
    uint8_t last_eeprom[8192];
};

static StormPokeminiHandle* g_active_pm = NULL;

static size_t measure_pokemini_state_bytes(const uint8_t* buf, size_t cap) {
    /* Header is 12 ("PokeMiniStat") + 4 (PokeMini_ID) + 4 (StatTime) = 20 bytes */
    if (!buf || cap < 28) return 0;
    if (memcmp(buf, "PokeMiniStat", 12) != 0) return 0;
    size_t pos = 20;
    while (pos + 8 <= cap) {
        char tag[4];
        uint32_t bsize = 0;
        memcpy(tag, buf + pos, 4);
        memcpy(&bsize, buf + pos + 4, 4);
        pos += 8;
        if (memcmp(tag, "END-", 4) == 0 && bsize == 0) {
            return pos;
        }
        if (bsize > cap - pos) {
            return 0;
        }
        pos += bsize;
    }
    return 0;
}

StormPokeminiHandle* storm_pm_create(const char* bios_min_path, int palette_index, int lcd_mode) {
    if (g_active_pm) {
        storm_pm_destroy(g_active_pm);
        g_active_pm = NULL;
    }

    StormPokeminiHandle* h = (StormPokeminiHandle*)calloc(1, sizeof(StormPokeminiHandle));
    if (!h) return NULL;

    h->palette_index = (palette_index >= 0 && palette_index <= 13) ? palette_index : 0;
    h->lcd_mode = (lcd_mode >= 0 && lcd_mode <= 3) ? lcd_mode : LCDMODE_ANALOG;
    h->lcd_filter = PokeMini_NoFilter;

    CommandLineInit();
    if (bios_min_path && bios_min_path[0]) {
        CommandLine.forcefreebios = 0;
        snprintf(CommandLine.bios_file, sizeof(CommandLine.bios_file), "%s", bios_min_path);
    } else {
        CommandLine.forcefreebios = 1;
        CommandLine.bios_file[0] = '\0';
    }
    CommandLine.eeprom_share = 0;
    CommandLine.updatertc = 2;
    CommandLine.synccycles = 8;
    CommandLine.sound = MINX_AUDIO_DIRECTPWM;
    CommandLine.piezofilter = 1;
    CommandLine.lcdfilter = h->lcd_filter;
    CommandLine.lcdmode = h->lcd_mode;
    CommandLine.palette = h->palette_index;
    CommandLine.rumblelvl = 3;

    if (!PokeMini_SetVideo((TPokeMini_VideoSpec*)&PokeMini_Video1x1, 32, CommandLine.lcdfilter, CommandLine.lcdmode)) {
        free(h);
        return NULL;
    }

    if (!PokeMini_Create(0, PMSOUNDBUFF)) {
        free(h);
        return NULL;
    }

    PokeMini_VideoPalette_Init(PokeMini_RGB32, 1);
    PokeMini_VideoPalette_Index(CommandLine.palette, NULL, CommandLine.lcdcontrast, CommandLine.lcdbright);
    PokeMini_ApplyChanges();
    MinxAudio_ChangeEngine(CommandLine.sound);

    g_active_pm = h;
    return h;
}

void storm_pm_destroy(StormPokeminiHandle* h) {
    if (!h) return;
    if (g_active_pm == h) {
        PokeMini_VideoPalette_Free();
        PokeMini_Destroy();
        g_active_pm = NULL;
    }
    free(h);
}

int storm_pm_load_rom_buffer(StormPokeminiHandle* h, const uint8_t* data, size_t size) {
    if (!h || !data || size <= 0x2100 || size > 0x200000) return -1;

    PokeMini_FreeColorInfo();
    if (!PokeMini_NewMIN((uint32_t)size)) {
        return -1;
    }
    if (PM_ROM && PM_ROM_Size > 0) {
        size_t copy_len = size < (size_t)PM_ROM_Size ? size : (size_t)PM_ROM_Size;
        memcpy(PM_ROM, data, copy_len);
    }

    NewMulticart();
    MinxIO_FormatEEPROM();
    if (EEPROM) {
        memcpy(h->last_eeprom, EEPROM, 8192);
    }
    PokeMini_EEPROMWritten = 0;
    PokeMini_Reset(1);
    return 0;
}

void storm_pm_reset(StormPokeminiHandle* h) {
    if (!h) return;
    h->audio_frames = 0;
    PokeMini_Reset(0);
}

static void sync_pm_key(uint32_t prev, uint32_t cur, uint32_t mask_bit, uint8_t minx_key) {
    int was_down = (prev & mask_bit) != 0;
    int is_down = (cur & mask_bit) != 0;
    if (is_down != was_down) {
        MinxIO_Keypad(minx_key, is_down);
    }
}

void storm_pm_set_keys(StormPokeminiHandle* h, uint32_t storm_key_mask) {
    if (!h) return;
    uint32_t prev = h->prev_keys;
    if (prev == storm_key_mask) return;

    sync_pm_key(prev, storm_key_mask, STORM_KEY_A,     MINX_KEY_A);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_B,     MINX_KEY_B);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_C,     MINX_KEY_C);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_UP,    MINX_KEY_UP);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_DOWN,  MINX_KEY_DOWN);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_LEFT,  MINX_KEY_LEFT);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_RIGHT, MINX_KEY_RIGHT);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_POWER, MINX_KEY_POWER);
    sync_pm_key(prev, storm_key_mask, STORM_KEY_SHAKE, MINX_KEY_SHOCK);

    h->prev_keys = storm_key_mask;
}

void storm_pm_set_palette(StormPokeminiHandle* h, int palette_index) {
    if (!h) return;
    int clamped = (palette_index >= 0 && palette_index <= 13) ? palette_index : 0;
    if (clamped == h->palette_index) return;
    h->palette_index = clamped;
    CommandLine.palette = clamped;
    PokeMini_VideoPalette_Index(CommandLine.palette, NULL, CommandLine.lcdcontrast, CommandLine.lcdbright);
    PokeMini_ApplyChanges();
}

void storm_pm_set_lcd_filter(StormPokeminiHandle* h, int video_filter) {
    if (!h) return;
    (void)video_filter;
}

void storm_pm_run_frame(StormPokeminiHandle* h, int collect_audio) {
    if (!h) return;
    PokeMini_EmulateFrame();

    /* Native audio generated at MINX_AUDIOFREQ (44100 Hz) / 72 Hz = 612..613 samples */
    const int samples_per_frame = 613;
    if (collect_audio) {
        h->audio_frames = samples_per_frame;
        MinxAudio_GetSamplesS16Ch(h->audio_buf, samples_per_frame, 2);
    } else {
        int16_t discard[613 * 2];
        MinxAudio_GetSamplesS16Ch(discard, samples_per_frame, 2);
        h->audio_frames = 0;
    }

    if (PokeMini_VideoBlit) {
        PokeMini_VideoBlit(h->pixels, PM_SCREEN_W);
        for (int i = 0; i < PM_SCREEN_W * PM_SCREEN_H; ++i) {
            h->pixels[i] |= 0xFF000000u;
        }
    }
}

void storm_pm_get_video_size(const StormPokeminiHandle* h, int* out_w, int* out_h, float* out_fps) {
    (void)h;
    if (out_w) *out_w = PM_SCREEN_W;
    if (out_h) *out_h = PM_SCREEN_H;
    if (out_fps) *out_fps = 72.0f;
}

const uint32_t* storm_pm_get_pixels(const StormPokeminiHandle* h) {
    return h ? h->pixels : NULL;
}

int storm_pm_drain_audio(StormPokeminiHandle* h, int16_t* dst, int max_frames) {
    if (!h || !dst || max_frames <= 0) return 0;
    int n = h->audio_frames < max_frames ? h->audio_frames : max_frames;
    if (n > 0) {
        memcpy(dst, h->audio_buf, (size_t)n * 2 * sizeof(int16_t));
        int rem = h->audio_frames - n;
        if (rem > 0) {
            memmove(h->audio_buf, h->audio_buf + n * 2, (size_t)rem * 2 * sizeof(int16_t));
        }
        h->audio_frames = rem;
    }
    return n;
}

float storm_pm_get_rumble(const StormPokeminiHandle* h) {
    (void)h;
    return PokeMini_Rumbling ? 1.0f : 0.0f;
}

size_t storm_pm_state_size(const StormPokeminiHandle* h) {
    if (!h) return 0;
    uint8_t* tmp = (uint8_t*)malloc(PM_STATE_MAX_BYTES);
    if (!tmp) return 0;
    size_t sz = 0;
    if (PokeMini_SaveSSStream(tmp, PM_STATE_MAX_BYTES)) {
        sz = measure_pokemini_state_bytes(tmp, PM_STATE_MAX_BYTES);
    }
    free(tmp);
    return sz;
}

int storm_pm_save_state(StormPokeminiHandle* h, uint8_t* dst, size_t size) {
    if (!h || !dst || size == 0) return -1;
    uint8_t* tmp = (uint8_t*)malloc(PM_STATE_MAX_BYTES);
    if (!tmp) return -1;
    int rc = -1;
    if (PokeMini_SaveSSStream(tmp, PM_STATE_MAX_BYTES)) {
        size_t actual = measure_pokemini_state_bytes(tmp, PM_STATE_MAX_BYTES);
        if (actual > 0 && actual <= size) {
            memcpy(dst, tmp, actual);
            rc = 0;
        }
    }
    free(tmp);
    return rc;
}

int storm_pm_load_state(StormPokeminiHandle* h, const uint8_t* src, size_t size) {
    if (!h || !src || size == 0) return -1;
    /* PokeMini_LoadSSStream takes non-const uint8_t* buffer */
    uint8_t* copy = (uint8_t*)malloc(size);
    if (!copy) return -1;
    memcpy(copy, src, size);
    int ok = PokeMini_LoadSSStream(copy, (uint64_t)size);
    free(copy);
    return ok ? 0 : -1;
}

size_t storm_pm_sram_size(void) {
    return 8192;
}

int storm_pm_save_sram_buffer(const StormPokeminiHandle* h, uint8_t* dst, size_t size) {
    (void)h;
    if (!dst || size < 8192 || !EEPROM) return -1;
    memcpy(dst, EEPROM, 8192);
    if (h) {
        memcpy(((StormPokeminiHandle*)h)->last_eeprom, EEPROM, 8192);
    }
    PokeMini_EEPROMWritten = 0;
    return 0;
}

int storm_pm_load_sram_buffer(StormPokeminiHandle* h, const uint8_t* src, size_t size) {
    if (!src || size == 0 || !EEPROM) return -1;
    size_t n = size < 8192 ? size : 8192;
    memcpy(EEPROM, src, n);
    if (h) {
        memcpy(h->last_eeprom, EEPROM, 8192);
    }
    PokeMini_EEPROMWritten = 0;
    return 0;
}

int storm_pm_is_sram_dirty(const StormPokeminiHandle* h) {
    if (!h || !EEPROM) return 0;
    if (PokeMini_EEPROMWritten) return 1;
    return memcmp(h->last_eeprom, EEPROM, 8192) != 0 ? 1 : 0;
}

size_t storm_pm_read_memory(const StormPokeminiHandle* h, int region, uint32_t addr, uint8_t* dst, size_t len) {
    if (!h || !dst || len == 0) return 0;
    if (region == STORM_MEM_CART_RAM && EEPROM) {
        if (addr >= 8192u) return 0;
        size_t avail = 8192u - addr;
        size_t n = len < avail ? len : avail;
        memcpy(dst, EEPROM + addr, n);
        return n;
    }
    if (region == STORM_MEM_CART_ROM && PM_ROM && PM_ROM_Size > 0) {
        if (addr >= (uint32_t)PM_ROM_Size) return 0;
        size_t avail = (size_t)PM_ROM_Size - addr;
        size_t n = len < avail ? len : avail;
        memcpy(dst, PM_ROM + addr, n);
        return n;
    }
    if (region == STORM_MEM_WRAM) {
        if (addr >= 0x1000u) return 0;
        size_t avail = 0x1000u - addr;
        size_t n = len < avail ? len : avail;
        memcpy(dst, PM_RAM + addr, n);
        return n;
    }
    if (region == STORM_MEM_IO) {
        if (addr >= 0x100u) return 0;
        size_t avail = 0x100u - addr;
        size_t n = len < avail ? len : avail;
        memcpy(dst, PM_RAM + 0x1000u + addr, n);
        return n;
    }
    /* STORM_MEM_SYSTEM_BUS / default: full 24-bit Pokemon Mini address space */
    for (size_t i = 0; i < len; ++i) {
        uint32_t a = addr + (uint32_t)i;
        if (a < 0x1000u) {
            dst[i] = PM_BIOS[a];
        } else if (a < 0x2000u) {
            dst[i] = PM_RAM[a - 0x1000u];
        } else if (a < 0x2100u) {
            dst[i] = PM_RAM[0x1000u + (a - 0x2000u)];
        } else if (PM_ROM && PM_ROM_Size > 0) {
            dst[i] = PM_ROM[a & (uint32_t)PM_ROM_Mask];
        } else {
            dst[i] = 0xFF;
        }
    }
    return len;
}

void storm_pm_write_memory_u8(StormPokeminiHandle* h, uint32_t addr, uint8_t val) {
    if (!h) return;
    if (addr < 0x1000u) {
        PM_RAM[addr] = val;
    } else if (addr >= 0x1000u && addr < 0x2000u) {
        PM_RAM[addr - 0x1000u] = val;
    }
}
