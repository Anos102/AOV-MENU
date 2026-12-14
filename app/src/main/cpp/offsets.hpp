#pragma once

#include <cstdint>
#include <optional>
#include <string_view>

namespace aov::offsets {

inline constexpr std::string_view kTargetBuild = "UNKNOWN_BUILD";
inline constexpr std::string_view kTargetModule = "libil2cpp.so";

struct BuildOffsets {
    std::optional<uintptr_t> fn_set_visible_rva = std::nullopt;
    std::optional<uintptr_t> fn_is_visible_rva = std::nullopt;

    std::optional<uintptr_t> fn_battle_update_rva = std::nullopt;
    std::optional<uintptr_t> fn_cast_talent_skill_rva = std::nullopt;

    std::optional<uintptr_t> actor_hp = std::nullopt;
    std::optional<uintptr_t> actor_max_hp = std::nullopt;
    std::optional<uintptr_t> actor_type = std::nullopt;
    std::optional<uintptr_t> actor_config_id = std::nullopt;
    std::optional<uintptr_t> actor_pos_x = std::nullopt;
    std::optional<uintptr_t> actor_pos_z = std::nullopt;
    std::optional<uintptr_t> hero_level = std::nullopt;
    std::optional<uintptr_t> punish_cooldown_ms = std::nullopt;

    [[nodiscard]] constexpr bool map_hack_ready() const noexcept {
        return fn_set_visible_rva.has_value() || fn_is_visible_rva.has_value();
    }

    [[nodiscard]] constexpr bool auto_punish_ready() const noexcept {
        return fn_battle_update_rva.has_value() &&
               fn_cast_talent_skill_rva.has_value() &&
               actor_hp.has_value() &&
               actor_type.has_value() &&
               actor_config_id.has_value() &&
               hero_level.has_value() &&
               punish_cooldown_ms.has_value();
    }
};

inline constexpr BuildOffsets kCurrent{};

} // namespace aov::offsets
