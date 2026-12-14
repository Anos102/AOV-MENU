#include <jni.h>
#include <string>
#include "features.hpp"
#include "offsets.hpp"

namespace {
aov::FeatureController g_controller(0);
}

extern "C" {

JNIEXPORT void JNICALL
Java_com_aov_menu_FloatingMenuService_nativeSetMapHack(JNIEnv*, jobject, jboolean enabled) {
    g_controller.state().map_hack_enabled = (enabled == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_aov_menu_FloatingMenuService_nativeSetAutoPunish(
    JNIEnv*, jobject,
    jboolean enabled, jboolean dragon_slayer, jboolean buffs,
    jfloat range_meters, jint margin_hp) {
    auto& st = g_controller.state();
    st.auto_punish_enabled = (enabled == JNI_TRUE);
    st.punish_dragon_slayer = (dragon_slayer == JNI_TRUE);
    st.punish_buffs = (buffs == JNI_TRUE);
    st.punish_range = range_meters;
    st.safety_margin_hp = margin_hp;
}

JNIEXPORT jstring JNICALL
Java_com_aov_menu_FloatingMenuService_nativeGetStatusText(JNIEnv* env, jobject) {
    std::string msg = "Build: ";
    msg += aov::offsets::kTargetBuild;
    msg += aov::offsets::kCurrent.map_hack_ready() ? " | Map: OK" : " | Map: Thieu Offset";
    msg += aov::offsets::kCurrent.auto_punish_ready() ? " | Punish: OK" : " | Punish: Thieu Offset";
    return env->NewStringUTF(msg.c_str());
}

} // extern "C"
