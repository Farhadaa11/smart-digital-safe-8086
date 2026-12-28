package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.AssemblySource
import com.example.data.ProjectContentData
import com.example.data.ReportAndSlidesData
import com.example.data.TestStatus
import java.io.File

object FileExportHelper {

    fun shareTextFile(
        context: Context,
        fileName: String,
        content: String,
        mimeType: String = "text/plain"
    ) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(content, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری $fileName"))
    }

    fun buildReportText(): String = buildString {
        appendLine("گزارش‌کار کامل پروژه آزمایشگاه ریزپردازنده - Intel 8086")
        appendLine("=".repeat(60))
        ReportAndSlidesData.REPORT_SECTIONS.forEach { sec ->
            appendLine()
            appendLine("[${sec.badge}] ${sec.title}")
            appendLine("-".repeat(40))
            appendLine(sec.body)
        }
        appendLine()
        appendLine("=".repeat(60))
        appendLine("پیوست: کد کامل اسمبلی")
        appendLine(AssemblySource.FULL_CODE)
    }

    fun buildTestCasesCsv(testStatuses: Map<Int, TestStatus>): String = buildString {
        // UTF-8 BOM for clean Persian rendering in Microsoft Excel
        append('\uFEFF')
        appendLine("شماره,عنوان,هدف,ورودی,مراحل اجرا,خروجی مورد انتظار,معیار موفقیت,نتیجه واقعی")
        ProjectContentData.TEST_CASES.forEach { tc ->
            val statusFa = when (testStatuses[tc.id] ?: TestStatus.NOT_RUN) {
                TestStatus.NOT_RUN -> "اجرا نشده"
                TestStatus.PASSED -> "موفق"
                TestStatus.FAILED -> "ناموفق"
            }
            fun esc(s: String) = "\"${s.replace("\"", "\"\"")}\""
            appendLine(
                listOf(
                    tc.id.toString(),
                    esc(tc.title),
                    esc(tc.objective),
                    esc(tc.input),
                    esc(tc.steps),
                    esc(tc.expected),
                    esc(tc.criterion),
                    esc(statusFa)
                ).joinToString(",")
            )
        }
    }

    fun buildPresentationOutline(): String = buildString {
        appendLine("محتوای پاورپوینت دفاع - SMART DIGITAL SAFE (Intel 8086)")
        appendLine("دانشجو: فرهاد علیزهی | استاد: جناب آقای دکتر مجید قاسمی")
        appendLine("=".repeat(60))
        ReportAndSlidesData.SLIDES.forEach { slide ->
            appendLine()
            appendLine("اسلاید ${slide.number}: ${slide.title}")
            appendLine("زیرعنوان: ${slide.subtitle}")
            slide.bullets.forEach { b -> appendLine("  • $b") }
        }
    }
}
