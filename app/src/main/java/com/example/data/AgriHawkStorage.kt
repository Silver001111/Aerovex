package com.example.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Local SharedPreferences + JSON persistence mirroring localStorage behavior
 * with graceful fallback if stored JSON is absent or malformed.
 */
class AgriHawkStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.EN.code))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit { putString(KEY_LANGUAGE, language.code) }
    }

    private fun parseStrictJsonObject(raw: String): JSONObject {
        val tokener = JSONTokener(raw)
        val value = tokener.nextValue() as? JSONObject ?: error("Expected JSON object")
        require(tokener.nextClean() == '\u0000') { "Unexpected trailing JSON content" }
        return value
    }

    private fun parseStrictJsonArray(raw: String): JSONArray {
        val tokener = JSONTokener(raw)
        val value = tokener.nextValue() as? JSONArray ?: error("Expected JSON array")
        require(tokener.nextClean() == '\u0000') { "Unexpected trailing JSON content" }
        return value
    }

    fun loadFlightWindow(): FlightWindow {
        val raw = prefs.getString(KEY_FLIGHT_WINDOW, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                val obj = parseStrictJsonObject(raw)
                val dateIso = obj.getString("dateIso")
                val timeHm = obj.getString("timeHm")
                val updatedAt = obj.optLong("updatedAtMillis", System.currentTimeMillis())
                if (TimeUtils.isDateInAllowedRange(dateIso) && TimeUtils.isValidTimeHm(timeHm)) {
                    return FlightWindow(dateIso, timeHm, updatedAt)
                }
            }
        }
        val defaultDate = TimeUtils.addDaysIso(TimeUtils.todayIso(), 1)
        return FlightWindow(defaultDate, "06:30", System.currentTimeMillis())
    }

    fun saveFlightWindow(window: FlightWindow) {
        val obj = JSONObject().apply {
            put("dateIso", window.dateIso)
            put("timeHm", window.timeHm)
            put("updatedAtMillis", window.updatedAtMillis)
        }
        prefs.edit { putString(KEY_FLIGHT_WINDOW, obj.toString()) }
    }

    fun loadChecklist(): List<ChecklistItem> {
        val raw = prefs.getString(KEY_CHECKLIST, null)
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching {
                val arr = parseStrictJsonArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val checkedAt = if (o.isNull("checkedAtMillis")) null else o.optLong("checkedAtMillis")
                        add(
                            ChecklistItem(
                                id = o.getString("id"),
                                title = o.getString("title"),
                                zoneId = o.getString("zoneId"),
                                zoneLabel = o.getString("zoneLabel"),
                                timeHm = o.getString("timeHm"),
                                severity = o.optString("severity", "normal"),
                                checkedAtMillis = checkedAt,
                            ),
                        )
                    }
                }
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return defaultChecklist().also(::saveChecklist)
    }

    fun saveChecklist(items: List<ChecklistItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("zoneId", item.zoneId)
                    put("zoneLabel", item.zoneLabel)
                    put("timeHm", item.timeHm)
                    put("severity", item.severity)
                    if (item.checkedAtMillis != null) {
                        put("checkedAtMillis", item.checkedAtMillis)
                    } else {
                        put("checkedAtMillis", JSONObject.NULL)
                    }
                },
            )
        }
        prefs.edit { putString(KEY_CHECKLIST, arr.toString()) }
    }

    fun loadScanLogs(): List<ScanLogEntry> {
        val raw = prefs.getString(KEY_SCAN_LOGS, null)
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching {
                val arr = parseStrictJsonArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            ScanLogEntry(
                                id = o.getString("id"),
                                dateIso = o.getString("dateIso"),
                                timeHm = o.getString("timeHm"),
                                zoneId = o.getString("zoneId"),
                                zoneLabel = o.getString("zoneLabel"),
                                sweepType = o.optString("sweepType", "NDVI Sweep"),
                                summary = o.getString("summary"),
                                severity = o.optString("severity", "ok"),
                                batteryUsedPercent = o.optInt("batteryUsedPercent", 14),
                            ),
                        )
                    }
                }
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return defaultScanLogs().also(::saveScanLogs)
    }

    fun saveScanLogs(logs: List<ScanLogEntry>) {
        val arr = JSONArray()
        logs.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("dateIso", entry.dateIso)
                    put("timeHm", entry.timeHm)
                    put("zoneId", entry.zoneId)
                    put("zoneLabel", entry.zoneLabel)
                    put("sweepType", entry.sweepType)
                    put("summary", entry.summary)
                    put("severity", entry.severity)
                    put("batteryUsedPercent", entry.batteryUsedPercent)
                },
            )
        }
        prefs.edit { putString(KEY_SCAN_LOGS, arr.toString()) }
    }

    fun loadSelectedZoneId(): String =
        prefs.getString(KEY_SELECTED_ZONE, "zone_a") ?: "zone_a"

    fun saveSelectedZoneId(zoneId: String) {
        prefs.edit { putString(KEY_SELECTED_ZONE, zoneId) }
    }

    fun buildExportJson(state: AgriHawkUiState): String {
        val lang = state.language
        val snapshot = TimeUtils.nowIstSnapshot()
        val root = JSONObject().apply {
            put("app", "AgriHawk")
            put("language", lang.code)
            put("location", "Ahmedabad, Gujarat (IST)")
            put("exportedAtIst", "${snapshot.dateIso} ${snapshot.timeHms} IST")
            put("telemetry", JSONObject().apply {
                put("droneId", state.telemetry.droneId)
                put("batteryPercent", state.telemetry.batteryPercent)
                put("signalDbm", state.telemetry.signalDbm)
                put("gpsSatellites", state.telemetry.gpsSatellites)
                put("status", AgriHawkI18n.stringsFor(lang).statusStandbyReady)
            })
            state.flightWindow?.let { fw ->
                put("nextFlightWindow", JSONObject().apply {
                    put("date", fw.dateIso)
                    put("timeIst", "${fw.timeHm} IST")
                })
            }
            put("zones", JSONArray().apply {
                state.zones.forEach { z ->
                    put(JSONObject().apply {
                        put("id", z.id)
                        put("title", AgriHawkI18n.localizedZoneTitle(z.id, z.title, lang))
                        put("cropType", AgriHawkI18n.localizedCropType(z.cropType, lang))
                        put("areaHectares", z.areaHectares)
                        put("gps", z.coordinatesFormatted)
                        put("moisturePercent", z.moisturePercent)
                        put("ndviScore", z.ndviScore)
                        put("status", AgriHawkI18n.localizedZoneStatus(z.severity, lang))
                        put("anomalyNote", AgriHawkI18n.localizedAnomalyNote(z.id, z.anomalyNote, lang))
                    })
                }
            })
            put("fieldChecklist", JSONArray().apply {
                state.checklist.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("source", "DRONE")
                        put("title", AgriHawkI18n.localizedChecklistTitle(c.id, c.title, lang))
                        put("zone", AgriHawkI18n.localizedZoneTitle(c.zoneId, c.zoneLabel, lang))
                        put("detectedTimeIst", "${c.timeHm} IST")
                        put("status", if (c.isDone) "DONE" else "CHECK")
                    })
                }
            })
            put("scanLog", JSONArray().apply {
                state.scanLogs.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id)
                        put("date", l.dateIso)
                        put("timeIst", "${l.timeHm} IST")
                        put("zone", AgriHawkI18n.localizedZoneTitle(l.zoneId, l.zoneLabel, lang))
                        put("sweepType", AgriHawkI18n.localizedSweepType(l.sweepType, lang))
                        put("summary", AgriHawkI18n.localizedScanSummary(l, lang))
                        put("severity", l.severity)
                        put("batteryUsedPercent", l.batteryUsedPercent)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun defaultZones(): List<FieldZone> = listOf(
        FieldZone(
            id = "zone_a",
            shortCode = "A",
            title = "Zone A • North Plot",
            subtitle = "Upper canal sector",
            cropType = "Bt Cotton",
            areaHectares = "4.2 ha",
            moisturePercent = 64,
            ndviScore = "0.78",
            gpsLat = "23.0338° N",
            gpsLng = "72.5850° E",
            statusLabel = "Healthy",
            severity = "healthy",
            anomalyNote = "Uniform canopy vigor across north rows. Minor thermal dip near row 14 boundary.",
            lastSweepHm = "06:30",
            pinXFraction = 0.34f,
            pinYFraction = 0.28f,
        ),
        FieldZone(
            id = "zone_b",
            shortCode = "B",
            title = "Zone B • Drip Line",
            subtitle = "Central lateral header",
            cropType = "Groundnut",
            areaHectares = "3.6 ha",
            moisturePercent = 41,
            ndviScore = "0.59",
            gpsLat = "23.0294° N",
            gpsLng = "72.5892° E",
            statusLabel = "Moisture Watch",
            severity = "watch",
            anomalyNote = "Soil reflectance suggests lowered emitter pressure on lateral B-3 and B-4.",
            lastSweepHm = "08:00",
            pinXFraction = 0.50f,
            pinYFraction = 0.55f,
        ),
        FieldZone(
            id = "zone_c",
            shortCode = "C",
            title = "Zone C • East Edge",
            subtitle = "Perimeter windbreak strip",
            cropType = "Castor",
            areaHectares = "2.9 ha",
            moisturePercent = 52,
            ndviScore = "0.49",
            gpsLat = "23.0271° N",
            gpsLng = "72.5936° E",
            statusLabel = "Inspection Needed",
            severity = "alert",
            anomalyNote = "Patchy leaf stress cluster spotted along east bund; verify pest trap counts.",
            lastSweepHm = "12:30",
            pinXFraction = 0.74f,
            pinYFraction = 0.70f,
        ),
    )

    private fun defaultChecklist(): List<ChecklistItem> = listOf(
        ChecklistItem(
            id = "chk_1",
            title = "Inspect drip emitters along lateral B-3",
            zoneId = "zone_b",
            zoneLabel = "Zone B • Drip Line",
            timeHm = "08:15",
            severity = "watch",
        ),
        ChecklistItem(
            id = "chk_2",
            title = "Check east perimeter leaf stress patch",
            zoneId = "zone_c",
            zoneLabel = "Zone C • East Edge",
            timeHm = "12:40",
            severity = "priority",
        ),
        ChecklistItem(
            id = "chk_3",
            title = "Verify north plot row-14 sensor stake",
            zoneId = "zone_a",
            zoneLabel = "Zone A • North Plot",
            timeHm = "06:45",
            severity = "normal",
        ),
        ChecklistItem(
            id = "chk_4",
            title = "Clear debris near canal intake filter",
            zoneId = "zone_a",
            zoneLabel = "Zone A • North Plot",
            timeHm = "16:30",
            severity = "normal",
        ),
    )

    private fun defaultScanLogs(): List<ScanLogEntry> {
        val today = TimeUtils.todayIso()
        val yesterday = TimeUtils.addDaysIso(today, -1)
        return listOf(
            ScanLogEntry(
                id = "scan_104",
                dateIso = today,
                timeHm = "12:30",
                zoneId = "zone_c",
                zoneLabel = "Zone C • East Edge",
                sweepType = "Multispectral",
                summary = "Detected localized leaf stress cluster near east windbreak (NDVI 0.49).",
                severity = "alert",
                batteryUsedPercent = 16,
            ),
            ScanLogEntry(
                id = "scan_103",
                dateIso = today,
                timeHm = "08:00",
                zoneId = "zone_b",
                zoneLabel = "Zone B • Drip Line",
                sweepType = "Thermal IR",
                summary = "Lower moisture band flagged on lateral B-3 and B-4 emitters.",
                severity = "watch",
                batteryUsedPercent = 14,
            ),
            ScanLogEntry(
                id = "scan_102",
                dateIso = today,
                timeHm = "06:30",
                zoneId = "zone_a",
                zoneLabel = "Zone A • North Plot",
                sweepType = "NDVI Sweep",
                summary = "Canopy density uniform and healthy across 4.2 ha north cotton plot.",
                severity = "ok",
                batteryUsedPercent = 12,
            ),
            ScanLogEntry(
                id = "scan_101",
                dateIso = yesterday,
                timeHm = "16:30",
                zoneId = "zone_a",
                zoneLabel = "Zone A • North Plot",
                sweepType = "Boundary Check",
                summary = "Evening perimeter sweep clear; irrigation valve shutoff confirmed.",
                severity = "ok",
                batteryUsedPercent = 11,
            ),
        )
    }

    companion object {
        private const val PREFS_NAME = "agrihawk_local_store"
        private const val KEY_FLIGHT_WINDOW = "flight_window"
        private const val KEY_CHECKLIST = "drone_checklist"
        private const val KEY_SCAN_LOGS = "scan_logs"
        private const val KEY_SELECTED_ZONE = "selected_zone_id"
        private const val KEY_LANGUAGE = "agrihawk_lang"
    }
}
