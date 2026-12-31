package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.AgriHawkI18n
import com.example.data.FieldZone
import com.example.data.LocalAgriHawkStrings
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun MapScreen(
    zones: List<FieldZone>,
    selectedZoneId: String,
    onSelectZone: (String) -> Unit,
    onCopyGps: (FieldZone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    val activeZone = zones.firstOrNull { it.id == selectedZoneId } ?: zones.first()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "map_header") {
            Column {
                Text(
                    text = s.mapTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Slate900,
                )
                Text(
                    text = s.mapSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }
        }

        // Quick Zone Switcher Pills
        item(key = "zone_switcher") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                zones.forEach { zone ->
                    val selected = zone.id == activeZone.id
                    val dotColor = severityColor(zone.severity)
                    Surface(
                        onClick = { onSelectZone(zone.id) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) Slate900 else PureWhite,
                        border = BorderStroke(1.dp, if (selected) Slate900 else Slate200),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("zone_chip_${zone.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Emerald100 else dotColor),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${s.zonePrefix} ${zone.shortCode}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else Slate700,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Interactive SVG-style Vector Parcel Map Canvas with tappable 48dp+ pins
        item(key = "parcel_map_canvas") {
            InteractiveParcelMapCard(
                zones = zones,
                selectedZoneId = activeZone.id,
                onSelectZone = onSelectZone,
            )
        }

        // Zone Detail Card
        item(key = "zone_detail_card") {
            ZoneDetailCard(
                zone = activeZone,
                onCopyGps = { onCopyGps(activeZone) },
            )
        }
    }
}

@Composable
private fun InteractiveParcelMapCard(
    zones: List<FieldZone>,
    selectedZoneId: String,
    onSelectZone: (String) -> Unit,
) {
    val pulseTransition = rememberInfiniteTransition(label = "pinPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseScale",
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseAlpha",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(Color(0xFFF3F7F4)),
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle coordinate gridlines
                    val gridStep = w / 8f
                    var x = gridStep
                    while (x < w) {
                        drawLine(
                            color = Color(0xFFDDE7E0),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1f,
                        )
                        x += gridStep
                    }
                    var y = gridStep
                    while (y < h) {
                        drawLine(
                            color = Color(0xFFDDE7E0),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f,
                        )
                        y += gridStep
                    }

                    // Irrigation canal along west border
                    val canal = Path().apply {
                        moveTo(w * 0.14f, 0f)
                        quadraticTo(w * 0.10f, h * 0.35f, w * 0.18f, h * 0.65f)
                        quadraticTo(w * 0.22f, h * 0.85f, w * 0.18f, h)
                    }
                    drawPath(
                        path = canal,
                        color = Sky200,
                        style = Stroke(width = 12.dp.toPx()),
                    )
                    drawPath(
                        path = canal,
                        color = Sky600.copy(alpha = 0.45f),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Zone A: North Plot polygon
                    val zoneAPath = Path().apply {
                        moveTo(w * 0.18f, h * 0.10f)
                        lineTo(w * 0.62f, h * 0.10f)
                        lineTo(w * 0.58f, h * 0.44f)
                        lineTo(w * 0.16f, h * 0.40f)
                        close()
                    }
                    val isASel = selectedZoneId == "zone_a"
                    drawPath(zoneAPath, color = if (isASel) Emerald100.copy(alpha = 0.88f) else Color(0xFFDCEEE2))
                    drawPath(
                        zoneAPath,
                        color = if (isASel) Emerald600 else Emerald600.copy(alpha = 0.45f),
                        style = Stroke(width = if (isASel) 2.5.dp.toPx() else 1.4.dp.toPx()),
                    )
                    // Crop row stripes in Zone A
                    for (i in 1..5) {
                        val fy = h * (0.14f + i * 0.045f)
                        drawLine(
                            color = Emerald700.copy(alpha = 0.18f),
                            start = Offset(w * 0.20f, fy),
                            end = Offset(w * 0.56f, fy + h * 0.01f),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    // Zone B: Drip Line polygon
                    val zoneBPath = Path().apply {
                        moveTo(w * 0.18f, h * 0.45f)
                        lineTo(w * 0.66f, h * 0.47f)
                        lineTo(w * 0.62f, h * 0.82f)
                        lineTo(w * 0.24f, h * 0.78f)
                        close()
                    }
                    val isBSel = selectedZoneId == "zone_b"
                    drawPath(zoneBPath, color = if (isBSel) Amber100.copy(alpha = 0.88f) else Color(0xFFFAF1DC))
                    drawPath(
                        zoneBPath,
                        color = if (isBSel) Amber600 else Amber600.copy(alpha = 0.45f),
                        style = Stroke(width = if (isBSel) 2.5.dp.toPx() else 1.4.dp.toPx()),
                    )
                    // Drip laterals (dashed)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    for (i in 1..4) {
                        val fy = h * (0.49f + i * 0.06f)
                        drawLine(
                            color = Amber700.copy(alpha = 0.30f),
                            start = Offset(w * 0.24f, fy),
                            end = Offset(w * 0.61f, fy + h * 0.01f),
                            strokeWidth = 1.2.dp.toPx(),
                            pathEffect = dashEffect,
                        )
                    }

                    // Zone C: East Edge polygon
                    val zoneCPath = Path().apply {
                        moveTo(w * 0.66f, h * 0.18f)
                        lineTo(w * 0.90f, h * 0.22f)
                        lineTo(w * 0.88f, h * 0.86f)
                        lineTo(w * 0.66f, h * 0.84f)
                        close()
                    }
                    val isCSel = selectedZoneId == "zone_c"
                    drawPath(zoneCPath, color = if (isCSel) Rose50.copy(alpha = 0.95f) else Color(0xFFF6E7EA))
                    drawPath(
                        zoneCPath,
                        color = if (isCSel) Rose600 else Rose600.copy(alpha = 0.42f),
                        style = Stroke(width = if (isCSel) 2.5.dp.toPx() else 1.4.dp.toPx()),
                    )

                    // Autonomous flight path dashed overlay connecting A -> B -> C
                    val routePath = Path().apply {
                        moveTo(w * 0.34f, h * 0.28f)
                        lineTo(w * 0.50f, h * 0.55f)
                        lineTo(w * 0.74f, h * 0.70f)
                    }
                    drawPath(
                        path = routePath,
                        color = Slate900.copy(alpha = 0.45f),
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                        ),
                    )
                }

                // North compass badge
                Surface(
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Navigation,
                            contentDescription = "North indicator",
                            tint = Slate900,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "N",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Slate900,
                        )
                    }
                }

                // Scale / Sector label
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "${LocalAgriHawkStrings.current.sectorSummaryPrefix} • 10.7 ha",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                        color = Slate700,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }

                // Tappable 48dp+ zone pins
                val pinHitSize = 52.dp
                val halfPinPx = with(androidx.compose.ui.platform.LocalDensity.current) { (pinHitSize / 2).toPx() }
                zones.forEach { zone ->
                    val isSelected = zone.id == selectedZoneId
                    val pinColor = severityColor(zone.severity)
                    val offsetX = (zone.pinXFraction * widthPx - halfPinPx).roundToInt()
                    val offsetY = (zone.pinYFraction * heightPx - halfPinPx).roundToInt()

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .size(pinHitSize)
                            .clip(CircleShape)
                            .clickable { onSelectZone(zone.id) }
                            .testTag("map_pin_${zone.id}"),
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(pinColor.copy(alpha = pulseAlpha)),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) pinColor else PureWhite,
                            border = BorderStroke(
                                width = if (isSelected) 3.dp else 2.dp,
                                color = if (isSelected) PureWhite else pinColor,
                            ),
                            shadowElevation = if (isSelected) 5.dp else 2.dp,
                            modifier = Modifier.size(if (isSelected) 38.dp else 32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = zone.shortCode,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) PureWhite else pinColor,
                                )
                            }
                        }
                    }
                }
            }

            // Legend strip
            HorizontalDivider(color = Slate200, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val ls = LocalAgriHawkStrings.current
                LegendDot(color = Emerald600, label = ls.legendHealthy)
                LegendDot(color = Amber600, label = ls.legendWatch)
                LegendDot(color = Rose600, label = ls.legendInspect)
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate600,
        )
    }
}

