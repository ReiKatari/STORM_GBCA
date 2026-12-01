#ifndef STORM_POKEMINI_BRIDGE_H
#define STORM_POKEMINI_BRIDGE_H

#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct StormPokeminiHandle StormPokeminiHandle;

StormPokeminiHandle* storm_pm_create(const char* bios_min_path, int palette_index, int lcd_mode);
void storm_pm_destroy(StormPokeminiHandle* h);
int storm_pm_load_rom_buffer(StormPokeminiHandle* h, const uint8_t* data, size_t size);
void storm_pm_reset(StormPokeminiHandle* h);
void storm_pm_set_keys(StormPokeminiHandle* h, uint32_t storm_key_mask);
void storm_pm_set_palette(StormPokeminiHandle* h, int palette_index);
void storm_pm_set_lcd_filter(StormPokeminiHandle* h, int video_filter);
void storm_pm_run_frame(StormPokeminiHandle* h, int collect_audio);

void storm_pm_get_video_size(const StormPokeminiHandle* h, int* out_w, int* out_h, float* out_fps);
const uint32_t* storm_pm_get_pixels(const StormPokeminiHandle* h);
int storm_pm_drain_audio(StormPokeminiHandle* h, int16_t* dst, int max_frames);
float storm_pm_get_rumble(const StormPokeminiHandle* h);

size_t storm_pm_state_size(const StormPokeminiHandle* h);
int storm_pm_save_state(StormPokeminiHandle* h, uint8_t* dst, size_t size);
int storm_pm_load_state(StormPokeminiHandle* h, const uint8_t* src, size_t size);

size_t storm_pm_sram_size(void);
int storm_pm_save_sram_buffer(const StormPokeminiHandle* h, uint8_t* dst, size_t size);
int storm_pm_load_sram_buffer(StormPokeminiHandle* h, const uint8_t* src, size_t size);
int storm_pm_is_sram_dirty(const StormPokeminiHandle* h);

size_t storm_pm_read_memory(const StormPokeminiHandle* h, int region, uint32_t addr, uint8_t* dst, size_t len);
void storm_pm_write_memory_u8(StormPokeminiHandle* h, uint32_t addr, uint8_t val);

#ifdef __cplusplus
}
#endif

#endif /* STORM_POKEMINI_BRIDGE_H */
