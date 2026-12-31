package com.example.data

import androidx.compose.runtime.Immutable

enum class AppTab(val label: String) {
    OVERVIEW("Overview"),
    MAP("Map"),
    LOG("Log"),
}

enum class ToastVariant {
    INFO,
    SUCCESS,
    WARN,
    ERROR,
}

@Immutable
data class ToastMessage(
    val id: Long,
    val message: String,
    val variant: ToastVariant = ToastVariant.INFO,
    val isInvalidDate: Boolean = false,
)

@Immutable
data class FlightWindow(
    val dateIso: String, // YYYY-MM-DD in IST
    val timeHm: String,  // Strict 24h HH:MM in IST
    val updatedAtMillis: Long,
)

@Immutable
data class ChecklistItem(
    val id: String,
    val title: String,
    val zoneId: String,
    val zoneLabel: String,
    val timeHm: String,        // Strict 24h HH:MM IST (plain time badge)
    val severity: String,      // "normal", "watch", "priority"
    val checkedAtMillis: Long? = null,
) {
    val isDone: Boolean get() = checkedAtMillis != null
}

@Immutable
data class FieldZone(
    val id: String,
    val shortCode: String,
    val title: String,
    val subtitle: String,
    val cropType: String,
    val areaHectares: String,
    val moisturePercent: Int,
    val ndviScore: String,
    val gpsLat: String,
    val gpsLng: String,
    val statusLabel: String,
    val severity: String, // "healthy", "watch", "alert"
    val anomalyNote: String,
    val lastSweepHm: String,
    val pinXFraction: Float, // Proportional position on map canvas
    val pinYFraction: Float,
) {
    val coordinatesFormatted: String get() = "$gpsLat, $gpsLng"
}

@Immutable
data class ScanLogEntry(
    val id: String,
    val dateIso: String,
    val timeHm: String, // Strict 24h HH:MM IST
    val zoneId: String,
    val zoneLabel: String,
    val sweepType: String,
    val summary: String,
    val severity: String, // "ok", "watch", "alert"
    val batteryUsedPercent: Int,
)

@Immutable
data class DroneTelemetry(
    val droneId: String = "AH-04",
    val batteryPercent: Int = 86,
    val flightMinutesRemaining: Int = 34,
    val signalDbm: Int = -62,
    val signalBars: Int = 4, // 0..4
    val gpsSatellites: Int = 18,
    val linkMode: String = "LTE-M + RF",
    val statusLabel: String = "STANDBY READY",
    val altitudeMeters: Int = 28,
    val windKmh: Int = 11,
)

@Immutable
data class AgriHawkUiState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.EN,
    val activeTab: AppTab = AppTab.OVERVIEW,
    val liveDateLabel: String = "",
    val liveTimeHm: String = "",
    val liveTimeHms: String = "",
    val todayIso: String = "",
    val maxDateIso: String = "",
    val telemetry: DroneTelemetry = DroneTelemetry(),
    val flightWindow: FlightWindow? = null,
    val checklist: List<ChecklistItem> = emptyList(),
    val zones: List<FieldZone> = emptyList(),
    val selectedZoneId: String = "zone_a",
    val scanLogs: List<ScanLogEntry> = emptyList(),
    val toasts: List<ToastMessage> = emptyList(),
    val isCalendarSheetOpen: Boolean = false,
    val isHelpSheetOpen: Boolean = false,
    val calendarDraftDateIso: String = "",
    val calendarDraftTimeHm: String = "06:30",
    val calendarMonthOffset: Int = 0, // 0 = current month, 1 = +1 month, 2 = +2 months
)
