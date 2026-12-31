package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Strict 24-hour IST (Asia/Kolkata) date and time utilities.
 * Never produces AM/PM strings anywhere.
 */
object TimeUtils {
    val IST_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    val QUICK_PRESETS: List<String> = listOf("06:30", "08:00", "12:30", "16:30")
    const val AUTO_CLEAR_MS: Long = 24L * 60L * 60L * 1000L

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = IST_ZONE }

    private fun hmFormat(): SimpleDateFormat =
        SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = IST_ZONE }

    private fun hmsFormat(): SimpleDateFormat =
        SimpleDateFormat("HH:mm:ss", Locale.US).apply { timeZone = IST_ZONE }

    private fun displayDateFormat(): SimpleDateFormat =
        SimpleDateFormat("EEE, dd MMM", Locale.US).apply { timeZone = IST_ZONE }

    private fun shortDateFormat(): SimpleDateFormat =
        SimpleDateFormat("dd MMM yyyy", Locale.US).apply { timeZone = IST_ZONE }

    private fun monthTitleFormat(): SimpleDateFormat =
        SimpleDateFormat("MMMM yyyy", Locale.US).apply { timeZone = IST_ZONE }

    fun nowIstCalendar(): Calendar = Calendar.getInstance(IST_ZONE)

    fun todayIso(): String = isoFormat().format(Date())

    fun nowHmIst(): String = hmFormat().format(Date())

    fun nowHmsIst(): String = hmsFormat().format(Date())

    private fun formatDisplayDate(cal: Calendar, strings: AgriHawkStrings? = null): String {
        if (strings == null) return displayDateFormat().format(cal.time)
        val weekday = strings.weekdayShortSunFirst[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val day = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val month = strings.monthShortNames[cal.get(Calendar.MONTH)]
        return "$weekday, $day $month"
    }

    data class IstSnapshot(
        val dateIso: String,
        val timeHm: String,
        val timeHms: String,
        val displayDate: String,
        val maxDateIso: String,
    )

    /**
     * Captures a single IST instant so date/time fields never straddle midnight.
     */
    fun nowIstSnapshot(strings: AgriHawkStrings? = null): IstSnapshot {
        val cal = nowIstCalendar()
        val nowDate = cal.time
        val maxCal = (cal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 2)
        }
        return IstSnapshot(
            dateIso = isoFormat().format(nowDate),
            timeHm = hmFormat().format(nowDate),
            timeHms = hmsFormat().format(nowDate),
            displayDate = formatDisplayDate(cal, strings),
            maxDateIso = isoFormat().format(maxCal.time),
        )
    }

    fun todayDisplayIst(strings: AgriHawkStrings? = null): String =
        formatDisplayDate(nowIstCalendar(), strings)

    /**
     * Exact +2 calendar months from today in IST (inclusive selectable upper bound).
     */
    fun maxSelectableIso(): String {
        val cal = nowIstCalendar().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 2)
        }
        return isoFormat().format(cal.time)
    }

    fun isDateInAllowedRange(dateIso: String): Boolean {
        val parsed = parseIsoDate(dateIso) ?: return false
        val min = parseIsoDate(todayIso()) ?: return false
        val max = parseIsoDate(maxSelectableIso()) ?: return false
        return !parsed.before(min) && !parsed.after(max)
    }

    fun formatReadableDate(dateIso: String, strings: AgriHawkStrings? = null): String {
        val today = todayIso()
        val tomorrow = addDaysIso(today, 1)
        return when (dateIso) {
            today -> strings?.todayLabel ?: "Today"
            tomorrow -> strings?.tomorrowLabel ?: "Tomorrow"
            else -> {
                val parsed = parseIsoDate(dateIso) ?: return dateIso
                if (strings == null) return displayDateFormat().format(parsed)
                val cal = nowIstCalendar().apply { time = parsed }
                val weekday = strings.weekdayShortSunFirst[cal.get(Calendar.DAY_OF_WEEK) - 1]
                val day = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
                val month = strings.monthShortNames[cal.get(Calendar.MONTH)]
                "$weekday, $day $month"
            }
        }
    }

    fun formatShortDate(dateIso: String, strings: AgriHawkStrings? = null): String {
        val parsed = parseIsoDate(dateIso) ?: return dateIso
        if (strings == null) return shortDateFormat().format(parsed)
        val cal = nowIstCalendar().apply { time = parsed }
        val day = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val month = strings.monthShortNames[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$day $month $year"
    }

    fun addDaysIso(baseIso: String, days: Int): String {
        val base = parseIsoDate(baseIso) ?: Date()
        val cal = nowIstCalendar().apply {
            time = base
            add(Calendar.DAY_OF_YEAR, days)
        }
        return isoFormat().format(cal.time)
    }

    fun parseIsoDate(dateIso: String): Date? {
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(dateIso)) return null
        return runCatching {
            isoFormat().apply { isLenient = false }.parse(dateIso)
        }.getOrNull()
    }

    /**
     * Auto-inserts `:` as the user types digits, keeping strict HH:MM numeric shape.
     */
    fun formatTimeInputAutoColon(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(4)
        return when {
            digits.length <= 2 -> digits
            else -> "${digits.substring(0, 2)}:${digits.substring(2)}"
        }
    }

    /**
     * Strict 24-hour validation: 00:00 through 23:59 only.
     */
    fun isValidTimeHm(value: String): Boolean {
        val match = Regex("""^(\d{2}):(\d{2})$""").matchEntire(value.trim()) ?: return false
        val hour = match.groupValues[1].toIntOrNull() ?: return false
        val minute = match.groupValues[2].toIntOrNull() ?: return false
        return hour in 0..23 && minute in 0..59
    }

    /**
     * Returns true while the user is typing a valid prefix of a 24-hour HH:MM time
     * (e.g. "", "0", "08", "08:", "08:3") or a complete valid time ("08:30"),
     * so valid partial inputs do not flash an error state.
     */
    fun isPartialOrValidTimeHm(value: String): Boolean {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return true
        val digits = trimmed.filter { it.isDigit() }
        if (digits.length > 4) return false
        return when (digits.length) {
            1 -> digits[0] in '0'..'2'
            2 -> (digits.toIntOrNull() ?: 99) in 0..23
            3 -> {
                val hour = digits.substring(0, 2).toIntOrNull() ?: return false
                hour in 0..23 && digits[2] in '0'..'5'
            }
            4 -> isValidTimeHm("${digits.substring(0, 2)}:${digits.substring(2)}")
            else -> false
        }
    }

    data class CalendarDayCell(
        val dateIso: String,
        val dayNumber: Int,
        val isSelectable: Boolean,
        val isToday: Boolean,
        val isCurrentMonth: Boolean,
    )

    data class CalendarMonthData(
        val monthTitle: String,
        val days: List<CalendarDayCell?>, // Null entries represent leading empty weekday slots
    )

    /**
     * Generates a month grid starting Monday..Sunday for the given monthOffset from today (IST).
     */
    fun buildCalendarMonth(monthOffset: Int, strings: AgriHawkStrings? = null): CalendarMonthData {
        val todayStr = todayIso()
        val maxStr = maxSelectableIso()
        val cal = nowIstCalendar().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, monthOffset)
        }
        val title = if (strings != null) {
            "${strings.monthNames[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
        } else {
            monthTitleFormat().format(cal.time)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        // Map Calendar weekday (SUN=1..SAT=7) to Monday-first index (MON=0..SUN=6)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val leadingEmptySlots = (firstDayOfWeek + 5) % 7

        val cells = mutableListOf<CalendarDayCell?>()
        repeat(leadingEmptySlots) { cells.add(null) }

        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val iso = isoFormat().format(cal.time)
            val inRange = iso >= todayStr && iso <= maxStr
            cells.add(
                CalendarDayCell(
                    dateIso = iso,
                    dayNumber = day,
                    isSelectable = inRange,
                    isToday = iso == todayStr,
                    isCurrentMonth = true,
                ),
            )
        }
        return CalendarMonthData(monthTitle = title, days = cells)
    }

    /**
     * Formats countdown to the scheduled flight window in IST.
     */
    fun flightWindowCountdownLabel(window: FlightWindow, strings: AgriHawkStrings? = null): String {
        val date = parseIsoDate(window.dateIso) ?: return ""
        val parts = window.timeHm.split(":")
        if (parts.size != 2) return ""
        val hour = parts[0].toIntOrNull() ?: return ""
        val minute = parts[1].toIntOrNull() ?: return ""

        val target = nowIstCalendar().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMs = target.timeInMillis - System.currentTimeMillis()
        if (diffMs <= 0L) return strings?.windowReady ?: "Window ready"
        val prefix = strings?.countdownInPrefix ?: "in"
        val totalMinutes = diffMs / 60_000L
        val days = totalMinutes / (60L * 24L)
        val hours = (totalMinutes % (60L * 24L)) / 60L
        val mins = totalMinutes % 60L
        return when {
            days > 0 -> "$prefix ${days}d ${hours}h"
            hours > 0 -> "$prefix ${hours}h ${mins}m"
            else -> "$prefix ${mins}m"
        }
    }
}
