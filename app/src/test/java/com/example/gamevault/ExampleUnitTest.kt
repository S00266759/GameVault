package com.example.gamevault

import com.example.gamevault.ui.screens.isGameTitleValid
import com.example.gamevault.ui.screens.isReleaseYearValid
import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {

    @Test
    fun validTitleIsAccepted() {
        assertTrue(isGameTitleValid("Zelda BOTW"))
    }

    @Test
    fun emptyTitleIsRejected() {
        assertFalse(isGameTitleValid(""))
        assertFalse(isGameTitleValid("   "))
    }

    @Test
    fun validReleaseYearIsAccepted() {
        assertTrue(isReleaseYearValid("2017"))
        assertTrue(isReleaseYearValid("1950"))
        assertTrue(isReleaseYearValid("2100"))
    }

    @Test
    fun invalidReleaseYearIsRejected() {
        assertFalse(isReleaseYearValid("1949"))
        assertFalse(isReleaseYearValid("2101"))
        assertFalse(isReleaseYearValid("abcd"))
    }

    @Test
    fun emptyReleaseYearIsAllowed() {
        assertTrue(isReleaseYearValid(""))
    }
}