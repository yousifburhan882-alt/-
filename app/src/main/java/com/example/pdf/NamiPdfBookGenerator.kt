package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.HandbookMetaData
import com.example.data.HandbookRepository
import com.example.model.BlockStyle
import com.example.model.ContentBlock
import com.example.model.GeneratedPdfInfo
import com.example.model.HandbookChapter
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.model.SubjectGuide
import java.io.File
import java.io.FileOutputStream

object NamiPdfBookGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 40f
    private const val MARGIN_TOP = 54f
    private const val MARGIN_BOTTOM = 48f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN_H * 2).toInt()

    // Exact Nami Logo Brand Palette
    private val COLOR_TEAL = Color.parseColor("#489BA3")
    private val COLOR_TEAL_DEEP = Color.parseColor("#23666D")
    private val COLOR_TEAL_INK = Color.parseColor("#154348")
    private val COLOR_TEAL_BG = Color.parseColor("#E6F3F4")
    private val COLOR_ROSE = Color.parseColor("#E85682")
    private val COLOR_ROSE_DEEP = Color.parseColor("#C2305C")
    private val COLOR_ROSE_BG = Color.parseColor("#FCEBF0")
    private val COLOR_MAUVE = Color.parseColor("#8C6280")
    private val COLOR_MAUVE_BG = Color.parseColor("#F3ECF1")
    private val COLOR_TEXT = Color.parseColor("#162B2E")
    private val COLOR_MUTED = Color.parseColor("#546E71")
    private val COLOR_BORDER = Color.parseColor("#D0DFE1")

    fun pdfCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "pdfs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getCachedPdfInfo(context: Context, scope: PdfExportScope): GeneratedPdfInfo? {
        val file = File(pdfCacheDir(context), "${scope.fileSlug}.pdf")
        if (!file.exists() || file.length() <= 100L) return null
        val pages = runCatching {
            android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                android.graphics.pdf.PdfRenderer(pfd).use { it.pageCount }
            }
        }.getOrDefault(0)
        if (pages <= 0) return null
        return GeneratedPdfInfo(
            scopeKey = scope.key,
            titleKu = scope.titleKu,
            filePath = file.absolutePath,
            pageCount = pages,
            sizeBytes = file.length(),
            createdAtMillis = file.lastModified()
        )
    }

    fun generate(
        context: Context,
        scope: PdfExportScope,
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): GeneratedPdfInfo {
        onProgress(0.05f, "ئامادەکردنی فۆنت و لۆگۆ...")
        val kurdishRegular = ResourcesCompat.getFont(context, R.font.noto_sans_arabic) ?: Typeface.DEFAULT
        val kurdishBold = Typeface.create(kurdishRegular, Typeface.BOLD)
        val latinBold = Typeface.create(
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF,
            Typeface.BOLD
        )
        val logoBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.logo_nami)
        }.getOrNull()

        val doc = PdfDocument()
        val writer = PageWriter(doc, kurdishRegular, kurdishBold, latinBold, logoBitmap, scope.titleKu)

        writer.drawCoverPage(scope.titleKu, scope.subtitleKu)

        when (scope) {
            is PdfExportScope.FullBook -> {
                onProgress(0.15f, "نووسینی پێشەکی و لیژنەی پسپۆڕان...")
                writer.drawCommitteeAndPriorityPage()
                writer.drawTocPage()
                onProgress(0.32f, "نووسینی بەشی یەکەم...")
                drawPartSection(writer, PartId.PART_1)
                onProgress(0.55f, "نووسینی بەشی دووەم...")
                drawPartSection(writer, PartId.PART_2)
                onProgress(0.75f, "نووسینی ڕێبەری ١٩ وانە...")
                drawSubjectsDivider(writer)
                HandbookRepository.allSubjects.forEach { writer.drawSubject(it) }
                onProgress(0.90f, "نووسینی لیستی ئامادەکاری و بەرگی دواوە...")
                writer.drawChecklistPage()
                writer.drawBackCoverPage()
            }
            is PdfExportScope.CommitteeAndPriority -> {
                onProgress(0.45f, "نووسینی دەستەی پسپۆڕان و نەخشەڕێگا...")
                writer.drawCommitteeAndPriorityPage()
                writer.drawChecklistPage()
                writer.drawBackCoverPage()
            }
            is PdfExportScope.SinglePart -> {
                onProgress(0.45f, "نووسینی ${scope.partId.shortTitleKu}...")
                drawPartSection(writer, scope.partId)
                writer.drawBackCoverPage()
            }
            is PdfExportScope.SingleChapter -> {
                onProgress(0.50f, "نووسینی ${scope.chapterTitle}...")
                HandbookRepository.findChapter(scope.chapterId)?.let { writer.drawChapter(it) }
                writer.drawBackCoverPage()
            }
            is PdfExportScope.AllSubjects -> {
                onProgress(0.40f, "نووسینی ١٩ وانە و ١٩٠ ڕێگە...")
                drawSubjectsDivider(writer)
                val all = HandbookRepository.allSubjects
                all.forEachIndexed { idx, subject ->
                    writer.drawSubject(subject)
                    onProgress(0.40f + 0.50f * ((idx + 1).toFloat() / all.size), "وانەی ${subject.titleKu}...")
                }
                writer.drawBackCoverPage()
            }
            is PdfExportScope.SingleSubject -> {
                onProgress(0.50f, "نووسینی ڕێبەری ${scope.subjectTitle}...")
                HandbookRepository.findSubject(scope.subjectId)?.let { writer.drawSubject(it) }
                writer.drawBackCoverPage()
            }
        }

        writer.finishCurrentPage()
        onProgress(0.96f, "پاشەکەوتکردنی فایلی PDF...")

        val outFile = File(pdfCacheDir(context), "${scope.fileSlug}.pdf")
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        val pageCount = doc.pages.size
        doc.close()
        logoBitmap?.recycle()

        onProgress(1f, "تەواو بوو!")
        return GeneratedPdfInfo(
            scopeKey = scope.key,
            titleKu = scope.titleKu,
            filePath = outFile.absolutePath,
            pageCount = pageCount,
            sizeBytes = outFile.length(),
            createdAtMillis = System.currentTimeMillis()
        )
    }

    private fun drawPartSection(writer: PageWriter, partId: PartId) {
        writer.drawPartDivider(partId)
        HandbookRepository.chaptersForPart(partId).forEach { writer.drawChapter(it) }
    }

    private fun drawSubjectsDivider(writer: PageWriter) {
        writer.startNewPage()
        val c = writer.canvas
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROSE_BG }
        c.drawRoundRect(RectF(MARGIN_H, 230f, PAGE_WIDTH - MARGIN_H, 490f), 18f, 18f, bg)
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROSE_DEEP }
        c.drawRect(PAGE_WIDTH - MARGIN_H - 8f, 230f, PAGE_WIDTH - MARGIN_H, 490f, accent)

        writer.drawRtlText(
            "بەشی سێیەم • ١٩ وانە × ١٠ ڕێگە",
            MARGIN_H + 22f,
            265f,
            CONTENT_WIDTH - 44,
            13f,
            COLOR_ROSE_DEEP,
            bold = true
        )
        writer.drawRtlText(
            "ڕێبەری ١٩٠ ڕێگەی فێرکردنی جیاواز بۆ هەموو وانەکان",
            MARGIN_H + 22f,
            302f,
            CONTENT_WIDTH - 44,
            22f,
            COLOR_TEAL_INK,
            bold = true
        )
        writer.drawRtlText(
            "بۆ هەر وانەیەک ١٠ ڕێگەی جیاواز بە ڕوونکردنەوە و نموونەی کرداری ناو پۆل، لەگەڵ ڕێنمایی بەستنەوەی بە چارەسەر بە یاری (Play Therapy).",
            MARGIN_H + 22f,
            385f,
            CONTENT_WIDTH - 44,
            12f,
            COLOR_MUTED
        )
    }

    private class PageWriter(
        private val doc: PdfDocument,
        private val regular: Typeface,
        private val bold: Typeface,
        private val latinBold: Typeface,
        private val logo: Bitmap?,
        private val runningHeaderTitle: String
    ) {
        private var currentPage: PdfDocument.Page? = null
        lateinit var canvas: Canvas
        var pageNumber = 0
        var y = MARGIN_TOP
        private val maxContentY = PAGE_HEIGHT - MARGIN_BOTTOM

        fun startNewPage(withChrome: Boolean = true) {
            finishCurrentPage()
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            currentPage = doc.startPage(info)
            canvas = currentPage!!.canvas
            canvas.drawColor(Color.WHITE)
            y = MARGIN_TOP
            if (withChrome) drawHeaderAndFooter()
        }

        fun finishCurrentPage() {
            currentPage?.let { doc.finishPage(it) }
            currentPage = null
        }

        private fun drawHeaderAndFooter() {
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BORDER
                strokeWidth = 0.7f
            }
            // Top bar
            val topStripe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL }
            canvas.drawRect(0f, 0f, PAGE_WIDTH * 0.65f, 5f, topStripe)
            topStripe.color = COLOR_ROSE
            canvas.drawRect(PAGE_WIDTH * 0.65f, 0f, PAGE_WIDTH.toFloat(), 5f, topStripe)

            drawRtlText(runningHeaderTitle, MARGIN_H, 20f, CONTENT_WIDTH - 120, 8.5f, COLOR_MUTED, bold = true)
            val enPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TEAL_DEEP
                textSize = 8f
                typeface = latinBold
            }
            canvas.drawText("NAMI SCHOOL", MARGIN_H, 29f, enPaint)
            canvas.drawLine(MARGIN_H, 38f, PAGE_WIDTH - MARGIN_H, 38f, linePaint)

            // Footer
            canvas.drawLine(MARGIN_H, PAGE_HEIGHT - 34f, PAGE_WIDTH - MARGIN_H, PAGE_HEIGHT - 34f, linePaint)
            drawRtlText(
                HandbookMetaData.SCHOOL_NAME_KU,
                MARGIN_H + 80f,
                PAGE_HEIGHT - 27f,
                CONTENT_WIDTH - 80,
                8f,
                COLOR_MUTED
            )
            val pgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TEAL_DEEP
                textSize = 8.5f
                typeface = latinBold
            }
            canvas.drawText("Page $pageNumber", MARGIN_H, PAGE_HEIGHT - 17f, pgPaint)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > maxContentY) {
                startNewPage(withChrome = true)
            }
        }

        fun measureRtlHeight(text: String, width: Int, textSizeSp: Float, isBold: Boolean = false, lineMult: Float = 1.38f): Float {
            if (text.isBlank()) return 0f
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.textSize = textSizeSp
                typeface = if (isBold) bold else regular
            }
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.coerceAtLeast(10))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineMult)
                .build()
            return layout.height.toFloat()
        }

        fun drawRtlText(
            text: String,
            left: Float,
            top: Float,
            width: Int,
            textSizeSp: Float,
            color: Int,
            bold: Boolean = false,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
            lineMult: Float = 1.38f
        ): Float {
            if (text.isBlank()) return 0f
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.textSize = textSizeSp
                this.color = color
                typeface = if (bold) this@PageWriter.bold else regular
            }
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.coerceAtLeast(10))
                .setAlignment(align)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineMult)
                .build()
            canvas.save()
            canvas.translate(left, top)
            layout.draw(canvas)
            canvas.restore()
            return layout.height.toFloat()
        }

        fun drawCoverPage(title: String, subtitle: String) {
            startNewPage(withChrome = false)
            // Diagonal/modern color header bands
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_INK }
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 14f, p)
            p.color = COLOR_TEAL
            canvas.drawRect(0f, 14f, PAGE_WIDTH * 0.68f, 24f, p)
            p.color = COLOR_ROSE
            canvas.drawRect(PAGE_WIDTH * 0.68f, 14f, PAGE_WIDTH.toFloat(), 24f, p)

            // Soft tint card
            p.color = COLOR_TEAL_BG
            canvas.drawRoundRect(RectF(MARGIN_H, 68f, PAGE_WIDTH - MARGIN_H, PAGE_HEIGHT - 88f), 22f, 22f, p)

            // White logo badge
            val badgeSize = 112f
            val badgeLeft = (PAGE_WIDTH - badgeSize) / 2f
            p.color = Color.WHITE
            canvas.drawRoundRect(RectF(badgeLeft, 128f, badgeLeft + badgeSize, 128f + badgeSize), 20f, 20f, p)
            logo?.let {
                val dst = RectF(badgeLeft + 10f, 138f, badgeLeft + badgeSize - 10f, 128f + badgeSize - 10f)
                canvas.drawBitmap(it, Rect(0, 0, it.width, it.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            // School name EN
            val enPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TEAL_DEEP
                textSize = 13f
                typeface = latinBold
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(HandbookMetaData.SCHOOL_NAME_EN, PAGE_WIDTH / 2f, 276f, enPaint)

            drawRtlText(
                HandbookMetaData.SCHOOL_NAME_KU,
                MARGIN_H + 28f,
                292f,
                CONTENT_WIDTH - 56,
                16f,
                COLOR_ROSE_DEEP,
                bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )

            // Divider
            p.color = COLOR_ROSE
            canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 46f, 342f, PAGE_WIDTH / 2f + 46f, 347f), 3f, 3f, p)

            drawRtlText(
                title,
                MARGIN_H + 28f,
                372f,
                CONTENT_WIDTH - 56,
                24f,
                COLOR_TEAL_INK,
                bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )

            drawRtlText(
                subtitle,
                MARGIN_H + 34f,
                474f,
                CONTENT_WIDTH - 68,
                12f,
                COLOR_MUTED,
                align = Layout.Alignment.ALIGN_CENTER
            )

            // Edition pill
            p.color = COLOR_TEAL_DEEP
            canvas.drawRoundRect(RectF(95f, 578f, PAGE_WIDTH - 95f, 616f), 19f, 19f, p)
            drawRtlText(
                HandbookMetaData.EDITION_LINE_KU,
                105f,
                589f,
                PAGE_WIDTH - 210,
                10.5f,
                Color.WHITE,
                bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )

            drawRtlText(
                "لیژنەی فرەپسپۆڕی پەروەردە، کارگێڕی، دەروونی و مێشک و دەمار",
                MARGIN_H + 24f,
                648f,
                CONTENT_WIDTH - 48,
                10.5f,
                COLOR_TEAL_INK,
                align = Layout.Alignment.ALIGN_CENTER
            )

            // Bottom strip
            p.color = COLOR_TEAL_DEEP
            canvas.drawRect(0f, PAGE_HEIGHT - 16f, PAGE_WIDTH * 0.65f, PAGE_HEIGHT.toFloat(), p)
            p.color = COLOR_ROSE_DEEP
            canvas.drawRect(PAGE_WIDTH * 0.65f, PAGE_HEIGHT - 16f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), p)
        }

        fun drawCommitteeAndPriorityPage() {
            startNewPage()
            val h = drawRtlText("پێشەکی و وەڵامی لیژنەی پسپۆڕان", MARGIN_H, y, CONTENT_WIDTH, 16f, COLOR_TEAL_INK, bold = true)
            y += h + 8f

            val fwH = measureRtlHeight(HandbookMetaData.FOREWORD_KU, CONTENT_WIDTH - 24, 10f)
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_BG }
            canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + fwH + 20f), 10f, 10f, boxPaint)
            drawRtlText(HandbookMetaData.FOREWORD_KU, MARGIN_H + 12f, y + 10f, CONTENT_WIDTH - 24, 10f, COLOR_TEXT)
            y += fwH + 34f

            val qH = drawRtlText("دەستەی پسپۆڕانی ئامادەکار (٩ پسپۆڕی)", MARGIN_H, y, CONTENT_WIDTH, 13f, COLOR_ROSE_DEEP, bold = true)
            y += qH + 6f
            HandbookRepository.committeeMembers.forEach { member ->
                val text = "• ${member.roleTitle}: ${member.expertiseSummary}"
                val mh = measureRtlHeight(text, CONTENT_WIDTH - 12, 9.5f)
                ensureSpace(mh + 8f)
                drawRtlText(text, MARGIN_H + 6f, y, CONTENT_WIDTH - 12, 9.5f, COLOR_TEXT)
                y += mh + 5f
            }

            y += 12f
            ensureSpace(80f)
            val priTitleH = drawRtlText("نەخشەڕێگای پێشینەکان بۆ وەرزی دووەم (٩ هەنگاو)", MARGIN_H, y, CONTENT_WIDTH, 13f, COLOR_TEAL_DEEP, bold = true)
            y += priTitleH + 6f

            HandbookRepository.prioritySteps.forEach { step ->
                val line = "${step.order}. ${step.title} [${step.tier.labelKu}] — ${step.actionSummary}"
                val sh = measureRtlHeight(line, CONTENT_WIDTH - 22, 9.3f)
                ensureSpace(sh + 16f)
                val bgCol = when (step.tier.badgeOrder) {
                    1 -> COLOR_ROSE_BG
                    2 -> COLOR_TEAL_BG
                    else -> COLOR_MAUVE_BG
                }
                val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgCol }
                canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + sh + 10f), 8f, 8f, bp)
                drawRtlText(line, MARGIN_H + 10f, y + 5f, CONTENT_WIDTH - 20, 9.3f, COLOR_TEXT, bold = step.tier.badgeOrder == 1)
                y += sh + 15f
            }
        }

        fun drawTocPage() {
            startNewPage()
            val th = drawRtlText("پێڕستی ناوەڕۆکی کتێب", MARGIN_H, y, CONTENT_WIDTH, 17f, COLOR_TEAL_INK, bold = true)
            y += th + 12f

            listOf(PartId.PART_1, PartId.PART_2).forEach { part ->
                ensureSpace(34f)
                val ph = drawRtlText(part.titleKu, MARGIN_H, y, CONTENT_WIDTH, 12f, COLOR_TEAL_DEEP, bold = true)
                y += ph + 6f
                HandbookRepository.chaptersForPart(part).forEach { ch ->
                    val label = "فەسڵی ${ch.number}: ${ch.title} (${ch.topics.size} بابەت)"
                    val chH = measureRtlHeight(label, CONTENT_WIDTH - 16, 10f)
                    ensureSpace(chH + 6f)
                    drawRtlText(label, MARGIN_H + 8f, y, CONTENT_WIDTH - 16, 10f, COLOR_TEXT)
                    y += chH + 4f
                }
                y += 10f
            }

            ensureSpace(60f)
            val sH = drawRtlText("بەشی سێیەم: ڕێبەری ١٩ وانە و ١٩٠ ڕێگەی فێرکردن", MARGIN_H, y, CONTENT_WIDTH, 12f, COLOR_ROSE_DEEP, bold = true)
            y += sH + 6f
            HandbookRepository.allSubjects.chunked(2).forEach { pair ->
                val rowText = pair.joinToString("   |   ") { "${it.number}. ${it.titleKu}" }
                val rh = measureRtlHeight(rowText, CONTENT_WIDTH - 12, 9.5f)
                ensureSpace(rh + 5f)
                drawRtlText(rowText, MARGIN_H + 6f, y, CONTENT_WIDTH - 12, 9.5f, COLOR_TEXT)
                y += rh + 4f
            }
        }

        fun drawPartDivider(partId: PartId) {
            startNewPage()
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (partId == PartId.PART_1) COLOR_TEAL_BG else COLOR_MAUVE_BG
            }
            canvas.drawRoundRect(RectF(MARGIN_H, 230f, PAGE_WIDTH - MARGIN_H, 480f), 18f, 18f, bg)
            val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (partId == PartId.PART_1) COLOR_TEAL_DEEP else COLOR_MAUVE
            }
            canvas.drawRect(PAGE_WIDTH - MARGIN_H - 8f, 230f, PAGE_WIDTH - MARGIN_H, 480f, accent)

            drawRtlText(partId.shortTitleKu, MARGIN_H + 22f, 270f, CONTENT_WIDTH - 44, 13f, accent.color, bold = true)
            drawRtlText(partId.titleKu, MARGIN_H + 22f, 304f, CONTENT_WIDTH - 44, 21f, COLOR_TEAL_INK, bold = true)
            drawRtlText(partId.subtitleKu, MARGIN_H + 22f, 385f, CONTENT_WIDTH - 44, 12f, COLOR_MUTED)
        }

        fun drawChapter(chapter: HandbookChapter) {
            startNewPage()
            val accentColor = chapter.accentHex.toInt()
            val banner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
            val subH = measureRtlHeight(chapter.subtitle, CONTENT_WIDTH - 28, 9.5f)
            val titleH = measureRtlHeight("فەسڵی ${chapter.number}: ${chapter.title}", CONTENT_WIDTH - 28, 16f, true)
            val totalBannerH = titleH + subH + 28f
            canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + totalBannerH), 12f, 12f, banner)
            drawRtlText("فەسڵی ${chapter.number}: ${chapter.title}", MARGIN_H + 14f, y + 10f, CONTENT_WIDTH - 28, 16f, Color.WHITE, bold = true)
            drawRtlText(chapter.subtitle, MARGIN_H + 14f, y + 14f + titleH, CONTENT_WIDTH - 28, 9.5f, Color.parseColor("#E8F5F6"))
            y += totalBannerH + 16f

            chapter.topics.forEach { topic ->
                val tTitle = "${topic.code}  ${topic.title}"
                val tTitleH = measureRtlHeight(tTitle, CONTENT_WIDTH, 12.5f, true)
                val tSumH = measureRtlHeight(topic.summary, CONTENT_WIDTH, 9.5f)
                ensureSpace(tTitleH + tSumH + 34f)

                drawRtlText(tTitle, MARGIN_H, y, CONTENT_WIDTH, 12.5f, COLOR_TEAL_INK, bold = true)
                y += tTitleH + 2f
                drawRtlText(topic.summary, MARGIN_H, y, CONTENT_WIDTH, 9.5f, COLOR_MUTED)
                y += tSumH + 8f

                topic.blocks.forEach { drawBlock(it) }
                y += 10f
            }
        }

        private fun drawBlock(block: ContentBlock) {
            when (block.style) {
                BlockStyle.TEXT -> {
                    block.title?.let {
                        val h = measureRtlHeight(it, CONTENT_WIDTH, 10.5f, true)
                        ensureSpace(h + 24f)
                        drawRtlText(it, MARGIN_H, y, CONTENT_WIDTH, 10.5f, COLOR_TEAL_DEEP, bold = true)
                        y += h + 3f
                    }
                    val bh = measureRtlHeight(block.body, CONTENT_WIDTH, 9.8f)
                    ensureSpace(bh + 6f)
                    drawRtlText(block.body, MARGIN_H, y, CONTENT_WIDTH, 9.8f, COLOR_TEXT)
                    y += bh + 8f
                }
                BlockStyle.BULLETS, BlockStyle.NUMBERED -> {
                    block.title?.let {
                        val h = measureRtlHeight(it, CONTENT_WIDTH, 10.5f, true)
                        ensureSpace(h + 22f)
                        drawRtlText(it, MARGIN_H, y, CONTENT_WIDTH, 10.5f, COLOR_TEAL_DEEP, bold = true)
                        y += h + 4f
                    }
                    block.items.forEachIndexed { idx, item ->
                        val prefix = if (block.style == BlockStyle.BULLETS) "• " else ""
                        val txt = "$prefix$item"
                        val ih = measureRtlHeight(txt, CONTENT_WIDTH - 10, 9.6f)
                        ensureSpace(ih + 5f)
                        drawRtlText(txt, MARGIN_H + 6f, y, CONTENT_WIDTH - 10, 9.6f, COLOR_TEXT)
                        y += ih + 3.5f
                    }
                    y += 5f
                }
                BlockStyle.CALLOUT_INFO, BlockStyle.CALLOUT_WARNING, BlockStyle.CALLOUT_ACTION -> {
                    val bg = when (block.style) {
                        BlockStyle.CALLOUT_WARNING -> COLOR_ROSE_BG
                        BlockStyle.CALLOUT_ACTION -> COLOR_MAUVE_BG
                        else -> COLOR_TEAL_BG
                    }
                    val accent = when (block.style) {
                        BlockStyle.CALLOUT_WARNING -> COLOR_ROSE_DEEP
                        BlockStyle.CALLOUT_ACTION -> COLOR_MAUVE
                        else -> COLOR_TEAL_DEEP
                    }
                    val titleH = block.title?.let { measureRtlHeight(it, CONTENT_WIDTH - 24, 10.2f, true) + 4f } ?: 0f
                    val bodyText = if (block.body.isNotBlank()) block.body else block.items.joinToString("\n") { "• $it" }
                    val bodyH = measureRtlHeight(bodyText, CONTENT_WIDTH - 24, 9.5f)
                    val total = titleH + bodyH + 18f
                    ensureSpace(total + 6f)
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
                    canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + total), 8f, 8f, p)
                    p.color = accent
                    canvas.drawRect(PAGE_WIDTH - MARGIN_H - 4f, y, PAGE_WIDTH - MARGIN_H, y + total, p)
                    var innerY = y + 8f
                    block.title?.let {
                        val h = drawRtlText(it, MARGIN_H + 10f, innerY, CONTENT_WIDTH - 24, 10.2f, accent, bold = true)
                        innerY += h + 3f
                    }
                    drawRtlText(bodyText, MARGIN_H + 10f, innerY, CONTENT_WIDTH - 24, 9.5f, COLOR_TEXT)
                    y += total + 9f
                }
                BlockStyle.TABLE -> {
                    block.title?.let {
                        val h = measureRtlHeight(it, CONTENT_WIDTH, 10.5f, true)
                        ensureSpace(h + 26f)
                        drawRtlText(it, MARGIN_H, y, CONTENT_WIDTH, 10.5f, COLOR_TEAL_DEEP, bold = true)
                        y += h + 4f
                    }
                    val colCount = block.tableHeaders.size.coerceAtLeast(1)
                    val colW = (CONTENT_WIDTH / colCount)
                    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = COLOR_BORDER
                        style = Paint.Style.STROKE
                        strokeWidth = 0.7f
                    }
                    val headFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_DEEP }
                    ensureSpace(26f)
                    canvas.drawRect(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + 22f, headFill)
                    block.tableHeaders.forEachIndexed { idx, header ->
                        val xLeft = PAGE_WIDTH - MARGIN_H - (idx + 1) * colW
                        drawRtlText(header, xLeft + 4f, y + 4f, colW - 8, 8.8f, Color.WHITE, bold = true)
                    }
                    y += 22f
                    block.tableRows.forEach { row ->
                        val rowH = (row.maxOfOrNull { measureRtlHeight(it, colW - 8, 8.8f) } ?: 14f) + 8f
                        ensureSpace(rowH + 2f)
                        canvas.drawRect(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + rowH, border)
                        row.forEachIndexed { idx, cell ->
                            val xLeft = PAGE_WIDTH - MARGIN_H - (idx + 1) * colW
                            drawRtlText(cell, xLeft + 4f, y + 4f, colW - 8, 8.8f, COLOR_TEXT)
                        }
                        y += rowH
                    }
                    y += 8f
                }
            }
        }

        fun drawSubject(subject: SubjectGuide) {
            startNewPage()
            val header = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_DEEP }
            canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + 66f), 12f, 12f, header)
            drawRtlText("وانەی ${subject.number}: ${subject.titleKu}", MARGIN_H + 14f, y + 10f, CONTENT_WIDTH - 28, 16f, Color.WHITE, bold = true)
            drawRtlText("${subject.titleEn} • ${subject.category.titleKu}", MARGIN_H + 14f, y + 40f, CONTENT_WIDTH - 28, 9.5f, Color.parseColor("#D9EEF0"))
            y += 78f

            val ovH = measureRtlHeight(subject.overview, CONTENT_WIDTH, 9.8f)
            drawRtlText(subject.overview, MARGIN_H, y, CONTENT_WIDTH, 9.8f, COLOR_TEXT)
            y += ovH + 8f

            // Play therapy tip
            val ptText = "چارەسەر بە یاری: ${subject.playTherapyTip}"
            val ptH = measureRtlHeight(ptText, CONTENT_WIDTH - 20, 9.3f)
            val ptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROSE_BG }
            canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + ptH + 14f), 8f, 8f, ptPaint)
            drawRtlText(ptText, MARGIN_H + 10f, y + 7f, CONTENT_WIDTH - 20, 9.3f, COLOR_ROSE_DEEP, bold = true)
            y += ptH + 26f

            subject.methods.forEach { method ->
                val title = "${method.number}. ${method.title}"
                val body = "${method.explanation}\nنموونەی کرداری: ${method.practicalExample}"
                val th = measureRtlHeight(title, CONTENT_WIDTH - 16, 10.2f, true)
                val bh = measureRtlHeight(body, CONTENT_WIDTH - 16, 9.2f)
                val boxH = th + bh + 16f
                ensureSpace(boxH + 8f)
                val card = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_BG }
                canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + boxH), 8f, 8f, card)
                drawRtlText(title, MARGIN_H + 8f, y + 6f, CONTENT_WIDTH - 16, 10.2f, COLOR_TEAL_INK, bold = true)
                drawRtlText(body, MARGIN_H + 8f, y + 9f + th, CONTENT_WIDTH - 16, 9.2f, COLOR_TEXT)
                y += boxH + 7f
            }
        }

        fun drawChecklistPage() {
            startNewPage()
            val th = drawRtlText("لیستی چاپکراوی ئامادەکاری پێش وەرزی دووەم (١٢ خاڵ)", MARGIN_H, y, CONTENT_WIDTH, 15f, COLOR_TEAL_INK, bold = true)
            y += th + 6f
            val subH = drawRtlText("تکایە هەر خاڵێک دوای جێبەجێکردن نیشانە (☑) بکە و لە فۆڵدەری کارگێڕی هەڵی بگرە.", MARGIN_H, y, CONTENT_WIDTH, 9.5f, COLOR_MUTED)
            y += subH + 14f

            HandbookRepository.readinessChecklist.forEach { item ->
                val txt = "☐  ${item.title}   [${item.category} • بەرپرس: ${item.ownerRole}]"
                val ih = measureRtlHeight(txt, CONTENT_WIDTH - 20, 9.8f)
                ensureSpace(ih + 16f)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_BORDER
                    style = Paint.Style.STROKE
                    strokeWidth = 0.7f
                }
                canvas.drawRoundRect(RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + ih + 12f), 7f, 7f, p)
                drawRtlText(txt, MARGIN_H + 10f, y + 6f, CONTENT_WIDTH - 20, 9.8f, COLOR_TEXT)
                y += ih + 17f
            }
        }

        fun drawBackCoverPage() {
            startNewPage(withChrome = false)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TEAL_BG }
            canvas.drawRoundRect(RectF(MARGIN_H, 80f, PAGE_WIDTH - MARGIN_H, PAGE_HEIGHT - 80f), 20f, 20f, p)

            drawRtlText(
                "پەسەندکردن و واژووی فەرمی",
                MARGIN_H + 24f,
                140f,
                CONTENT_WIDTH - 48,
                18f,
                COLOR_TEAL_INK,
                bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )
            drawRtlText(
                "ئەم ڕێبەرە وەک سەرچاوەی فەرمی کارکردنی وەرزی دووەمی ٢٠٢٦–٢٠٢٧ لە قوتابخانەی بنەڕەتیی (نامی)ی ئینگلیزی پەسەند کراوە.",
                MARGIN_H + 34f,
                190f,
                CONTENT_WIDTH - 68,
                11f,
                COLOR_MUTED,
                align = Layout.Alignment.ALIGN_CENTER
            )

            val roles = listOf("بەڕێوەبەری قوتابخانە", "بەرپرسی زانستی و کواڵیتی", "بەرپرسی ڕێنماییکاری و DSL")
            var sy = 290f
            roles.forEach { role ->
                val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_TEAL_DEEP
                    strokeWidth = 1f
                }
                drawRtlText("$role:", MARGIN_H + 40f, sy, CONTENT_WIDTH - 80, 12f, COLOR_TEAL_INK, bold = true)
                drawRtlText("ناو و واژوو: _______________________     بەروار: ___ / ___ / ٢٠٢٧", MARGIN_H + 40f, sy + 28f, CONTENT_WIDTH - 80, 10.5f, COLOR_MUTED)
                canvas.drawLine(MARGIN_H + 40f, sy + 64f, PAGE_WIDTH - MARGIN_H - 40f, sy + 64f, lineP)
                sy += 96f
            }

            logo?.let {
                val size = 68f
                val left = (PAGE_WIDTH - size) / 2f
                canvas.drawBitmap(it, Rect(0, 0, it.width, it.height), RectF(left, 635f, left + size, 635f + size), Paint(Paint.FILTER_BITMAP_FLAG))
            }
            val enPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TEAL_DEEP
                textSize = 10f
                typeface = latinBold
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${HandbookMetaData.SCHOOL_NAME_EN} • 2026–2027", PAGE_WIDTH / 2f, 725f, enPaint)
        }
    }
}
