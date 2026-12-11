package com.example

import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Local unit tests executed on the JVM (no Android device required).
 */
class ExampleUnitTest {

    @Test
    fun language_codes_round_trip() {
        assertEquals("fr", AppLanguage.FR.code)
        assertEquals("en", AppLanguage.EN.code)
        assertEquals("sw", AppLanguage.SW.code)
        assertEquals(AppLanguage.FR, AppLanguage.fromCode("fr"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.SW, AppLanguage.fromCode("sw"))
    }

    @Test
    fun unknown_language_falls_back_to_french() {
        assertEquals(AppLanguage.FR, AppLanguage.fromCode("de"))
        assertEquals(AppLanguage.FR, AppLanguage.fromCode(null))
    }
}
