package com.dailydivine.app.data.content

/**
 * One passage of the Gita corpus (assets/gita/gita_corpus.json). [id] is the canonical key "chapter.verse" in the
 * standard 700-verse numbering ("13.0" is Arjuna's question that opens chapter 13). The corpus holds only what
 * is the same in every language: the key, the label, the speaker and the Sanskrit. Translations are separate
 * packs (see [TranslationPack]), so a new language never changes this file.
 */
data class GitaPassage(
    val id: String,
    val label: String,
    val sanskrit: String,
    val speaker: String? = null
)

data class GitaChapter(val number: Int, val title: String, val passages: List<GitaPassage>)

data class GitaBook(val version: Int = 0, val source: String = "", val chapters: List<GitaChapter> = emptyList())

/**
 * One translation (assets/gita/tr/<id>.json): who wrote it, under what licence, what to credit, whether it
 * is published, and the text for each verse key it covers. A pack need not cover every verse.
 *
 * [kind]: "translation" (a full translation, e.g. Besant) or "plain-words" (a short meaning).
 * [origin]: "public-domain-text" (someone else's public-domain work) or "original-work" (written for the app
 * and reviewed by [reviewedBy]).
 */
data class TranslationPack(
    val id: String = "",
    val language: String = "",
    val kind: String = "",
    val title: String = "",
    val translator: String = "",
    val license: String = "",
    val credit: String = "",
    val status: String = "",
    val origin: String = "",
    val reviewedBy: String = "",
    val priority: Int = 0,
    val verses: Map<String, String> = emptyMap()
)

/** assets/gita/tr/index.json: which pack files the app loads. */
data class TranslationIndex(val packs: List<String> = emptyList())
