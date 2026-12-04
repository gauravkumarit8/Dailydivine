package com.dailydivine.app.domain

import com.dailydivine.app.data.content.GitaBook
import com.dailydivine.app.data.content.GitaChapter
import com.dailydivine.app.data.content.GitaPassage
import com.dailydivine.app.data.content.TranslationPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitaSearchTest {
    private val book = GitaBook(
        chapters = listOf(
            GitaChapter(2, "The Philosophy", listOf(
                GitaPassage("2.20", "Verse 20", "न जायते म्रियते वा", "Sanjaya said"),
                GitaPassage("2.47", "Verse 47", "कर्मण्येवाधिकारस्ते", null),
            )),
            GitaChapter(3, "Action", listOf(GitaPassage("3.8", "Verse 8", "नियतं कुरु कर्म त्वं", null))),
        )
    )
    private val besant = TranslationPack(id = "b", language = "en", status = "published", verses = mapOf(
        "2.20" to "The spirit is never born", "2.47" to "Thy right is to action only", "3.8" to "Do thou thine allotted work"))
    private val hindi = TranslationPack(id = "h", language = "hi", status = "published", verses = mapOf("2.47" to "तुम्हारा अधिकार केवल कर्म में है"))
    private val draft = TranslationPack(id = "d", language = "en", status = "draft", verses = mapOf("3.8" to "secret draft words"))
    private val packs = listOf(besant, hindi, draft)

    private fun ids(q: String, lang: String = "en") = GitaSearch.search(book, packs, lang, q).map { it.passage.id }

    @Test fun `a verse number finds that verse in any of the usual spellings`() {
        for (q in listOf("2.47", "2:47", "2 47", " 2.47 ")) assertEquals(q, listOf("2.47"), ids(q))
        assertEquals(listOf("3.8"), ids("3.8"))
    }

    @Test fun `an unknown verse number finds nothing`() = assertTrue(ids("9.99").isEmpty())

    @Test fun `an english word is found in the translation, in any case`() {
        assertEquals(listOf("2.20"), ids("NEVER BORN"))
        assertEquals(listOf("2.47"), ids("action only"))
    }

    @Test fun `every word must match`() = assertTrue(ids("never action").isEmpty())

    @Test fun `Devanagari is found in the Sanskrit`() = assertEquals(listOf("3.8"), ids("नियतं"))

    @Test fun `a Hindi reader can search in Hindi and still in English`() {
        assertEquals(listOf("2.47"), ids("अधिकार केवल", "hi"))
        assertEquals(listOf("2.20"), ids("spirit", "hi"))
    }

    @Test fun `Hindi text is not searched for an English reader`() = assertTrue(ids("अधिकार केवल", "en").isEmpty())

    @Test fun `the speaker is searchable and an unpublished pack never is`() {
        assertEquals(listOf("2.20"), ids("sanjaya"))
        assertTrue(ids("secret draft").isEmpty())
    }

    @Test fun `one letter or an empty query finds nothing`() {
        assertTrue(ids("").isEmpty())
        assertTrue(ids("   ").isEmpty())
        assertTrue(ids("a").isEmpty())
    }

    @Test fun `hits carry their chapter and the result list is capped`() {
        val hit = GitaSearch.search(book, packs, "en", "2.47").single()
        assertEquals(2, hit.chapterNumber)
        assertEquals("The Philosophy", hit.chapterTitle)
        assertEquals(1, GitaSearch.search(book, packs, "en", "th", limit = 1).size)
    }
}
