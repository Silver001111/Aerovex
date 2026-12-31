package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgriHawkI18n
import com.example.data.AgriHawkUiState
import com.example.data.ChecklistItem
import com.example.data.DroneTelemetry
import com.example.data.FlightWindow
import com.example.data.LocalAgriHawkStrings
import com.example.data.TimeUtils
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.theme.tabular

@Composable
fun OverviewScreen(
    state: AgriHawkUiState,
    onOpenCalendar: () -> Unit,
    onQuickPreset: (String) -> Unit,
    onToggleChecklist: (String) -> Unit,
    onZoneJump: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    val pendingCount = state.checklist.count { !it.isDone }
    val doneCount = state.checklist.count { it.isDone }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Bento Battery / Telemetry Hero Card
        item(key = "hero_status") {
            DroneStatusBentoCard(
                telemetry = state.telemetry,
                liveTimeHms = state.liveTimeHms,
            )
        }

        // 2. Next Flight Window Card
        item(key = "next_flight") {
            NextFlightWindowCard(
                flightWindow = state.flightWindow,
                onOpenCalendar = onOpenCalendar,
                onQuickPreset = onQuickPreset,
            )
        }

        // 3. Drone Field Check List Header
        item(key = "checklist_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = s.checklistTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Slate900,
                    )
                    Text(
                        text = "${s.checklistSubtitlePrefix} ${state.telemetry.droneId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
                StatusPill(
                    text = "$pendingCount ${s.openLabel} • $doneCount ${s.doneLabel}",
                    containerColor = if (pendingCount > 0) Emerald50 else Slate100,
                    contentColor = if (pendingCount > 0) Emerald700 else Slate600,
                    borderColor = if (pendingCount > 0) Emerald200 else Slate200,
                )
            }
        }

        // Drone-generated checklist rows (no add form, no checkboxes)
        if (state.checklist.isEmpty()) {
            item(key = "checklist_empty") {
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
                                .background(Emerald50),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radar,
                                contentDescription = null,
                                tint = Emerald600,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.checklistEmptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.checklistEmptyBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                        )
                    }
                }
            }
        } else {
            items(items = state.checklist, key = { it.id }) { item ->
                DroneChecklistCard(
                    item = item,
                    onToggle = { onToggleChecklist(item.id) },
                    onZoneClick = { onZoneJump(item.zoneId) },
                )
            }
        }

        item(key = "checklist_footer") {
            Text(
                text = s.checklistFooter,
                style = MaterialTheme.typography.labelSmall,
                color = Slate400,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun DroneStatusBentoCard(
    telemetry: DroneTelemetry,
    liveTimeHms: String,
) {
    val s = LocalAgriHawkStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_field_hero_1798703492889)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Slate950,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drone_status_card"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle top-down aerial crop field texture
            AsyncImage(
                model = R.drawable.img_field_hero_1798703492889,
                contentDescription = s.cdFieldHero,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .aspectRatio(16f / 9f, matchHeightConstraintsFirst = true),
            )
            // Deep slate-emerald gradient scrim for crisp legibility
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0F172A),
                                Color(0xE00B1324),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Emerald400),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${telemetry.droneId} • ${s.statusStandbyReady}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Emerald100,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = if (liveTimeHms.isNotEmpty()) "$liveTimeHms IST" else "--:--:-- IST",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = s.batteryReserve,
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate300,
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.displaySmall.tabular(),
                                color = PureWhite,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${telemetry.flightMinutesRemaining} ${s.minutesEstSuffix}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = Emerald100,
                                modifier = Modifier.padding(bottom = 5.dp),
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.BatteryChargingFull,
                        contentDescription = "Battery ${telemetry.batteryPercent}%",
                        tint = Emerald400,
                        modifier = Modifier.size(34.dp),
                    )
                }

                // Battery bar
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(telemetry.batteryPercent / 100f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Emerald400),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TelemetryMiniMetric(
                        icon = Icons.Outlined.SignalCellularAlt,
                        label = s.metricSignal,
                        value = "${telemetry.signalDbm} dBm",
                    )
                    TelemetryMiniMetric(
                        icon = Icons.Outlined.GpsFixed,
                        label = s.metricGpsLock,
                        value = "${telemetry.gpsSatellites} ${s.satsSuffix}",
                    )
                    TelemetryMiniMetric(
                        icon = Icons.Outlined.Air,
                        label = s.metricWind,
                        value = "${telemetry.windKmh} km/h",
                    )
                    TelemetryMiniMetric(
                        icon = Icons.Outlined.WbSunny,
                        label = s.metricAlt,
                        value = "${telemetry.altitudeMeters} m",
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniMetric(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Emerald400,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Slate300,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
            color = PureWhite,
        )
    }
}

