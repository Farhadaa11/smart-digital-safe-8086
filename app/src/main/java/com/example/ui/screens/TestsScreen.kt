package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ProjectContentData
import com.example.data.TestStatus
import com.example.ui.components.LabCard
import com.example.ui.components.LabeledInfoRow
import com.example.ui.components.MonoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.LabBgDeep
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabSurfaceVariant
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FileExportHelper

@Composable
fun TestsScreen(
    testStatuses: Map<Int, TestStatus>,
    onUpdateStatus: (Int, TestStatus) -> Unit,
    onResetAll: () -> Unit,
    onOpenSimulator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val total = ProjectContentData.TEST_CASES.size
    val passedCount = testStatuses.values.count { it == TestStatus.PASSED }
    val failedCount = testStatuses.values.count { it == TestStatus.FAILED }
    val notRunCount = (total - passedCount - failedCount).coerceAtLeast(0)
    val progress = if (total > 0) (passedCount + failedCount).toFloat() / total else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LabBgDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "سناریوهای تست و اعتبارسنجی",
                    subtitle = "$total سناریوی آزمون • تفکیک نتیجه واقعی از مورد انتظار",
                    icon = Icons.Filled.FactCheck,
                    accent = SafeGreen,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        FileExportHelper.shareTextFile(
                            context,
                            "Smart_Digital_Safe_Test_Cases.csv",
                            FileExportHelper.buildTestCasesCsv(testStatuses),
                            "text/csv"
                        )
                    },
                    modifier = Modifier.testTag("export_tests_csv")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = "خروجی CSV اکسل",
                        tint = CyanAccent
                    )
                }
                IconButton(
                    onClick = onResetAll,
                    modifier = Modifier.testTag("reset_all_tests")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = "پاک کردن وضعیت تست‌ها",
                        tint = TextMuted
                    )
                }
            }
        }

        // Honest Execution Summary Card
        item {
            LabCard(borderColor = CyanAccent.copy(alpha = 0.35f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("اجرا نشده", "$notRunCount", AmberAccent, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatBadge("موفق", "$passedCount", SafeGreen, Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatBadge("ناموفق", "$failedCount", AlertRed, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (failedCount > 0) AmberAccent else SafeGreen,
                        trackColor = LabSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "هیچ تستی به‌صورت پیش‌فرض موفق اعلام نشده است؛ پس از اجرای هر سناریو در شبیه‌ساز یا Proteus، وضعیت واقعی آن را ثبت کنید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        items(ProjectContentData.TEST_CASES, key = { it.id }) { tc ->
            val currentStatus = testStatuses[tc.id] ?: TestStatus.NOT_RUN
            var expanded by remember { mutableStateOf(false) }

            val statusColor = when (currentStatus) {
                TestStatus.PASSED -> SafeGreen
                TestStatus.FAILED -> AlertRed
                TestStatus.NOT_RUN -> AmberAccent
            }

            LabCard(
                modifier = Modifier.clickable { expanded = !expanded },
                borderColor = statusColor.copy(alpha = if (currentStatus == TestStatus.NOT_RUN) 0.3f else 0.6f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonoBadge(text = "T${tc.id.toString().padStart(2, '0')}", color = statusColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tc.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "هدف: ${tc.objective}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    AnimatedVisibility(visible = expanded) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            LabeledInfoRow("ورودی:", tc.input, valueLtr = false)
                            LabeledInfoRow("مراحل اجرا:", tc.steps)
                            LabeledInfoRow("مورد انتظار:", tc.expected)
                            LabeledInfoRow("معیار موفقیت:", tc.criterion)
                            LabeledInfoRow("راهنما:", tc.quickHint)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onOpenSimulator,
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اجرای دستی در شبیه‌ساز", color = CyanAccent)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    // Separate Actual Result buttons (min 48.dp height for accessibility)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusSelectButton(
                            label = "اجرا نشده",
                            selected = currentStatus == TestStatus.NOT_RUN,
                            color = AmberAccent,
                            icon = Icons.Filled.HourglassEmpty,
                            onClick = { onUpdateStatus(tc.id, TestStatus.NOT_RUN) },
                            modifier = Modifier.weight(1f)
                        )
                        StatusSelectButton(
                            label = "موفق",
                            selected = currentStatus == TestStatus.PASSED,
                            color = SafeGreen,
                            icon = Icons.Filled.CheckCircle,
                            onClick = { onUpdateStatus(tc.id, TestStatus.PASSED) },
                            modifier = Modifier.weight(1f)
                        )
                        StatusSelectButton(
                            label = "ناموفق",
                            selected = currentStatus == TestStatus.FAILED,
                            color = AlertRed,
                            icon = Icons.Filled.Cancel,
                            onClick = { onUpdateStatus(tc.id, TestStatus.FAILED) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun StatusSelectButton(
    label: String,
    selected: Boolean,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) color.copy(alpha = 0.2f) else LabSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) color else LabOutline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) color else TextMuted,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) color else TextSecondary,
                maxLines = 1
            )
        }
    }
}
