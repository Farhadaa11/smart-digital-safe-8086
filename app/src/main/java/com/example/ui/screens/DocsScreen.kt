package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssemblySource
import com.example.data.ReportAndSlidesData
import com.example.data.TestStatus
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
import com.example.ui.theme.LabSurfaceHigh
import com.example.ui.theme.LabSurfaceVariant
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FileExportHelper

@Composable
fun DocsScreen(
    testStatuses: Map<Int, TestStatus>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("گزارش‌کار", "۱۵ اسلاید", "۳۲ سؤال دفاع", "خروجی‌ها")

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    val categories = remember {
        listOf("همه") + ReportAndSlidesData.DEFENSE_QA.map { it.category }.distinct()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Official Academic Cover Banner (exact user details, no fabricated university/ID!)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LabSurface,
                border = BorderStroke(1.dp, GoldTrim.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(LabSurfaceHigh, LabSurface, Color(0xFF17202A))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = GoldTrim,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "آزمایشگاه ریزپردازنده • ۱۴۰۵–۱۴۰۶",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldTrim
                            )
                        }
                        MonoBadge(text = "Intel 8086", color = CyanAccent)
                    }
                    Text(
                        text = "طراحی و پیاده‌سازی گاوصندوق هوشمند دیجیتال",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "دانشجو: فرهاد علیزهی  |  استاد: جناب آقای دکتر مجید قاسمی",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Proteus • EMU8086 • Assembly 8086",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CyanAccent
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
                        modifier = Modifier.testTag("docs_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    SectionHeader(
                        title = "گزارش‌کار کامل دانشگاهی",
                        subtitle = "جلد رسمی، چکیده و ۱۲ فصل ساختاریافته",
                        icon = Icons.Filled.Description,
                        accent = GoldTrim
                    )
                }
                items(ReportAndSlidesData.REPORT_SECTIONS) { sec ->
                    var expanded by remember { mutableStateOf(sec.badge == "صفحه اول" || sec.badge == "صفحه دوم") }
                    LabCard(
                        modifier = Modifier.clickable { expanded = !expanded },
                        borderColor = if (expanded) GoldTrim.copy(alpha = 0.45f) else LabOutline
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    MonoBadge(text = sec.badge, color = GoldTrim)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = sec.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = sec.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    PresentationDeckCard()
                }
            }

            2 -> {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("جست‌وجو در ۳۲ سؤال و پاسخ دفاع...", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanAccent) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qa_search_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = LabOutline,
                            focusedContainerColor = LabSurface,
                            unfocusedContainerColor = LabSurface
                        )
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            LabSubChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
                val filtered = ReportAndSlidesData.DEFENSE_QA.filter { qa ->
                    (selectedCategory == "همه" || qa.category == selectedCategory) &&
                        (searchQuery.isBlank() ||
                            qa.question.contains(searchQuery, ignoreCase = true) ||
                            qa.answer.contains(searchQuery, ignoreCase = true))
                }
                items(filtered, key = { it.id }) { qa ->
                    var expanded by remember { mutableStateOf(false) }
                    LabCard(
                        modifier = Modifier.clickable { expanded = !expanded },
                        borderColor = if (expanded) CyanAccent.copy(alpha = 0.5f) else LabOutline
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MonoBadge(text = "Q${qa.id}", color = CyanAccent)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    MonoBadge(text = qa.category, color = AmberAccent)
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = qa.question,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            AnimatedVisibility(visible = expanded) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = LabSurfaceVariant
                                ) {
                                    Text(
                                        text = qa.answer,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        lineHeight = 22.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        LabCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.QuestionAnswer, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("سؤالی مطابق جست‌وجو پیدا نشد.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    LabCard(
                        containerColor = AmberAccent.copy(alpha = 0.08f),
                        borderColor = AmberAccent.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "فایل‌های زیر واقعی هستند و مستقیماً از داخل گوشی ساخته و اشتراک‌گذاری می‌شوند. برای فایل‌های دودویی (.docx/.pdf/.pptx/.pdsprj)، خروجی‌های متنی استاندارد (ASM / CSV سازگار با Excel / گزارش / اسلایدها) آماده انتقال به کامپیوتر هستند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
                item {
                    ExportItemCard(
                        title = "Smart_Digital_Safe_Source.asm",
                        desc = "کد کامل و یکپارچه Assembly 8086 آماده اجرا در EMU8086 / MASM",
                        icon = Icons.Filled.Code,
                        accent = CyanAccent,
                        onExport = {
                            FileExportHelper.shareTextFile(context, AssemblySource.FILE_NAME, AssemblySource.FULL_CODE)
                        }
                    )
                }
                item {
                    ExportItemCard(
                        title = "Smart_Digital_Safe_Report.txt",
                        desc = "متن کامل گزارش‌کار ۱۲ فصلی + چکیده + جلد + پیوست کد اسمبلی",
                        icon = Icons.Filled.Description,
                        accent = GoldTrim,
                        onExport = {
                            FileExportHelper.shareTextFile(context, "Smart_Digital_Safe_Report.txt", FileExportHelper.buildReportText())
                        }
                    )
                }
                item {
                    ExportItemCard(
                        title = "Smart_Digital_Safe_Test_Cases.csv",
                        desc = "جدول ۲۲ سناریوی تست همراه با نتایج واقعی ثبت‌شده (UTF-8 BOM برای Excel)",
                        icon = Icons.Filled.TableChart,
                        accent = SafeGreen,
                        onExport = {
                            FileExportHelper.shareTextFile(
                                context,
                                "Smart_Digital_Safe_Test_Cases.csv",
                                FileExportHelper.buildTestCasesCsv(testStatuses),
                                "text/csv"
                            )
                        }
                    )
                }
                item {
                    ExportItemCard(
                        title = "Smart_Digital_Safe_Presentation_Outline.txt",
                        desc = "متن ساختاریافته هر ۱۵ اسلاید ارائه دفاع دانشگاهی",
                        icon = Icons.Filled.Slideshow,
                        accent = AmberAccent,
                        onExport = {
                            FileExportHelper.shareTextFile(
                                context,
                                "Smart_Digital_Safe_Presentation_Outline.txt",
                                FileExportHelper.buildPresentationOutline()
                            )
                        }
                    )
                }
                item {
                    ExportItemCard(
                        title = "README.txt",
                        desc = "راهنمای سریع پورت‌ها، رمز پیش‌فرض (1234)، کد بازیابی ادمین (9999) و مشخصات",
                        icon = Icons.Filled.Info,
                        accent = CyanAccent,
                        onExport = {
                            FileExportHelper.shareTextFile(context, "README.txt", ReportAndSlidesData.README_TEXT)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PresentationDeckCard() {
    val slides = ReportAndSlidesData.SLIDES
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                title = "پاورپوینت ارائه دفاع (۱۵ اسلاید)",
                subtitle = "برای جابه‌جایی به چپ یا راست بکشید",
                icon = Icons.Filled.Slideshow,
                accent = CyanAccent,
                modifier = Modifier.weight(1f)
            )
            MonoBadge(text = "${pagerState.currentPage + 1}/${slides.size}", color = AmberAccent)
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 4.dp),
            pageSpacing = 12.dp
        ) { page ->
            val slide = slides[page]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
                shape = RoundedCornerShape(22.dp),
                color = LabSurface,
                border = BorderStroke(1.5.dp, CyanAccent.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF14202C), LabSurface, Color(0xFF0E141B))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonoBadge(text = "SLIDE ${slide.number.toString().padStart(2, '0')}", color = CyanAccent)
                            Text(
                                text = slide.visualTag,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = GoldTrim
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            slide.bullets.forEach { bullet ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AmberAccent)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "فرهاد علیزهی • دکتر مجید قاسمی",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = "SMART DIGITAL SAFE",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Slide Indicator Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val isCurrent = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (isCurrent) 18.dp else 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isCurrent) CyanAccent else LabOutline)
                )
            }
        }

        Text(
            text = "از تب «خروجی‌ها» می‌توانید متن کامل این ۱۵ اسلاید را برای ساخت فایل PowerPoint ارسال کنید.",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ExportItemCard(
    title: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    onExport: () -> Unit
) {
    LabCard(borderColor = accent.copy(alpha = 0.35f)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = LabBgDeep)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ساخت و اشتراک‌گذاری فایل", fontWeight = FontWeight.Bold)
            }
        }
    }
}
