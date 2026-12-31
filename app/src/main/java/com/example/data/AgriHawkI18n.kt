package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
    val code: String,
    val chipLabel: String,
    val nativeName: String,
) {
    EN("en", "EN", "English"),
    GU("gu", "ગુ", "ગુજરાતી"),
    HI("hi", "हि", "हिन्दी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

@Immutable
data class AgriHawkStrings(
    val language: AppLanguage,
    // App & Header
    val appName: String,
    val locationSubtitle: String,
    val cdOpenCalendar: String,
    val cdOpenHelp: String,
    val cdDismissToast: String,
    val cdCloseSheet: String,
    val cdPrevMonth: String,
    val cdNextMonth: String,
    val cdFieldHero: String,
    val cdBatteryLevel: (percent: Int) -> String,
    val cdNorthIndicator: String,
    // Tabs
    val tabOverview: String,
    val tabMap: String,
    val tabLog: String,
    // Calendar months & weekdays (Western digits always used for day numbers)
    val monthNames: List<String>,
    val monthShortNames: List<String>,
    val weekdayShortMonFirst: List<String>, // MO..SU
    val weekdayShortSunFirst: List<String>, // Sun..Sat for displayDate
    val todayLabel: String,
    val tomorrowLabel: String,
    // Overview - Telemetry Hero Card
    val statusStandbyReady: String,
    val batteryReserve: String,
    val minutesEstSuffix: String,
    val metricSignal: String,
    val metricGpsLock: String,
    val metricWind: String,
    val metricAlt: String,
    val satsSuffix: String,
    // Overview - Next Flight Window Card
    val nextFlightTitle: String,
    val nextFlightSubtitle: String,
    val selectDate: String,
    val scheduleButton: String,
    val quickPresetsLabel: String,
    val windowReady: String,
    val countdownInPrefix: String,
    // Overview - Drone Field Check List
    val checklistTitle: String,
    val checklistSubtitlePrefix: String,
    val openLabel: String,
    val doneLabel: String,
    val droneBadge: String,
    val checkButton: String,
    val autoClear24h: String,
    val checklistEmptyTitle: String,
    val checklistEmptyBody: String,
    val checklistFooter: String,
    // Map Screen
    val mapTitle: String,
    val mapSubtitle: String,
    val zonePrefix: String,
    val sectorSummaryPrefix: String,
    val legendHealthy: String,
    val legendWatch: String,
    val legendInspect: String,
    val gpsCoordinatesLabel: String,
    val moistureLabel: String,
    val ndviIndexLabel: String,
    val anomalyNoteLabel: String,
    val copyGpsButton: String,
    val statusHealthy: String,
    val statusMoistureWatch: String,
    val statusInspectionNeeded: String,
    // Scan Log Screen
    val logTitle: String,
    val logSubtitle: String,
    val kpiTotalSweeps: String,
    val kpiFlagged: String,
    val kpiLastSweep: String,
    val logQuickScanButton: String,
    val exportJsonButton: String,
    val badgeFlagged: String,
    val badgeWatch: String,
    val badgeClear: String,
    val logEmptyTitle: String,
    val logEmptyBody: String,
    val shareSubject: String,
    val shareChooserTitle: String,
    // Calendar Bottom Sheet
    val calSheetTitle: String,
    val calSheetSubtitle: String,
    val flightTimeLabel: String,
    val timeErrorHelper: String,
    val timeNormalHelper: String,
    val setFlightButton: String,
    // Help Bottom Sheet
    val helpTitle: String,
    val helpSubtitle: String,
    val helpLanguageLabel: String,
    val helpGuide1Title: String,
    val helpGuide1Body: String,
    val helpGuide2Title: String,
    val helpGuide2Body: String,
    val helpGuide3Title: String,
    val helpGuide3Body: String,
    val helpGuide4Title: String,
    val helpGuide4Body: String,
    val gotItButton: String,
    // Toasts (including exact "Invalid date")
    val toastInvalidDate: String,
    val toastInvalidTime: String,
    val toastFlightDateSetPrefix: String,
    val toastQuickPresetPrefix: String,
    val toastFlightSavedPrefix: String,
    val toastMarkedDone: (zone: String) -> String,
    val toastReopened: (zone: String) -> String,
    val toastAutoCleared: (count: Int) -> String,
    val toastCopiedGpsPrefix: String,
    val toastQuickScanLoggedPrefix: String,
    val toastJsonReady: String,
    val toastLanguageChanged: String,
) {
    fun tabLabel(tab: AppTab): String = when (tab) {
        AppTab.OVERVIEW -> tabOverview
        AppTab.MAP -> tabMap
        AppTab.LOG -> tabLog
    }
}

object AgriHawkI18n {
    private val EN = AgriHawkStrings(
        language = AppLanguage.EN,
        appName = "AgriHawk",
        locationSubtitle = "Ahmedabad, GJ • IST",
        cdOpenCalendar = "Open flight window calendar",
        cdOpenHelp = "Open help guide",
        cdDismissToast = "Dismiss notification",
        cdCloseSheet = "Close sheet",
        cdPrevMonth = "Previous month",
        cdNextMonth = "Next month",
        cdFieldHero = "Aerial view of irrigated agricultural crop plots in Ahmedabad",
        cdBatteryLevel = { pct -> "Battery $pct%" },
        cdNorthIndicator = "North indicator",
        tabOverview = "Overview",
        tabMap = "Map",
        tabLog = "Log",
        monthNames = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        ),
        monthShortNames = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        ),
        weekdayShortMonFirst = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU"),
        weekdayShortSunFirst = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
        todayLabel = "Today",
        tomorrowLabel = "Tomorrow",
        statusStandbyReady = "STANDBY READY",
        batteryReserve = "BATTERY RESERVE",
        minutesEstSuffix = "min est.",
        metricSignal = "Signal",
        metricGpsLock = "GPS Lock",
        metricWind = "Wind",
        metricAlt = "Alt",
        satsSuffix = "sats",
        nextFlightTitle = "Next Flight Window",
        nextFlightSubtitle = "24-hour IST schedule • +2 mo max",
        selectDate = "Select Date",
        scheduleButton = "Schedule",
        quickPresetsLabel = "QUICK PRESETS (IST)",
        windowReady = "Window ready",
        countdownInPrefix = "in",
        checklistTitle = "Drone Field Check List",
        checklistSubtitlePrefix = "Autonomous flags detected by",
        openLabel = "OPEN",
        doneLabel = "DONE",
        droneBadge = "DRONE",
        checkButton = "CHECK",
        autoClear24h = "Auto-clear 24h",
        checklistEmptyTitle = "All fields clear",
        checklistEmptyBody = "AgriHawk will add new items automatically after the next scheduled sweep.",
        checklistFooter = "Completed items automatically clear 24 hours after verification.",
        mapTitle = "Field Parcel Map",
        mapSubtitle = "Tap any zone pin to inspect GPS & anomaly status",
        zonePrefix = "Zone",
        sectorSummaryPrefix = "Ahmedabad Sector",
        legendHealthy = "Healthy",
        legendWatch = "Watch",
        legendInspect = "Inspect",
        gpsCoordinatesLabel = "GPS COORDINATES",
        moistureLabel = "Moisture",
        ndviIndexLabel = "NDVI Index",
        anomalyNoteLabel = "ANOMALY NOTE",
        copyGpsButton = "Copy GPS Coordinates",
        statusHealthy = "Healthy",
        statusMoistureWatch = "Moisture Watch",
        statusInspectionNeeded = "Inspection Needed",
        logTitle = "Scan Log",
        logSubtitle = "Chronological AgriHawk sweep records (24h HH:MM IST)",
        kpiTotalSweeps = "Total Sweeps",
        kpiFlagged = "Flagged",
        kpiLastSweep = "Last Sweep",
        logQuickScanButton = "Log Quick Scan",
        exportJsonButton = "Export JSON",
        badgeFlagged = "FLAGGED",
        badgeWatch = "WATCH",
        badgeClear = "CLEAR",
        logEmptyTitle = "No scans logged yet",
        logEmptyBody = "Tap Log Quick Scan to record a sweep.",
        shareSubject = "AgriHawk Field Scan Report (IST)",
        shareChooserTitle = "Export AgriHawk JSON Report",
        calSheetTitle = "Schedule Flight Window",
        calSheetSubtitle = "Today through +2 months (IST) • Tap a date to apply",
        flightTimeLabel = "FLIGHT TIME (STRICT 24-HOUR IST)",
        timeErrorHelper = "Use 24-hour range 00:00 to 23:59",
        timeNormalHelper = "Auto-inserts colon as you type digits (e.g. 0800 -> 08:00)",
        setFlightButton = "Set Flight",
        helpTitle = "AgriHawk Field Guide",
        helpSubtitle = "Ahmedabad, Gujarat • Autonomous Ops",
        helpLanguageLabel = "Language",
        helpGuide1Title = "Strict 24-Hour IST",
        helpGuide1Body = "All flight schedules, logs, and time badges use 24-hour HH:MM IST (00:00 to 23:59) with numeric auto-colon input.",
        helpGuide2Title = "2-Month Flight Window",
        helpGuide2Body = "Use the calendar sheet to pick any date from today through +2 months IST. Selecting a date or pressing Set Flight closes the sheet automatically.",
        helpGuide3Title = "Drone-Only Check List",
        helpGuide3Body = "AgriHawk populates inspection flags automatically. Tap CHECK to mark DONE; completed items auto-clear after 24 hours.",
        helpGuide4Title = "Zones & JSON Export",
        helpGuide4Body = "Tap any Zone A, B, or C pin on the Map to copy tabular GPS coordinates, and share field sweep reports directly from the Log tab.",
        gotItButton = "Got it",
        toastInvalidDate = "Invalid date",
        toastInvalidTime = "Enter valid 24h time (00:00–23:59)",
        toastFlightDateSetPrefix = "Flight date set:",
        toastQuickPresetPrefix = "Next flight set for",
        toastFlightSavedPrefix = "Flight window saved:",
        toastMarkedDone = { zone -> "Marked DONE ($zone) • Auto-clear 24h" },
        toastReopened = { zone -> "Reopened field check ($zone)" },
        toastAutoCleared = { count -> "Cleared $count completed field item${if (count == 1) "" else "s"} after 24h" },
        toastCopiedGpsPrefix = "Copied GPS:",
        toastQuickScanLoggedPrefix = "Quick scan logged •",
        toastJsonReady = "JSON report ready & copied",
        toastLanguageChanged = "Language switched to English",
    )

    private val GU = AgriHawkStrings(
        language = AppLanguage.GU,
        appName = "AgriHawk",
        locationSubtitle = "અમદાવાદ, ગુજરાત • IST",
        cdOpenCalendar = "ફ્લાઇટ કેલેન્ડર ખોલો",
        cdOpenHelp = "મદદ માર્ગદર્શિકા ખોલો",
        cdDismissToast = "સૂચના બંધ કરો",
        cdCloseSheet = "શીટ બંધ કરો",
        cdPrevMonth = "પાછલો મહિનો",
        cdNextMonth = "આગલો મહિનો",
        cdFieldHero = "અમદાવાદના સિંચાઈવાળા ખેતરોનું એરિયલ દૃશ્ય",
        cdBatteryLevel = { pct -> "બેટરી $pct%" },
        cdNorthIndicator = "ઉત્તર દિશા સૂચક",
        tabOverview = "ઝાંખી",
        tabMap = "નકશો",
        tabLog = "લોગ",
        monthNames = listOf(
            "જાન્યુઆરી", "ફેબ્રુઆરી", "માર્ચ", "એપ્રિલ", "મે", "જૂન",
            "જુલાઈ", "ઓગસ્ટ", "સપ્ટેમ્બર", "ઓક્ટોબર", "નવેમ્બર", "ડિસેમ્બર",
        ),
        monthShortNames = listOf(
            "જાન્યુ", "ફેબ્રુ", "માર્ચ", "એપ્રિલ", "મે", "જૂન",
            "જુલાઈ", "ઓગસ્ટ", "સપ્ટે", "ઓક્ટો", "નવે", "ડિસે",
        ),
        weekdayShortMonFirst = listOf("સોમ", "મંગ", "બુધ", "ગુરુ", "શુક્ર", "શનિ", "રવિ"),
        weekdayShortSunFirst = listOf("રવિ", "સોમ", "મંગ", "બુધ", "ગુરુ", "શુક્ર", "શનિ"),
        todayLabel = "આજે",
        tomorrowLabel = "આવતીકાલે",
        statusStandbyReady = "તૈયાર સ્થિતિમાં",
        batteryReserve = "બેટરી અનામત",
        minutesEstSuffix = "મિનિટ અંદા.",
        metricSignal = "સિગ્નલ",
        metricGpsLock = "GPS લોક",
        metricWind = "પવન",
        metricAlt = "ઊંચાઈ",
        satsSuffix = "ઉપગ્રહ",
        nextFlightTitle = "આગલી ફ્લાઇટ વિન્ડો",
        nextFlightSubtitle = "24-કલાક IST સમયપત્રક • મહત્તમ +2 મહિના",
        selectDate = "તારીખ પસંદ કરો",
        scheduleButton = "સમયપત્રક",
        quickPresetsLabel = "ઝડપી સમય વિકલ્પો (IST)",
        windowReady = "ફ્લાઇટ માટે તૈયાર",
        countdownInPrefix = "બાકી",
        checklistTitle = "ડ્રોન ખેતર તપાસ સૂચિ",
        checklistSubtitlePrefix = "સ્વયંસંચાલિત નિશાનો:",
        openLabel = "બાકી",
        doneLabel = "પૂર્ણ",
        droneBadge = "ડ્રોન",
        checkButton = "તપાસો",
        autoClear24h = "24 કલાકમાં સાફ",
        checklistEmptyTitle = "બધા ખેતરો સ્પષ્ટ છે",
        checklistEmptyBody = "આગલી સ્કેન પછી AgriHawk નવી તપાસ આપમેળે ઉમેરશે.",
        checklistFooter = "પૂર્ણ કરેલ આઇટમ્સ 24 કલાક પછી આપમેળે દૂર થઈ જશે.",
        mapTitle = "ખેતર પ્લોટ નકશો",
        mapSubtitle = "GPS અને સ્થિતિ જોવા માટે કોઈપણ ઝોન પિન પર ટૅપ કરો",
        zonePrefix = "ઝોન",
        sectorSummaryPrefix = "અમદાવાદ સેક્ટર",
        legendHealthy = "સ્વસ્થ",
        legendWatch = "ધ્યાન",
        legendInspect = "તપાસ",
        gpsCoordinatesLabel = "GPS કોઓર્ડિનેટ્સ",
        moistureLabel = "ભેજ",
        ndviIndexLabel = "NDVI સૂચકાંક",
        anomalyNoteLabel = "અસામાન્યતા નોંધ",
        copyGpsButton = "GPS કોઓર્ડિનેટ્સ કોપી કરો",
        statusHealthy = "સ્વસ્થ",
        statusMoistureWatch = "ભેજ પર ધ્યાન",
        statusInspectionNeeded = "તપાસ જરૂરી",
        logTitle = "સ્કેન લોગ",
        logSubtitle = "AgriHawk સ્કેન ઇતિહાસ (24 કલાક HH:MM IST)",
        kpiTotalSweeps = "કુલ સ્કેન",
        kpiFlagged = "ચિહ્નિત",
        kpiLastSweep = "છેલ્લું સ્કેન",
        logQuickScanButton = "ઝડપી સ્કેન નોંધો",
        exportJsonButton = "JSON નિકાસ",
        badgeFlagged = "ચિહ્નિત",
        badgeWatch = "ધ્યાન",
        badgeClear = "સ્પષ્ટ",
        logEmptyTitle = "હજુ કોઈ સ્કેન નોંધાયેલ નથી",
        logEmptyBody = "નવું સ્કેન નોંધવા ઝડપી સ્કેન નોંધો પર ટૅપ કરો.",
        shareSubject = "AgriHawk ખેતર સ્કેન રિપોર્ટ (IST)",
        shareChooserTitle = "AgriHawk JSON રિપોર્ટ શેર કરો",
        calSheetTitle = "ફ્લાઇટ વિન્ડો નક્કી કરો",
        calSheetSubtitle = "આજથી +2 મહિના (IST) • લાગુ કરવા તારીખ ટૅપ કરો",
        flightTimeLabel = "ફ્લાઇટ સમય (24-કલાક IST)",
        timeErrorHelper = "24-કલાકનો સમય 00:00 થી 23:59 વાપરો",
        timeNormalHelper = "અંકો લખતાં આપમેળે કોલન ઉમેરાશે (દા.ત. 0800 -> 08:00)",
        setFlightButton = "ફ્લાઇટ સેટ કરો",
        helpTitle = "AgriHawk માર્ગદર્શિકા",
        helpSubtitle = "અમદાવાદ, ગુજરાત • સ્વયંસંચાલિત કામગીરી",
        helpLanguageLabel = "ભાષા",
        helpGuide1Title = "24-કલાક IST સમય",
        helpGuide1Body = "બધા સમયપત્રક, લોગ અને સમય બેજ 24-કલાક HH:MM IST (00:00–23:59) નો ઉપયોગ કરે છે.",
        helpGuide2Title = "2-મહિનાની ફ્લાઇટ વિન્ડો",
        helpGuide2Body = "આજથી +2 મહિના સુધીની કોઈપણ તારીખ પસંદ કરો. તારીખ પસંદ કરતાં અથવા ફ્લાઇટ સેટ કરો દબાવતાં શીટ આપમેળે બંધ થાય છે.",
        helpGuide3Title = "ફક્ત ડ્રોન તપાસ સૂચિ",
        helpGuide3Body = "AgriHawk આપમેળે તપાસ ઉમેરે છે. પૂર્ણ કરવા તપાસો પર ટૅપ કરો; પૂર્ણ આઇટમ 24 કલાકમાં સાફ થાય છે.",
        helpGuide4Title = "ઝોન અને JSON નિકાસ",
        helpGuide4Body = "નકશા પર ઝોન A, B, અથવા C પિન પર ટૅપ કરીને GPS કોપી કરો અને લોગ ટેબમાંથી રિપોર્ટ શેર કરો.",
        gotItButton = "સમજાયું",
        toastInvalidDate = "અમાન્ય તારીખ",
        toastInvalidTime = "માન્ય 24-કલાક સમય દાખલ કરો (00:00–23:59)",
        toastFlightDateSetPrefix = "ફ્લાઇટ તારીખ સેટ:",
        toastQuickPresetPrefix = "આગલી ફ્લાઇટ સેટ:",
        toastFlightSavedPrefix = "ફ્લાઇટ વિન્ડો સાચવી:",
        toastMarkedDone = { zone -> "પૂર્ણ થયું ($zone) • 24 કલાકમાં સાફ" },
        toastReopened = { zone -> "તપાસ ફરી ખોલી ($zone)" },
        toastAutoCleared = { count -> "24 કલાક પછી $count પૂર્ણ આઇટમ દૂર કરી" },
        toastCopiedGpsPrefix = "GPS કોપી થયું:",
        toastQuickScanLoggedPrefix = "ઝડપી સ્કેન નોંધાયું •",
        toastJsonReady = "JSON રિપોર્ટ તૈયાર અને કોપી થયો",
        toastLanguageChanged = "ભાષા ગુજરાતીમાં બદલાઈ",
    )

    private val HI = AgriHawkStrings(
        language = AppLanguage.HI,
        appName = "AgriHawk",
        locationSubtitle = "अहमदाबाद, गुजरात • IST",
        cdOpenCalendar = "फ़्लाइट कैलेंडर खोलें",
        cdOpenHelp = "सहायता गाइड खोलें",
        cdDismissToast = "सूचना बंद करें",
        cdCloseSheet = "शीट बंद करें",
        cdPrevMonth = "पिछला महीना",
        cdNextMonth = "अगला महीना",
        cdFieldHero = "अहमदाबाद के सिंचित खेतों का हवाई दृश्य",
        cdBatteryLevel = { pct -> "बैटरी $pct%" },
        cdNorthIndicator = "उत्तर दिशा सूचक",
        tabOverview = "सारांश",
        tabMap = "नक्शा",
        tabLog = "लॉग",
        monthNames = listOf(
            "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
            "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर",
        ),
        monthShortNames = listOf(
            "जन", "फ़र", "मार्च", "अप्रै", "मई", "जून",
            "जुला", "अग", "सितं", "अक्टू", "नवं", "दिसं",
        ),
        weekdayShortMonFirst = listOf("सोम", "मंग", "बुध", "गुरु", "शुक्र", "शनि", "रवि"),
        weekdayShortSunFirst = listOf("रवि", "सोम", "मंग", "बुध", "गुरु", "शुक्र", "शनि"),
        todayLabel = "आज",
        tomorrowLabel = "कल",
        statusStandbyReady = "तैयार स्थिति में",
        batteryReserve = "बैटरी स्तर",
        minutesEstSuffix = "मिनट अनु.",
        metricSignal = "सिग्नल",
        metricGpsLock = "GPS लॉक",
        metricWind = "हवा",
        metricAlt = "ऊँचाई",
        satsSuffix = "उपग्रह",
        nextFlightTitle = "अगली फ़्लाइट विंडो",
        nextFlightSubtitle = "24-घंटे IST समय • अधिकतम +2 माह",
        selectDate = "तिथि चुनें",
        scheduleButton = "शेड्यूल",
        quickPresetsLabel = "त्वरित समय विकल्प (IST)",
        windowReady = "उड़ान के लिए तैयार",
        countdownInPrefix = "शेष",
        checklistTitle = "ड्रोन खेत जाँच सूची",
        checklistSubtitlePrefix = "स्वचालित संकेत:",
        openLabel = "खुले",
        doneLabel = "पूर्ण",
        droneBadge = "ड्रोन",
        checkButton = "जाँचें",
        autoClear24h = "24 घंटे में साफ़",
        checklistEmptyTitle = "सभी खेत स्पष्ट हैं",
        checklistEmptyBody = "अगले स्कैन के बाद AgriHawk नई जाँच स्वतः जोड़ेगा।",
        checklistFooter = "पूर्ण की गई जाँच 24 घंटे बाद स्वतः हट जाएगी।",
        mapTitle = "खेत पार्सल नक्शा",
        mapSubtitle = "GPS और स्थिति देखने के लिए किसी ज़ोन पिन पर टैप करें",
        zonePrefix = "ज़ोन",
        sectorSummaryPrefix = "अहमदाबाद सेक्टर",
        legendHealthy = "स्वस्थ",
        legendWatch = "निगरानी",
        legendInspect = "जाँच",
        gpsCoordinatesLabel = "GPS निर्देशांक",
        moistureLabel = "नमी",
        ndviIndexLabel = "NDVI सूचकांक",
        anomalyNoteLabel = "असामान्यता नोट",
        copyGpsButton = "GPS निर्देशांक कॉपी करें",
        statusHealthy = "स्वस्थ",
        statusMoistureWatch = "नमी पर ध्यान",
        statusInspectionNeeded = "जाँच आवश्यक",
        logTitle = "स्कैन लॉग",
        logSubtitle = "AgriHawk स्कैन रिकॉर्ड (24 घंटे HH:MM IST)",
        kpiTotalSweeps = "कुल स्कैन",
        kpiFlagged = "चिह्नित",
        kpiLastSweep = "अंतिम स्कैन",
        logQuickScanButton = "त्वरित स्कैन लॉग",
        exportJsonButton = "JSON निर्यात",
        badgeFlagged = "चिह्नित",
        badgeWatch = "निगरानी",
        badgeClear = "स्पष्ट",
        logEmptyTitle = "अभी कोई स्कैन लॉग नहीं",
        logEmptyBody = "स्कैन रिकॉर्ड करने के लिए त्वरित स्कैन लॉग दबाएँ।",
        shareSubject = "AgriHawk खेत स्कैन रिपोर्ट (IST)",
        shareChooserTitle = "AgriHawk JSON रिपोर्ट साझा करें",
        calSheetTitle = "फ़्लाइट विंडो सेट करें",
        calSheetSubtitle = "आज से +2 माह (IST) • लागू करने को तिथि चुनें",
        flightTimeLabel = "फ़्लाइट समय (24-घंटे IST)",
        timeErrorHelper = "24-घंटे की सीमा 00:00 से 23:59 उपयोग करें",
        timeNormalHelper = "अंक टाइप करते ही कोलन स्वतः जुड़ेगा (उदा. 0800 -> 08:00)",
        setFlightButton = "फ़्लाइट सेट करें",
        helpTitle = "AgriHawk फील्ड गाइड",
        helpSubtitle = "अहमदाबाद, गुजरात • स्वायत्त संचालन",
        helpLanguageLabel = "भाषा",
        helpGuide1Title = "24-घंटे IST समय",
        helpGuide1Body = "सभी शेड्यूल, लॉग और समय बैज 24-घंटे HH:MM IST (00:00–23:59) प्रारूप में हैं।",
        helpGuide2Title = "2-माह की फ़्लाइट विंडो",
        helpGuide2Body = "आज से +2 माह तक की तिथि चुनें। तिथि चुनने या फ़्लाइट सेट करें दबाने पर शीट स्वतः बंद हो जाती है।",
        helpGuide3Title = "केवल ड्रोन जाँच सूची",
        helpGuide3Body = "AgriHawk जाँच स्वतः जोड़ता है। पूर्ण करने के लिए जाँचें दबाएँ; पूर्ण आइटम 24 घंटे में हट जाते हैं।",
        helpGuide4Title = "ज़ोन और JSON निर्यात",
        helpGuide4Body = "नक्शे पर ज़ोन A, B या C पिन दबाकर GPS कॉपी करें और लॉग टैब से रिपोर्ट साझा करें।",
        gotItButton = "समझ गया",
        toastInvalidDate = "अमान्य तिथि",
        toastInvalidTime = "मान्य 24-घंटे समय दर्ज करें (00:00–23:59)",
        toastFlightDateSetPrefix = "फ़्लाइट तिथि सेट:",
        toastQuickPresetPrefix = "अगली फ़्लाइट सेट:",
        toastFlightSavedPrefix = "फ़्लाइट विंडो सहेजी गई:",
        toastMarkedDone = { zone -> "पूर्ण चिह्नित ($zone) • 24 घंटे में साफ़" },
        toastReopened = { zone -> "जाँच पुनः खोली गई ($zone)" },
        toastAutoCleared = { count -> "24 घंटे बाद $count पूर्ण आइटम हटाए गए" },
        toastCopiedGpsPrefix = "GPS कॉपी हुआ:",
        toastQuickScanLoggedPrefix = "त्वरित स्कैन दर्ज •",
        toastJsonReady = "JSON रिपोर्ट तैयार और कॉपी हुई",
        toastLanguageChanged = "भाषा हिन्दी में बदली गई",
    )

    fun stringsFor(language: AppLanguage): AgriHawkStrings = when (language) {
        AppLanguage.EN -> EN
        AppLanguage.GU -> GU
        AppLanguage.HI -> HI
    }

    fun localizedZoneTitle(zoneId: String, fallback: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> fallback
        AppLanguage.GU -> when (zoneId) {
            "zone_a" -> "ઝોન A • ઉત્તર પ્લોટ"
            "zone_b" -> "ઝોન B • ડ્રિપ લાઇન"
            "zone_c" -> "ઝોન C • પૂર્વ ધાર"
            else -> fallback
        }
        AppLanguage.HI -> when (zoneId) {
            "zone_a" -> "ज़ोन A • उत्तर प्लॉट"
            "zone_b" -> "ज़ोन B • ड्रिप लाइन"
            "zone_c" -> "ज़ोन C • पूर्वी किनारा"
            else -> fallback
        }
    }

    fun localizedZoneSubtitle(zoneId: String, fallback: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> fallback
        AppLanguage.GU -> when (zoneId) {
            "zone_a" -> "ઉપલા નહેર વિભાગ"
            "zone_b" -> "મધ્ય લેટરલ હેડર"
            "zone_c" -> "સરહદી પવન-અવરોધ પટ્ટી"
            else -> fallback
        }
        AppLanguage.HI -> when (zoneId) {
            "zone_a" -> "ऊपरी नहर क्षेत्र"
            "zone_b" -> "मध्य लेटरल हेडर"
            "zone_c" -> "सीमावर्ती हवा-रोक पट्टी"
            else -> fallback
        }
    }

    fun localizedCropType(cropType: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> cropType
        AppLanguage.GU -> when (cropType) {
            "Bt Cotton" -> "બીટી કપાસ"
            "Groundnut" -> "મગફળી"
            "Castor" -> "એરંડા"
            else -> cropType
        }
        AppLanguage.HI -> when (cropType) {
            "Bt Cotton" -> "बीटी कपास"
            "Groundnut" -> "मूंगफली"
            "Castor" -> "अरंडी"
            else -> cropType
        }
    }

    fun localizedZoneStatus(severity: String, lang: AppLanguage): String {
        val s = stringsFor(lang)
        return when (severity) {
            "alert" -> s.statusInspectionNeeded
            "watch" -> s.statusMoistureWatch
            else -> s.statusHealthy
        }
    }

    fun localizedAnomalyNote(zoneId: String, fallback: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> fallback
        AppLanguage.GU -> when (zoneId) {
            "zone_a" -> "ઉત્તર હરોળમાં એકસમાન પાક વૃદ્ધિ. હરોળ 14 નજીક સામાન્ય તાપમાન ઘટાડો."
            "zone_b" -> "લેટરલ B-3 અને B-4 પર એમીટરનું દબાણ ઓછું હોવાના સંકેત."
            "zone_c" -> "પૂર્વ પાળા પાસે પાંદડામાં તણાવના ડાઘ; જંતુ ટ્રેપની ગણતરી ચકાસો."
            else -> fallback
        }
        AppLanguage.HI -> when (zoneId) {
            "zone_a" -> "उत्तरी पंक्तियों में एकसमान फसल वृद्धि। पंक्ति 14 के पास हल्की तापमान गिरावट।"
            "zone_b" -> "लेटरल B-3 और B-4 पर एमिटर दबाव कम होने के संकेत।"
            "zone_c" -> "पूर्वी मेड़ के पास पत्तियों में तनाव के धब्बे; कीट ट्रैप जाँचें।"
            else -> fallback
        }
    }

    fun localizedChecklistTitle(id: String, fallback: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> fallback
        AppLanguage.GU -> when (id) {
            "chk_1" -> "લેટરલ B-3 પર ડ્રિપ એમીટર તપાસો"
            "chk_2" -> "પૂર્વ ધાર પર પાંદડાના તણાવની તપાસ"
            "chk_3" -> "ઉત્તર પ્લોટ હરોળ-14 સેન્સર ચકાસો"
            "chk_4" -> "નહેર ઇન્ટેક ફિલ્ટર પાસેનો કચરો સાફ કરો"
            else -> fallback
        }
        AppLanguage.HI -> when (id) {
            "chk_1" -> "लेटरल B-3 पर ड्रिप एमिटर की जाँच करें"
            "chk_2" -> "पूर्वी किनारे पर पत्ती तनाव पैच देखें"
            "chk_3" -> "उत्तर प्लॉट पंक्ति-14 सेंसर स्टेक सत्यापित करें"
            "chk_4" -> "नहर इनटेक फ़िल्टर के पास से मलबा हटाएँ"
            else -> fallback
        }
    }

    fun localizedSweepType(sweepType: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> sweepType
        AppLanguage.GU -> when (sweepType) {
            "Multispectral" -> "મલ્ટીસ્પેક્ટ્રલ"
            "Thermal IR" -> "થર્મલ IR"
            "NDVI Sweep" -> "NDVI સ્કેન"
            "Boundary Check" -> "સરહદ તપાસ"
            "Quick Recon" -> "ઝડપી તપાસ"
            else -> sweepType
        }
        AppLanguage.HI -> when (sweepType) {
            "Multispectral" -> "मल्टीस्पेक्ट्रल"
            "Thermal IR" -> "थर्मल IR"
            "NDVI Sweep" -> "NDVI स्कैन"
            "Boundary Check" -> "सीमा जाँच"
            "Quick Recon" -> "त्वरित जाँच"
            else -> sweepType
        }
    }

    fun localizedScanSummary(entry: ScanLogEntry, lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> entry.summary
        AppLanguage.GU -> when (entry.id) {
            "scan_104" -> "પૂર્વ પવન-અવરોધ પાસે પાંદડામાં તણાવ જણાયો (NDVI 0.49)."
            "scan_103" -> "લેટરલ B-3 અને B-4 પર ઓછા ભેજનો પટ્ટો નોંધાયો."
            "scan_102" -> "4.2 ha ઉત્તર કપાસ પ્લોટમાં એકસમાન અને સ્વસ્થ પાક."
            "scan_101" -> "સાંજની સરહદ તપાસ સ્પષ્ટ; સિંચાઈ વાલ્વ બંધ હોવાની ખાતરી."
            else -> if (entry.sweepType == "Quick Recon") {
                "મેન્યુઅલ ખેતર તપાસ સ્કેન પૂર્ણ (${localizedZoneTitle(entry.zoneId, entry.zoneLabel, lang)})."
            } else entry.summary
        }
        AppLanguage.HI -> when (entry.id) {
            "scan_104" -> "पूर्वी किनारे के पास पत्ती तनाव समूह मिला (NDVI 0.49)।"
            "scan_103" -> "लेटरल B-3 और B-4 पर कम नमी का क्षेत्र चिह्नित।"
            "scan_102" -> "4.2 ha उत्तरी कपास प्लॉट में एकसमान और स्वस्थ फसल।"
            "scan_101" -> "शाम की सीमा जाँच स्पष्ट; सिंचाई वाल्व बंद होने की पुष्टि।"
            else -> if (entry.sweepType == "Quick Recon") {
                "मैनुअल खेत जाँच स्कैन पूर्ण (${localizedZoneTitle(entry.zoneId, entry.zoneLabel, lang)})।"
            } else entry.summary
        }
    }
}

val LocalAgriHawkStrings = staticCompositionLocalOf { AgriHawkI18n.stringsFor(AppLanguage.EN) }
