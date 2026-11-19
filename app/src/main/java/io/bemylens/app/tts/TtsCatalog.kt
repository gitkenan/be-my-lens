package io.bemylens.app.tts

import java.util.Locale

/**
 * Engine and voice filtering plus the rules for turning a saved selection into the one
 * that can actually be applied. Deliberately free of Android APIs so the filtering
 * and the fallback behaviour can be unit tested.
 */
object TtsCatalog {
    /**
     * Supported languages. Extend this list when adding new localizations.
     * The language codes are ISO 639-1 (e.g., "ar", "en").
     */
    private val SUPPORTED_LANGUAGES = setOf("ar", "en")
    private const val ARABIC_LEGACY_LANGUAGE = "arb"

    /** Returns the language code for the given locale, or the default (Arabic) if unsupported. */
    fun languageForLocale(locale: Locale): String {
        val lang = locale.language.lowercase(Locale.ROOT)
        return if (lang in SUPPORTED_LANGUAGES) lang else "ar"
    }

    /** Returns the language code for the given BCP 47 language tag, or the default (Arabic) if unsupported. */
    fun languageForTag(tag: String): String {
        val lang = tag.lowercase(Locale.ROOT)
            .substringBefore('-')
            .substringBefore('_')
        return if (lang in SUPPORTED_LANGUAGES) lang else "ar"
    }

    fun orderedEngines(engines: List<TtsEngineOption>): List<TtsEngineOption> {
        return engines
            .distinctBy { it.componentName }
            .sortedWith(compareBy({ it.label.lowercase(Locale.ROOT) }, { it.packageName }))
    }

    /**
     * Filters voices to those matching the given language code (e.g., "ar", "en").
     * Falls back to Arabic if the language is not supported.
     */
    fun voicesForLanguage(voices: List<TtsVoiceOption>, language: String): List<TtsVoiceOption> {
        val targetLang = if (language in SUPPORTED_LANGUAGES) language else "ar"
        return voices
            .filter { isLanguage(it.languageTag, targetLang) }
            .distinctBy { it.voiceId }
            .sortedWith(compareBy({ it.languageTag }, { it.name }))
    }

    /** @deprecated Use [voicesForLanguage] with an explicit language. */
    @Deprecated("Use voicesForLanguage with explicit language", ReplaceWith("voicesForLanguage(voices, \"ar\")"))
    fun arabicVoices(voices: List<TtsVoiceOption>): List<TtsVoiceOption> = voicesForLanguage(voices, "ar")

    /** Keeps the saved engine only while it is still installed, otherwise falls back to the system default. */
    fun resolveEngineComponent(available: List<TtsEngineOption>, saved: String?): String? {
        val candidate = normalizeStoredValue(saved) ?: return null
        return candidate.takeIf { savedEngine -> available.any { it.componentName == savedEngine } }
    }

    /** Keeps the saved voice only while the active engine still offers it, otherwise the engine default is used. */
    fun resolveVoiceId(available: List<TtsVoiceOption>, saved: String?): String? {
        val candidate = normalizeStoredValue(saved) ?: return null
        return candidate.takeIf { savedVoice -> available.any { it.voiceId == savedVoice } }
    }

    /** Treats a missing or blank stored value as "nothing selected". */
    fun normalizeStoredValue(value: String?): String? {
        return value?.trim()?.takeIf { it.isNotEmpty() }
    }

    /** Checks if a BCP 47 language tag matches the given language code. */
    fun isLanguage(languageTag: String, language: String): Boolean {
        val tagLang = languageTag.lowercase(Locale.ROOT)
            .substringBefore('-')
            .substringBefore('_')
        if (language == "ar") {
            return tagLang == "ar" || tagLang == ARABIC_LEGACY_LANGUAGE
        }
        return tagLang == language
    }

    /** @deprecated Use [isLanguage] with an explicit language. */
    @Deprecated("Use isLanguage with explicit language", ReplaceWith("isLanguage(languageTag, \"ar\")"))
    fun isArabic(languageTag: String): Boolean = isLanguage(languageTag, "ar")
}
