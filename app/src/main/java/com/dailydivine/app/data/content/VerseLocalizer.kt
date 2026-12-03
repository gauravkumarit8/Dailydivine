package com.dailydivine.app.data.content

import android.content.Context
import com.dailydivine.app.data.local.datastore.UserPreferences
import com.dailydivine.app.data.local.entity.Verse
import com.dailydivine.app.domain.GitaRefs
import com.dailydivine.app.domain.TranslationResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shows a Hinduism verse in the user's chosen language. The stored row stays English (Arnold's translation, or
 * DailyDivine's English meaning); on the way to the screen the row's Gita key(s) (see [GitaRefs]) are looked up in the
 * translation packs, and when a published pack of that language covers ALL of the row's verses its text replaces the
 * English. Anything else stays English, so a missing translation can never produce an empty screen, and a passage is
 * never shown with only part of its meaning. A new language is a new pack file: no change here.
 */
@Singleton
class VerseLocalizer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences
) {
    /** Loaded once, on first use (a few hundred KB of assets). */
    private val packs: List<TranslationPack> by lazy { TranslationPackLoader.loadAll(context) }

    /** The chosen language code, re-emitted when the user changes it. */
    val languageCode: Flow<String> = userPreferences.state.map { it.languageCode }.distinctUntilChanged()

    suspend fun currentLanguage(): String = userPreferences.state.first().languageCode

    /** The loaded translation packs, for the daily rotation. */
    fun packs(): List<TranslationPack> = packs

    fun localize(verse: Verse, lang: String): Verse {
        if (lang == TranslationResolver.FALLBACK_LANGUAGE) return verse
        val keys = GitaRefs.keysOf(verse.sourceReference)
        val text = TranslationResolver.textFor(keys, lang, packs)
        // The text now shown is DailyDivine's, not Arnold's: the reference line must say "Bhagavad Gita 2.20", not
        // "The Song Celestial (Arnold, 1885)", so the credit under the verse names the right author.
        return apply(verse, lang, text, GitaRefs.referenceOf(keys))
    }

    fun localize(verses: List<Verse>, lang: String): List<Verse> =
        if (lang == TranslationResolver.FALLBACK_LANGUAGE) verses else verses.map { localize(it, lang) }

    companion object {
        /** The verse with [text] as its meaning in [lang] (and [reference] as its reference line, if given); unchanged when there is no usable text. */
        fun apply(verse: Verse, lang: String, text: String?, reference: String? = null): Verse =
            if (text.isNullOrBlank()) verse
            else verse.copy(
                translatedText = text,
                languageCode = lang,
                sourceReference = if (reference.isNullOrBlank()) verse.sourceReference else reference
            )
    }
}
