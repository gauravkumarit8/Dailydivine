package com.dailydivine.app.data.content

import com.google.gson.Gson
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the Gita corpus and every translation pack (assets/gita) against data mistakes that only show on a device. */
class GitaCorpusAndPacksTest {
    private val gson = Gson()
    private val dir = File("src/main/assets/gita")
    private val book: GitaBook = gson.fromJson(File(dir, "gita_corpus.json").readText(Charsets.UTF_8), GitaBook::class.java)
    private val index: TranslationIndex = gson.fromJson(File(dir, "tr/index.json").readText(Charsets.UTF_8), TranslationIndex::class.java)
    private val packs: List<TranslationPack> = index.packs.map {
        gson.fromJson(File(dir, "tr/$it.json").readText(Charsets.UTF_8), TranslationPack::class.java)
    }
    private val expectedVerses = listOf(47, 72, 43, 42, 29, 47, 30, 28, 34, 42, 55, 20, 34, 27, 20, 24, 28, 78)
    private val corpusIds = book.chapters.flatMap { c -> c.passages.map { it.id } }.toSet()

    @Test fun hasEighteenChaptersInOrder() {
        assertEquals((1..18).toList(), book.chapters.map { it.number })
        assertTrue(book.chapters.all { it.title.isNotBlank() })
    }

    @Test fun everyChapterCoversItsVersesExactlyOnceInStandardNumbering() {
        for (chapter in book.chapters) {
            val covered = chapter.passages.filterNot { it.id.endsWith(".0") }.map { it.id.substringAfter('.').toInt() }
            assertEquals("chapter ${chapter.number}", (1..expectedVerses[chapter.number - 1]).toList(), covered.sorted())
        }
        assertEquals("700 verses plus the introduction of chapter 13", 701, corpusIds.size)
    }

    @Test fun passageIdsAreUniqueAndEveryPassageHasSanskrit() {
        val ids = book.chapters.flatMap { c -> c.passages.map { it.id } }
        assertEquals("duplicate passage ids", ids.size, ids.toSet().size)
        for (p in book.chapters.flatMap { it.passages }) {
            assertTrue("no Sanskrit for ${p.id}", p.sanskrit.any { it in '\u0900'..'\u097F' })
        }
    }

    @Test fun everyPackKeyExistsInTheCorpusAndHasText() {
        for (pack in packs) {
            for ((key, text) in pack.verses) {
                assertTrue("${pack.id}: unknown verse key $key", key in corpusIds)
                assertTrue("${pack.id}: empty text for $key", text.isNotBlank())
                assertFalse("${pack.id}: a double space in $key", text.contains("  "))
            }
        }
    }

    @Test fun publishedPacksCarryTheirLicenceCreditAndProvenance() {
        assertTrue(packs.isNotEmpty())
        assertEquals("pack ids must be unique", packs.size, packs.map { it.id }.toSet().size)
        for (p in packs.filter { it.status == "published" }) {
            assertTrue("${p.id}: language", p.language.length in 2..3)
            assertTrue("${p.id}: kind", p.kind in setOf("translation", "plain-words"))
            assertTrue("${p.id}: origin", p.origin in setOf("public-domain-text", "original-work"))
            assertTrue("${p.id}: translator", p.translator.isNotBlank())
            assertTrue("${p.id}: licence", p.license.isNotBlank())
            assertTrue("${p.id}: credit", p.credit.isNotBlank())
            assertTrue("${p.id}: title", p.title.isNotBlank())
            if (p.origin == "original-work") assertTrue("${p.id}: an original work needs a reviewer", p.reviewedBy.isNotBlank())
        }
    }

    @Test fun coverageOfTheShippedPacks() {
        val byId = packs.associateBy { it.id }
        assertEquals("Besant covers every passage", corpusIds, byId.getValue("en-besant-1922").verses.keys)
        val en = byId.getValue("en-dailydivine").verses.keys
        val hi = byId.getValue("hi-dailydivine").verses.keys
        assertEquals(349, en.size) // 49, 46, 43, 40 and 31 in batches 1 to 5, 33, 50 and 57 in batches 6 to 8 (some are reader-only)
        assertEquals("our English and Hindi meanings are written and reviewed together", en, hi)
        assertFalse("3.35 is deliberately without a plain-words meaning", "3.35" in en)
    }
}
