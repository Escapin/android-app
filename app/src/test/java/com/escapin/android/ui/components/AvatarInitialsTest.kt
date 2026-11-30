package com.escapin.android.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarInitialsTest {

    @Test
    fun twoWords_givesTwoLetters() = assertEquals("TA", avatarInitials("Tamara Andorine"))

    @Test
    fun moreThanTwoWords_keepsFirstTwo() = assertEquals("JD", avatarInitials("jean de la Fontaine"))

    @Test
    fun oneWord_givesOneLetter() = assertEquals("J", avatarInitials("jules"))

    @Test
    fun extraSpaces_areIgnored() = assertEquals("CL", avatarInitials("  Carine   Lecomte "))

    @Test
    fun accents_areUppercased() = assertEquals("ÉÀ", avatarInitials("émilie àlbert"))

    @Test
    fun emoji_isNotSplit() = assertEquals("😀B", avatarInitials("😀 bob"))

    @Test
    fun emptyName_givesEmptyString() {
        assertEquals("", avatarInitials(""))
        assertEquals("", avatarInitials("   "))
    }
}
