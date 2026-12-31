package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppTab
import com.example.data.LocalAgriHawkStrings
import com.example.data.ToastMessage
import com.example.data.ToastVariant
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.FrostedLight
import com.example.ui.theme.FrostedNav
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700
import com.example.ui.theme.Sky200
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.tabular

/**
 * Sticky frosted top header bar with AgriHawk brand mark, live 24h IST clock,
 * compact EN / ગુ / हि language switcher, calendar jump icon button, and help guide button.
 */
@Composable
fun AgriHawkTopBar(
    liveDateLabel: String,
    liveTimeHm: String,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCalendarClick: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    Surface(
        color = FrostedLight,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Slate900),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = Emerald100,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Slate900,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Emerald600),
                            )
                        }
                        Text(
                            text = if (liveTimeHm.isNotEmpty()) "$liveDateLabel • $liveTimeHm IST" else s.locationSubtitle,
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCalendarClick,
                        modifier = Modifier.testTag("header_calendar_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = s.cdOpenCalendar,
                            tint = Emerald700,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onHelpClick,
                        modifier = Modifier.testTag("header_help_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = s.cdOpenHelp,
                            tint = Slate600,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Compact thumb-friendly multi-language switcher row (EN / ગુ / हि)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = s.locationSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                LanguageSwitcherCompact(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = Slate200)
        }
    }
}

/**
 * Compact segmented language toggle (`EN` / `ગુ` / `हि`) with minimum 48dp touch height.
 */
@Composable
fun LanguageSwitcherCompact(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Slate100,
        border = BorderStroke(1.dp, Slate200),
        modifier = modifier.testTag("language_switcher_compact"),
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == selectedLanguage
                Surface(
                    onClick = { onSelectLanguage(lang) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) Emerald600 else Color.Transparent,
                    modifier = Modifier.testTag("lang_chip_${lang.code}"),
                ) {
                    Text(
                        text = lang.chipLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = if (selected) Color.White else Slate600,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}

/**
 * Sticky frosted bottom tab bar with subtle emerald active pill and 48.dp+ touch targets.
 */
@Composable
fun AgriHawkBottomBar(
    activeTab: AppTab,
    pendingChecklistCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    Surface(
        color = FrostedNav,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 1.dp, color = Slate200)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val label = s.tabLabel(tab)
                    val icon = when (tab) {
                        AppTab.OVERVIEW -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
                        AppTab.MAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
                        AppTab.LOG -> if (selected) Icons.Rounded.Assessment else Icons.Outlined.Assessment
                    }
                    val pillColor = if (selected) Emerald50 else Color.Transparent
                    val borderStroke = if (selected) BorderStroke(1.dp, Emerald200) else null
                    val tint = if (selected) Emerald700 else Slate500

                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(14.dp),
                        color = pillColor,
                        border = borderStroke,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .testTag("tab_${tab.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier.size(22.dp),
                                )
                                if (tab == AppTab.OVERVIEW && pendingChecklistCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Emerald600)
                                            .border(1.dp, Color.White, CircleShape),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = tint,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adaptive side NavigationRail for tablet / expanded screens.
 */
@Composable
fun AgriHawkNavigationRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAgriHawkStrings.current
    NavigationRail(
        containerColor = FrostedNav,
        modifier = modifier.border(width = 1.dp, color = Slate200),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val label = s.tabLabel(tab)
            val icon = when (tab) {
                AppTab.OVERVIEW -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
                AppTab.MAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
                AppTab.LOG -> if (selected) Icons.Rounded.Assessment else Icons.Outlined.Assessment
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Emerald700,
                    selectedTextColor = Emerald700,
                    indicatorColor = Emerald50,
                    unselectedIconColor = Slate500,
                    unselectedTextColor = Slate500,
                ),
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
            )
        }
    }
}

/**
 * Stacked mobile toast container positioned cleanly below the top header bar.
 * Supports info, success, warn, and error variants with animated enter/exit and manual dismiss.
 */
private data class ToastDisplayItem(
    val toast: ToastMessage,
    val visibility: MutableTransitionState<Boolean>,
)

@Composable
fun StackedToastHost(
    toasts: List<ToastMessage>,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayed = remember { mutableStateListOf<ToastDisplayItem>() }

    LaunchedEffect(toasts) {
        val activeIds = toasts.mapTo(HashSet()) { it.id }
        toasts.forEach { toast ->
            if (displayed.none { it.toast.id == toast.id }) {
                displayed.add(
                    ToastDisplayItem(
                        toast = toast,
                        visibility = MutableTransitionState(false).apply { targetState = true },
                    ),
                )
            }
        }
        displayed.forEach { item ->
            if (item.toast.id !in activeIds) {
                item.visibility.targetState = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        displayed.forEach { item ->
            key(item.toast.id) {
                LaunchedEffect(item.visibility.currentState, item.visibility.targetState) {
                    if (!item.visibility.currentState && !item.visibility.targetState) {
                        displayed.removeAll { it.toast.id == item.toast.id }
                    }
                }
                AnimatedVisibility(
                    visibleState = item.visibility,
                    enter = slideInVertically(
                        initialOffsetY = { -it / 2 },
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                    ) + fadeIn(animationSpec = tween(180)),
                    exit = slideOutVertically(
                        targetOffsetY = { -it / 2 },
                        animationSpec = tween(160),
                    ) + fadeOut(animationSpec = tween(140)),
                ) {
                    ToastBanner(toast = item.toast, onDismiss = { onDismiss(item.toast.id) })
                }
            }
        }
    }
}

@Composable
private fun ToastBanner(
    toast: ToastMessage,
    onDismiss: () -> Unit,
) {
    val bg: Color
    val border: Color
    val content: Color
    val icon = when (toast.variant) {
        ToastVariant.SUCCESS -> {
            bg = Emerald50; border = Emerald200; content = Emerald700
            Icons.Outlined.CheckCircle
        }
        ToastVariant.WARN -> {
            bg = Amber50; border = Amber200; content = Amber700
            Icons.Outlined.WarningAmber
        }
        ToastVariant.ERROR -> {
            bg = Rose50; border = Rose200; content = Rose700
            Icons.Outlined.ErrorOutline
        }
        ToastVariant.INFO -> {
            bg = Sky50; border = Sky200; content = Sky700
            Icons.Outlined.Info
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("toast_${toast.variant.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = toast.message,
                style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                color = Slate900,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("toast_dismiss_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = LocalAgriHawkStrings.current.cdDismissToast,
                    tint = Slate500,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Reusable compact semantic pill badge.
 */
@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Subtle shimmer effect for initial skeleton loading state.
 */
fun Modifier.shimmerEffect(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerTranslate",
    )
    background(
        brush = Brush.linearGradient(
            colors = listOf(Slate100, Slate200.copy(alpha = 0.65f), Slate100),
            start = Offset(translate, 0f),
            end = Offset(translate + 300f, 180f),
        ),
        shape = RoundedCornerShape(16.dp),
    )
}

@Composable
fun OverviewSkeletonContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(152.dp).shimmerEffect())
        Box(modifier = Modifier.fillMaxWidth().height(144.dp).shimmerEffect())
        Box(modifier = Modifier.fillMaxWidth().height(220.dp).shimmerEffect())
    }
}

@Composable
fun ClickableQuiet(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        ),
    ) {
        content()
    }
}

@Composable
fun TabTransition(
    activeTab: AppTab,
    content: @Composable (AppTab) -> Unit,
) {
    AnimatedContent(
        targetState = activeTab,
        transitionSpec = {
            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(130))
        },
        label = "tabTransition",
    ) { tab ->
        content(tab)
    }
}
