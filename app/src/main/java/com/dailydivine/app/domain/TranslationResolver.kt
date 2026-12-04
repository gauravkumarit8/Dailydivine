package com.dailydivine.app.domain

import com.dailydivine.app.data.content.TranslationPack

/** One piece of translation text ready to show, with the pack it came from. */
data class ResolvedTranslation(val packId: String, val kind: String, val title: String, val translator: String, val text: String)

/** [usedFallback] is true when the wanted language had no text for the verse and English is shown instead. */
data class Resolution(val items: List<ResolvedTranslation>, val usedFallback: Boolean)

/**
 * Chooses which translation text to show for a verse in the user's language. Rules:
 * 1. only published packs are used;
 * 2. every pack in the wanted language that covers the verse is shown, in priority order;
 * 3. if there is none, the English packs are shown instead and [Resolution.usedFallback] says so, so the screen
 *    can tell the user plainly (never an empty verse);
 * 4. English has no further fallback.
 * Pure and Android-free so it is unit-tested.
 */
object TranslationResolver {
    const val FALLBACK_LANGUAGE = "en"
    const val PUBLISHED = "published"

    fun resolve(key: String, language: String, packs: List<TranslationPack>): Resolution {
        val published = packs.filter { it.status == PUBLISHED }
        fun inLanguage(lang: String): List<ResolvedTranslation> =
            published
                .filter { it.language == lang && !it.verses[key].isNullOrBlank() }
                .sortedBy { it.priority }
                .map { ResolvedTranslation(it.id, it.kind, it.title, it.translator, it.verses.getValue(key)) }

        val own = inLanguage(language)
        if (own.isNotEmpty() || language == FALLBACK_LANGUAGE) return Resolution(own, usedFallback = false)
        return Resolution(inLanguage(FALLBACK_LANGUAGE), usedFallback = true)
    }

    /**
     * The text of [keys] (one verse, or a passage of several consecutive verses) in [language], or null if no
     * published pack of that language covers ALL of them. Several verses are joined by a line break. Used by the
     * daily verse, so a passage is never shown with only part of its meaning.
     */
    fun textFor(keys: List<String>, language: String, packs: List<TranslationPack>): String? {
        if (keys.isEmpty()) return null
        val pack = packs
            .filter { it.status == PUBLISHED && it.language == language }
            .sortedBy { it.priority }
            .firstOrNull { p -> keys.all { !p.verses[it].isNullOrBlank() } } ?: return null
        return keys.joinToString("\n") { pack.verses.getValue(it) }
    }

    /** The credit lines of every published pack: English first, then by priority. Generated from the packs, so it cannot drift. */
    fun credits(packs: List<TranslationPack>): List<String> =
        packs.filter { it.status == PUBLISHED && it.credit.isNotBlank() }
            .sortedWith(compareBy({ it.language != FALLBACK_LANGUAGE }, { it.language }, { it.priority }))
            .map { it.credit }
            .distinct()
}
