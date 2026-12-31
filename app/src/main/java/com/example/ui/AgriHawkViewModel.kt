package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgriHawkI18n
import com.example.data.AgriHawkStorage
import com.example.data.AgriHawkStrings
import com.example.data.AgriHawkUiState
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.FlightWindow
import com.example.data.ScanLogEntry
import com.example.data.TimeUtils
import com.example.data.ToastMessage
import com.example.data.ToastVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class AgriHawkViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AgriHawkStorage(application.applicationContext)
    private val toastIdCounter = AtomicLong(1L)

    private val initialLang = storage.loadLanguage()
    private val initialStrings = AgriHawkI18n.stringsFor(initialLang)
    private val initialSnapshot = TimeUtils.nowIstSnapshot(initialStrings)

    private val _uiState = MutableStateFlow(
        AgriHawkUiState(
            isLoading = true,
            language = initialLang,
            liveDateLabel = initialSnapshot.displayDate,
            liveTimeHm = initialSnapshot.timeHm,
            liveTimeHms = initialSnapshot.timeHms,
            todayIso = initialSnapshot.dateIso,
            maxDateIso = initialSnapshot.maxDateIso,
            zones = storage.defaultZones(),
        ),
    )
    val uiState: StateFlow<AgriHawkUiState> = _uiState.asStateFlow()

    private fun currentStrings(): AgriHawkStrings = AgriHawkI18n.stringsFor(_uiState.value.language)

    init {
        hydrateFromStorage()
        startIstClockTicker()
        startAutoClearTicker()
    }

    private fun hydrateFromStorage() {
        viewModelScope.launch {
            val savedLang = storage.loadLanguage()
            val s = AgriHawkI18n.stringsFor(savedLang)
            val flightWindow = storage.loadFlightWindow()
            val cleanedChecklist = pruneExpiredCheckedItems(storage.loadChecklist())
            storage.saveChecklist(cleanedChecklist)
            val logs = storage.loadScanLogs()
            val selectedZone = storage.loadSelectedZoneId()

            delay(320L)
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    language = savedLang,
                    liveDateLabel = TimeUtils.todayDisplayIst(s),
                    flightWindow = flightWindow,
                    checklist = cleanedChecklist,
                    scanLogs = logs,
                    selectedZoneId = selectedZone,
                    calendarDraftDateIso = flightWindow.dateIso,
                    calendarDraftTimeHm = flightWindow.timeHm,
                )
            }
        }
    }

    private fun startIstClockTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val snapshot = TimeUtils.nowIstSnapshot(currentStrings())
                _uiState.update { state ->
                    state.copy(
                        liveDateLabel = snapshot.displayDate,
                        liveTimeHm = snapshot.timeHm,
                        liveTimeHms = snapshot.timeHms,
                        todayIso = snapshot.dateIso,
                        maxDateIso = snapshot.maxDateIso,
                    )
                }
            }
        }
    }

    /**
     * Automatically clears checked checklist items older than 24 hours.
     * Runs on initial load and every 60 seconds thereafter.
     */
    private fun startAutoClearTicker() {
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val current = _uiState.value.checklist
                val pruned = pruneExpiredCheckedItems(current)
                if (pruned.size != current.size) {
                    val removedCount = current.size - pruned.size
                    storage.saveChecklist(pruned)
                    _uiState.update { it.copy(checklist = pruned) }
                    showToast(currentStrings().toastAutoCleared(removedCount), ToastVariant.INFO)
                }
            }
        }
    }

    private fun pruneExpiredCheckedItems(items: List<com.example.data.ChecklistItem>): List<com.example.data.ChecklistItem> {
        val now = System.currentTimeMillis()
        return items.filter { item ->
            val checkedAt = item.checkedAtMillis ?: return@filter true
            (now - checkedAt) < TimeUtils.AUTO_CLEAR_MS
        }
    }

    fun setLanguage(language: AppLanguage) {
        if (language == _uiState.value.language) return
        storage.saveLanguage(language)
        val newStrings = AgriHawkI18n.stringsFor(language)
        _uiState.update { state ->
            state.copy(
                language = language,
                liveDateLabel = TimeUtils.todayDisplayIst(newStrings),
            )
        }
        showToast(newStrings.toastLanguageChanged, ToastVariant.SUCCESS)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openCalendarFromHeader() {
        val current = _uiState.value.flightWindow
        val dateIso = current?.dateIso ?: TimeUtils.addDaysIso(TimeUtils.todayIso(), 1)
        val timeHm = current?.timeHm ?: "06:30"
        _uiState.update { state ->
            state.copy(
                activeTab = AppTab.OVERVIEW,
                isCalendarSheetOpen = true,
                calendarDraftDateIso = dateIso,
                calendarDraftTimeHm = timeHm,
                calendarMonthOffset = 0,
            )
        }
    }

    fun openCalendarSheet() {
        val current = _uiState.value.flightWindow
        _uiState.update { state ->
            state.copy(
                isCalendarSheetOpen = true,
                calendarDraftDateIso = current?.dateIso ?: TimeUtils.addDaysIso(TimeUtils.todayIso(), 1),
                calendarDraftTimeHm = current?.timeHm ?: "06:30",
                calendarMonthOffset = 0,
            )
        }
    }

    fun closeCalendarSheet() {
        _uiState.update { it.copy(isCalendarSheetOpen = false) }
    }

    fun setCalendarMonthOffset(offset: Int) {
        _uiState.update { it.copy(calendarMonthOffset = offset.coerceIn(0, 2)) }
    }

    /**
     * Tapping a calendar date selects it if within today..+2 months IST and auto-closes the sheet.
     * Out-of-range taps trigger the localized "Invalid date" error toast immediately.
     */
    fun onCalendarDateSelected(dateIso: String, isSelectable: Boolean) {
        val s = currentStrings()
        if (!isSelectable || !TimeUtils.isDateInAllowedRange(dateIso)) {
            showToast(s.toastInvalidDate, ToastVariant.ERROR, isInvalidDate = true)
            return
        }
        val currentTime = _uiState.value.calendarDraftTimeHm
        val validTime = if (TimeUtils.isValidTimeHm(currentTime)) currentTime else "06:30"
        val updatedWindow = FlightWindow(
            dateIso = dateIso,
            timeHm = validTime,
            updatedAtMillis = System.currentTimeMillis(),
        )
        storage.saveFlightWindow(updatedWindow)
        _uiState.update { state ->
            state.copy(
                flightWindow = updatedWindow,
                calendarDraftDateIso = dateIso,
                calendarDraftTimeHm = validTime,
                isCalendarSheetOpen = false,
            )
        }
        showToast(
            "${s.toastFlightDateSetPrefix} ${TimeUtils.formatReadableDate(dateIso, s)} • $validTime IST",
            ToastVariant.SUCCESS,
        )
    }

    fun updateDraftTimeInput(raw: String) {
        val formatted = TimeUtils.formatTimeInputAutoColon(raw)
        _uiState.update { it.copy(calendarDraftTimeHm = formatted) }
    }

    fun applyQuickTimePreset(timeHm: String) {
        val s = currentStrings()
        if (!TimeUtils.isValidTimeHm(timeHm)) {
            showToast(s.toastInvalidTime, ToastVariant.WARN)
            return
        }
        val currentWindow = _uiState.value.flightWindow
        val dateIso = currentWindow?.dateIso ?: TimeUtils.addDaysIso(TimeUtils.todayIso(), 1)
        val updatedWindow = FlightWindow(
            dateIso = dateIso,
            timeHm = timeHm,
            updatedAtMillis = System.currentTimeMillis(),
        )
        storage.saveFlightWindow(updatedWindow)
        _uiState.update { state ->
            state.copy(
                flightWindow = updatedWindow,
                calendarDraftTimeHm = timeHm,
            )
        }
        showToast("${s.toastQuickPresetPrefix} $timeHm IST", ToastVariant.SUCCESS)
    }

    fun confirmFlightWindowFromSheet() {
        val state = _uiState.value
        val s = currentStrings()
        val dateIso = state.calendarDraftDateIso
        val timeHm = state.calendarDraftTimeHm.trim()

        if (!TimeUtils.isDateInAllowedRange(dateIso)) {
            showToast(s.toastInvalidDate, ToastVariant.ERROR, isInvalidDate = true)
            return
        }
        if (!TimeUtils.isValidTimeHm(timeHm)) {
            showToast(s.toastInvalidTime, ToastVariant.WARN)
            return
        }

        val updatedWindow = FlightWindow(
            dateIso = dateIso,
            timeHm = timeHm,
            updatedAtMillis = System.currentTimeMillis(),
        )
        storage.saveFlightWindow(updatedWindow)
        _uiState.update { st ->
            st.copy(
                flightWindow = updatedWindow,
                isCalendarSheetOpen = false,
            )
        }
        showToast(
            "${s.toastFlightSavedPrefix} ${TimeUtils.formatReadableDate(dateIso, s)}, $timeHm IST",
            ToastVariant.SUCCESS,
        )
    }

    fun toggleChecklistItem(itemId: String) {
        val lang = _uiState.value.language
        val s = currentStrings()
        val now = System.currentTimeMillis()
        var markedDone = false
        var label = ""
        val updated = _uiState.value.checklist.map { item ->
            if (item.id == itemId) {
                label = AgriHawkI18n.localizedZoneTitle(item.zoneId, item.zoneLabel, lang)
                if (item.isDone) {
                    item.copy(checkedAtMillis = null)
                } else {
                    markedDone = true
                    item.copy(checkedAtMillis = now)
                }
            } else {
                item
            }
        }
        storage.saveChecklist(updated)
        _uiState.update { it.copy(checklist = updated) }
        if (markedDone) {
            showToast(s.toastMarkedDone(label), ToastVariant.SUCCESS)
        } else {
            showToast(s.toastReopened(label), ToastVariant.INFO)
        }
    }

    fun selectZone(zoneId: String) {
        storage.saveSelectedZoneId(zoneId)
        _uiState.update { it.copy(selectedZoneId = zoneId) }
    }

    fun jumpToZoneOnMap(zoneId: String) {
        storage.saveSelectedZoneId(zoneId)
        _uiState.update {
            it.copy(
                selectedZoneId = zoneId,
                activeTab = AppTab.MAP,
            )
        }
    }

    fun logQuickScan() {
        val state = _uiState.value
        val s = currentStrings()
        val activeZone = state.zones.firstOrNull { it.id == state.selectedZoneId } ?: state.zones.first()
        val snapshot = TimeUtils.nowIstSnapshot(s)
        val nowTime = snapshot.timeHm
        val nowDate = snapshot.dateIso
        val entry = ScanLogEntry(
            id = "scan_${System.currentTimeMillis()}",
            dateIso = nowDate,
            timeHm = nowTime,
            zoneId = activeZone.id,
            zoneLabel = activeZone.title,
            sweepType = "Quick Recon",
            summary = "Manual field check sweep complete (${activeZone.cropType}, NDVI ${activeZone.ndviScore}).",
            severity = when (activeZone.severity) {
                "alert" -> "alert"
                "watch" -> "watch"
                else -> "ok"
            },
            batteryUsedPercent = 8,
        )
        val updatedLogs = listOf(entry) + state.scanLogs
        storage.saveScanLogs(updatedLogs)
        _uiState.update { it.copy(scanLogs = updatedLogs) }
        showToast("${s.toastQuickScanLoggedPrefix} $nowTime IST", ToastVariant.SUCCESS)
    }

    fun buildJsonReport(): String = storage.buildExportJson(_uiState.value)

    fun openHelpSheet() {
        _uiState.update { it.copy(isHelpSheetOpen = true) }
    }

    fun closeHelpSheet() {
        _uiState.update { it.copy(isHelpSheetOpen = false) }
    }

    fun showToast(
        message: String,
        variant: ToastVariant = ToastVariant.INFO,
        isInvalidDate: Boolean = false,
    ) {
        val id = toastIdCounter.getAndIncrement()
        val toast = ToastMessage(
            id = id,
            message = message,
            variant = variant,
            isInvalidDate = isInvalidDate,
        )
        _uiState.update { state ->
            state.copy(toasts = (state.toasts + toast).takeLast(3))
        }
        viewModelScope.launch {
            delay(3200L)
            dismissToast(id)
        }
    }

    fun dismissToast(id: Long) {
        _uiState.update { state ->
            state.copy(toasts = state.toasts.filterNot { it.id == id })
        }
    }
}
