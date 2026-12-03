package com.dailydivine.app.util

/**
 * Which languages actually have verses. Languages not listed here are shown as "Coming soon" and cannot be chosen.
 * English works for every tradition. Any other language is available for one tradition only, and only where that
 * tradition has a published translation pack in that language (Hindi for Hinduism: assets/gita/tr/hi-*.json).
 * [PACK_LANGUAGES] is kept in step with the packs by GitaPacksMatchLanguageSupportTest: add a code here only
 * together with its pack.
 */
object LanguageSupport {
    private val EVERYWHERE = setOf("en")

    /** religion id -> language codes that have a published pack (Hinduism is religion 1). */
    val PACK_LANGUAGES: Map<Int, Set<String>> = mapOf(1 to setOf("hi"))

    /** English only: what is available for every tradition. */
    fun isAvailable(code: String): Boolean = code in EVERYWHERE

    fun isAvailable(religionId: Int?, code: String): Boolean =
        code in EVERYWHERE || (religionId != null && code in PACK_LANGUAGES[religionId].orEmpty())

    /** (display name, code) pairs the user can choose for this tradition, in the tradition's own order. */
    fun optionsFor(religionId: Int?): List<Pair<String, String>> =
        Religions.byId(religionId ?: -1)?.languages.orEmpty().filter { isAvailable(religionId, it.second) }
}
