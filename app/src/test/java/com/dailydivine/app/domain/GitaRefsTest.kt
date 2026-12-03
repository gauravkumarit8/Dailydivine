package com.dailydivine.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitaRefsTest {
    @Test fun `a Gita row gives one key`() = assertEquals(listOf("2.47"), GitaRefs.keysOf("Bhagavad Gita 2.47"))

    @Test fun `an Arnold row gives the verse it translates`() =
        assertEquals(listOf("2.20"), GitaRefs.keysOf("The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.20"))

    @Test fun `a range is expanded`() =
        assertEquals(listOf("2.47", "2.48"), GitaRefs.keysOf("The Song Celestial, Ch. II (Arnold, 1885) \u00B7 Gita 2.47-48"))

    @Test fun `a longer range and a two-digit chapter`() {
        assertEquals(listOf("2.23", "2.24", "2.25"), GitaRefs.keysOf("x \u00B7 Gita 2.23-25"))
        assertEquals(listOf("18.66"), GitaRefs.keysOf("Bhagavad Gita 18.66"))
    }

    @Test fun `rows without a Gita reference give no key`() {
        assertTrue(GitaRefs.keysOf("Psalm 23:1-4 (KJV)").isEmpty())
        assertTrue(GitaRefs.keysOf("").isEmpty())
        assertTrue(GitaRefs.keysOf("Bhagavad Gita 2.48-47").isEmpty()) // a backwards range is not a verse
    }

    @Test fun `the plain reference line is built from the keys`() {
        assertEquals("Bhagavad Gita 2.20", GitaRefs.referenceOf(listOf("2.20")))
        assertEquals("Bhagavad Gita 2.47-48", GitaRefs.referenceOf(listOf("2.47", "2.48")))
        assertEquals("", GitaRefs.referenceOf(emptyList()))
    }
}
