package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    @Test
    fun todayIso_uses_yyyy_mm_dd_format() {
        val today = DateUtils.todayIso()
        assertTrue("expected ISO date, got $today", today.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")))
    }

    @Test
    fun currentMonth_uses_yyyy_mm_format() {
        val month = DateUtils.currentMonth()
        assertTrue("expected ISO month, got $month", month.matches(Regex("^\\d{4}-\\d{2}$")))
    }

    @Test
    fun recentMonths_returns_count_months_oldest_to_newest() {
        val months = DateUtils.recentMonths(3)
        assertEquals(3, months.size)
        assertEquals(months.sorted(), months)
        assertEquals(DateUtils.currentMonth(), months.last())
    }

    @Test
    fun isoDaysFromNow_offset_matches_format() {
        val future = DateUtils.isoDaysFromNow(7)
        assertTrue(future.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")))
    }
}
