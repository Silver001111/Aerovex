package com.example

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import com.example.data.AgriHawkI18n
import com.example.data.AgriHawkStorage
import com.example.data.AgriHawkUiState
import com.example.data.AppLanguage
import com.example.data.ChecklistItem
import com.example.data.FlightWindow
import com.example.data.ScanLogEntry
import com.example.data.TimeUtils
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AgriHawkStorageTest {

    private lateinit var context: Context
    private lateinit var storage: AgriHawkStorage

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("agrihawk_local_store", Context.MODE_PRIVATE)
            .edit { clear() }
        storage = AgriHawkStorage(context)
    }

    @Test
    fun defaults_loadCleanlyOnEmptyPreferences() {
        assertEquals(AppLanguage.EN, storage.loadLanguage())
        assertEquals("zone_a", storage.loadSelectedZoneId())

        val fw = storage.loadFlightWindow()
        assertTrue(TimeUtils.isDateInAllowedRange(fw.dateIso))
        assertTrue(TimeUtils.isValidTimeHm(fw.timeHm))

        assertTrue(storage.loadChecklist().isNotEmpty())
        assertTrue(storage.loadScanLogs().isNotEmpty())
    }

    @Test
    fun roundTripPersistence_savesAndLoadsAllFields() {
        storage.saveLanguage(AppLanguage.GU)
        assertEquals(AppLanguage.GU, storage.loadLanguage())

        storage.saveSelectedZoneId("zone_c")
        assertEquals("zone_c", storage.loadSelectedZoneId())

        val today = TimeUtils.todayIso()
        val window = FlightWindow(dateIso = today, timeHm = "16:30", updatedAtMillis = 1234L)
        storage.saveFlightWindow(window)
        assertEquals(window, storage.loadFlightWindow())

        val checklist = listOf(
            ChecklistItem("c1", "Open item", "zone_a", "Zone A", "08:00", "normal", null),
            ChecklistItem("c2", "Done item", "zone_b", "Zone B", "09:15", "watch", 5678L),
        )
        storage.saveChecklist(checklist)
        val loadedChecklist = storage.loadChecklist()
        assertEquals(2, loadedChecklist.size)
        assertNull(loadedChecklist[0].checkedAtMillis)
        assertEquals(5678L, loadedChecklist[1].checkedAtMillis)

        val logs = listOf(
            ScanLogEntry("s1", today, "12:30", "zone_c", "Zone C", "Quick Recon", "All good", "ok", 9),
        )
        storage.saveScanLogs(logs)
        assertEquals(logs, storage.loadScanLogs())
    }

    @Test
    fun malformedJson_fallsBackToValidDefaults() {
        val prefs = context.getSharedPreferences("agrihawk_local_store", Context.MODE_PRIVATE)
        prefs.edit {
            putString("flight_window", "{not valid json")
            putString("drone_checklist", "corrupt")
            putString("scan_logs", "[]nope")
        }

        val fw = storage.loadFlightWindow()
        assertTrue(TimeUtils.isDateInAllowedRange(fw.dateIso))
        assertTrue(TimeUtils.isValidTimeHm(fw.timeHm))
        assertTrue(storage.loadChecklist().isNotEmpty())
        assertTrue(storage.loadScanLogs().isNotEmpty())
    }

    @Test
    fun outOfRangeStoredFlightWindow_fallsBackToDefault() {
        val prefs = context.getSharedPreferences("agrihawk_local_store", Context.MODE_PRIVATE)
        val staleDate = TimeUtils.addDaysIso(TimeUtils.todayIso(), -10)
        prefs.edit {
            putString("flight_window", """{"dateIso":"$staleDate","timeHm":"06:30","updatedAtMillis":1}""")
        }

        val fw = storage.loadFlightWindow()
        assertTrue(TimeUtils.isDateInAllowedRange(fw.dateIso))
    }

    @Test
    fun buildExportJson_localizesContentForActiveLanguage() {
        val state = AgriHawkUiState(
            isLoading = false,
            language = AppLanguage.HI,
            flightWindow = FlightWindow(TimeUtils.todayIso(), "08:00", 1L),
            zones = storage.defaultZones(),
            checklist = storage.loadChecklist(),
            scanLogs = storage.loadScanLogs(),
        )

        val json = JSONObject(storage.buildExportJson(state))
        assertEquals("AgriHawk", json.getString("app"))
        assertEquals("hi", json.getString("language"))
        assertNotNull(json.getJSONObject("nextFlightWindow"))
        assertEquals(
            AgriHawkI18n.stringsFor(AppLanguage.HI).statusStandbyReady,
            json.getJSONObject("telemetry").getString("status"),
        )
        assertEquals(
            AgriHawkI18n.localizedZoneTitle("zone_a", "Zone A • North Plot", AppLanguage.HI),
            json.getJSONArray("zones").getJSONObject(0).getString("title"),
        )
    }
}

