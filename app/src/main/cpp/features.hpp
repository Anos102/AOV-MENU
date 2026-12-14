#pragma once

#include <cstdint>
#include <vector>

namespace aov {

struct MenuState {
    bool show_menu = true;
    bool map_hack_enabled = false;
    bool auto_punish_enabled = false;
    bool punish_dragon_slayer = true;
    bool punish_buffs = true;
    float punish_range = 6.5f;
    int32_t safety_margin_hp = 50;
};

enum class ObjectiveKind : uint8_t {
    Unknown = 0,
    DragonOrSlayer = 1,
    Buff = 2
};

struct ObjectiveSnapshot {
    uintptr_t actor_ptr = 0;
    ObjectiveKind kind = ObjectiveKind::Unknown;
    int32_t current_hp = 0;
    float distance = 0.0f;
};

class FeatureController {
public:
    explicit FeatureController(uintptr_t il2cpp_base) noexcept;

    [[nodiscard]] MenuState& state() noexcept { return state_; }
    [[nodiscard]] const MenuState& state() const noexcept { return state_; }

    [[nodiscard]] static int32_t compute_punish_damage(int32_t hero_level) noexcept;

    [[nodiscard]] uintptr_t select_punish_target(
        int32_t hero_level,
        int32_t punish_cd_ms,
        const std::vector<ObjectiveSnapshot>& objectives) const noexcept;

    [[nodiscard]] bool override_visibility(bool original_visible) const noexcept;
    void on_battle_tick() noexcept;

private:
    static bool is_valid_ptr(uintptr_t ptr) noexcept;

    uintptr_t il2cpp_base_ = 0;
    MenuState state_{};
};

} // namespace aov
