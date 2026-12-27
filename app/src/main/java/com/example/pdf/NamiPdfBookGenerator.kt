package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
import com.example.model.BookPart
import com.example.model.HandbookChapter
import com.example.model.PdfExportScope
import com.example.model.SubjectGuide
import java.io.File
import java.io.FileOutputStream

data class GeneratedPdfResult(
    val file: File,
    val pageCount: Int,
    val fileSizeKb: Long
)

class NamiPdfBookGenerator(
    private val context: Context,
    private val repository: HandbookRepository
) {
    // A4 dimensions in PDF points (72 dpi)
    private val pageWidth = 595
    private val pageHeight = 842
    private val marginH = 40f
    private val marginTop = 62f
    private val marginBottom = 56f
    private val contentWidth = (pageWidth - marginH * 2).toInt()

    // Official Nami logo colors
    private val colorTealDeep = Color.parseColor("#23666D")
    private val colorTeal = Color.parseColor("#489BA3")
    private val colorTealTint = Color.parseColor("#E6F3F4")
    private val colorTealLine = Color.parseColor("#B6D6D9")
    private val colorRose = Color.parseColor("#E85682")
    private val colorRoseDeep = Color.parseColor("#C2305C")
    private val colorRoseTint = Color.parseColor("#FCEBF0")
    private val colorInk = Color.parseColor("#142729")
    private val colorMuted = Color.parseColor("#4E6568")
    private val colorPaper = Color.parseColor("#FFFFFF")
    private val colorCard = Color.parseColor("#F6FBFB")

    private val kurdishTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.noto_sans_arabic) ?: Typeface.SANS_SERIF
    }

    private val kurdishBoldTypeface: Typeface by lazy {
        Typeface.create(kurdishTypeface, Typeface.BOLD)
    }

    private val latinTypeface: Typeface by lazy {
        ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    }

    private val logoBitmap: Bitmap? by lazy {
        val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
        BitmapFactory.decodeResource(context.resources, R.drawable.logo_nami, opts)
    }

    fun generate(
        scope: PdfExportScope,
        onProgress: (Float, String) -> Unit
    ): GeneratedPdfResult {
        val doc = PdfDocument()
        val exportDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val fileName = when (scope) {
            PdfExportScope.FullBook -> "Nami_School_Master_Handbook_2026_2027.pdf"
            is PdfExportScope.SinglePart -> "Nami_${scope.part.id}_Handbook.pdf"
            is PdfExportScope.SingleChapter -> "Nami_Chapter_${scope.chapterId}.pdf"
            PdfExportScope.AllSubjects -> "Nami_All_Subjects_190_Methods.pdf"
            is PdfExportScope.SingleSubject -> "Nami_Subject_${scope.subjectId}.pdf"
            PdfExportScope.CommitteeAndPriority -> "Nami_Committee_Priority_Roadmap.pdf"
        }
        val outFile = File(exportDir, fileName)

        var currentPageNum = 0
        var activePage: PdfDocument.Page? = null
        var activeCanvas: Canvas? = null
        var cursorY = marginTop
        var activeRunningTitle = HandbookMetaData.BOOK_TITLE

        fun finishPage() {
            activePage?.let { page ->
                drawFooter(page.canvas, currentPageNum)
                doc.finishPage(page)
            }
            activePage = null
            activeCanvas = null
        }

        fun startPage(runningTitle: String = activeRunningTitle, isCover: Boolean = false) {
            if (activePage != null) finishPage()
            currentPageNum += 1
            activeRunningTitle = runningTitle
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create()
            val page = doc.startPage(pageInfo)
            activePage = page
            activeCanvas = page.canvas
            page.canvas.drawColor(colorPaper)
            if (!isCover) {
                drawHeader(page.canvas, runningTitle)
                cursorY = marginTop
            } else {
                cursorY = 0f
            }
        }

        fun ensureSpace(neededHeight: Float) {
            if (activeCanvas == null) startPage()
            if (cursorY + neededHeight > pageHeight - marginBottom) {
                startPage(activeRunningTitle)
            }
        }

        fun makeLayout(
            text: String,
            width: Int,
            sizeSp: Float,
            color: Int,
            bold: Boolean = false,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
            lineMult: Float = 1.32f,
            useLatin: Boolean = false
        ): StaticLayout {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = sizeSp
                typeface = when {
                    useLatin && bold -> Typeface.create(latinTypeface, Typeface.BOLD)
                    useLatin -> latinTypeface
                    bold -> kurdishBoldTypeface
                    else -> kurdishTypeface
                }
            }
            return StaticLayout.Builder.obtain(text, 0, text.length, tp, width.coerceAtLeast(10))
                .setAlignment(align)
                .setTextDirection(if (useLatin) TextDirectionHeuristics.LTR else TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineMult)
                .setIncludePad(true)
                .build()
        }

        fun drawLayoutAt(layout: StaticLayout, x: Float, y: Float) {
            val c = activeCanvas ?: return
            c.save()
            c.translate(x, y)
            layout.draw(c)
            c.restore()
        }

        fun drawCoverPage(subTitle: String, badgeText: String) {
            startPage(isCover = true)
            val c = activeCanvas ?: return

            // Top geometric teal & rose bands echoing Nami logo
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.color = colorTealDeep
            c.drawRect(0f, 0f, pageWidth.toFloat(), 118f, paint)
            paint.color = colorTeal
            c.drawRect(0f, 108f, pageWidth.toFloat(), 126f, paint)
            paint.color = colorRose
            c.drawRect(0f, 126f, pageWidth.toFloat(), 134f, paint)

            // Bottom matching accent bar
            paint.color = colorTealDeep
            c.drawRect(0f, pageHeight - 76f, pageWidth.toFloat(), pageHeight.toFloat(), paint)
            paint.color = colorRose
            c.drawRect(0f, pageHeight - 82f, pageWidth.toFloat(), pageHeight - 76f, paint)

            // Outer frame inside white body
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            paint.color = colorTealLine
            c.drawRoundRect(RectF(28f, 152f, pageWidth - 28f, pageHeight - 102f), 18f, 18f, paint)
            paint.style = Paint.Style.FILL

            // School English name on top band
            val enTitle = makeLayout(
                "NAMI ENGLISH BASIC SCHOOL",
                contentWidth, 16f, Color.WHITE, bold = true,
                align = Layout.Alignment.ALIGN_CENTER, useLatin = true
            )
            drawLayoutAt(enTitle, marginH, 34f)
            val kuHeader = makeLayout(
                "قوتابخانەی بنەڕەتیی (نامی) ی ئینگلیزی",
                contentWidth, 15f, Color.parseColor("#E6F3F4"), bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )
            drawLayoutAt(kuHeader, marginH, 60f)

            // Centered real Nami Logo
            logoBitmap?.let { bmp ->
                val targetSize = 210f
                val left = (pageWidth - targetSize) / 2f
                val top = 190f
                paint.color = Color.WHITE
                c.drawCircle(pageWidth / 2f, top + targetSize / 2f, targetSize / 2f + 10f, paint)
                val dest = RectF(left, top, left + targetSize, top + targetSize)
                c.drawBitmap(bmp, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            // Rose badge
            val badgeRect = RectF(150f, 428f, pageWidth - 150f, 462f)
            paint.color = colorRoseTint
            c.drawRoundRect(badgeRect, 17f, 17f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            paint.color = colorRose
            c.drawRoundRect(badgeRect, 17f, 17f, paint)
            paint.style = Paint.Style.FILL
            val badgeLayout = makeLayout(
                badgeText, (badgeRect.width() - 16).toInt(), 11.5f, colorRoseDeep, bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )
            drawLayoutAt(badgeLayout, badgeRect.left + 8f, badgeRect.top + 8f)

            // Main Book Title
            val titleLayout = makeLayout(
                HandbookMetaData.BOOK_TITLE,
                contentWidth - 36, 22f, colorTealDeep, bold = true,
                align = Layout.Alignment.ALIGN_CENTER, lineMult = 1.45f
            )
            drawLayoutAt(titleLayout, marginH + 18f, 488f)

            // Subtitle
            val subLayout = makeLayout(
                subTitle,
                contentWidth - 48, 12.5f, colorMuted, bold = false,
                align = Layout.Alignment.ALIGN_CENTER, lineMult = 1.4f
            )
            drawLayoutAt(subLayout, marginH + 24f, 488f + titleLayout.height + 14f)

            // Decorative divider
            val divY = 488f + titleLayout.height + subLayout.height + 36f
            paint.color = colorTeal
            c.drawRect(pageWidth / 2f - 55f, divY, pageWidth / 2f - 6f, divY + 3f, paint)
            paint.color = colorRose
            c.drawRect(pageWidth / 2f + 6f, divY, pageWidth / 2f + 55f, divY + 3f, paint)

            // Edition summary strip
            val metaLayout = makeLayout(
                "${HandbookMetaData.BOOK_EDITION}\nئامادەکراوە لەلایەن لیژنەی پسپۆڕی پەروەردەیی، دەروونی، مێشک و دەمار و مامۆستایانی نموونەیی",
                contentWidth - 40, 10.5f, colorInk, bold = false,
                align = Layout.Alignment.ALIGN_CENTER, lineMult = 1.5f
            )
            drawLayoutAt(metaLayout, marginH + 20f, divY + 18f)

            // Footer text on bottom band
            val footerCover = makeLayout(
                "2026 – 2027  •  OFFICIAL SCHOOL SYSTEM & DISCIPLINE HANDBOOK",
                contentWidth, 10f, Color.WHITE, bold = true,
                align = Layout.Alignment.ALIGN_CENTER, useLatin = true
            )
            drawLayoutAt(footerCover, marginH, pageHeight - 46f)

            // Do not call standard footer on cover
            activePage?.let { doc.finishPage(it) }
            activePage = null
            activeCanvas = null
        }

        fun drawSectionBanner(label: String, title: String, subtitle: String?, useRose: Boolean) {
            val accent = if (useRose) colorRoseDeep else colorTealDeep
            val tint = if (useRose) colorRoseTint else colorTealTint
            val titleL = makeLayout(title, contentWidth - 28, 16f, accent, bold = true)
            val subL = subtitle?.let { makeLayout(it, contentWidth - 28, 10f, colorMuted) }
            val labelL = makeLayout(label, contentWidth - 28, 9.5f, accent, bold = true)
            val boxH = 18f + labelL.height + titleL.height + (subL?.height ?: 0) + 12f
            ensureSpace(boxH + 12f)
            val c = activeCanvas ?: return
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val rect = RectF(marginH, cursorY, pageWidth - marginH, cursorY + boxH)
            p.color = tint
            c.drawRoundRect(rect, 10f, 10f, p)
            // RTL right-side accent stripe
            p.color = accent
            c.drawRoundRect(RectF(rect.right - 6f, rect.top, rect.right, rect.bottom), 3f, 3f, p)

            var y = cursorY + 10f
            drawLayoutAt(labelL, marginH + 12f, y)
            y += labelL.height + 2f
            drawLayoutAt(titleL, marginH + 12f, y)
            y += titleL.height + 2f
            if (subL != null) drawLayoutAt(subL, marginH + 12f, y)
            cursorY += boxH + 12f
        }

        fun drawCommitteeAndRoadmap() {
            startPage("لیژنەی پسپۆڕ و پێشینەی جێبەجێکردن")
            drawSectionBanner("پێشەکی", "پەیامی لیژنەی پسپۆڕی قوتابخانەی نامی", null, false)
            val fore = makeLayout(HandbookMetaData.BOOK_FOREWORD, contentWidth, 10.5f, colorInk, lineMult = 1.48f)
            ensureSpace(fore.height + 16f)
            drawLayoutAt(fore, marginH, cursorY)
            cursorY += fore.height + 16f

            drawSectionBanner("ئەندامانی لیژنە", "دەستەی ئامادەکار و سەرپەرشتیار", null, true)
            for (member in repository.committee) {
                val rL = makeLayout(member.roleTitle, contentWidth - 20, 10.5f, colorTealDeep, bold = true)
                val eL = makeLayout("${member.expertise} — ${member.keyContribution}", contentWidth - 20, 9.5f, colorInk)
                val h = rL.height + eL.height + 14f
                ensureSpace(h + 8f)
                val c = activeCanvas ?: break
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + h), 8f, 8f, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 0.7f
                p.color = colorTealLine
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + h), 8f, 8f, p)
                drawLayoutAt(rL, marginH + 10f, cursorY + 6f)
                drawLayoutAt(eL, marginH + 10f, cursorY + 8f + rL.height)
                cursorY += h + 6f
            }

            startPage("نەخشەڕێگای پێشینەی وەرزی دووەم")
            drawSectionBanner("وەڵامی سەرەکی", "کام بابەتانەی بەشی دووەم لە پێشترن؟", "ڕیزبەندیی جێبەجێکردن پێش وەرزی دووەم و لە ناو وەرزدا", true)
            for (item in repository.priorityRoadmap) {
                val badgeColor = when (item.priorityLevel) {
                    "زۆر بەپەلە" -> colorRoseDeep
                    "پێویست" -> colorTealDeep
                    else -> Color.parseColor("#8A611C")
                }
                val headL = makeLayout("${item.orderNumber}. ${item.title}  [${item.priorityLevel}]", contentWidth - 20, 10.5f, badgeColor, bold = true)
                val metaL = makeLayout("${item.phase} • ${item.targetWeek}", contentWidth - 20, 8.8f, colorMuted)
                val ratL = makeLayout(item.rationale, contentWidth - 20, 9.5f, colorInk)
                val h = headL.height + metaL.height + ratL.height + 16f
                ensureSpace(h + 8f)
                val c = activeCanvas ?: break
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + h), 8f, 8f, p)
                p.color = badgeColor
                c.drawRect(pageWidth - marginH - 4f, cursorY, pageWidth - marginH, cursorY + h, p)
                drawLayoutAt(headL, marginH + 10f, cursorY + 6f)
                drawLayoutAt(metaL, marginH + 10f, cursorY + 7f + headL.height)
                drawLayoutAt(ratL, marginH + 10f, cursorY + 9f + headL.height + metaL.height)
                cursorY += h + 7f
            }
        }

        fun drawReadinessChecklist() {
            startPage("لیستی پشکنینی ئامادەکاریی وەرزی دووەم")
            drawSectionBanner(
                "پاشکۆی کرداری",
                "لیستی پشکنین و ئامادەکاریی وەرزی دووەم",
                "بۆ چاپکردن و تیک‌دان لە کۆبوونەوەکانی دەستەی کارگێڕی و ستافدا",
                false
            )
            var lastGroup = ""
            for ((idx, chk) in repository.checklist.withIndex()) {
                if (chk.group != lastGroup) {
                    lastGroup = chk.group
                    val gL = makeLayout(lastGroup, contentWidth, 10.8f, colorRoseDeep, bold = true)
                    ensureSpace(gL.height + 10f)
                    drawLayoutAt(gL, marginH, cursorY + 2f)
                    cursorY += gL.height + 5f
                }
                val itemText = "${idx + 1}. ${chk.text}  (بەرپرس: ${chk.owner})"
                val l = makeLayout(itemText, contentWidth - 42, 9.6f, colorInk, lineMult = 1.38f)
                val rowH = l.height + 12f
                ensureSpace(rowH + 6f)
                val c = activeCanvas ?: break
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + rowH), 7f, 7f, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.1f
                p.color = colorTealDeep
                val boxSize = 14f
                val boxRight = pageWidth - marginH - 12f
                val boxTop = cursorY + (rowH - boxSize) / 2f
                c.drawRoundRect(RectF(boxRight - boxSize, boxTop, boxRight, boxTop + boxSize), 3f, 3f, p)
                drawLayoutAt(l, marginH + 10f, cursorY + 6f)
                cursorY += rowH + 6f
            }
        }

        fun drawBackCoverSignaturePage() {
            startPage(isCover = true)
            val c = activeCanvas ?: return
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            paint.color = colorTealDeep
            c.drawRect(0f, 0f, pageWidth.toFloat(), 54f, paint)
            paint.color = colorRose
            c.drawRect(0f, 54f, pageWidth.toFloat(), 60f, paint)

            paint.color = colorTealDeep
            c.drawRect(0f, pageHeight - 76f, pageWidth.toFloat(), pageHeight.toFloat(), paint)
            paint.color = colorRose
            c.drawRect(0f, pageHeight - 82f, pageWidth.toFloat(), pageHeight - 76f, paint)

            val card = RectF(44f, 110f, pageWidth - 44f, 440f)
            paint.color = colorCard
            c.drawRoundRect(card, 16f, 16f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.2f
            paint.color = colorTealLine
            c.drawRoundRect(card, 16f, 16f, paint)
            paint.style = Paint.Style.FILL

            val hL = makeLayout(
                "پەسەندکردن و واژۆی فەرمیی وەرزی دووەم",
                (card.width() - 36).toInt(), 16f, colorTealDeep, bold = true,
                align = Layout.Alignment.ALIGN_CENTER
            )
            drawLayoutAt(hL, card.left + 18f, card.top + 28f)

            val bodyL = makeLayout(
                "ئێمە وەک سەرکردایەتی و ستافی قوتابخانەی بنەڕەتیی (نامی)ی ئینگلیزی، بەڵێن دەدەین بە دڵسۆزی، دادپەروەری، پاراستنی کەرامەتی قوتابی و دیسپلینی پیشەیی کار بەم ڕێبەرە بکەین لە وەرزی دووەمدا.",
                (card.width() - 48).toInt(), 11f, colorInk,
                align = Layout.Alignment.ALIGN_CENTER, lineMult = 1.55f
            )
            drawLayoutAt(bodyL, card.left + 24f, card.top + 76f)

            val sigLines = listOf(
                "واژۆی بەڕێوەبەری قوتابخانە",
                "واژۆی بەرپرسی سەرپەرشتیی زانستی",
                "واژۆی نوێنەری ستاف و لیژنەی دەروونی"
            )
            var sy = card.top + 178f
            for (label in sigLines) {
                paint.color = colorTealLine
                c.drawLine(card.left + 48f, sy + 16f, card.right - 48f, sy + 16f, paint)
                val lL = makeLayout(
                    label, (card.width() - 96).toInt(), 10f, colorMuted, bold = true,
                    align = Layout.Alignment.ALIGN_CENTER
                )
                drawLayoutAt(lL, card.left + 48f, sy + 22f)
                sy += 52f
            }

            logoBitmap?.let { bmp ->
                val sz = 148f
                val left = (pageWidth - sz) / 2f
                val top = 496f
                c.drawBitmap(bmp, null, RectF(left, top, left + sz, top + sz), Paint(Paint.FILTER_BITMAP_FLAG))
            }

            val endText = makeLayout(
                "قوتابخانەی بنەڕەتیی (نامی) ی ئینگلیزی\nساڵی خوێندنی ٢٠٢٦–٢٠٢٧ • چاپی فەرمی",
                contentWidth, 12.5f, colorTealDeep, bold = true,
                align = Layout.Alignment.ALIGN_CENTER, lineMult = 1.5f
            )
            drawLayoutAt(endText, marginH, 668f)

            val bottomLatin = makeLayout(
                "NAMI ENGLISH BASIC SCHOOL  •  ALL RIGHTS RESERVED",
                contentWidth, 9.5f, Color.WHITE, bold = true,
                align = Layout.Alignment.ALIGN_CENTER, useLatin = true
            )
            drawLayoutAt(bottomLatin, marginH, pageHeight - 46f)

            activePage?.let { doc.finishPage(it) }
            activePage = null
            activeCanvas = null
        }

        fun drawTableOfContents(chapters: List<HandbookChapter>, subjects: List<SubjectGuide>) {
            startPage("پێڕستی گشتیی کتێبەکە")
            drawSectionBanner("پێڕست", "پێکهاتەی تەواوی کتێب و ڕێبەرەکان", null, false)
            if (chapters.isNotEmpty()) {
                for (ch in chapters) {
                    val line = "${ch.part.numberKu} • ${ch.numberKu}: ${ch.title} (${ch.topics.size} بابەت)"
                    val l = makeLayout(line, contentWidth - 16, 10f, if (ch.part == BookPart.PART_2) colorRoseDeep else colorTealDeep, bold = true)
                    ensureSpace(l.height + 6f)
                    drawLayoutAt(l, marginH + 8f, cursorY)
                    cursorY += l.height + 4f
                }
                cursorY += 8f
            }
            if (subjects.isNotEmpty()) {
                val subHead = makeLayout("بەشی سێیەم: ڕێبەری تایبەتی وانەکان (${subjects.size} وانە × ١٠ میتۆد = ${subjects.size * 10} میتۆد)", contentWidth, 11f, colorRoseDeep, bold = true)
                ensureSpace(subHead.height + 8f)
                drawLayoutAt(subHead, marginH, cursorY)
                cursorY += subHead.height + 6f
                for (s in subjects) {
                    val l = makeLayout("• ${s.title} (${s.englishSubtitle})", contentWidth - 16, 9.6f, colorInk)
                    ensureSpace(l.height + 3f)
                    drawLayoutAt(l, marginH + 8f, cursorY)
                    cursorY += l.height + 2f
                }
            }
        }

        fun drawChapter(chapter: HandbookChapter) {
            startPage("${chapter.part.numberKu} • ${chapter.numberKu}")
            drawSectionBanner(
                "${chapter.part.numberKu} • ${chapter.numberKu} • سەرپەرشتیار: ${chapter.leadExpert}",
                chapter.title,
                chapter.subtitle,
                chapter.part == BookPart.PART_2
            )
            for ((idx, topic) in chapter.topics.withIndex()) {
                val tHead = makeLayout("${idx + 1}. ${topic.title}", contentWidth - 16, 12f, colorTealDeep, bold = true)
                val tSum = makeLayout(topic.summary, contentWidth - 16, 9.3f, colorMuted)
                ensureSpace(tHead.height + tSum.height + 26f)
                val c = activeCanvas ?: break
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorTealTint }
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + tHead.height + tSum.height + 12f), 6f, 6f, p)
                drawLayoutAt(tHead, marginH + 8f, cursorY + 4f)
                drawLayoutAt(tSum, marginH + 8f, cursorY + 6f + tHead.height)
                cursorY += tHead.height + tSum.height + 18f

                for (block in topic.blocks) {
                    block.heading?.let { h ->
                        val hL = makeLayout(h, contentWidth, 10.5f, colorRoseDeep, bold = true)
                        ensureSpace(hL.height + 6f)
                        drawLayoutAt(hL, marginH, cursorY)
                        cursorY += hL.height + 3f
                    }
                    block.paragraph?.let { text ->
                        val pL = makeLayout(text, contentWidth, 9.8f, colorInk, lineMult = 1.42f)
                        ensureSpace(pL.height + 6f)
                        drawLayoutAt(pL, marginH, cursorY)
                        cursorY += pL.height + 5f
                    }
                    for (b in block.bullets) {
                        val bL = makeLayout("• $b", contentWidth - 14, 9.5f, colorInk, lineMult = 1.38f)
                        ensureSpace(bL.height + 4f)
                        drawLayoutAt(bL, marginH + 6f, cursorY)
                        cursorY += bL.height + 3f
                    }
                    for ((k, v) in block.numberedItems) {
                        val nL = makeLayout("$k — $v", contentWidth - 14, 9.4f, colorInk, lineMult = 1.36f)
                        ensureSpace(nL.height + 4f)
                        val pNum = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                        activeCanvas?.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + nL.height + 5f), 5f, 5f, pNum)
                        drawLayoutAt(nL, marginH + 7f, cursorY + 2f)
                        cursorY += nL.height + 7f
                    }
                    for ((k, v) in block.tableRows) {
                        val rowText = "$k :  $v"
                        val rL = makeLayout(rowText, contentWidth - 16, 9.3f, colorInk, lineMult = 1.34f)
                        ensureSpace(rL.height + 8f)
                        val rowH = rL.height + 7f
                        val cp = activeCanvas ?: break
                        val pRow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                        cp.drawRect(marginH, cursorY, pageWidth - marginH, cursorY + rowH, pRow)
                        pRow.color = colorTealLine
                        cp.drawLine(marginH, cursorY + rowH, pageWidth - marginH, cursorY + rowH, pRow)
                        drawLayoutAt(rL, marginH + 8f, cursorY + 3f)
                        cursorY += rowH + 2f
                    }
                    if (block.calloutTitle != null || block.calloutBody != null) {
                        val ct = block.calloutTitle?.let { makeLayout(it, contentWidth - 22, 10f, colorRoseDeep, bold = true) }
                        val cb = block.calloutBody?.let { makeLayout(it, contentWidth - 22, 9.4f, colorInk, lineMult = 1.38f) }
                        val ch = (ct?.height ?: 0) + (cb?.height ?: 0) + 14f
                        ensureSpace(ch + 8f)
                        val cp = activeCanvas ?: break
                        val pCall = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorRoseTint }
                        cp.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + ch), 7f, 7f, pCall)
                        pCall.color = colorRose
                        cp.drawRect(pageWidth - marginH - 4f, cursorY, pageWidth - marginH, cursorY + ch, pCall)
                        var cy = cursorY + 6f
                        if (ct != null) {
                            drawLayoutAt(ct, marginH + 10f, cy)
                            cy += ct.height + 2f
                        }
                        if (cb != null) drawLayoutAt(cb, marginH + 10f, cy)
                        cursorY += ch + 8f
                    }
                }
                cursorY += 10f
            }
        }

        fun drawSubject(subject: SubjectGuide) {
            startPage("ڕێبەری وانە: ${subject.title}")
            drawSectionBanner(
                "${subject.category.title} • ${subject.expertRole}",
                "${subject.title} (${subject.englishSubtitle})",
                subject.overview,
                true
            )

            // Semester Rule + Play Tip card
            val ruleL = makeLayout("یاسای وەرزی دووەم: ${subject.semesterRule}\nتێکەڵکردنی یاری: ${subject.playIntegrationTip}", contentWidth - 20, 9.3f, colorTealDeep, lineMult = 1.38f)
            ensureSpace(ruleL.height + 16f)
            val cp = activeCanvas
            if (cp != null) {
                val pRule = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorTealTint }
                cp.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + ruleL.height + 12f), 8f, 8f, pRule)
                drawLayoutAt(ruleL, marginH + 10f, cursorY + 6f)
            }
            cursorY += ruleL.height + 20f

            for (m in subject.methods) {
                val titleL = makeLayout("میتۆدی ${m.number}: ${m.name}  (${m.timeAndAge})", contentWidth - 20, 10.2f, colorRoseDeep, bold = true)
                val bodyText = "ئامانج: ${m.purpose}\nشێوازی بەکارهێنان: ${m.howToUse}\nنموونەی وانە: ${m.lessonExample}"
                val bodyL = makeLayout(bodyText, contentWidth - 20, 9.1f, colorInk, lineMult = 1.36f)
                val h = titleL.height + bodyL.height + 14f
                ensureSpace(h + 7f)
                val c = activeCanvas ?: break
                val pCard = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorCard }
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + h), 7f, 7f, pCard)
                pCard.style = Paint.Style.STROKE
                pCard.strokeWidth = 0.65f
                pCard.color = colorTealLine
                c.drawRoundRect(RectF(marginH, cursorY, pageWidth - marginH, cursorY + h), 7f, 7f, pCard)
                drawLayoutAt(titleL, marginH + 10f, cursorY + 5f)
                drawLayoutAt(bodyL, marginH + 10f, cursorY + 7f + titleL.height)
                cursorY += h + 6f
            }
        }

        // Execute scope rendering
        when (scope) {
            PdfExportScope.FullBook -> {
                onProgress(0.05f, "ئامادەکردنی بەرگی فەرمی...")
                drawCoverPage(
                    "بەشی یەکەم + بەشی دووەم + ڕێبەری ١٩ وانە و ١٩٠ میتۆدی زێڕین",
                    "چاپی گشتگیری کتێبەکە"
                )
                onProgress(0.12f, "نووسینی لیژنەی پسپۆڕ و پێشینەکان...")
                drawCommitteeAndRoadmap()
                drawTableOfContents(repository.chapters, repository.subjects)
                val totalSteps = (repository.chapters.size + repository.subjects.size).coerceAtLeast(1)
                var done = 0
                for (ch in repository.chapters) {
                    done++
                    onProgress(0.15f + 0.45f * (done.toFloat() / totalSteps), "ئامادەکردنی ${ch.title}...")
                    drawChapter(ch)
                }
                for (s in repository.subjects) {
                    done++
                    onProgress(0.15f + 0.78f * (done.toFloat() / totalSteps), "ئامادەکردنی میتۆدەکانی ${s.title}...")
                    drawSubject(s)
                }
                onProgress(0.93f, "زیادکردنی لیستی پشکنین و پەڕەی واژۆ...")
                drawReadinessChecklist()
                drawBackCoverSignaturePage()
            }
            is PdfExportScope.SinglePart -> {
                val list = repository.chaptersByPart(scope.part)
                onProgress(0.1f, "ئامادەکردنی بەرگ...")
                drawCoverPage(scope.part.title, scope.part.numberKu)
                drawTableOfContents(list, emptyList())
                list.forEachIndexed { i, ch ->
                    onProgress(0.2f + 0.7f * ((i + 1).toFloat() / list.size.coerceAtLeast(1)), "ئامادەکردنی ${ch.title}...")
                    drawChapter(ch)
                }
            }
            is PdfExportScope.SingleChapter -> {
                val ch = repository.findChapter(scope.chapterId)
                if (ch != null) {
                    drawCoverPage(ch.title, "${ch.part.numberKu} • ${ch.numberKu}")
                    drawChapter(ch)
                }
            }
            PdfExportScope.AllSubjects -> {
                drawCoverPage("ڕێبەری تایبەتی ١٩ وانە و ١٩٠ میتۆدی زێڕین لەگەڵ نموونەی وانە", "ڕێبەری مامۆستایان")
                drawTableOfContents(emptyList(), repository.subjects)
                repository.subjects.forEachIndexed { i, s ->
                    onProgress(0.15f + 0.8f * ((i + 1).toFloat() / repository.subjects.size), "ئامادەکردنی ${s.title}...")
                    drawSubject(s)
                }
            }
            is PdfExportScope.SingleSubject -> {
                val s = repository.findSubject(scope.subjectId)
                if (s != null) {
                    drawCoverPage("${s.title} — ١٠ میتۆدی زێڕین بۆ وەرزی دووەم", "ڕێبەری تایبەتی مامۆستا")
                    drawSubject(s)
                }
            }
            PdfExportScope.CommitteeAndPriority -> {
                drawCoverPage("لیژنەی پسپۆڕ و نەخشەڕێگای پێشینەکانی وەرزی دووەم", "پوختەی بەڕێوەبەر")
                drawCommitteeAndRoadmap()
                drawReadinessChecklist()
                drawBackCoverSignaturePage()
            }
        }

        if (activePage != null) finishPage()
        onProgress(0.96f, "پاشەکەوتکردنی فایلی PDF...")

        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
        }
        doc.close()

        val kb = (outFile.length() / 1024L).coerceAtLeast(1L)
        onProgress(1f, "تەواو بوو!")
        return GeneratedPdfResult(outFile, currentPageNum, kb)
    }

    private fun drawHeader(canvas: Canvas, title: String) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // Subtle header rule in Nami Teal + Rose accent
        p.color = colorTealLine
        canvas.drawLine(marginH, 44f, pageWidth - marginH, 44f, p)
        p.color = colorRose
        canvas.drawLine(pageWidth - marginH - 56f, 44f, pageWidth - marginH, 44f, p)

        // Small English mark left, Kurdish running title right
        val leftPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTealDeep
            textSize = 8.5f
            typeface = Typeface.create(latinTypeface, Typeface.BOLD)
        }
        canvas.drawText("NAMI SCHOOL", marginH, 35f, leftPaint)

        val rightLayout = StaticLayout.Builder.obtain(
            title, 0, title.length,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colorMuted
                textSize = 9.2f
                typeface = kurdishBoldTypeface
            },
            (contentWidth - 90).coerceAtLeast(50)
        )
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setMaxLines(1)
            .build()
        canvas.save()
        canvas.translate(marginH + 90f, 22f)
        rightLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int) {
        val y = pageHeight - 40f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = colorTealLine
        canvas.drawLine(marginH, y, pageWidth - marginH, y, p)
        p.color = colorTeal
        canvas.drawLine(marginH, y, marginH + 56f, y, p)

        val leftPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorMuted
            textSize = 8f
            typeface = latinTypeface
        }
        canvas.drawText("2026–2027 • Nami English Basic School", marginH, y + 18f, leftPaint)

        val pgText = "لاپەڕە $pageNum"
        val pgPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTealDeep
            textSize = 9.5f
            typeface = kurdishBoldTypeface
        }
        val pgWidth = pgPaint.measureText(pgText)
        canvas.drawText(pgText, pageWidth - marginH - pgWidth, y + 18f, pgPaint)
    }
}
