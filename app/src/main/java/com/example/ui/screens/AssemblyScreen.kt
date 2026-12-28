package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssemblySource
import com.example.data.ProjectContentData
import com.example.ui.components.LabCard
import com.example.ui.components.LabSubChip
import com.example.ui.components.LabeledInfoRow
import com.example.ui.components.MonoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurface
import com.example.ui.theme.LabSurfaceVariant
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SynComment
import com.example.ui.theme.SynDirective
import com.example.ui.theme.SynInstruction
import com.example.ui.theme.SynLabel
import com.example.ui.theme.SynNumber
import com.example.ui.theme.SynRegister
import com.example.ui.theme.SynString
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FileExportHelper

@Composable
fun AssemblyScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("کد کامل .ASM", "۱۵ زیرروال", "فلوچارت‌ها")

    val codeLines = remember { AssemblySource.FULL_CODE.lines() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "برنامه‌نویسی Assembly 8086",
                subtitle = "${codeLines.size} خط کد واقعی EMU8086 • ۱۵ زیرروال مستند",
                icon = Icons.Filled.Code,
                accent = CyanAccent
            )
        }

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
                        modifier = Modifier.testTag("asm_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("SmartSafe8086", AssemblySource.FULL_CODE))
                                Toast.makeText(context, "کد کامل اسمبلی کپی شد", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_asm_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = LabBgDeep)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("کپی کل کد")
                        }
                        OutlinedButton(
                            onClick = {
                                FileExportHelper.shareTextFile(
                                    context,
                                    AssemblySource.FILE_NAME,
                                    AssemblySource.FULL_CODE
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_asm_button"),
                            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("خروجی .asm", color = AmberAccent)
                        }
                    }
                }

                item {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0A0E12),
                            border = BorderStroke(1.dp, LabOutline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                codeLines.forEachIndexed { idx, rawLine ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text(
                                            text = (idx + 1).toString().padStart(3, ' '),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 10.5.sp,
                                            color = TextMuted.copy(alpha = 0.6f),
                                            modifier = Modifier.width(30.dp)
                                        )
                                        Text(
                                            text = highlightAsmLine(rawLine),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 11.sp,
                                            lineHeight = 17.sp,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                items(ProjectContentData.SUBROUTINES) { sub ->
                    var expanded by remember { mutableStateOf(false) }
                    LabCard(
                        modifier = Modifier.clickable { expanded = !expanded },
                        borderColor = if (expanded) CyanAccent.copy(alpha = 0.5f) else LabOutline
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MonoBadge(text = sub.name, color = CyanAccent)
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = sub.purpose,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            AnimatedVisibility(visible = expanded) {
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    LabeledInfoRow("ورودی:", sub.inputs)
                                    LabeledInfoRow("خروجی:", sub.outputs)
                                    LabeledInfoRow("ثبات‌ها:", sub.registers, valueLtr = true)
                                    LabeledInfoRow("ارتباط با سایر بخش‌ها:", sub.callsAndCallers)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    FlowchartCard(
                        title = "۱. فلوچارت راه‌اندازی سیستم و منوی اصلی",
                        steps = listOf(
                            FlowStep("شروع برنامه (MAIN)", FlowType.TERMINAL),
                            FlowStep("تنظیم DS/ES و فراخوانی INIT_SYSTEM\n(OUT 86H, 88H و LCD_INIT)", FlowType.PROCESS),
                            FlowStep("آیا LOCKOUT_FLAG = 1 است؟", FlowType.DECISION, "بله ← SECURITY_LOCKOUT"),
                            FlowStep("نمایش منوی خوشامدگویی\nA:PIN | B:CHG | D:LOCK", FlowType.PROCESS),
                            FlowStep("اسکن صفحه‌کلید (KEYPAD_SCAN)\nو مسیریابی به زیرروال مربوطه", FlowType.PROCESS),
                            FlowStep("بازگشت به حلقه MAIN_LOOP", FlowType.TERMINAL)
                        )
                    )
                }
                item {
                    FlowchartCard(
                        title = "۲. فلوچارت دریافت رمز، بررسی و قفل امنیتی",
                        steps = listOf(
                            FlowStep("فشردن کلید A", FlowType.TERMINAL),
                            FlowStep("نمایش ENTER PASSWORD و تلاش‌های باقی‌مانده", FlowType.PROCESS),
                            FlowStep("دریافت ۴ رقم با نمایش '*' (C:پاک، #:تأیید)", FlowType.PROCESS),
                            FlowStep("طول ورودی = ۴ رقم؟", FlowType.DECISION, "خیر ← INVALID INPUT"),
                            FlowStep("مقایسه با CURRENT_PASS (REPE CMPSB)", FlowType.DECISION, "بله ← ACCESS GRANTED + OPEN_SAFE"),
                            FlowStep("افزایش FAIL_COUNT و دوبوق خطا + ACCESS DENIED", FlowType.PROCESS),
                            FlowStep("آیا FAIL_COUNT == 3؟", FlowType.DECISION, "خیر ← بازگشت به منو"),
                            FlowStep("فعال‌سازی آژیر + SECURITY ALERT + SYSTEM LOCKED", FlowType.ALERT),
                            FlowStep("انتظار برای '*' و کد ادمین 9999# → RESET_SYSTEM", FlowType.TERMINAL)
                        )
                    )
                }
                item {
                    FlowchartCard(
                        title = "۳. فلوچارت تغییر رمز عبور (CHANGE_PASSWORD)",
                        steps = listOf(
                            FlowStep("فشردن کلید B", FlowType.TERMINAL),
                            FlowStep("دریافت رمز قبلی و بررسی با CURRENT_PASS", FlowType.DECISION, "غلط ← INVALID INPUT (لغو)"),
                            FlowStep("دریافت رمز جدید ۴ رقمی در NEW_PASS_BUF", FlowType.PROCESS),
                            FlowStep("دریافت تأیید رمز جدید در CONF_PASS_BUF", FlowType.PROCESS),
                            FlowStep("آیا رمز جدید و تأیید آن برابرند؟", FlowType.DECISION, "خیر ← INVALID INPUT (رمز قبلی حفظ)"),
                            FlowStep("کپی با REP MOVSB → CURRENT_PASS", FlowType.PROCESS),
                            FlowStep("نمایش PASSWORD CHANGED / SAVED TO RAM", FlowType.TERMINAL)
                        )
                    )
                }
            }
        }
    }
}

private enum class FlowType { TERMINAL, PROCESS, DECISION, ALERT }

private data class FlowStep(
    val text: String,
    val type: FlowType,
    val branchNote: String = ""
)

@Composable
private fun FlowchartCard(title: String, steps: List<FlowStep>) {
    LabCard {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionHeader(
                title = title,
                icon = Icons.Filled.AccountTree,
                accent = AmberAccent
            )
            Spacer(modifier = Modifier.height(12.dp))
            steps.forEachIndexed { idx, step ->
                val color = when (step.type) {
                    FlowType.TERMINAL -> SafeGreen
                    FlowType.PROCESS -> CyanAccent
                    FlowType.DECISION -> AmberAccent
                    FlowType.ALERT -> AlertRed
                }
                val shape = when (step.type) {
                    FlowType.TERMINAL -> RoundedCornerShape(50)
                    FlowType.DECISION -> RoundedCornerShape(10.dp)
                    else -> RoundedCornerShape(12.dp)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = color.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, color.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = step.text,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (step.type == FlowType.TERMINAL || step.type == FlowType.ALERT) FontWeight.Bold else FontWeight.Normal,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        if (step.branchNote.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "↳ ${step.branchNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = color
                            )
                        }
                    }
                }
                if (idx < steps.lastIndex) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDownward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    }
}

