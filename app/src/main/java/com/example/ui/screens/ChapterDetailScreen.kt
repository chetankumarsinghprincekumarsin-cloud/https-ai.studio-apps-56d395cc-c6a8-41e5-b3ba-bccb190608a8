package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChapterContent
import com.example.data.model.ExamYearHelper
import com.example.data.model.StructuredAnswer
import com.example.data.pdf.HandwrittenPdfExporter
import com.example.ui.components.CopyCard
import com.example.ui.components.TagPill
import com.example.ui.components.ruledCopyPaper
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.AnswerInk
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HandwrittenAnswerStyle
import com.example.ui.theme.HandwrittenQuestionStyle
import com.example.ui.theme.MutedInk
import com.example.ui.theme.QuestionInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftWrongTint
import com.example.ui.theme.WrongInk

private val chapterSections = listOf(
    "Line-by-Line पाठ",
    "अध्याय नोट्स",
    "अलग फ़ॉर्मूला नोट्स",
    "सभी प्रश्न-उत्तर",
    "मॉडल सेट",
    "10 साल PYQ व Important",
)

@Composable
fun ChapterDetailScreen(
    chapter: ChapterContent,
    syllabusEditionLabel: String,
    handwrittenMode: Boolean,
    isGeneratingPack: Boolean,
    packError: String?,
    onToggleHandwritten: () -> Unit,
    onGenerateAiPack: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedSection by remember { mutableIntStateOf(0) }
    val pyqRange = ExamYearHelper.tenYearPyqShortRange(chapter.examYear)

    val allPdfItems = remember(chapter) {
        buildList {
            addAll(chapter.formulaNotes)
            addAll(chapter.intextQuestions)
            addAll(chapter.exerciseQuestions)
            addAll(chapter.modelSetQuestions)
            addAll(chapter.importantAndPyq.map { it.answer })
        }
    }

    // Zero popup ads while reading notes!
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (handwrittenMode) {
                    Modifier.ruledCopyPaper(lineSpacing = 28.dp, showMarginLine = true, marginOffset = 22.dp)
                } else {
                    Modifier.ruledCopyPaper(lineSpacing = 28.dp, showMarginLine = false)
                },
            )
            .safeDrawingPadding(),
    ) {
        // Top Bar
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, RuleLine),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "वापस जाएँ", tint = BrandInk)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "अध्याय ${chapter.chapterNumber}: ${chapter.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrandInk,
                                maxLines = 1,
                            )
                            Text(
                                text = "${chapter.subject} • कक्षा ${chapter.classLevel} • $syllabusEditionLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedInk,
                                maxLines = 1,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            HandwrittenPdfExporter.exportAndShare(
                                context = context,
                                title = "Vidya Path - ${chapter.title}",
                                subtitle = "${chapter.subject} • कक्षा ${chapter.classLevel} • ${chapter.examYear}",
                                items = allPdfItems,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCta),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp).testTag("chapter_download_pdf_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "PDF डाउनलोड", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", color = CardSurface, style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Handwritten Copy Mode Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, tint = AnswerInk, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Handwritten कॉपी मोड (Kalam • नीली स्याही)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (handwrittenMode) AnswerInk else BrandInk,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Switch(
                        checked = handwrittenMode,
                        onCheckedChange = { onToggleHandwritten() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CardSurface,
                            checkedTrackColor = AnswerInk,
                        ),
                        modifier = Modifier.testTag("chapter_handwritten_toggle"),
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    items(chapterSections.indices.toList()) { idx ->
                        val active = idx == selectedSection
                        FilterChip(
                            selected = active,
                            onClick = { selectedSection = idx },
                            label = { Text(chapterSections[idx]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandInk,
                                selectedLabelColor = CardSurface,
                                containerColor = BgPaper,
                                labelColor = BrandInk,
                            ),
                            modifier = Modifier.height(48.dp).testTag("chapter_tab_$idx"),
                        )
                    }
                }
            }
        }

        // Scrollable Ruled Notebook Content
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = if (handwrittenMode) 32.dp else 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1-Tap AI Full Chapter Pack Generator
                item {
                    CopyCard(containerColor = SoftInkTint, borderColor = BrandInk.copy(alpha = 0.25f)) {
                        Text(
                            text = "AI ऑटो-अपडेट: पूरा अध्याय पैक (${chapter.examYear} पैटर्न)",
                            style = MaterialTheme.typography.labelLarge.copy(color = BrandInk, fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Line-by-Line पाठ + नोट्स + अलग Formula शीट + सभी प्रकार के प्रश्न-उत्तर + मॉडल सेट + 10 साल PYQ ($pyqRange)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onGenerateAiPack,
                            enabled = !isGeneratingPack,
                            border = BorderStroke(1.dp, AccentBudh),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("chapter_generate_ai_pack_button"),
                        ) {
                            if (isGeneratingPack) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AccentBudh)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI पूरा अध्याय पैक तैयार कर रहा है...", color = AccentBudh)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentBudh, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI से पूरा अध्याय पैक लाएँ", color = AccentBudh, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (packError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(color = SoftWrongTint, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(packError, color = WrongInk, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }

                when (selectedSection) {
                    0 -> items(chapter.lineByLineText) { line ->
                        CopyCard(
                            containerColor = if (handwrittenMode) BgPaper.copy(alpha = 0.85f) else CardSurface,
                            borderColor = RuleLine,
                        ) {
                            Text(
                                text = line,
                                style = if (handwrittenMode) HandwrittenAnswerStyle else MaterialTheme.typography.bodyLarge,
                                color = if (handwrittenMode) AnswerInk else QuestionInk,
                            )
                        }
                    }

                    1 -> items(chapter.simpleExplanation) { line ->
                        CopyCard(
                            containerColor = SoftBudhTint.copy(alpha = 0.65f),
                            borderColor = AccentBudh.copy(alpha = 0.3f),
                        ) {
                            Text(
                                text = line,
                                style = if (handwrittenMode) HandwrittenAnswerStyle else MaterialTheme.typography.bodyLarge,
                                color = if (handwrittenMode) AnswerInk else BrandInk,
                            )
                        }
                    }

                    2 -> {
                        // Dedicated Separate Notes Formulation / Formula Sheet + Separate PDF Export
                        item {
                            Button(
                                onClick = {
                                    HandwrittenPdfExporter.exportAndShare(
                                        context = context,
                                        title = "Formula Sheet - ${chapter.title}",
                                        subtitle = "Vidya Path Notes Formulation • कक्षा ${chapter.classLevel}",
                                        items = chapter.formulaNotes.ifEmpty { chapter.exerciseQuestions.take(1) },
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBudh),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("formula_download_pdf_button"),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("अलग Formula व Notes Formulation PDF डाउनलोड करें", color = CardSurface)
                            }
                        }
                        items(chapter.formulaNotes) { formula ->
                            StructuredAnswerCard(formula, handwrittenMode)
                        }
                    }

                    3 -> {
                        items(chapter.intextQuestions) { ans ->
                            StructuredAnswerCard(ans, handwrittenMode)
                        }
                        items(chapter.exerciseQuestions) { ans ->
                            StructuredAnswerCard(ans, handwrittenMode)
                        }
                    }

                    4 -> items(chapter.modelSetQuestions) { ans ->
                        StructuredAnswerCard(ans, handwrittenMode)
                    }

                    else -> items(chapter.importantAndPyq) { pyq ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TagPill(
                                    text = "10 साल ($pyqRange) में ${pyq.askedCountLast10Years} बार",
                                    containerColor = SoftCtaTint,
                                    contentColor = AccentCta,
                                )
                                TagPill(
                                    text = "${pyq.expectedMarks} अंक",
                                    containerColor = SoftInkTint,
                                    contentColor = BrandInk,
                                )
                            }
                            StructuredAnswerCard(pyq.answer, handwrittenMode)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StructuredAnswerCard(
    item: StructuredAnswer,
    handwrittenMode: Boolean,
    modifier: Modifier = Modifier,
) {
    CopyCard(
        modifier = modifier,
        containerColor = if (handwrittenMode) BgPaper.copy(alpha = 0.8f) else CardSurface,
        borderColor = RuleLine,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TagPill(item.sectionType, SoftInkTint, BrandInk)
            if (item.marks > 0) {
                TagPill("${item.marks} अंक", SoftCtaTint, AccentCta)
            } else {
                TagPill("Revision Sheet", SoftBudhTint, AccentBudh)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "प्र. ${item.question}",
            style = if (handwrittenMode) HandwrittenQuestionStyle else MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = QuestionInk,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "उत्तर: ${item.directAnswer}",
            style = if (handwrittenMode) HandwrittenAnswerStyle else MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = AnswerInk,
        )
        if (item.bulletPoints.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            item.bulletPoints.forEach { bp ->
                Text(
                    text = "• $bp",
                    style = if (handwrittenMode) HandwrittenAnswerStyle else MaterialTheme.typography.bodyMedium,
                    color = AnswerInk,
                    modifier = Modifier.padding(start = 6.dp, top = 2.dp),
                )
            }
        }
        if (item.formulaOrExample.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SoftBudhTint,
                border = BorderStroke(0.5.dp, AccentBudh.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = item.formulaOrExample,
                    style = if (handwrittenMode) HandwrittenAnswerStyle.copy(color = AccentBudh) else MaterialTheme.typography.bodySmall.copy(
                        color = AccentBudh,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
        if (item.keywords.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(item.keywords) { kw ->
                    TagPill(text = "#$kw", containerColor = SoftCtaTint, contentColor = AccentCta)
                }
            }
        }
    }
}
