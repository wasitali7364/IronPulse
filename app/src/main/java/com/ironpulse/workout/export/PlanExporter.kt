package com.ironpulse.workout.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ironpulse.workout.model.WorkoutPlan
import java.io.File
import java.io.FileOutputStream

object PlanExporter {

    fun toMarkdown(plan: WorkoutPlan): String = buildString {
        appendLine("# ${plan.title}")
        appendLine()
        appendLine("**Goal:** ${plan.goalLabel} | **Split:** ${plan.splitName} | **Days:** ${plan.daysPerWeek}")
        appendLine()
        appendLine("## 1. Personal Profile Analysis")
        appendLine(plan.profileAnalysis)
        appendLine()
        appendLine("## 2. Gym Routine Overview")
        appendLine(plan.splitRationale)
        appendLine()
        plan.weeklyScheduleOutline.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## 3. Detailed Workout Plan")
        plan.trainingDays.forEach { day ->
            appendLine()
            appendLine("### ${day.title}")
            if (day.focus.isNotBlank()) appendLine("*Focus: ${day.focus}*")
            appendLine()
            appendLine("**Warm-up:**")
            day.warmup.forEach { appendLine("- $it") }
            appendLine()
            day.exercises.forEachIndexed { i, ex ->
                appendLine("#### ${i + 1}. ${ex.name}")
                appendLine("- **Sets:** ${ex.sets} | **Reps:** ${ex.reps} | **Rest:** ${ex.rest}")
                appendLine("- **Muscles Targeted:** ${ex.musclesTargeted}")
                if (ex.benefit.isNotBlank()) appendLine("- **Benefit:** ${ex.benefit}")
                appendLine("- **Form Cues:** ${ex.formCues}")
                appendLine("- **Common Mistakes:** ${ex.commonMistakes}")
                appendLine()
            }
            appendLine("**Cool-down:**")
            day.cooldown.forEach { appendLine("- $it") }
            appendLine()
        }
        appendLine("## 4. Progression Guidance")
        plan.progressionGuidance.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## 5. Cardio Recommendations")
        appendLine(plan.cardioRecommendations)
        appendLine()
        appendLine("## 6. Lifestyle & Nutrition Notes")
        plan.lifestyleAndNutritionNotes.forEach { appendLine("- $it") }
        appendLine()
        appendLine("## 7. Important Disclaimers")
        plan.disclaimers.forEach { appendLine("- $it") }
    }

    fun shareMarkdown(context: Context, plan: WorkoutPlan) {
        val md = toMarkdown(plan)
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = plan.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "workout_plan" }
        val mdFile = File(exportsDir, "$safeName.md")
        mdFile.writeText(md, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", mdFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_SUBJECT, plan.title)
            putExtra(Intent.EXTRA_TEXT, md)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Markdown Workout Plan"))
    }

    fun sharePdf(context: Context, plan: WorkoutPlan) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = plan.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "workout_plan" }
        val pdfFile = File(exportsDir, "$safeName.pdf")

        val pageWidth = 595 // A4 pt
        val pageHeight = 842
        val margin = 42f
        val maxLineWidth = pageWidth - margin * 2

        val pdf = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas
        var y = 50f

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0D0F12")
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#1E222B")
            textSize = 13f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#333842")
            textSize = 10.5f
            isAntiAlias = true
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - 40f) {
                pdf.finishPage(page)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                page = pdf.startPage(pageInfo)
                canvas = page.canvas
                y = 48f
            }
        }

        fun drawWrapped(text: String, paint: Paint, lineHeight: Float = 15f, indent: Float = 0f) {
            val words = text.split(Regex("\\s+"))
            var line = ""
            val limit = maxLineWidth - indent
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > limit && line.isNotEmpty()) {
                    ensureSpace(lineHeight)
                    canvas.drawText(line, margin + indent, y, paint)
                    y += lineHeight
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(lineHeight)
                canvas.drawText(line, margin + indent, y, paint)
                y += lineHeight
            }
        }

        // Header
        drawWrapped(plan.title, titlePaint, 24f)
        drawWrapped("Goal: ${plan.goalLabel}  |  Split: ${plan.splitName}  |  Days: ${plan.daysPerWeek}", bodyPaint, 18f)
        y += 8f

        drawWrapped("1. Personal Profile Analysis", headingPaint, 20f)
        drawWrapped(plan.profileAnalysis, bodyPaint)
        y += 8f

        drawWrapped("2. Gym Routine Overview", headingPaint, 20f)
        drawWrapped(plan.splitRationale, bodyPaint)
        plan.weeklyScheduleOutline.forEach { drawWrapped("• $it", bodyPaint, indent = 10f) }
        y += 10f

        drawWrapped("3. Detailed Workout Plan", headingPaint, 20f)
        plan.trainingDays.forEach { day ->
            y += 6f
            drawWrapped(day.title, headingPaint, 18f)
            if (day.focus.isNotBlank()) drawWrapped("Focus: ${day.focus}", bodyPaint, 14f)
            drawWrapped("Warm-up:", bodyPaint, 14f)
            day.warmup.forEach { drawWrapped("• $it", bodyPaint, 14f, 10f) }
            day.exercises.forEachIndexed { idx, ex ->
                y += 4f
                drawWrapped("${idx + 1}. ${ex.name}  (${ex.sets} sets × ${ex.reps} reps, Rest: ${ex.rest})", headingPaint.apply { textSize = 11f }, 15f)
                headingPaint.textSize = 13f
                drawWrapped("Muscles: ${ex.musclesTargeted}", bodyPaint, 14f, 10f)
                drawWrapped("Form: ${ex.formCues}", bodyPaint, 14f, 10f)
                drawWrapped("Avoid: ${ex.commonMistakes}", bodyPaint, 14f, 10f)
            }
            drawWrapped("Cool-down:", bodyPaint, 14f)
            day.cooldown.forEach { drawWrapped("• $it", bodyPaint, 14f, 10f) }
            y += 6f
        }

        drawWrapped("4. Progression Guidance", headingPaint, 20f)
        plan.progressionGuidance.forEach { drawWrapped("• $it", bodyPaint, 14f, 10f) }
        y += 6f

        drawWrapped("5. Cardio Recommendations", headingPaint, 20f)
        drawWrapped(plan.cardioRecommendations, bodyPaint)
        y += 6f

        drawWrapped("6. Lifestyle & Nutrition Notes", headingPaint, 20f)
        plan.lifestyleAndNutritionNotes.forEach { drawWrapped("• $it", bodyPaint, 14f, 10f) }
        y += 6f

        drawWrapped("7. Important Disclaimers", headingPaint, 20f)
        plan.disclaimers.forEach { drawWrapped("• $it", bodyPaint, 14f, 10f) }

        pdf.finishPage(page)
        FileOutputStream(pdfFile).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, plan.title)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export PDF Workout Plan"))
    }
}
