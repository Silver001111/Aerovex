package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AgriHawkI18n
import com.example.data.AppTab
import com.example.data.LocalAgriHawkStrings
import com.example.data.ToastVariant
import com.example.ui.AgriHawkViewModel
import com.example.ui.components.AgriHawkBottomBar
import com.example.ui.components.AgriHawkNavigationRail
import com.example.ui.components.AgriHawkTopBar
import com.example.ui.components.CalendarBottomSheet
import com.example.ui.components.HelpBottomSheet
import com.example.ui.components.OverviewSkeletonContent
import com.example.ui.components.StackedToastHost
import com.example.ui.components.TabTransition
import com.example.ui.screens.MapScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ScanLogScreen
import com.example.ui.theme.AgriHawkTheme
import com.example.ui.theme.Slate50

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgriHawkRoot()
        }
    }
}

@Composable
private fun AgriHawkRoot(
    viewModel: AgriHawkViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AgriHawkTheme(language = state.language) {
        AgriHawkAppContent(
            viewModel = viewModel,
            state = state,
        )
    }
}

@Composable
private fun AgriHawkAppContent(
    viewModel: AgriHawkViewModel,
    state: com.example.data.AgriHawkUiState,
) {
    val context = LocalContext.current
    val s = LocalAgriHawkStrings.current

    BackHandler(enabled = state.activeTab != AppTab.OVERVIEW) {
        viewModel.selectTab(AppTab.OVERVIEW)
    }

    val pendingChecklistCount = state.checklist.count { !it.isDone }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50),
    ) {
        val useNavigationRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                AgriHawkNavigationRail(
                    activeTab = state.activeTab,
                    onSelectTab = viewModel::selectTab,
                    modifier = Modifier.fillMaxHeight(),
                )
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                AgriHawkTopBar(
                    liveDateLabel = state.liveDateLabel,
                    liveTimeHm = state.liveTimeHm,
                    selectedLanguage = state.language,
                    onSelectLanguage = viewModel::setLanguage,
                    onCalendarClick = viewModel::openCalendarFromHeader,
                    onHelpClick = viewModel::openHelpSheet,
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)

                    if (state.isLoading) {
                        OverviewSkeletonContent(modifier = contentModifier)
                    } else {
                        TabTransition(activeTab = state.activeTab) { tab ->
                            when (tab) {
                                AppTab.OVERVIEW -> OverviewScreen(
                                    state = state,
                                    onOpenCalendar = viewModel::openCalendarSheet,
                                    onQuickPreset = viewModel::applyQuickTimePreset,
                                    onToggleChecklist = viewModel::toggleChecklistItem,
                                    onZoneJump = viewModel::jumpToZoneOnMap,
                                    modifier = contentModifier,
                                )

                                AppTab.MAP -> MapScreen(
                                    zones = state.zones,
                                    selectedZoneId = state.selectedZoneId,
                                    onSelectZone = viewModel::selectZone,
                                    onCopyGps = { zone ->
                                        val localizedTitle = AgriHawkI18n.localizedZoneTitle(zone.id, zone.title, state.language)
                                        copyToClipboard(
                                            context = context,
                                            label = "$localizedTitle GPS",
                                            text = zone.coordinatesFormatted,
                                        )
                                        viewModel.showToast(
                                            "${s.toastCopiedGpsPrefix} ${zone.coordinatesFormatted}",
                                            ToastVariant.SUCCESS,
                                        )
                                    },
                                    modifier = contentModifier,
                                )

                                AppTab.LOG -> ScanLogScreen(
                                    scanLogs = state.scanLogs,
                                    onLogQuickScan = viewModel::logQuickScan,
                                    onExportJson = {
                                        val json = viewModel.buildJsonReport()
                                        copyToClipboard(context, "AgriHawk JSON Report", json)
                                        shareJsonReport(context, json, s.shareSubject, s.shareChooserTitle)
                                        viewModel.showToast(s.toastJsonReady, ToastVariant.SUCCESS)
                                    },
                                    onZoneClick = viewModel::jumpToZoneOnMap,
                                    modifier = contentModifier,
                                )
                            }
                        }
                    }

                    StackedToastHost(
                        toasts = state.toasts,
                        onDismiss = viewModel::dismissToast,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 600.dp),
                    )
                }

                if (!useNavigationRail) {
                    AgriHawkBottomBar(
                        activeTab = state.activeTab,
                        pendingChecklistCount = pendingChecklistCount,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            }
        }

        if (state.isCalendarSheetOpen) {
            CalendarBottomSheet(
                selectedDateIso = state.calendarDraftDateIso,
                draftTimeHm = state.calendarDraftTimeHm,
                monthOffset = state.calendarMonthOffset,
                recentToast = state.toasts.lastOrNull(),
                onDismiss = viewModel::closeCalendarSheet,
                onMonthOffsetChange = viewModel::setCalendarMonthOffset,
                onDateTapped = viewModel::onCalendarDateSelected,
                onTimeInputChange = viewModel::updateDraftTimeInput,
                onQuickPresetSelect = { preset ->
                    viewModel.updateDraftTimeInput(preset)
                },
                onConfirmSetFlight = viewModel::confirmFlightWindowFromSheet,
            )
        }

        if (state.isHelpSheetOpen) {
            HelpBottomSheet(
                selectedLanguage = state.language,
                onSelectLanguage = viewModel::setLanguage,
                onDismiss = viewModel::closeHelpSheet,
            )
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareJsonReport(context: Context, jsonText: String, subject: String, chooserTitle: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, jsonText)
    }
    val chooser = Intent.createChooser(shareIntent, chooserTitle)
    runCatching { context.startActivity(chooser) }
}
