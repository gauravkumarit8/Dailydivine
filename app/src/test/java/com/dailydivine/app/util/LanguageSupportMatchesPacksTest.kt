package com.dailydivine.app.util

import com.dailydivine.app.data.content.TranslationIndex
import com.dailydivine.app.data.content.TranslationPack
import com.google.gson.Gson
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The language choices offered in Settings must be exactly the languages that have a published pack. */
class LanguageSupportMatchesPacksTest {
    private val dir = File("src/main/assets/gita/tr")
    private val gson = Gson()
    private val packs = gson.fromJson(File(dir, "index.json").readText(Charsets.UTF_8), TranslationIndex::class.java).packs
        .map { gson.fromJson(File(dir, "$it.json").readText(Charsets.UTF_8), TranslationPack::class.java) }

    @Test fun `the languages with a published pack, other than English, are exactly the ones offered for Hinduism`() {
        val withPacks = packs.filter { it.status == "published" && it.language != "en" }.map { it.language }.toSet()
        assertEquals(withPacks, LanguageSupport.PACK_LANGUAGES.getValue(1))
    }

    @Test fun `Hindi is offered for Hinduism only, English for every tradition`() {
        assertTrue(LanguageSupport.isAvailable(1, "hi"))
        assertFalse(LanguageSupport.isAvailable(2, "hi"))
        assertFalse(LanguageSupport.isAvailable(null, "hi"))
        assertTrue(LanguageSupport.isAvailable(2, "en"))
    }
}
