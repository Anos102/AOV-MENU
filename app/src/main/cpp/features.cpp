#include "features.hpp"
#include "offsets.hpp"

#include <algorithm>
#include <android/log.h>

namespace aov {

namespace {
constexpr const char* kLogTag = "AOV_MENU";
}

FeatureController::FeatureController(uintptr_t il2cpp_base) noexcept
    : il2cpp_base_(il2cpp_base) {}

bool FeatureController::is_valid_ptr(uintptr_t ptr) noexcept {
    return ptr > 0x10000000ULL && ptr < 0x0000FFFFFFFFFFFFULL;
}

int32_t FeatureController::compute_punish_damage(int32_t hero_level) noexcept {
    const int32_t clamped_lv = std::clamp(hero_level, 1, 15);
    return 800 + (clamped_lv - 1) * 140;
}

uintptr_t FeatureController::select_punish_target(
    int32_t hero_level,
    int32_t punish_cd_ms,
    const std::vector<ObjectiveSnapshot>& objectives) const noexcept {

    if (!state_.auto_punish_enabled || punish_cd_ms > 0) {
        return 0;
    }

    const int32_t lethal_hp = compute_punish_damage(hero_level) - state_.safety_margin_hp;
    if (lethal_hp <= 0) return 0;

    uintptr_t best_target = 0;
    int32_t lowest_hp = lethal_hp + 1;

    for (const auto& obj : objectives) {
        if (!is_valid_ptr(obj.actor_ptr)) continue;
        if (obj.current_hp <= 0 || obj.current_hp > lethal_hp) continue;
        if (obj.distance < 0.0f || obj.distance > state_.punish_range) continue;

        if (obj.kind == ObjectiveKind::DragonOrSlayer && !state_.punish_dragon_slayer) continue;
        if (obj.kind == ObjectiveKind::Buff && !state_.punish_buffs) continue;
        if (obj.kind == ObjectiveKind::Unknown) continue;

        if (obj.current_hp < lowest_hp) {
            lowest_hp = obj.current_hp;
            best_target = obj.actor_ptr;
        }
    }
    return best_target;
}

bool FeatureController::override_visibility(bool original_visible) const noexcept {
    if (state_.map_hack_enabled && offsets::kCurrent.map_hack_ready()) {
        return true;
    }
    return original_visible;
}

void FeatureController::on_battle_tick() noexcept {
    if (!state_.auto_punish_enabled || !is_valid_ptr(il2cpp_base_)) {
        return;
    }

    if (!offsets::kCurrent.auto_punish_ready()) {
        static bool logged_once = false;
        if (!logged_once) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag,
                                "Auto Trung Tri dang bi khoa: thieu offset trong offsets.hpp (%s)",
                                offsets::kTargetBuild.data());
            logged_once = true;
        }
        return;
    }
}

} // namespace aov
