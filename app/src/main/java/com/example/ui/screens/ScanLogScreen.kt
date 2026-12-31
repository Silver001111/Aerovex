package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AgriHawkI18n
import com.example.data.LocalAgriHawkStrings
import com.example.data.ScanLogEntry
import com.example.data.TimeUtils
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.tabular

@Composable
fun ScanLogScreen(
    scanLogs: List<ScanLogEntry>,
    onLogQuickScan: () -> Unit,
    onExportJson: () -> Unit,
    onZoneClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    val flaggedCount = scanLogs.count { it.severity == "alert" || it.severity == "watch" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "log_header") {
            Column {
                Text(
                    text = s.logTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Slate900,
                )
                Text(
                    text = s.logSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }
        }

        // Compact summary KPI strip
        item(key = "log_kpis") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryStatCard(
                    label = s.kpiTotalSweeps,
                    value = scanLogs.size.toString(),
                    accent = Slate900,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatCard(
                    label = s.kpiFlagged,
                    value = flaggedCount.toString(),
                    accent = if (flaggedCount > 0) Amber700 else Emerald700,
                    modifier = Modifier.weight(1f),
                )
                SummaryStatCard(
                    label = s.kpiLastSweep,
                    value = scanLogs.firstOrNull()?.timeHm ?: "--:--",
                    accent = Emerald700,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Primary action buttons
        item(key = "log_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onLogQuickScan,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald600,
                        contentColor = PureWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("log_quick_scan_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddTask,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.logQuickScanButton,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onExportJson,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Slate200),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = Slate700,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_json_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.exportJsonButton,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }

        if (scanLogs.isEmpty()) {
            item(key = "log_empty") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Slate100),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, tint = Slate500)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(s.logEmptyTitle, style = MaterialTheme.typography.titleMedium, color = Slate900)
                        Text(s.logEmptyBody, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                }
            }
        } else {
            items(items = scanLogs, key = { it.id }) { entry ->
                ScanLogItemCard(
                    entry = entry,
                    onClick = { onZoneClick(entry.zoneId) },
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ScanLogItemCard(
    entry: ScanLogEntry,
    onClick: () -> Unit,
) {
    val s = LocalAgriHawkStrings.current
    val (badgeLabel, badgeBg, badgeText, badgeBorder) = when (entry.severity) {
        "alert" -> Quad(s.badgeFlagged, Rose50, Rose700, Rose200)
        "watch" -> Quad(s.badgeWatch, Amber50, Amber700, Amber200)
        else -> Quad(s.badgeClear, Emerald50, Emerald700, Emerald200)
    }

    val localizedZone = AgriHawkI18n.localizedZoneTitle(entry.zoneId, entry.zoneLabel, s.language)
    val localizedSummary = AgriHawkI18n.localizedScanSummary(entry, s.language)
    val localizedSweep = AgriHawkI18n.localizedSweepType(entry.sweepType, s.language)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scan_log_item_${entry.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Slate100,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = Slate600,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${entry.timeHm} IST",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = Slate900,
                            )
                        }
                    }
                    Text(
                        text = TimeUtils.formatShortDate(entry.dateIso, s),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = Slate500,
                    )
                }
                StatusPill(
                    text = badgeLabel,
                    containerColor = badgeBg,
                    contentColor = badgeText,
                    borderColor = badgeBorder,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = localizedZone,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Slate900,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.BatteryStd,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "-${entry.batteryUsedPercent}%",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = Slate600,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = localizedSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = localizedSweep,
                style = MaterialTheme.typography.labelSmall,
                color = Emerald700,
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
