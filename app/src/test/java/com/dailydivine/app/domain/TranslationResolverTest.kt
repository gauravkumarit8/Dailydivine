package com.dailydivine.app.domain

import com.dailydivine.app.data.content.TranslationPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationResolverTest {
    private fun pack(id: String, lang: String, kind: String, priority: Int, verses: Map<String, String>, status: String = "published", credit: String = "credit $id") =
        TranslationPack(id = id, language = lang, kind = kind, title = id, status = status, priority = priority, verses = verses, credit = credit)

    private val besant = pack("en-besant", "en", "translation", 10, mapOf("2.47" to "Besant 2.47", "2.48" to "Besant 2.48"))
    private val enOwn = pack("en-own", "en", "plain-words", 20, mapOf("2.47" to "own en 2.47"))
    private val hiOwn = pack("hi-own", "hi", "plain-words", 20, mapOf("2.47" to "hindi 2.47"))
    private val all = listOf(enOwn, hiOwn, besant) // deliberately not in priority order

    @Test fun `english shows every english pack that has the verse, in priority order`() {
        val r = TranslationResolver.resolve("2.47", "en", all)
        assertEquals(listOf("en-besant", "en-own"), r.items.map { it.packId })
        assertFalse(r.usedFallback)
    }

    @Test fun `a verse covered by only one english pack shows just that pack`() {
        assertEquals(listOf("en-besant"), TranslationResolver.resolve("2.48", "en", all).items.map { it.packId })
    }

    @Test fun `a language that has the verse shows only that language and no fallback`() {
        val r = TranslationResolver.resolve("2.47", "hi", all)
        assertEquals(listOf("hi-own"), r.items.map { it.packId })
        assertFalse(r.usedFallback)
    }

    @Test fun `a language without the verse falls back to english and says so`() {
        val r = TranslationResolver.resolve("2.48", "hi", all)
        assertEquals(listOf("en-besant"), r.items.map { it.packId })
        assertTrue(r.usedFallback)
    }

    @Test fun `an unpublished pack is never shown`() {
        val draft = pack("hi-draft", "hi", "plain-words", 5, mapOf("2.48" to "draft"), status = "draft")
        val r = TranslationResolver.resolve("2.48", "hi", all + draft)
        assertTrue(r.items.none { it.packId == "hi-draft" })
        assertTrue(r.usedFallback)
    }

    @Test fun `a verse in no pack gives an empty result and english has no further fallback`() {
        val r = TranslationResolver.resolve("9.99", "en", all)
        assertTrue(r.items.isEmpty())
        assertFalse(r.usedFallback)
    }

    @Test fun `an unknown language behaves like a language without the verse`() {
        val r = TranslationResolver.resolve("2.47", "ta", all)
        assertTrue(r.usedFallback)
        assertEquals(2, r.items.size)
    }

    @Test fun `credits come from the published packs, english first and without duplicates`() {
        val draft = pack("x", "hi", "plain-words", 1, emptyMap(), status = "draft", credit = "draft credit")
        val credits = TranslationResolver.credits(listOf(hiOwn, enOwn, besant, draft))
        assertEquals(listOf("credit en-besant", "credit en-own", "credit hi-own"), credits)
    }

    @Test fun `text for one verse comes from the pack of that language`() =
        assertEquals("hindi 2.47", TranslationResolver.textFor(listOf("2.47"), "hi", all))

    @Test fun `text for a passage needs every verse and joins them with a line break`() {
        val twoVerses = pack("hi-two", "hi", "plain-words", 5, mapOf("2.47" to "a", "2.48" to "b"))
        assertEquals("a\nb", TranslationResolver.textFor(listOf("2.47", "2.48"), "hi", listOf(twoVerses)))
        // only one of the two verses is covered: no partial meaning
        assertEquals(null, TranslationResolver.textFor(listOf("2.47", "2.48"), "hi", all))
    }

    @Test fun `text for an unpublished pack, an unknown language or no key is null`() {
        val draft = pack("hi-draft", "hi", "plain-words", 5, mapOf("2.47" to "draft"), status = "draft")
        assertEquals(null, TranslationResolver.textFor(listOf("2.47"), "hi", listOf(draft)))
        assertEquals(null, TranslationResolver.textFor(listOf("2.47"), "ta", all))
        assertEquals(null, TranslationResolver.textFor(emptyList(), "hi", all))
    }

    @Test fun `when two packs of a language cover the verse the lower priority number wins`() {
        val first = pack("hi-a", "hi", "plain-words", 1, mapOf("2.47" to "first"))
        val second = pack("hi-b", "hi", "plain-words", 9, mapOf("2.47" to "second"))
        assertEquals("first", TranslationResolver.textFor(listOf("2.47"), "hi", listOf(second, first)))
    }
}
