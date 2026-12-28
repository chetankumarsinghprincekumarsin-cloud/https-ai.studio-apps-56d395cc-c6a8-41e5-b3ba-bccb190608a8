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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Board
import com.example.data.model.ExamYearHelper
import com.example.data.model.GuessQuestion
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
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftWrongTint
import com.example.ui.theme.WrongInk

@Composable
fun GuessSheetScreen(
    board: Board,
    classLevel: Int,
    subject: String,
    questions: List<GuessQuestion>,
    handwrittenMode: Boolean,
    isGenerating: Boolean,
    errorMessage: String?,
    onToggleHandwritten: () -> Unit,
    onGenerateAi: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val examYear = ExamYearHelper.currentTargetExamYear()
    val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ruledCopyPaper(lineSpacing = 28.dp, showMarginLine = handwrittenMode, marginOffset = 22.dp)
            .safeDrawingPadding(),
    ) {
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, RuleLine),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("guess_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "वापस जाएँ", tint = BrandInk)
                        }
                        Column {
                            Text("AI Combined Guess Paper ($examYear)", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                            Text(
                                text = "${board.shortLabel} • कक्षा $classLevel • $subject",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            HandwrittenPdfExporter.exportAndShare(
                                context = context,
                                title = "Vidya Path Guess Paper $examYear ($subject)",
                                subtitle = "${board.fullHindiLabel} • 10 साल PYQ ($pyqRange) + मॉडल सेट",
                                items = questions.map { it.answer },
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCta),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp).testTag("guess_download_pdf_button"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "PDF डाउनलोड", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", color = CardSurface)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Handwritten कॉपी मोड (Kalam फ़ॉन्ट)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (handwrittenMode) AnswerInk else BrandInk,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Switch(
                        checked = handwrittenMode,
                        onCheckedChange = { onToggleHandwritten() },
                        colors = SwitchDefaults.colors(checkedThumbColor = CardSurface, checkedTrackColor = AnswerInk),
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = if (handwrittenMode) 32.dp else 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    CopyCard(containerColor = SoftInkTint, borderColor = BrandInk.copy(alpha = 0.2f)) {
                        Text(
                            text = "${board.fullHindiLabel} — ऑटो वार्षिक पैटर्न ($examYear)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandInk,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "पिछले 10 साल PYQ ($pyqRange) + मॉडल सेट + Important प्रश्न मिलाकर हर साल नए पैटर्न अनुसार स्वतः तैयार।",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandInk,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onGenerateAi,
                            enabled = !isGenerating,
                            border = BorderStroke(1.dp, AccentBudh),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("guess_generate_ai_button"),
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = AccentBudh)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI से 10 साल PYQ + मॉडल सेट विश्लेषण जारी...", color = AccentBudh)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AccentBudh, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI से नया $examYear गेस पेपर बनाएँ", color = AccentBudh, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(color = SoftWrongTint, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(errorMessage, color = WrongInk, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                }

                items(questions, key = { it.id }) { gq ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TagPill(
                                text = "10 साल ($pyqRange) में ${gq.askedCountLast10Years} बार",
                                containerColor = SoftCtaTint,
                                contentColor = AccentCta,
                            )
                            TagPill(
                                text = "${gq.expectedMarks} अंक",
                                containerColor = SoftBudhTint,
                                contentColor = AccentBudh,
                            )
                        }
                        TagPill(
                            text = "स्रोत: ${gq.sourceTag}",
                            containerColor = SoftInkTint,
                            contentColor = BrandInk,
                        )
                        if (gq.options.isNotEmpty()) {
                            CopyCard(containerColor = BgPaper) {
                                Text(gq.sectionName, style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(gq.questionText, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                gq.options.forEachIndexed { idx, opt ->
                                    val prefix = ('A' + idx)
                                    val isRight = idx == gq.correctOptionIndex
                                    Text(
                                        text = "($prefix) $opt" + if (isRight) "  ✓" else "",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isRight) AccentBudh else BrandInk,
                                            fontWeight = if (isRight) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                    )
                                }
                            }
                        }
                        StructuredAnswerCard(gq.answer, handwrittenMode)
                    }
                }
            }
        }
    }
}
