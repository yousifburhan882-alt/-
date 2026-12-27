package com.example.data

import com.example.model.BlockStyle
import com.example.model.ContentBlock
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PartId

object Part2AdminStaffData {

    val chapters: List<HandbookChapter> = listOf(
        HandbookChapter(
            id = "p2_ch1",
            partId = PartId.PART_2,
            number = 1,
            title = "کارگێڕی و دیسیپلینی دامەزراوەیی",
            subtitle = "KPI، قەیران و فریاگوزاری، کۆبوونەوەی کاریگەر، ئەرشیف، Onboarding و چاککردنەوە",
            accentHex = 0xFF154348,
            topics = listOf(
                HandbookTopic(
                    id = "p2_ch1_t1",
                    code = "٢.١.١",
                    title = "پێوەرەکانی ئەدای قوتابخانە (School KPIs)",
                    summary = "دیاریکردنی ئەو ژمارانەی کە پێشکەوتنی ڕاستەقینەی قوتابخانەی نامی دەپێون.",
                    tags = listOf("KPI", "پێوەر", "کواڵیتی"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.TABLE,
                            title = "KPI سەرەکییەکانی وەرزی دووەم",
                            tableHeaders = listOf("پێوەر", "ئامانج", "ماوەی پێوانە"),
                            tableRows = listOf(
                                listOf("ڕێژەی ئامادەبوونی قوتابیان", "سەروو ٩٤٪", "مانگانە"),
                                listOf("ڕێژەی ئامادەبوونی ستاف", "سەروو ٩٧٪", "مانگانە"),
                                listOf("پێشکەوتنی خوێندنەوەی ئینگلیزی", "+٢٠٪ بەرزبوونەوە", "وەرزی"),
                                listOf("ڕەزامەندی گشتی بەخێوکاران", "سەروو ٨٥٪", "کۆتایی وەرز"),
                                listOf("کاتی وەڵامدانەوەی سکاڵا", "کەمتر لە ٤٨ کاتژمێر", "بەردەوام")
                            )
                        )
                    )
                ),
                HandbookTopic(
                    id = "p2_ch1_t2",
                    code = "٢.١.٢",
                    title = "بەڕێوەبردنی قەیران، فریاگوزاری سەرەتایی و چۆڵکردن",
                    summary = "ئامادەیی خێرا و هێمن بۆ ئاگر، بوومەلەرزە یان ڕووداوی تەندروستی لەناکاو.",
                    tags = listOf("قەیران", "فریاگوزاری", "چۆڵکردن"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.NUMBERED,
                            title = "ڕێکاری خێرای چۆڵکردنی قوتابخانە",
                            items = listOf(
                                "لێدانی زەنگی ئاگادارکردنەوەی دیاریکراو.",
                                "مامۆستا قوتابییەکان بە ڕیز و بێ هەڵاتن بەرەو دەرگای سەلامەت دەبات.",
                                "بردنی دەفتەری ئامادەبوونی پۆل بۆ ژماردن لە شوێنی کۆبوونەوەی دەرەوە.",
                                "پەیوەندیکردنی کارگێڕی بە فریاکەوتن و دڵنیاکردنەوەی خێزانەکان لە کەناڵی فەرمی."
                            )
                        ),
                        ContentBlock(
                            BlockStyle.CALLOUT_WARNING,
                            title = "مەشقی کرداری وەرزی",
                            body = "پێویستە لە وەرزی دووەمدا لانیکەم جارێک مەشقی چۆڵکردنی بێ ترس بۆ هەموو پۆلەکان ئەنجام بدرێت و سندووقی فریاگوزاری سەرەتایی مانگانە پشکنرێت."
                        )
                    )
                ),
                HandbookTopic(
                    id = "p2_ch1_t3",
                    code = "٢.١.٣",
                    title = "کۆبوونەوەی کاریگەر، ئەرشیف، Onboarding و لیژنەکان",
                    summary = "کەمکردنەوەی کاتی بەفیڕۆچوو و ڕێکخستنی کاری ناوخۆی قوتابخانە.",
                    tags = listOf("کۆبوونەوە", "Onboarding", "ئەرشیف", "لیژنە"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.BULLETS,
                            title = "٤ یاسای کۆبوونەوەی کاریگەر",
                            items = listOf(
                                "ناردنی کارنامە ٢٤ کاتژمێر پێش کۆبوونەوە.",
                                "ماوە نابێت لە ٤٥–٦٠ خولەک زیاتر بێت.",
                                "هەر خاڵێک بەرپرس و کاتی کۆتایی دیاری دەکرێت.",
                                "ناردنی کورتەی بڕیارەکان دوای کۆبوونەوە."
                            )
                        ),
                        ContentBlock(
                            BlockStyle.BULLETS,
                            title = "ئەرشیف، پێشوازی ستافی نوێ (Onboarding) و چاککردنەوە",
                            items = listOf(
                                "ئەرشیفی دیجیتاڵی و پاراستنی نهێنی داتای قوتابیان لە فۆڵدەری ڕێپێدراو.",
                                "بەرنامەی ٢ هەفتەی پێشوازی بۆ هەر مامۆستایەکی نوێ لەگەڵ ڕاهێنەرێک (Mentor).",
                                "دروستکردنی لیژنەی ناوخۆیی ڕوون (کواڵیتی، ئاسایش، چالاکی، ڕێنمایی).",
                                "تۆماری کەرەستەکان و چاککردنەوەی پێشوەختە (Preventive Maintenance)."
                            )
                        )
                    )
                )
            )
        ),
        HandbookChapter(
            id = "p2_ch2",
            partId = PartId.PART_2,
            number = 2,
            title = "پەرەپێدانی مامۆستا و دیسیپلینی پیشەیی",
            subtitle = "فۆرمی چاودێری وانە، IDP، چاودێری هاوپیشە، مامۆستای جێگر، ئیتیکی دیجیتاڵی و Burnout",
            accentHex = 0xFFC2305C,
            topics = listOf(
                HandbookTopic(
                    id = "p2_ch2_t1",
                    code = "٢.٢.١",
                    title = "فۆرمی چاودێریکردنی وانە (Observation Rubric) و IDP",
                    summary = "پێوەرێکی بابەتیانە بۆ چاودێری پۆل و پلانی گەشەی تاکەکەسی مامۆستا.",
                    tags = listOf("Rubric", "IDP", "چاودێری وانە"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.TABLE,
                            title = "تەوەرەکانی چاودێری وانە",
                            tableHeaders = listOf("تەوەر", "ئەوەی دەبینرێت"),
                            tableRows = listOf(
                                listOf("ئامانجی فێربوون", "ئایا قوتابی دەزانێت ئەمڕۆ چی فێر دەبێت؟"),
                                listOf("بەشداری قوتابی", "چالاکی، پرسیار و کارکردنی گروپی"),
                                listOf("بەڕێوەبردنی پۆل", "هێمنی، ڕێز و گواستنەوەی خێرای نێوان چالاکی"),
                                listOf("هەڵسەنگاندن", "دڵنیابوون لە تێگەیشتن پێش کۆتایی وانە"),
                                listOf("جیاوازی فێربوون", "یارمەتیدانی لاوازتر و ئاڵنگاری بۆ بەهێزتر")
                            )
                        ),
                        ContentBlock(
                            BlockStyle.CALLOUT_INFO,
                            title = "پلانی گەشەی تاکەکەسی (IDP)",
                            body = "هەر مامۆستایەک لە سەرەتای وەرزدا ١ تا ٢ ئامانجی کرداری بۆ پەرەپێدانی خۆی دیاری دەکات و قوتابخانە بە سەرچاوە و چاودێری هاوپیشە (Peer Observation) پاڵپشتی دەکات."
                        )
                    )
                ),
                HandbookTopic(
                    id = "p2_ch2_t2",
                    code = "٢.٢.٢",
                    title = "ڕێکاری مامۆستای جێگر (Substitution Protocol)",
                    summary = "دڵنیابوون لەوەی هیچ وانەیەک بێ بەرهەم و بێ چاودێری تێناپەڕێت.",
                    tags = listOf("مامۆستای جێگر", "خشتە"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.NUMBERED,
                            title = "پێکهاتەی پاکێجی وانەی جێگر",
                            items = listOf(
                                "ناوی پۆل، لیستی قوتابیان و ئاگاداری گرنگ (وەک ADHD یان هەستیاری خۆراک).",
                                "چالاکی ٣٥ خولەکی ئامادە کە بەستراوەتەوە بە بابەتی وەرزەکە.",
                                "فۆرمی کورتی ڕاپۆرتی دوای وانە بۆ مامۆستای سەرەکی."
                            )
                        )
                    )
                ),
                HandbookTopic(
                    id = "p2_ch2_t3",
                    code = "٢.٢.٣",
                    title = "ئیتیکی دیجیتاڵی و تەندروستی دەروونی ستاف (Burnout)",
                    summary = "پاراستنی سنوورە پیشەییەکان لە سۆشیاڵ میدیا و ڕێگری لە سووتانی پیشەیی.",
                    tags = listOf("ئیتیک", "سۆشیاڵ میدیا", "Burnout"),
                    blocks = listOf(
                        ContentBlock(
                            BlockStyle.BULLETS,
                            title = "بنەماکانی ئیتیکی دیجیتاڵی",
                            items = listOf(
                                "پەیوەندی لەگەڵ قوتابی و خێزان تەنیا لە کەناڵە فەرمییەکانەوە دەبێت.",
                                "قەدەغەیە وێنە یان ڤیدیۆی منداڵ لە ئەکاونتی تایبەتدا بڵاوبکرێتەوە.",
                                "پاراستنی وێنەی شکۆمەندی قوتابخانە لە گفتوگۆی گشتیدا."
                            )
                        ),
                        ContentBlock(
                            BlockStyle.CALLOUT_ACTION,
                            title = "ڕێگری لە سووتانی پیشەیی (Burnout)",
                            body = "ڕێزگرتن لە کاتی پشوو و نەناردنی پەیامی کار لە دوای کاتی فەرمی، کەمکردنەوەی کۆبوونەوەی ناپێویست، و ئەنجامدانی چالاکی سوپاسگوزاری مانگانە بۆ ستاف."
                        )
                    )
                )
            )
        )
    )
}
