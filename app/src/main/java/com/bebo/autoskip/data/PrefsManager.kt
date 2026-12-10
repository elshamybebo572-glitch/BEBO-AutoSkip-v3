package com.bebo.autoskip.data

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("bebo_autoskip_prefs", Context.MODE_PRIVATE)

    var isOnboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    var languageCode: String
        get() = prefs.getString("language_code", "ar") ?: "ar"
        set(value) = prefs.edit().putString("language_code", value).apply()

    var skippedCount: Int
        get() = prefs.getInt("skipped_count", 0)
        set(value) = prefs.edit().putInt("skipped_count", value).apply()

    fun incrementSkippedCount(): Int {
        val next = skippedCount + 1
        skippedCount = next
        return next
    }

    var applyAllApps: Boolean
        get() = prefs.getBoolean("apply_all_apps", true)
        set(value) = prefs.edit().putBoolean("apply_all_apps", value).apply()

    var floatingBubbleEnabled: Boolean
        get() = prefs.getBoolean("floating_bubble_enabled", false)
        set(value) = prefs.edit().putBoolean("floating_bubble_enabled", value).apply()

    var cornerGesturesEnabled: Boolean
        get() = prefs.getBoolean("corner_gestures_enabled", true)
        set(value) = prefs.edit().putBoolean("corner_gestures_enabled", value).apply()

    var skipDelaySeconds: Float
        get() = prefs.getFloat("skip_delay_seconds", 0.5f)
        set(value) = prefs.edit().putFloat("skip_delay_seconds", value).apply()

    var customTexts: String
        get() = prefs.getString("custom_texts", "تخطي, Skip, إغلاق, Close") ?: ""
        set(value) = prefs.edit().putString("custom_texts", value).apply()

    fun isPlatformEnabled(key: String): Boolean =
        prefs.getBoolean("platform_$key", true)

    fun setPlatformEnabled(key: String, enabled: Boolean) =
        prefs.edit().putBoolean("platform_$key", enabled).apply()

    fun setAllPlatformsEnabled(enabled: Boolean) {
        prefs.edit().apply {
            listOf("youtube", "meta", "tiktok", "snap_x", "ads_sdks", "popups").forEach {
                putBoolean("platform_$it", enabled)
            }
            apply()
        }
    }
}