private val ASM_INSTRUCTIONS = setOf(
    "MOV", "OUT", "IN", "CALL", "RET", "PUSH", "POP", "CMP", "JE", "JNE",
    "JMP", "JB", "JL", "JAE", "JNZ", "LOOP", "OR", "AND", "NOT", "INC", "DEC",
    "ADD", "SUB", "XOR", "SHL", "ROL", "CLD", "CLC", "STC", "LEA", "LODSB",
    "REPE", "CMPSB", "REP", "MOVSB", "NOP"
)
private val ASM_REGISTERS = setOf(
    "AX", "BX", "CX", "DX", "AL", "AH", "BL", "BH", "CL", "CH", "DL", "DH",
    "SI", "DI", "DS", "ES", "CS", "SS", "SP", "BP"
)
private val ASM_DIRECTIVES = setOf(
    ".MODEL", "SMALL", ".STACK", ".DATA", ".CODE", "EQU", "DB", "DUP", "PROC",
    "ENDP", "FAR", "END", "@DATA"
)

private fun highlightAsmLine(line: String): AnnotatedString = buildAnnotatedString {
    val commentIdx = line.indexOf(';')
    val codePart = if (commentIdx >= 0) line.substring(0, commentIdx) else line
    val commentPart = if (commentIdx >= 0) line.substring(commentIdx) else ""

    var i = 0
    while (i < codePart.length) {
        val ch = codePart[i]
        when {
            ch == '\'' -> {
                val end = codePart.indexOf('\'', i + 1)
                val tokenEnd = if (end >= 0) end + 1 else codePart.length
                pushStyle(SpanStyle(color = SynString))
                append(codePart.substring(i, tokenEnd))
                pop()
                i = tokenEnd
            }
            ch.isLetterOrDigit() || ch == '_' || ch == '.' || ch == '@' -> {
                var end = i + 1
                while (end < codePart.length && (codePart[end].isLetterOrDigit() || codePart[end] == '_' || codePart[end] == '.' || codePart[end] == '@')) {
                    end++
                }
                val word = codePart.substring(i, end)
                val upper = word.uppercase()
                val isLabel = end < codePart.length && codePart[end] == ':'
                val color = when {
                    isLabel -> SynLabel
                    upper in ASM_INSTRUCTIONS -> SynInstruction
                    upper in ASM_REGISTERS -> SynRegister
                    upper in ASM_DIRECTIVES -> SynDirective
                    word[0].isDigit() -> SynNumber
                    else -> TextPrimary
                }
                pushStyle(SpanStyle(color = color, fontWeight = if (upper in ASM_INSTRUCTIONS || isLabel) FontWeight.Bold else FontWeight.Normal))
                append(word)
                pop()
                i = end
            }
            else -> {
                append(ch)
                i++
            }
        }
    }

    if (commentPart.isNotEmpty()) {
        pushStyle(SpanStyle(color = SynComment))
        append(commentPart)
        pop()
    }
}
