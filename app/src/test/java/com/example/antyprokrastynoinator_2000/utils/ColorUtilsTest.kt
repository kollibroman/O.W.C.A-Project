package com.example.antyprokrastynoinator_2000.utils

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorUtilsTest {

    private val fallback = Color(0xFF000001)

    @Test
    fun shouldParseColorWhenStoredWithHexPrefix() {
        // when
        val result = "0xFF8B1E3F".toColorOrDefault(fallback)

        // then
        assertEquals(Color(0xFF8B1E3F), result)
    }

    @Test
    fun shouldParseColorWhenStoredWithHashPrefix() {
        // when
        val result = "#FF1E4E79".toColorOrDefault(fallback)

        // then
        assertEquals(Color(0xFF1E4E79), result)
    }

    @Test
    fun shouldAddOpaqueAlphaWhenColorHasSixDigits() {
        // when
        val result = "2E6F95".toColorOrDefault(fallback)

        // then
        assertEquals(Color(0xFF2E6F95), result)
    }

    @Test
    fun shouldReturnDefaultWhenStringIsNull() {
        // when
        val result = (null as String?).toColorOrDefault(fallback)

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnDefaultWhenStringIsEmpty() {
        // when
        val result = "".toColorOrDefault(fallback)

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnDefaultWhenStringIsNotHex() {
        // when
        val result = "0xZZZZZZZZ".toColorOrDefault(fallback)

        // then
        assertEquals(fallback, result)
    }

    @Test
    fun shouldReturnDefaultWhenStringHasWrongLength() {
        // when
        val result = "0xFFF".toColorOrDefault(fallback)

        // then
        assertEquals(fallback, result)
    }
}
