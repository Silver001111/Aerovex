package com.example

import com.example.data.AgriHawkI18n
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.FlightWindow
import com.example.data.ScanLogEntry
import com.example.data.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgriHawkLogicTest {

    @Test
    fun isValidTimeHm_acceptsStrict24HourRangeOnly() {
        assertTrue(TimeUtils.isValidTimeHm("00:00"))
        assertTrue(TimeUtils.isValidTimeHm("06:30"))
        assertTrue(TimeUtils.isValidTimeHm("23:59"))
        assertFalse(TimeUtils.isValidTimeHm("24:00"))
        assertFalse(TimeUtils.isValidTimeHm("12:60"))
        assertFalse(TimeUtils.isValidTimeHm("8:30"))
        assertFalse(TimeUtils.isValidTimeHm("08:3"))
        assertFalse(TimeUtils.isValidTimeHm(""))
    }

    @Test
    fun isPartialOrValidTimeHm_allowsValidPrefixesWithoutFalseErrors() {
        assertTrue(TimeUtils.isPartialOrValidTimeHm(""))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("0"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("08"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("08:"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("08:3"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("08:30"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("2"))
        assertTrue(TimeUtils.isPartialOrValidTimeHm("23:5"))

        assertFalse(TimeUtils.isPartialOrValidTimeHm("3"))
        assertFalse(TimeUtils.isPartialOrValidTimeHm("24"))
        assertFalse(TimeUtils.isPartialOrValidTimeHm("25:0"))
        assertFalse(TimeUtils.isPartialOrValidTimeHm("08:6"))
        assertFalse(TimeUtils.isPartialOrValidTimeHm("08:65"))
    }

    @Test
    fun formatTimeInputAutoColon_insertsColonAndStripsNonDigits() {
        assertEquals("0", TimeUtils.formatTimeInputAutoColon("0"))
        assertEquals("08", TimeUtils.formatTimeInputAutoColon("08"))
        assertEquals("08:3", TimeUtils.formatTimeInputAutoColon("083"))
        assertEquals("08:30", TimeUtils.formatTimeInputAutoColon("0830"))
        assertEquals("16:30", TimeUtils.formatTimeInputAutoColon("16a:309"))
    }

    @Test
    fun parseIsoDate_rejectsMalformedAndImpossibleDates() {
        assertNotNull(TimeUtils.parseIsoDate("2026-12-31"))
        assertNull(TimeUtils.parseIsoDate("2026-02-30"))
        assertNull(TimeUtils.parseIsoDate("31-12-2026"))
        assertNull(TimeUtils.parseIsoDate("not-a-date"))
    }

    @Test
    fun isDateInAllowedRange_enforcesTodayThroughTwoMonths() {
        val today = TimeUtils.todayIso()
        val max = TimeUtils.maxSelectableIso()
        val yesterday = TimeUtils.addDaysIso(today, -1)
        val afterMax = TimeUtils.addDaysIso(max, 1)

        assertTrue(TimeUtils.isDateInAllowedRange(today))
        assertTrue(TimeUtils.isDateInAllowedRange(max))
        assertFalse(TimeUtils.isDateInAllowedRange(yesterday))
        assertFalse(TimeUtils.isDateInAllowedRange(afterMax))
    }

    @Test
    fun nowIstSnapshot_returnsConsistentFormats() {
        val snap = TimeUtils.nowIstSnapshot(AgriHawkI18n.stringsFor(AppLanguage.EN))
        assertTrue(Regex("""^\d{4}-\d{2}-\d{2}$""").matches(snap.dateIso))
        assertTrue(Regex("""^\d{2}:\d{2}$""").matches(snap.timeHm))
        assertTrue(Regex("""^\d{2}:\d{2}:\d{2}$""").matches(snap.timeHms))
        assertTrue(snap.timeHms.startsWith(snap.timeHm))
        assertTrue(snap.displayDate.isNotBlank())
        assertTrue(snap.maxDateIso >= snap.dateIso)
    }

    @Test
    fun buildCalendarMonth_clampsSelectableDaysProperly() {
        val currentMonth = TimeUtils.buildCalendarMonth(0, AgriHawkI18n.stringsFor(AppLanguage.EN))
        val nonNullDays = currentMonth.days.filterNotNull()
        assertTrue(nonNullDays.isNotEmpty())
        assertEquals(1, nonNullDays.count { it.isToday })
        assertTrue(nonNullDays.first { it.isToday }.isSelectable)

        val todayIso = TimeUtils.todayIso()
        val maxIso = TimeUtils.maxSelectableIso()
        val pastDays = nonNullDays.filter { it.dateIso < todayIso }
        assertTrue(pastDays.all { !it.isSelectable })

        val plusTwo = TimeUtils.buildCalendarMonth(2, AgriHawkI18n.stringsFor(AppLanguage.EN))
        val afterMaxDays = plusTwo.days.filterNotNull().filter { it.dateIso > maxIso }
        assertTrue(afterMaxDays.all { !it.isSelectable })
    }

    @Test
    fun flightWindowCountdownLabel_handlesPastAndFutureWindows() {
        val s = AgriHawkI18n.stringsFor(AppLanguage.EN)
        val past = FlightWindow(TimeUtils.addDaysIso(TimeUtils.todayIso(), -1), "06:30", 0L)
        assertEquals(s.windowReady, TimeUtils.flightWindowCountdownLabel(past, s))

        val future = FlightWindow(TimeUtils.addDaysIso(TimeUtils.todayIso(), 5), "12:30", 0L)
        assertTrue(TimeUtils.flightWindowCountdownLabel(future, s).startsWith(s.countdownInPrefix))
    }

    @Test
    fun i18n_allLanguagesProvideCompleteTablesAndHelpers() {
        val quickEntry = ScanLogEntry(
            id = "scan_custom",
            dateIso = "2026-12-31",
            timeHm = "12:00",
            zoneId = "zone_a",
            zoneLabel = "Zone A • North Plot",
            sweepType = "Quick Recon",
            summary = "Manual field check sweep complete (Bt Cotton, NDVI 0.78).",
            severity = "ok",
            batteryUsedPercent = 8,
        )

        AppLanguage.entries.forEach { lang ->
            val s = AgriHawkI18n.stringsFor(lang)
            assertEquals(12, s.monthNames.size)
            assertEquals(12, s.monthShortNames.size)
            assertEquals(7, s.weekdayShortMonFirst.size)
            assertEquals(7, s.weekdayShortSunFirst.size)
            assertTrue(s.cdBatteryLevel(86).contains("86"))
            assertTrue(s.cdNorthIndicator.isNotBlank())
            assertFalse(s.mapSubtitle.contains("48dp"))
            AppTab.entries.forEach { tab -> assertTrue(s.tabLabel(tab).isNotBlank()) }
            assertTrue(AgriHawkI18n.localizedZoneTitle("zone_a", "Zone A", lang).isNotBlank())
            assertTrue(AgriHawkI18n.localizedChecklistTitle("chk_1", "Check", lang).isNotBlank())
            assertTrue(AgriHawkI18n.localizedSweepType("Quick Recon", lang).isNotBlank())
            assertTrue(AgriHawkI18n.localizedScanSummary(quickEntry, lang).isNotBlank())
        }
    }
}

