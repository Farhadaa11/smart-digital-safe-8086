package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CpuTelemetry
import com.example.data.ProjectContentData
import com.example.data.SafeMode
import com.example.data.SafeUiState
import com.example.ui.components.Hd44780LcdDisplay
import com.example.ui.components.LabCard
import com.example.ui.components.MonoBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GoldTrim
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceHigh
import com.example.ui.theme.LabSurfaceVariant
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatorScreen(
    state: SafeUiState,
    onKeyPress: (String) -> Unit,
    onToggleMute: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTelemetry by remember { mutableStateOf(true) }
    var showLcdGallery by remember { mutableStateOf(false) }

    val statusColor by animateColorAsState(
        targetValue = when {
            state.isSecurityLocked -> AlertRed
            state.isUnlocked -> SafeGreen
            else -> AmberAccent
        },
        animationSpec = tween(250),
        label = "statusColor"
    )

    val statusText = when {
        state.isSecurityLocked -> "LOCKOUT امنیتی"
        state.isUnlocked -> "باز • UNLOCKED"
        else -> "قفل • LOCKED"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SMART DIGITAL SAFE",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "شبیه‌ساز زنده Intel 8086 • رمز اولیه: ${state.storedPassword} | ادمین: 9999",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("mute_button")
                    ) {
                        Icon(
                            imageVector = if (state.isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_mute_audio),
                            tint = if (state.isMuted) TextMuted else CyanAccent
                        )
                    }
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_reset_sim),
                            tint = AmberAccent
                        )
                    }
                }
            }
        }

        // Main Safe Chassis (LCD + Actuators + Vault Bolt)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = LabSurface,
                border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.45f)),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(LabSurfaceHigh.copy(alpha = 0.6f), LabSurface)
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status Strip + Attempts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        state.isSecurityLocked -> Icons.Filled.Security
                                        state.isUnlocked -> Icons.Filled.LockOpen
                                        else -> Icons.Filled.Lock
                                    },
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Remaining attempts dots
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "تلاش باقی‌مانده:",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            repeat(state.maxAttempts) { index ->
                                val active = index < state.triesLeft
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                state.isSecurityLocked -> AlertRed
                                                active -> SafeGreen
                                                else -> LabOutline
                                            }
                                        )
                                )
                            }
                        }
                    }

                    // Authentic 16x2 HD44780 LCD
                    Hd44780LcdDisplay(
                        line1 = state.lcdLine1,
                        line2 = state.lcdLine2,
                        screenId = state.lcdScreenId,
                        alertGlow = state.isSecurityLocked || state.mode == SafeMode.ACCESS_DENIED,
                        successGlow = state.isUnlocked || state.mode == SafeMode.PASSWORD_CHANGED,
                        modifier = Modifier
                            .semantics {
                                contentDescription = "نمایشگر LCD: ${state.lcdLine1.trim()} / ${state.lcdLine2.trim()}"
                            }
                            .testTag("lcd_display")
                    )

                    // Hardware LEDs + Buzzer + Solenoid Vault Bolt
                    HardwareActuatorsBar(
                        telemetry = state.telemetry,
                        isSecurityLocked = state.isSecurityLocked
                    )
                }
            }
        }

        // Tactile 4x4 Matrix Keypad
        item {
            MatrixKeypadCard(
                activePressedKey = state.activePressedKey,
                onKeyPress = onKeyPress
            )
        }

        // Quick Action Helper Row (LCD Gallery)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showLcdGallery = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lcd_gallery_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = LabSurfaceVariant,
                    border = BorderStroke(1.dp, LabOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ViewModule,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "۱۲ صفحه LCD",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = { showTelemetry = !showTelemetry },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("telemetry_toggle_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = LabSurfaceVariant,
                    border = BorderStroke(1.dp, if (showTelemetry) CyanAccent.copy(alpha = 0.5f) else LabOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeveloperBoard,
                            contentDescription = null,
                            tint = if (showTelemetry) CyanAccent else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "پورت‌های 8255",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (showTelemetry) CyanAccent else TextSecondary,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = if (showTelemetry) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Expandable 8255 PPI Telemetry Inspector
        item {
            AnimatedVisibility(visible = showTelemetry) {
                TelemetryPanel(telemetry = state.telemetry)
            }
        }

        // Recent Event Log
        item {
            LabCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "گزارش زنده رویدادهای سیستم",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${state.eventLog.size} رخداد",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    state.eventLog.take(6).forEachIndexed { idx, entry ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = LabOutline.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 5.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = entry.timeLabel,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = entry.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    entry.isError -> AlertRed
                                    entry.isSuccess -> SafeGreen
                                    else -> TextSecondary
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLcdGallery) {
        ModalBottomSheet(
            onDismissRequest = { showLcdGallery = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = LabSurface
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مشخصات کامل ۱۲ صفحه LCD 16×2",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = { showLcdGallery = false }) {
                        Text("بستن")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.height(500.dp)
                ) {
                    items(ProjectContentData.LCD_SCREENS) { spec ->
                        LabCard(containerColor = LabSurfaceVariant) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${spec.id}. ${spec.titleFa}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    MonoBadge(text = spec.titleEn, color = CyanAccent)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Hd44780LcdDisplay(
                                    line1 = spec.line1,
                                    line2 = spec.line2,
                                    screenId = spec.id
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("شرط نمایش: ${spec.conditionFa}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("مدت نمایش: ${spec.durationFa}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text("رویداد بعدی: ${spec.nextEventFa}", style = MaterialTheme.typography.bodySmall, color = AmberAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareActuatorsBar(
    telemetry: CpuTelemetry,
    isSecurityLocked: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "alertBlink")
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "blinkAlpha"
    )

    val boltOffset by animateDpAsState(
        targetValue = if (telemetry.solenoidUnlocked) (-14).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 320f),
        label = "boltOffset"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LabBgDeep.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LedIndicator(
            label = "PB3 قرمز",
            isOn = telemetry.redLedOn,
            color = AlertRed,
            alphaMod = if (isSecurityLocked && telemetry.alertStrobeOn) blinkAlpha else 1f
        )
        LedIndicator(
            label = "PB4 سبز",
            isOn = telemetry.greenLedOn,
            color = SafeGreen
        )
        // Buzzer
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (telemetry.buzzerOn) AmberAccent.copy(alpha = 0.25f) else LabSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = "نشانگر بازر",
                    tint = if (telemetry.buzzerOn) AmberAccent else TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "PB5 بازر",
                style = MaterialTheme.typography.labelSmall,
                color = if (telemetry.buzzerOn) AmberAccent else TextSecondary
            )
        }
        // Mechanical Solenoid Bolt Indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LabSurfaceVariant),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = boltOffset)
                        .width(18.dp)
                        .height(12.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (telemetry.solenoidUnlocked) SafeGreen else GoldTrim)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "PB6 قفل",
                style = MaterialTheme.typography.labelSmall,
                color = if (telemetry.solenoidUnlocked) SafeGreen else TextSecondary
            )
        }
    }
}

@Composable
private fun LedIndicator(
    label: String,
    isOn: Boolean,
    color: Color,
    alphaMod: Float = 1f
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .alpha(if (isOn) alphaMod else 1f)
                .shadow(if (isOn) 8.dp else 0.dp, CircleShape, ambientColor = color, spotColor = color)
                .clip(CircleShape)
                .background(if (isOn) color else color.copy(alpha = 0.16f))
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isOn) color else TextSecondary
        )
    }
}

