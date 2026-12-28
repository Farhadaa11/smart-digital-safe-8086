package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HardwareData
import com.example.data.WiringRow
import com.example.ui.components.LabCard
import com.example.ui.components.LabSubChip
import com.example.ui.components.MonoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GoldTrim
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceVariant
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HardwareScreen(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("معماری و قطعات", "پورت‌ها و پایه‌ها", "راهنمای پروتئوس")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_safe_hardware_1798490430694)
                } else {
                    null
                }
                AsyncImage(
                    model = R.drawable.img_safe_hardware_1798490430694,
                    contentDescription = stringResource(R.string.cd_hardware_hero),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, LabBgDeep.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    MonoBadge(text = "Intel 8086 + 8255A • 5 MHz", color = CyanAccent)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "طراحی سخت‌افزار و مدار واسط",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "دیاگرام بلوکی، جدول پایه‌ها، دیکودینگ 80H..86H و آموزش Proteus",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Sub-tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    LabSubChip(
                        label = label,
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("hardware_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item { BlockDiagramCard() }
                item {
                    SectionHeader(
                        title = "فهرست قطعات و سازگاری Proteus",
                        subtitle = "${HardwareData.COMPONENTS.size} مجموعه قطعه استاندارد",
                        icon = Icons.Filled.Memory,
                        accent = AmberAccent
                    )
                }
                items(HardwareData.COMPONENTS) { item ->
                    LabCard {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                MonoBadge(text = item.qty, color = GoldTrim)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = item.model,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.5.sp,
                                    color = CyanAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.role,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "وضعیت Proteus: ${item.proteusCompatible}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SafeGreen
                            )
                        }
                    }
                }
                item {
                    LabCard(borderColor = CyanAccent.copy(alpha = 0.35f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionHeader(
                                title = "مدار کلاک و ریست (8284A)",
                                icon = Icons.Filled.SettingsInputComponent,
                                accent = CyanAccent
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = HardwareData.RESET_CLOCK_EXPLANATION,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            1 -> {
                item {
                    LabCard(borderColor = AmberAccent.copy(alpha = 0.4f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionHeader(
                                title = "چرا آدرس‌های زوج 80H..86H؟",
                                icon = Icons.Filled.Info,
                                accent = AmberAccent
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = HardwareData.BUS_INTERFACE_NOTE,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                item {
                    WiringTableCard(
                        title = "جدول آدرس‌دهی پورت‌های 8255A (Control = 88H)",
                        rows = HardwareData.PORT_MAP,
                        accent = CyanAccent
                    )
                }
                item {
                    WiringTableCard(
                        title = "جدول دیکودینگ آدرس (M/IO'=0, A7=1, A6..A3=0, A0=0)",
                        rows = HardwareData.ADDRESS_DECODING,
                        accent = SafeGreen
                    )
                }
                item {
                    WiringTableCard(
                        title = "اتصالات پایه‌های Intel 8086 (Minimum Mode)",
                        rows = HardwareData.PIN_8086,
                        accent = AmberAccent
                    )
                }
                item {
                    WiringTableCard(
                        title = "اتصالات پایه‌های Intel 8255A PPI",
                        rows = HardwareData.PIN_8255,
                        accent = CyanAccent
                    )
                }
                item {
                    WiringTableCard(
                        title = "اتصالات LCD 16×2، LEDها، Buzzer و Solenoid",
                        rows = HardwareData.PIN_LCD_AND_IO,
                        accent = GoldTrim
                    )
                }
                item {
                    WiringTableCard(
                        title = "ماتریس صفحه‌کلید 4×4 (Port C)",
                        rows = HardwareData.KEYPAD_MAPPING,
                        accent = SafeGreen
                    )
                }
            }

            2 -> {
                item {
                    LabCard(
                        containerColor = AmberAccent.copy(alpha = 0.1f),
                        borderColor = AmberAccent.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "توجه حرفه‌ای: فایل باینری .pdsprj شبیه‌ساز Proteus در این اپلیکیشن تولید نشده است. در ادامه راهنمای واقعی و گام‌به‌گام ساخت دستی شماتیک و بارگذاری فایل اسمبلی کامپایل‌شده ارائه شده است.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
                items(HardwareData.PROTEUS_STEPS) { step ->
                    LabCard {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyanAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = step.number.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CyanAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = step.details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (step.tip.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "نکته: ${step.tip}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberAccent
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    WiringTableCard(
                        title = "تفاوت شبیه‌ساز Proteus با سخت‌افزار واقعی",
                        rows = HardwareData.SIM_VS_REAL,
                        accent = AmberAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun BlockDiagramCard() {
    LabCard {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionHeader(
                title = "دیاگرام بلوکی سیستم (Block Diagram)",
                subtitle = "جریان داده و کنترل بین Intel 8086 و تجهیزات جانبی",
                icon = Icons.Filled.DeveloperBoard,
                accent = CyanAccent
            )
            Spacer(modifier = Modifier.height(14.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiagramNode("8284A", "CLK 5MHz\nRESET", AmberAccent, Modifier.weight(0.9f))
                    DiagramNode("Intel 8086 CPU", "Min Mode (MN/MX'=1)\nAD0..AD15, M/IO', RD', WR'", CyanAccent, Modifier.weight(1.7f))
                }
                ArrowDown("ALE / DEN' / DT/R'")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagramNode("74LS373 (×2)", "Address Latch\nA0..A15", GoldTrim, Modifier.weight(1f))
                    DiagramNode("74LS245 (×2)", "Data Buffer\nD0..D15", GoldTrim, Modifier.weight(1f))
                    DiagramNode("74LS138", "CS' Decoder\n80H..86H", SafeGreen, Modifier.weight(1f))
                }
                ArrowDown("D0..D7, A1→A0, A2→A1, CS', RD', WR'")
                DiagramNode(
                    title = "Intel 8255A PPI (Control Word: 88H)",
                    subtitle = "Port A (80H): OUT  |  Port B (82H): OUT  |  Port C (84H): Split I/O",
                    color = CyanAccent,
                    modifier = Modifier.fillMaxWidth()
                )
                ArrowDown("PA0..PA7   |   PB0..PB7   |   PC0..PC7")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagramNode("LCD 16×2", "LM016L\nD0..D7 + RS,RW,E", SafeGreen, Modifier.weight(1f))
                    DiagramNode("Actuators", "Red/Green LED\nBuzzer + Solenoid", AmberAccent, Modifier.weight(1f))
                    DiagramNode("Keypad 4×4", "PC0..3 Rows OUT\nPC4..7 Cols IN", CyanAccent, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DiagramNode(
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = color,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 8.5.sp,
                color = TextPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
private fun ArrowDown(label: String) {
    Column(
        modifier = Modifier.padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowDownward,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 8.5.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun WiringTableCard(
    title: String,
    rows: List<WiringRow>,
    accent: Color
) {
    LabCard {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Cable,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            rows.forEachIndexed { idx, row ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = LabOutline.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = row.col1,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = accent
                            )
                        }
                        if (row.col3.isNotBlank()) {
                            MonoBadge(text = row.col3, color = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = row.col2,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    if (row.col4.isNotBlank()) {
                        Text(
                            text = row.col4,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
