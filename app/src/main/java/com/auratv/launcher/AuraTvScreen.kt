package com.auratv.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AuraTvScreen(
    apps: List<TvAppInfo>,
    prefs: PrefsManager,
    onLaunchApp: (TvAppInfo) -> Unit,
    onLaunchSystemAction: (String) -> Unit
) {
    var theme by remember { mutableStateOf(prefs.theme) }
    var cardStyle by remember { mutableStateOf(prefs.cardStyle) }
    var use24h by remember { mutableStateOf(prefs.use24HourClock) }
    var showSystemRow by remember { mutableStateOf(prefs.showSystemRow) }
    var hiddenPkgs by remember { mutableStateOf(prefs.hiddenPackages) }
    var pinnedPkgs by remember { mutableStateOf(prefs.pinnedPackages) }
    var settingsOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = settingsOpen) {
        settingsOpen = false
    }

    // Live clock
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }

    val timePattern = if (use24h) "HH:mm" else "h:mm a"
    val timeText = remember(now, use24h) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
    }

    val visibleApps = remember(apps, hiddenPkgs, pinnedPkgs) {
        val visible = apps.filterNot { hiddenPkgs.contains(it.packageName) }
        val pinned = visible.filter { pinnedPkgs.contains(it.packageName) }
        val rest = visible.filterNot { pinnedPkgs.contains(it.packageName) }
        pinned + rest
    }

    // Root container locked to 16:9 safe canvas centered on screen
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundBrush()),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(16f / 9f, matchHeightConstraintsFirst = false)
                .padding(horizontal = 48.dp, vertical = 32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = timeText,
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = dateText,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "AURATV",
                            color = Color.White.copy(alpha = 0.28f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.sp
                        )
                        FocusableIconButton(
                            theme = theme,
                            onClick = { settingsOpen = true }
                        )
                    }
                }

                // Main Content Rows
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    SectionLabel("APPS")
                    Spacer(Modifier.height(14.dp))

                    if (visibleApps.isEmpty()) {
                        Text(
                            text = "No apps visible. Open Settings to unhide apps.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 15.sp
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                        ) {
                            items(visibleApps, key = { it.packageName }) { app ->
                                AppTile(
                                    app = app,
                                    theme = theme,
                                    cardStyle = cardStyle,
                                    isPinned = pinnedPkgs.contains(app.packageName),
                                    onClick = { onLaunchApp(app) }
                                )
                            }
                        }
                    }

                    if (showSystemRow) {
                        Spacer(Modifier.height(28.dp))
                        SectionLabel("SYSTEM & TOOLS")
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            items(AppRepository.systemShortcuts(), key = { it.id }) { shortcut ->
                                SystemTile(
                                    shortcut = shortcut,
                                    theme = theme,
                                    onClick = { onLaunchSystemAction(shortcut.action) }
                                )
                            }
                        }
                    }
                }

                // Subtle bottom status bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${visibleApps.size} apps ready",
                        color = Color.White.copy(alpha = 0.35f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "D-Pad Navigate  •  OK Launch  •  Gear Customize",
                        color = Color.White.copy(alpha = 0.35f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Slide-over Settings Drawer
        AnimatedVisibility(
            visible = settingsOpen,
            enter = fadeIn(tween(200)) + slideInHorizontally(tween(250)) { it },
            exit = fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            SettingsDrawer(
                theme = theme,
                cardStyle = cardStyle,
                use24h = use24h,
                showSystemRow = showSystemRow,
                apps = apps,
                hiddenPkgs = hiddenPkgs,
                pinnedPkgs = pinnedPkgs,
                onThemeChange = {
                    theme = it
                    prefs.theme = it
                },
                onCardStyleChange = {
                    cardStyle = it
                    prefs.cardStyle = it
                },
                onToggle24h = {
                    use24h = !use24h
                    prefs.use24HourClock = use24h
                },
                onToggleSystemRow = {
                    showSystemRow = !showSystemRow
                    prefs.showSystemRow = showSystemRow
                },
                onToggleHidden = { pkg ->
                    hiddenPkgs = if (hiddenPkgs.contains(pkg)) hiddenPkgs - pkg else hiddenPkgs + pkg
                    prefs.hiddenPackages = hiddenPkgs
                },
                onTogglePinned = { pkg ->
                    pinnedPkgs = if (pinnedPkgs.contains(pkg)) pinnedPkgs - pkg else pinnedPkgs + pkg
                    prefs.pinnedPackages = pinnedPkgs
                },
                onClose = { settingsOpen = false }
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.45f),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
private fun FocusableIconButton(
    theme: AuraTheme,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.12f else 1f, tween(150), label = "btnScale")

    Box(
        modifier = Modifier
            .scale(scale)
            .size(44.dp)
            .clip(CircleShape)
            .background(if (focused) theme.cardFocusedBg else theme.cardBg.copy(alpha = 0.7f))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) theme.accent else Color.White.copy(alpha = 0.12f),
                shape = CircleShape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = "Settings",
            tint = if (focused) Color.White else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun AppTile(
    app: TvAppInfo,
    theme: AuraTheme,
    cardStyle: CardStyle,
    isPinned: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.07f else 1f, tween(160), label = "tileScale")

    val width = when (cardStyle) {
        CardStyle.WIDE_16_9 -> 208.dp
        CardStyle.COMPACT_SQUARE -> 124.dp
        CardStyle.PURE_TEXT -> 184.dp
    }
    val height = when (cardStyle) {
        CardStyle.WIDE_16_9 -> 117.dp // exact 16:9 tile
        CardStyle.COMPACT_SQUARE -> 124.dp
        CardStyle.PURE_TEXT -> 64.dp
    }

    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (focused) theme.accent else Color.White.copy(alpha = 0.09f)

    Box(
        modifier = Modifier
            .scale(scale)
            .size(width = width, height = height)
            .clip(shape)
            .background(if (focused) theme.cardFocusedBg else theme.cardBg)
            .border(if (focused) 2.dp else 1.dp, borderColor, shape)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
    ) {
        when (cardStyle) {
            CardStyle.WIDE_16_9 -> {
                if (app.banner != null) {
                    Image(
                        bitmap = app.banner,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = if (focused) 0.15f else 0.35f))
                    )
                } else if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(44.dp)
                            .align(Alignment.Center)
                            .offset(y = (-8).dp)
                    )
                }
                Text(
                    text = app.label,
                    color = Color.White.copy(alpha = if (focused) 1f else 0.85f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            CardStyle.COMPACT_SQUARE -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (app.icon != null) {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Text(
                        text = app.label,
                        color = Color.White.copy(alpha = if (focused) 1f else 0.82f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            CardStyle.PURE_TEXT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = app.label,
                        color = if (focused) Color.White else Color.White.copy(alpha = 0.72f),
                        fontSize = 15.sp,
                        fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (isPinned) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(theme.accent)
            )
        }
    }
}

@Composable
private fun SystemTile(
    shortcut: SystemShortcut,
    theme: AuraTheme,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, tween(150), label = "sysScale")
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .scale(scale)
            .width(164.dp)
            .height(64.dp)
            .clip(shape)
            .background(if (focused) theme.cardFocusedBg else theme.cardBg.copy(alpha = 0.75f))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) theme.accent else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = shortcut.label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        Text(
            text = shortcut.subtitle,
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsDrawer(
    theme: AuraTheme,
    cardStyle: CardStyle,
    use24h: Boolean,
    showSystemRow: Boolean,
    apps: List<TvAppInfo>,
    hiddenPkgs: Set<String>,
    pinnedPkgs: Set<String>,
    onThemeChange: (AuraTheme) -> Unit,
    onCardStyleChange: (CardStyle) -> Unit,
    onToggle24h: () -> Unit,
    onToggleSystemRow: () -> Unit,
    onToggleHidden: (String) -> Unit,
    onTogglePinned: (String) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(360.dp),
        color = Color(0xF50B0E14),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Customize AuraTV",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    DrawerOptionRow(
                        label = "Done",
                        selected = false,
                        accent = theme.accent,
                        compact = true,
                        onClick = onClose
                    )
                }
            }

            item { SectionLabel("THEME") }
            items(AuraTheme.entries) { t ->
                DrawerOptionRow(
                    label = t.label,
                    selected = t == theme,
                    accent = t.accent,
                    onClick = { onThemeChange(t) }
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                SectionLabel("CARD STYLE")
            }
            items(CardStyle.entries) { style ->
                DrawerOptionRow(
                    label = style.label,
                    selected = style == cardStyle,
                    accent = theme.accent,
                    onClick = { onCardStyleChange(style) }
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                SectionLabel("PREFERENCES")
            }
            item {
                DrawerOptionRow(
                    label = "24-Hour Clock",
                    selected = use24h,
                    accent = theme.accent,
                    onClick = onToggle24h
                )
            }
            item {
                DrawerOptionRow(
                    label = "Show System & Tools Row",
                    selected = showSystemRow,
                    accent = theme.accent,
                    onClick = onToggleSystemRow
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                SectionLabel("PIN / HIDE APPS")
            }
            items(apps, key = { "manage_${it.packageName}" }) { app ->
                val isHidden = hiddenPkgs.contains(app.packageName)
                val isPinned = pinnedPkgs.contains(app.packageName)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.label,
                        color = if (isHidden) Color.White.copy(alpha = 0.35f) else Color.White,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    SmallToggleChip(
                        active = isPinned,
                        accent = theme.accent,
                        onClick = { onTogglePinned(app.packageName) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pin",
                            tint = if (isPinned) Color.Black else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    SmallToggleChip(
                        active = !isHidden,
                        accent = theme.accent,
                        onClick = { onToggleHidden(app.packageName) }
                    ) {
                        Icon(
                            imageVector = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Visibility",
                            tint = if (!isHidden) Color.Black else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerOptionRow(
    label: String,
    selected: Boolean,
    accent: Color,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .clip(shape)
            .background(
                when {
                    focused -> Color.White.copy(alpha = 0.16f)
                    selected -> accent.copy(alpha = 0.18f)
                    else -> Color.White.copy(alpha = 0.05f)
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) accent else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (selected || focused) FontWeight.Medium else FontWeight.Normal
        )
        if (!compact && selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

@Composable
private fun SmallToggleChip(
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(shape)
            .background(if (active) accent else Color.White.copy(alpha = 0.08f))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.Transparent,
                shape = shape
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