@Composable
private fun MatrixKeypadCard(
    activePressedKey: String?,
    onKeyPress: (String) -> Unit
) {
    val rows = listOf(
        listOf("1" to "", "2" to "", "3" to "", "A" to "ورود رمز"),
        listOf("4" to "", "5" to "", "6" to "", "B" to "تغییر رمز"),
        listOf("7" to "", "8" to "", "9" to "", "C" to "پاک"),
        listOf("*" to "بازیابی", "0" to "", "#" to "تأیید", "D" to "قفل")
    )
    val rowLabels = listOf("PC0", "PC1", "PC2", "PC3")

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        LabCard {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "4×4 MATRIX KEYPAD (PORT C: 84H)",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "PC4  PC5  PC6  PC7",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.5.sp,
                        color = CyanAccent
                    )
                }

                rows.forEachIndexed { rIdx, rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rowLabels[rIdx],
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.5.sp,
                            color = AmberAccent,
                            modifier = Modifier.width(26.dp)
                        )
                        rowKeys.forEach { (key, sub) ->
                            val isFunc = key in listOf("A", "B", "C", "D")
                            val isSpecial = key in listOf("*", "#")
                            val isPressed = activePressedKey == key

                            val bgColor = when {
                                isPressed -> CyanAccent
                                key == "#" -> SafeGreen.copy(alpha = 0.22f)
                                key == "C" -> AlertRed.copy(alpha = 0.18f)
                                key == "A" -> CyanAccent.copy(alpha = 0.20f)
                                key == "B" -> AmberAccent.copy(alpha = 0.18f)
                                key == "D" -> GoldTrim.copy(alpha = 0.18f)
                                isSpecial -> LabSurfaceHigh
                                else -> LabSurfaceVariant
                            }
                            val contentColor = when {
                                isPressed -> LabBgDeep
                                key == "#" -> SafeGreen
                                key == "C" -> AlertRed
                                key == "A" -> CyanAccent
                                key == "B" -> AmberAccent
                                key == "D" -> GoldTrim
                                isFunc -> CyanAccent
                                else -> TextPrimary
                            }
                            val borderColor = when {
                                isPressed -> CyanAccent
                                key == "#" -> SafeGreen.copy(alpha = 0.5f)
                                key == "C" -> AlertRed.copy(alpha = 0.45f)
                                isFunc -> contentColor.copy(alpha = 0.4f)
                                else -> LabOutline
                            }

                            KeypadButton(
                                key = key,
                                subtitle = sub,
                                bgColor = bgColor,
                                borderColor = borderColor,
                                contentColor = contentColor,
                                onClick = { onKeyPress(key) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    key: String,
    subtitle: String,
    bgColor: Color,
    borderColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                onClick()
            }
            .testTag("key_$key"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = key,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = contentColor,
                maxLines = 1
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = contentColor.copy(alpha = 0.9f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TelemetryPanel(telemetry: CpuTelemetry) {
    fun hex2(v: Int) = "${v.toString(16).uppercase().padStart(2, '0')}H"
    fun hex4(v: Int) = "${v.toString(16).uppercase().padStart(4, '0')}H"
    fun bin8(v: Int) = v.toString(2).padStart(8, '0').let { "${it.substring(0, 4)}_${it.substring(4)}" }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        LabCard(containerColor = LabSurfaceVariant, borderColor = CyanAccent.copy(alpha = 0.35f)) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "8255A PPI & 8086 TELEMETRY",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = CyanAccent
                    )
                    MonoBadge(text = telemetry.activeSubroutine, color = AmberAccent)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortBox("PA (80H)", hex2(telemetry.portA), bin8(telemetry.portA), Modifier.weight(1f))
                    PortBox("PB (82H)", hex2(telemetry.portB), bin8(telemetry.portB), Modifier.weight(1f))
                    PortBox("PC (84H)", hex2(telemetry.portC), bin8(telemetry.portC), Modifier.weight(1f))
                }

                HorizontalDivider(color = LabOutline.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RegMini("CTRL", hex2(telemetry.ctrlWord))
                    RegMini("AX", hex4(telemetry.ax))
                    RegMini("BX", hex4(telemetry.bx))
                    RegMini("CX", hex4(telemetry.cx))
                    RegMini("SI", hex4(telemetry.si))
                }

                Text(
                    text = "LAST BUS: ${telemetry.lastPortOp}   |   KEY: ${telemetry.lastKey}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PortBox(title: String, hex: String, bin: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(LabBgDeep)
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, fontFamily = JetBrainsMonoFamily, fontSize = 9.5.sp, color = TextMuted)
        Text(text = hex, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CyanAccent)
        Text(text = bin, fontFamily = JetBrainsMonoFamily, fontSize = 8.5.sp, color = SafeGreen)
    }
}

@Composable
private fun RegMini(name: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = name, fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, color = TextMuted)
        Text(text = value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AmberAccent)
    }
}