@Composable
private fun ZoneDetailCard(
    zone: FieldZone,
    onCopyGps: () -> Unit,
) {
    val s = LocalAgriHawkStrings.current
    val (statusBg, statusText, statusBorder) = when (zone.severity) {
        "alert" -> Triple(Rose50, Rose700, Rose200)
        "watch" -> Triple(Amber50, Amber700, Amber200)
        else -> Triple(Emerald50, Emerald700, Emerald200)
    }

    val localizedTitle = AgriHawkI18n.localizedZoneTitle(zone.id, zone.title, s.language)
    val localizedSub = AgriHawkI18n.localizedZoneSubtitle(zone.id, zone.subtitle, s.language)
    val localizedCrop = AgriHawkI18n.localizedCropType(zone.cropType, s.language)
    val localizedStatus = AgriHawkI18n.localizedZoneStatus(zone.severity, s.language)
    val localizedNote = AgriHawkI18n.localizedAnomalyNote(zone.id, zone.anomalyNote, s.language)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zone_detail_card"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = localizedTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Slate900,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$localizedSub • $localizedCrop • ${zone.areaHectares}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = localizedStatus,
                    containerColor = statusBg,
                    contentColor = statusText,
                    borderColor = statusBorder,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // GPS Readout Row (tabular numerals)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Slate50,
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Emerald700,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = s.gpsCoordinatesLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500,
                            )
                            Text(
                                text = zone.coordinatesFormatted,
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = Slate900,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${zone.lastSweepHm} IST",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = Slate600,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = Sky600, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(s.moistureLabel, style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text("${zone.moisturePercent}%", style = MaterialTheme.typography.titleMedium.tabular(), color = Slate900)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Grass, contentDescription = null, tint = Emerald600, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(s.ndviIndexLabel, style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text(zone.ndviScore, style = MaterialTheme.typography.titleMedium.tabular(), color = Slate900)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = s.anomalyNoteLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = localizedNote,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCopyGps,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_gps_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.copyGpsButton,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private fun severityColor(severity: String): Color = when (severity) {
    "alert" -> Rose600
    "watch" -> Amber600
    else -> Emerald600
}
