package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Date helpers compatible with minSdk 24 (java.time desugaring not required).
 * All formats use Locale.US so digits are always ASCII and sortable as ISO text.
 */
object DateUtils {
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val isoMonthFormat = SimpleDateFormat("yyyy-MM", Locale.US)

    /** Today as YYYY-MM-DD. */
    fun todayIso(): String = isoDateFormat.format(Date())

    /** Current month as YYYY-MM. */
    fun currentMonth(): String = isoMonthFormat.format(Date())

    /** Date offset from today by [days] (negative allowed), formatted YYYY-MM-DD. */
    fun isoDaysFromNow(days: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return isoDateFormat.format(calendar.time)
    }

    /** The most recent [count] months (oldest → newest), e.g. ["2026-10", "2026-11", "2026-12"]. */
    fun recentMonths(count: Int = 3): List<String> {
        val calendar = Calendar.getInstance()
        val result = ArrayList<String>(count)
        repeat(count) { offset ->
            calendar.time = Date()
            calendar.add(Calendar.MONTH, -(count - 1 - offset))
            result.add(isoMonthFormat.format(calendar.time))
        }
        return result
    }
}
