package com.dailydivine.app.domain

import com.dailydivine.app.data.content.GitaBook
import com.dailydivine.app.data.content.GitaPassage
import com.dailydivine.app.data.content.TranslationPack
import java.util.Locale

/** A passage found by [GitaSearch], with the chapter it belongs to. */
data class GitaHit(val chapterNumber: Int, val chapterTitle: String, val passage: GitaPassage)

/**
 * Search inside the Gita reader. Pure and Android-free (unit-tested).
 * - A verse number ("2.47", "2:47" or "2 47") finds that verse.
 * - Anything else: every word typed must appear (anywhere, any case) in the verse's Sanskrit, its speaker, or its
 *   text in the reader's language or in English, so a Hindi reader can search in Hindi, English or Devanagari.
 * - At least two characters are needed for a word search (one letter would match almost everything).
 */
object GitaSearch {
    private val VERSE_KEY = Regex("""^(\d{1,2})\s*[.:\s]\s*(\d{1,3})$""")

    fun search(book: GitaBook, packs: List<TranslationPack>, language: String, query: String, limit: Int = 40): List<GitaHit> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return emptyList()

        VERSE_KEY.matchEntire(q)?.let { m ->
            val key = "${m.groupValues[1].toInt()}.${m.groupValues[2].toInt()}"
            return book.chapters.flatMap { c -> c.passages.filter { it.id == key }.map { GitaHit(c.number, c.title, it) } }
        }

        if (q.length < 2) return emptyList()
        val words = q.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val usable = packs.filter { it.status == TranslationResolver.PUBLISHED && (it.language == language || it.language == TranslationResolver.FALLBACK_LANGUAGE) }
        val hits = ArrayList<GitaHit>()
        for (chapter in book.chapters) {
            for (p in chapter.passages) {
                val haystack = buildString {
                    append(p.sanskrit).append(' ').append(p.speaker.orEmpty())
                    for (pack in usable) pack.verses[p.id]?.let { append(' ').append(it) }
                }.lowercase(Locale.ROOT)
                if (words.all { haystack.contains(it) }) {
                    hits += GitaHit(chapter.number, chapter.title, p)
                    if (hits.size >= limit) return hits
                }
            }
        }
        return hits
    }
}
