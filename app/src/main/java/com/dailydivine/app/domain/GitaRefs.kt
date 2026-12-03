package com.dailydivine.app.domain

/**
 * The canonical Gita verse key ("chapter.verse", standard 700-verse numbering) of a Hinduism row, read from its
 * reference line: "Bhagavad Gita 2.47" gives [2.47]; "The Song Celestial, Ch. II (Arnold, 1885) · Gita 2.47-48"
 * gives [2.47, 2.48]; a row with no Gita reference gives an empty list. This key is what ties the daily verses,
 * the reader and the translation packs together.
 */
object GitaRefs {
    private val REF = Regex("""Gita (\d+)\.(\d+)(?:-(\d+))?""")

    fun keysOf(sourceReference: String): List<String> {
        val m = REF.find(sourceReference) ?: return emptyList()
        val chapter = m.groupValues[1]
        val first = m.groupValues[2].toInt()
        val last = m.groupValues[3].takeIf { it.isNotEmpty() }?.toInt() ?: first
        if (last < first) return emptyList()
        return (first..last).map { "$chapter.$it" }
    }

    /** The plain reference line for [keys]: ["2.47"] gives "Bhagavad Gita 2.47"; ["2.47","2.48"] gives "Bhagavad Gita 2.47-48". */
    fun referenceOf(keys: List<String>): String {
        if (keys.isEmpty()) return ""
        val first = keys.first()
        val lastVerse = keys.last().substringAfter('.')
        return if (keys.size == 1) "Bhagavad Gita $first" else "Bhagavad Gita $first-$lastVerse"
    }
}
