package com.example

import android.app.Application
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import com.example.data.AgriHawkI18n
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.TimeUtils
import com.example.data.ToastVariant
import com.example.ui.AgriHawkViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AgriHawkViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("agrihawk_local_store", Application.MODE_PRIVATE)
            .edit { clear() }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createHydratedViewModel(): AgriHawkViewModel {
        val vm = AgriHawkViewModel(app)
        advanceAndRun(400L)
        return vm
    }

    private fun advanceAndRun(ms: Long) {
        testDispatcher.scheduler.advanceTimeBy(ms)
        testDispatcher.scheduler.runCurrent()
    }

    @Test
    fun hydrate_clearsLoadingAndLoadsDefaults() {
        val vm = createHydratedViewModel()
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.checklist.isNotEmpty())
        assertTrue(state.scanLogs.isNotEmpty())
        assertEquals(AppTab.OVERVIEW, state.activeTab)
    }

    @Test
    fun setLanguage_updatesStateAndShowsSuccessToast() {
        val vm = createHydratedViewModel()
        vm.setLanguage(AppLanguage.GU)

        assertEquals(AppLanguage.GU, vm.uiState.value.language)
        assertEquals(
            AgriHawkI18n.stringsFor(AppLanguage.GU).toastLanguageChanged,
            vm.uiState.value.toasts.last().message,
        )
    }

    @Test
    fun calendarDateSelection_rejectsOutOfRangeAndAcceptsValidDate() {
        val vm = createHydratedViewModel()
        vm.openCalendarSheet()
        assertTrue(vm.uiState.value.isCalendarSheetOpen)

        val invalidDate = TimeUtils.addDaysIso(TimeUtils.todayIso(), -3)
        vm.onCalendarDateSelected(invalidDate, isSelectable = false)
        assertTrue(vm.uiState.value.isCalendarSheetOpen)
        assertEquals(ToastVariant.ERROR, vm.uiState.value.toasts.last().variant)
        assertTrue(vm.uiState.value.toasts.last().isInvalidDate)

        val validDate = TimeUtils.addDaysIso(TimeUtils.todayIso(), 2)
        vm.onCalendarDateSelected(validDate, isSelectable = true)
        assertFalse(vm.uiState.value.isCalendarSheetOpen)
        assertEquals(validDate, vm.uiState.value.flightWindow?.dateIso)
    }

    @Test
    fun confirmFlightWindow_rejectsInvalidTime() {
        val vm = createHydratedViewModel()
        vm.openCalendarSheet()
        vm.updateDraftTimeInput("2599")
        vm.confirmFlightWindowFromSheet()

        assertTrue(vm.uiState.value.isCalendarSheetOpen)
        assertEquals(ToastVariant.WARN, vm.uiState.value.toasts.last().variant)
    }

    @Test
    fun toggleChecklistItem_marksDoneAndReopens() {
        val vm = createHydratedViewModel()
        val id = vm.uiState.value.checklist.first().id

        vm.toggleChecklistItem(id)
        assertTrue(vm.uiState.value.checklist.first { it.id == id }.isDone)

        vm.toggleChecklistItem(id)
        assertFalse(vm.uiState.value.checklist.first { it.id == id }.isDone)
    }

    @Test
    fun jumpToZoneAndLogQuickScan_updateTabZoneAndPrependLog() {
        val vm = createHydratedViewModel()
        val beforeCount = vm.uiState.value.scanLogs.size

        vm.jumpToZoneOnMap("zone_c")
        assertEquals(AppTab.MAP, vm.uiState.value.activeTab)
        assertEquals("zone_c", vm.uiState.value.selectedZoneId)

        vm.logQuickScan()
        val logs = vm.uiState.value.scanLogs
        assertEquals(beforeCount + 1, logs.size)
        assertEquals("zone_c", logs.first().zoneId)
        assertEquals("Quick Recon", logs.first().sweepType)
    }
}
