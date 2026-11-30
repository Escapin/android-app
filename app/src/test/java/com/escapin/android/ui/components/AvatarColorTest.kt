package com.escapin.android.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarColorTest {

    @Test
    fun sameSeed_givesSameIndex() {
        assertEquals(avatarColorIndex("Tamara Andorine", 3), avatarColorIndex("Tamara Andorine", 3))
        assertEquals(avatarColorIndex("user-42", 3), avatarColorIndex("user-42", 3))
    }

    @Test
    fun index_isAlwaysInRange() {
        val seeds = listOf("", "a", "Jules", "Carine Lecomte", "polygenelubricants", "ÉÀü 😀", "x".repeat(1_000))
        for (count in 1..5) {
            for (seed in seeds) {
                val index = avatarColorIndex(seed, count)
                assertTrue("seed=\"$seed\" count=$count → $index", index in 0 until count)
            }
        }
    }

    @Test
    fun negativeHashCode_givesPositiveIndex() {
        // "polygenelubricants".hashCode() == Int.MIN_VALUE : le cas où un % brut serait négatif.
        assertEquals(Int.MIN_VALUE, "polygenelubricants".hashCode())
        assertTrue(avatarColorIndex("polygenelubricants", 3) in 0 until 3)
    }

    @Test
    fun emptySeed_isValid() {
        assertEquals(0, avatarColorIndex("", 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroCount_isRejected() {
        avatarColorIndex("Jules", 0)
    }
}