@Composable
private fun NextFlightWindowCard(
    flightWindow: FlightWindow?,
    onOpenCalendar: () -> Unit,
    onQuickPreset: (String) -> Unit,
) {
    val s = LocalAgriHawkStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_flight_card"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Emerald50),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = Emerald700,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = s.nextFlightTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900,
                        )
                        Text(
                            text = s.nextFlightSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                        )
                    }
                }

                if (flightWindow != null) {
                    StatusPill(
                        text = TimeUtils.flightWindowCountdownLabel(flightWindow, s),
                        containerColor = Emerald50,
                        contentColor = Emerald700,
                        borderColor = Emerald200,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary readout surface (tappable to open 2-month calendar sheet)
            Surface(
                onClick = onOpenCalendar,
                shape = RoundedCornerShape(14.dp),
                color = Slate100.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_calendar_card_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = flightWindow?.let { TimeUtils.formatReadableDate(it.dateIso, s) } ?: s.selectDate,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Slate700,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = flightWindow?.let { "${it.timeHm} IST" } ?: "--:-- IST",
                            style = MaterialTheme.typography.headlineSmall.tabular(),
                            color = Slate900,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Emerald200),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = Emerald700,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = s.scheduleButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = Emerald700,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = s.quickPresetsLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TimeUtils.QUICK_PRESETS.forEach { preset ->
                    val selected = flightWindow?.timeHm == preset
                    Surface(
                        onClick = { onQuickPreset(preset) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) Emerald600 else PureWhite,
                        border = BorderStroke(1.dp, if (selected) Emerald600 else Slate200),
                        modifier = Modifier.testTag("preset_${preset.replace(":", "")}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = if (selected) PureWhite else Slate500,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = if (selected) PureWhite else Slate700,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DroneChecklistCard(
    item: ChecklistItem,
    onToggle: () -> Unit,
    onZoneClick: () -> Unit,
) {
    val s = LocalAgriHawkStrings.current
    val isDone = item.isDone
    val pillBg by animateColorAsState(
        targetValue = if (isDone) Emerald600 else PureWhite,
        label = "pillBg",
    )
    val pillBorder by animateColorAsState(
        targetValue = if (isDone) Emerald600 else Slate300,
        label = "pillBorder",
    )
    val pillText by animateColorAsState(
        targetValue = if (isDone) PureWhite else Slate700,
        label = "pillText",
    )
    val cardScale by animateFloatAsState(
        targetValue = if (isDone) 0.992f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "cardScale",
    )

    val (tagBg, tagText, tagBorder) = when (item.severity) {
        "priority" -> Triple(Rose50, Rose700, Rose200)
        "watch" -> Triple(Amber50, Amber700, Amber200)
        else -> Triple(Emerald50, Emerald700, Emerald200)
    }

    val localizedTitle = AgriHawkI18n.localizedChecklistTitle(item.id, item.title, s.language)
    val localizedZone = AgriHawkI18n.localizedZoneTitle(item.zoneId, item.zoneLabel, s.language)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDone) Slate100.copy(alpha = 0.72f) else PureWhite,
        border = BorderStroke(1.dp, if (isDone) Emerald200 else Slate200),
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            .testTag("checklist_item_${item.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPill(
                        text = s.droneBadge,
                        containerColor = tagBg,
                        contentColor = tagText,
                        borderColor = tagBorder,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Slate100,
                        border = BorderStroke(1.dp, Slate200),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(11.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${item.timeHm} IST",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Medium),
                                color = Slate600,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = localizedTitle,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (isDone) Slate500 else Slate900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = onZoneClick,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp, horizontal = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = Slate400,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = localizedZone,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (isDone) {
                        StatusPill(
                            text = s.autoClear24h,
                            containerColor = Amber100,
                            contentColor = Amber700,
                        )
                    }
                }
            }

            // Tappable CHECK / DONE pill button (no checkbox, 48.dp touch target height)
            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(50),
                color = pillBg,
                border = BorderStroke(1.dp, pillBorder),
                modifier = Modifier.testTag("checklist_toggle_${item.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isDone) s.doneLabel else s.checkButton,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = pillText,
                    )
                }
            }
        }
    }
}
