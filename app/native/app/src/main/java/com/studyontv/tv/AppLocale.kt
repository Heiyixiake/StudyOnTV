package com.studyontv.tv

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

/**
 * Unified multi-language runtime (zero third-party deps, API 21+ compatible).
 *
 * ============================================================
 * ENGLISH EDITION FORCED
 * ------------------------------------------------------------
 * This build pins the entire app to English regardless of the
 * device system language or any stored preference, so the UI,
 * WebView study pages and the LAN parent panel are always in
 * English. To restore upstream behaviour, revert the three
 * marked functions (wrap / effectiveCode / resolveLocaleCode)
 * to their original implementation.
 * ============================================================
 *
 * Original behaviour (kept for reference):
 * - default "system" follows the device language;
 * - settings could switch to 12 supported languages;
 * - fallback chain: exact match → primary language → English (en).
 */
object AppLocale {
    const val SYSTEM = "system"

    val SUPPORTED = listOf(
        "zh-CN", "zh-TW", "en", "vi", "ja", "ko",
        "es", "fr", "de", "ru", "th", "id"
    )

    val VALID_SETTINGS = listOf(SYSTEM) + SUPPORTED

    /** Code that this English-only build always resolves to. */
    private const val FORCED_CODE = "en"

    /** Normalize a config value; illegal values fall back to "system". */
    fun normalizeSetting(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed.equals(SYSTEM, ignoreCase = true)) return SYSTEM
        return matchSupported(trimmed) ?: SYSTEM
    }

    /** Map any BCP-47 / Android Locale tag to one of the 12 supported languages; null if unsupported. */
    fun matchSupported(tag: String?): String? {
        if (tag.isNullOrBlank()) return null
        val normalized = tag.trim().replace('_', '-')
        SUPPORTED.firstOrNull { it.equals(normalized, ignoreCase = true) }?.let { return it }
        val lower = normalized.lowercase(Locale.ROOT)
        val parts = lower.split('-')
        val lang = parts.firstOrNull().orEmpty()
        if (lang == "zh") {
            val traditional = parts.any { it in setOf("tw", "hk", "mo", "hant") }
            return if (traditional) "zh-TW" else "zh-CN"
        }
        if (lang == "in" || lang == "id") return "id"
        return SUPPORTED.firstOrNull { it.equals(lang, ignoreCase = true) }
    }

    /** FORCED ENGLISH: always return "en" regardless of setting or system locale. */
    fun resolveLocaleCode(setting: String?, systemLocale: Locale = systemLocale()): String = FORCED_CODE

    /** FORCED ENGLISH: code used by WebView and LAN APIs. */
    fun effectiveCode(context: Context): String = FORCED_CODE

    fun systemLocale(): Locale {
        val cfg = android.content.res.Resources.getSystem().configuration
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (!cfg.locales.isEmpty) cfg.locales.get(0) else Locale.getDefault()
        } else {
            @Suppress("DEPRECATION")
            cfg.locale ?: Locale.getDefault()
        }
    }

    fun toJavaLocale(code: String): Locale = when (code) {
        "zh-CN" -> Locale.SIMPLIFIED_CHINESE
        "zh-TW" -> Locale.TRADITIONAL_CHINESE
        "id" -> Locale("in", "ID")
        else -> Locale(code)
    }

    /** FORCED ENGLISH: called from Activity.attachBaseContext(); always applies English. */
    fun wrap(base: Context): Context {
        val target = Locale.ENGLISH
        Locale.setDefault(target)
        val cfg = Configuration(base.resources.configuration)
        cfg.setLocale(target)
        return base.createConfigurationContext(cfg)
    }
}
