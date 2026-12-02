#include "storm_internal.hpp"
#include <algorithm>
#include <cmath>
#include <cstring>

namespace storm {

namespace {

inline float hermite4(float y0, float y1, float y2, float y3, float mu) {
    // 4-point Catmull-Rom / cubic Hermite spline (inspired by NanoBoyAdvance MusicPlayer2K HQ interpolation)
    const float mu2 = mu * mu;
    const float a0 = -0.5f * y0 + 1.5f * y1 - 1.5f * y2 + 0.5f * y3;
    const float a1 = y0 - 2.5f * y1 + 2.0f * y2 - 0.5f * y3;
    const float a2 = -0.5f * y0 + 0.5f * y2;
    const float a3 = y1;
    return ((a0 * mu + a1) * mu2 + a2 * mu + a3);
}

inline int16_t clamp_s16_fast(float v) {
    if (!(v >= -32768.0f)) return (v == v) ? -32768 : 0; // handles NaN and < -32768
    if (v >= 32767.0f) return 32767;
    return static_cast<int16_t>(v + (v >= 0.0f ? 0.5f : -0.5f));
}

template <int HighpassMode, int InterpMode>
void process_source_specialized(AudioDsp& dsp,
                                const int16_t* src_interleaved,
                                int src_frames,
                                float step,
                                float master) {
    constexpr float hp_alpha = (HighpassMode == STORM_AUDIO_HIGHPASS_ACCURATE) ? 0.9958f : 0.9992f;
    constexpr float one_minus_hp = 1.0f - hp_alpha;

    uint32_t w = dsp.write_pos_.load(std::memory_order_relaxed);
    uint32_t r = dsp.read_pos_.load(std::memory_order_acquire);
    if (dsp.flush_pending_.load(std::memory_order_relaxed)) {
        const uint32_t target = dsp.flush_target_.load(std::memory_order_relaxed);
        if (static_cast<int32_t>(target - r) > 0) {
            r = target;
        }
    }
    const uint32_t cap_limit = static_cast<uint32_t>(AudioDsp::kRingFrames - 512);
    int16_t* ring = dsp.out_ring.data();

    // Direct zero-DSP bulk passthrough when rate is 1:1, unity gain, no highpass, nearest interp
    if constexpr (HighpassMode == STORM_AUDIO_HIGHPASS_OFF && InterpMode == STORM_AUDIO_INTERP_NEAREST) {
        if (std::fabs(step - 1.0f) < 1e-5f && std::fabs(master - 1.0f) < 1e-5f) {
            const uint32_t used = static_cast<uint32_t>(w - r);
            if (used < cap_limit) {
                const uint32_t can_write = std::min(static_cast<uint32_t>(src_frames), cap_limit - used);
                const size_t start_idx = static_cast<size_t>(w & AudioDsp::kRingMask);
                const size_t first = std::min<size_t>(can_write, AudioDsp::kRingFrames - start_idx);
                std::memcpy(ring + start_idx * 2u, src_interleaved, first * 2u * sizeof(int16_t));
                const size_t second = can_write - first;
                if (second > 0) {
                    std::memcpy(ring, src_interleaved + first * 2u, second * 2u * sizeof(int16_t));
                }
                w += can_write;
            }
            if (src_frames > 0) {
                dsp.hist_l[3] = static_cast<float>(src_interleaved[(src_frames - 1) * 2 + 0]);
                dsp.hist_r[3] = static_cast<float>(src_interleaved[(src_frames - 1) * 2 + 1]);
            }
            dsp.write_pos_.store(w, std::memory_order_release);
            return;
        }
    }

    float hp_il = dsp.hp_prev_in_l, hp_ir = dsp.hp_prev_in_r;
    float hp_ol = dsp.hp_prev_out_l, hp_or = dsp.hp_prev_out_r;
    float dc_l = dsp.dc_acc_l, dc_r = dsp.dc_acc_r;
    float hl0 = dsp.hist_l[0], hl1 = dsp.hist_l[1], hl2 = dsp.hist_l[2], hl3 = dsp.hist_l[3];
    float hr0 = dsp.hist_r[0], hr1 = dsp.hist_r[1], hr2 = dsp.hist_r[2], hr3 = dsp.hist_r[3];
    float frac = dsp.frac_pos;

    for (int i = 0; i < src_frames; ++i) {
        float sl = static_cast<float>(src_interleaved[i * 2 + 0]) * master;
        float sr = static_cast<float>(src_interleaved[i * 2 + 1]) * master;

        if constexpr (HighpassMode == STORM_AUDIO_HIGHPASS_ACCURATE) {
            const float out_l = sl - hp_il + hp_alpha * hp_ol;
            const float out_r = sr - hp_ir + hp_alpha * hp_or;
            hp_il = sl; hp_ir = sr;
            hp_ol = out_l; hp_or = out_r;
            sl = out_l; sr = out_r;
        } else if constexpr (HighpassMode == STORM_AUDIO_HIGHPASS_REMOVE_DC) {
            dc_l = dc_l * hp_alpha + sl * one_minus_hp;
            dc_r = dc_r * hp_alpha + sr * one_minus_hp;
            sl -= dc_l;
            sr -= dc_r;
        }

        hl0 = hl1; hl1 = hl2; hl2 = hl3; hl3 = sl;
        hr0 = hr1; hr1 = hr2; hr2 = hr3; hr3 = sr;

        while (frac < 1.0f) {
            float out_l = hl2;
            float out_r = hr2;
            if constexpr (InterpMode == STORM_AUDIO_INTERP_LINEAR) {
                out_l = hl1 + (hl2 - hl1) * frac;
                out_r = hr1 + (hr2 - hr1) * frac;
            } else if constexpr (InterpMode == STORM_AUDIO_INTERP_HERMITE) {
                out_l = hermite4(hl0, hl1, hl2, hl3, frac);
                out_r = hermite4(hr0, hr1, hr2, hr3, frac);
            }

            if (static_cast<uint32_t>(w - r) < cap_limit) {
                const size_t slot = static_cast<size_t>(w & AudioDsp::kRingMask) * 2u;
                ring[slot + 0] = clamp_s16_fast(out_l);
                ring[slot + 1] = clamp_s16_fast(out_r);
                ++w;
            }
            frac += step;
        }
        frac -= 1.0f;
    }

    dsp.hp_prev_in_l = hp_il; dsp.hp_prev_in_r = hp_ir;
    dsp.hp_prev_out_l = hp_ol; dsp.hp_prev_out_r = hp_or;
    dsp.dc_acc_l = dc_l; dsp.dc_acc_r = dc_r;
    dsp.hist_l[0] = hl0; dsp.hist_l[1] = hl1; dsp.hist_l[2] = hl2; dsp.hist_l[3] = hl3;
    dsp.hist_r[0] = hr0; dsp.hist_r[1] = hr1; dsp.hist_r[2] = hr2; dsp.hist_r[3] = hr3;
    dsp.frac_pos = frac;
    dsp.write_pos_.store(w, std::memory_order_release);
}

template <int HighpassMode>
void dispatch_interp(AudioDsp& dsp,
                     const int16_t* src,
                     int src_frames,
                     float step,
                     float master,
                     int interp_mode) {
    switch (interp_mode) {
        case STORM_AUDIO_INTERP_NEAREST:
            process_source_specialized<HighpassMode, STORM_AUDIO_INTERP_NEAREST>(dsp, src, src_frames, step, master);
            break;
        case STORM_AUDIO_INTERP_LINEAR:
            process_source_specialized<HighpassMode, STORM_AUDIO_INTERP_LINEAR>(dsp, src, src_frames, step, master);
            break;
        case STORM_AUDIO_INTERP_HERMITE:
        default:
            process_source_specialized<HighpassMode, STORM_AUDIO_INTERP_HERMITE>(dsp, src, src_frames, step, master);
            break;
    }
}

} // namespace

AudioDsp::AudioDsp() : out_ring(kRingFrames * 2u, 0) {}

void AudioDsp::reset() {
    hp_prev_in_l = hp_prev_in_r = 0.0f;
    hp_prev_out_l = hp_prev_out_r = 0.0f;
    dc_acc_l = dc_acc_r = 0.0f;
    for (int i = 0; i < 4; ++i) {
        hist_l[i] = 0.0f;
        hist_r[i] = 0.0f;
    }
    frac_pos = 0.0f;
    ext_fill_ratio_.store(-1.0f, std::memory_order_relaxed);
    clear_ring();
}

void AudioDsp::clear_ring() {
    const uint32_t w = write_pos_.load(std::memory_order_relaxed);
    flush_target_.store(w, std::memory_order_relaxed);
    flush_pending_.store(true, std::memory_order_release);
}

void AudioDsp::set_external_fill_ratio(float ratio) {
    ext_fill_ratio_.store(std::clamp(ratio, 0.0f, 1.0f), std::memory_order_relaxed);
}

void AudioDsp::push_source_frames(const int16_t* src_interleaved, int src_frames,
                                  double src_rate, const StormGbcaAudioConfig& cfg) {
    if (!src_interleaved || src_frames <= 0) return;

    const double dst_rate = (cfg.target_sample_rate > 0) ? static_cast<double>(cfg.target_sample_rate) : 48000.0;
    double drc_adj = 1.0;
    if (cfg.dynamic_rate_control) {
        const float ext = ext_fill_ratio_.load(std::memory_order_relaxed);
        double fill_ratio;
        if (ext >= 0.0f) {
            fill_ratio = static_cast<double>(ext);
        } else {
            // Closed-loop auto-DRC from SPSC ring occupancy around 2048-frame target (~42 ms)
            uint32_t eff_r = read_pos_.load(std::memory_order_acquire);
            if (flush_pending_.load(std::memory_order_relaxed)) {
                const uint32_t target = flush_target_.load(std::memory_order_relaxed);
                if (static_cast<int32_t>(target - eff_r) > 0) {
                    eff_r = target;
                }
            }
            const uint32_t buffered = write_pos_.load(std::memory_order_relaxed) - eff_r;
            fill_ratio = std::clamp(static_cast<double>(buffered) / 4096.0, 0.0, 1.0);
        }
        const double max_skew = std::clamp(static_cast<double>(cfg.drc_max_skew), 0.0, 0.05);
        const double err = fill_ratio - 0.5;
        drc_adj = 1.0 + err * 2.0 * max_skew;
    }
    const float step = static_cast<float>((src_rate * drc_adj) / dst_rate);
    const float master = std::clamp(cfg.master_volume, 0.0f, 2.0f);

    switch (cfg.highpass_mode) {
        case STORM_AUDIO_HIGHPASS_ACCURATE:
            dispatch_interp<STORM_AUDIO_HIGHPASS_ACCURATE>(*this, src_interleaved, src_frames, step, master, cfg.interp_mode);
            break;
        case STORM_AUDIO_HIGHPASS_REMOVE_DC:
            dispatch_interp<STORM_AUDIO_HIGHPASS_REMOVE_DC>(*this, src_interleaved, src_frames, step, master, cfg.interp_mode);
            break;
        case STORM_AUDIO_HIGHPASS_OFF:
        default:
            dispatch_interp<STORM_AUDIO_HIGHPASS_OFF>(*this, src_interleaved, src_frames, step, master, cfg.interp_mode);
            break;
    }
}

int AudioDsp::read_frames(int16_t* dst_interleaved, int max_frames) {
    if (!dst_interleaved || max_frames <= 0 || out_ring.empty()) return 0;

    const uint32_t w = write_pos_.load(std::memory_order_acquire);
    uint32_t r = read_pos_.load(std::memory_order_relaxed);
    if (flush_pending_.exchange(false, std::memory_order_acq_rel)) {
        const uint32_t target = flush_target_.load(std::memory_order_relaxed);
        if (static_cast<int32_t>(target - r) > 0) {
            r = target;
            read_pos_.store(r, std::memory_order_release);
        }
        last_out_l_ = 0;
        last_out_r_ = 0;
    }
    const uint32_t avail = w - r;
    const uint32_t to_read = std::min(static_cast<uint32_t>(max_frames), avail);

    if (to_read > 0) {
        const size_t start_idx = static_cast<size_t>(r & kRingMask);
        const size_t first_chunk = std::min<size_t>(to_read, kRingFrames - start_idx);
        std::memcpy(dst_interleaved,
                    out_ring.data() + start_idx * 2u,
                    first_chunk * 2u * sizeof(int16_t));
        const size_t second_chunk = to_read - first_chunk;
        if (second_chunk > 0) {
            std::memcpy(dst_interleaved + first_chunk * 2u,
                        out_ring.data(),
                        second_chunk * 2u * sizeof(int16_t));
        }
        read_pos_.store(r + to_read, std::memory_order_release);
        last_out_l_ = dst_interleaved[(to_read - 1) * 2u + 0];
        last_out_r_ = dst_interleaved[(to_read - 1) * 2u + 1];
    }

    // Smooth click-free decay tail into caller's remaining frames on underrun (caller sees real count)
    if (to_read < static_cast<uint32_t>(max_frames) && (last_out_l_ != 0 || last_out_r_ != 0)) {
        const int remain = max_frames - static_cast<int>(to_read);
        const int ramp = std::min(remain, 64);
        int16_t* tail = dst_interleaved + static_cast<size_t>(to_read) * 2u;
        for (int i = 0; i < ramp; ++i) {
            const float gain = static_cast<float>(ramp - 1 - i) / static_cast<float>(ramp);
            tail[i * 2 + 0] = static_cast<int16_t>(last_out_l_ * gain);
            tail[i * 2 + 1] = static_cast<int16_t>(last_out_r_ * gain);
        }
        if (remain > ramp) {
            std::memset(tail + ramp * 2, 0, static_cast<size_t>(remain - ramp) * 2u * sizeof(int16_t));
        }
        last_out_l_ = 0;
        last_out_r_ = 0;
    }

    return static_cast<int>(to_read);
}

} // namespace storm
