package com.example.antyprokrastynoinator_2000.utils

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorUtilsTest {

    private val fallback = Color(0xFF2E6F95)

    @Test
    fun shouldParseColorWhenStoredWithHexPrefix() {
        // when
        val result = parseColorString("0xFF8B1E3F")

        // then
        assertEquals(Color(0xFF8B1E3F), result)
    }

    @Test
    fun shouldParseColorWhenStoredWithHashPrefix() {
        // when
        val result = parseColorString("#FF1E4E79")

        // then
        assertEquals(Color(0xFF1E4E79), result)
    }

    @Test
    fun shouldAddOpaqueAlphaWhenColorHasSixDigits() {
        // when
        val result = parseColorString("2E6F95")

        // then
        assertEquals(Color(0xFF2E6F95), result)
    }

    @Test
    fun shouldReturnFallbackWhenStringIsNull() {
        // when
        val result = parseColorString(null)

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnFallbackWhenStringIsEmpty() {
        // when
        val result = parseColorString("")

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnFallbackWhenStringIsNotHex() {
        // when
        val result = parseColorString("0xZZZZZZZZ")

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnFallbackWhenStringHasWrongLength() {
        // when
        val result = parseColorString("0xFFF")

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldWriteColorInStoredFormat() {
        // when
        val result = Color(0xFF8B1E3F).toColorString()

        // then
        assertEquals("0xFF8B1E3F", result)
    }
}
