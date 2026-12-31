package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LocalAgriHawkStrings
import com.example.data.TimeUtils
import com.example.data.ToastMessage
import com.example.ui.theme.Emerald100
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
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarBottomSheet(
    selectedDateIso: String,
    draftTimeHm: String,
    monthOffset: Int,
    recentToast: ToastMessage?,
    onDismiss: () -> Unit,
    onMonthOffsetChange: (Int) -> Unit,
    onDateTapped: (dateIso: String, isSelectable: Boolean) -> Unit,
    onTimeInputChange: (String) -> Unit,
    onQuickPresetSelect: (String) -> Unit,
    onConfirmSetFlight: () -> Unit,
) {
    val s = LocalAgriHawkStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val monthData = remember(monthOffset, s.language) { TimeUtils.buildCalendarMonth(monthOffset, s) }
    val isTimeValid = draftTimeHm.isEmpty() || TimeUtils.isValidTimeHm(draftTimeHm)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("calendar_bottom_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.calSheetTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Slate900,
                    )
                    Text(
                        text = s.calSheetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("calendar_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = s.cdCloseSheet,
                        tint = Slate600,
                    )
                }
            }

            if (recentToast != null && recentToast.isInvalidDate) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Rose50,
                    border = BorderStroke(1.dp, Rose200),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_inline_error"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = Rose700,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = recentToast.message,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Rose700,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Slate50,
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = { onMonthOffsetChange(monthOffset - 1) },
                            enabled = monthOffset > 0,
                            modifier = Modifier.testTag("calendar_prev_month"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = s.cdPrevMonth,
                                tint = if (monthOffset > 0) Slate900 else Slate300,
                            )
                        }
                        Text(
                            text = monthData.monthTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate900,
                        )
                        IconButton(
                            onClick = { onMonthOffsetChange(monthOffset + 1) },
                            enabled = monthOffset < 2,
                            modifier = Modifier.testTag("calendar_next_month"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = s.cdNextMonth,
                                tint = if (monthOffset < 2) Slate900 else Slate300,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        s.weekdayShortMonFirst.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Slate500,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val rows = monthData.days.chunked(7)
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            for (i in 0 until 7) {
                                val cell = week.getOrNull(i)
                                if (cell == null) {
                                    Box(modifier = Modifier.weight(1f).height(44.dp))
                                } else {
                                    val isSelected = cell.dateIso == selectedDateIso
                                    val bg = when {
                                        isSelected -> Emerald600
                                        cell.isToday -> Emerald50
                                        else -> Color.Transparent
                                    }
                                    val textColor = when {
                                        isSelected -> PureWhite
                                        !cell.isSelectable -> Slate300
                                        cell.isToday -> Emerald700
                                        else -> Slate900
                                    }
                                    val border = if (cell.isToday && !isSelected) {
                                        BorderStroke(1.dp, Emerald200)
                                    } else {
                                        null
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(bg)
                                            .clickable { onDateTapped(cell.dateIso, cell.isSelectable) }
                                            .testTag("cal_day_${cell.dateIso}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (border != null) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.Transparent,
                                                border = border,
                                                modifier = Modifier.size(38.dp),
                                            ) {}
                                        }
                                        Text(
                                            text = cell.dayNumber.toString(),
                                            style = MaterialTheme.typography.labelLarge.tabular().copy(
                                                fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            color = textColor,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = s.flightTimeLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Slate500,
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = draftTimeHm,
                onValueChange = onTimeInputChange,
                singleLine = true,
                isError = !isTimeValid && draftTimeHm.length >= 4,
                placeholder = { Text("06:30", style = MaterialTheme.typography.titleMedium.tabular()) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Emerald700,
                    )
                },
                trailingIcon = {
                    Text(
                        text = "IST",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate500,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
                supportingText = {
                    Text(
                        text = if (!isTimeValid && draftTimeHm.length >= 4) {
                            s.timeErrorHelper
                        } else {
                            s.timeNormalHelper
                        },
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Emerald600,
                    unfocusedBorderColor = Slate200,
                    focusedContainerColor = Slate50,
                    unfocusedContainerColor = Slate50,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flight_time_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TimeUtils.QUICK_PRESETS.forEach { preset ->
                    val active = draftTimeHm == preset
                    Surface(
                        onClick = { onQuickPresetSelect(preset) },
                        shape = RoundedCornerShape(50),
                        color = if (active) Emerald100 else Slate100,
                        border = BorderStroke(1.dp, if (active) Emerald600 else Slate200),
                        modifier = Modifier.testTag("sheet_preset_${preset.replace(":", "")}"),
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = if (active) Emerald700 else Slate700,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onConfirmSetFlight,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("set_flight_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlightTakeoff,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.setFlightButton,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
