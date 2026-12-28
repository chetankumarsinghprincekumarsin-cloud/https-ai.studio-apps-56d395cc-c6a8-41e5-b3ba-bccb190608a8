package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TestAnswerEntity
import com.example.data.model.StudyTest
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
import com.example.ui.theme.QuestionInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftWrongTint
import com.example.ui.theme.WrongInk

/**
 * Active Test Player — ZERO popup ads, ZERO Submit lock required!
 * Every answer is auto-saved & auto-scored immediately to local Room DB.
 */
@Composable
fun TestPlayerScreen(
    test: StudyTest,
    answers: Map<String, TestAnswerEntity>,
    onSelectMcq: (questionId: String, optionIdx: Int) -> Unit,
    onEditWritten: (questionId: String, text: String) -> Unit,
    onViewResultAnytime: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val answeredCount = answers.values.count { it.selectedOptionIndex >= 0 || it.writtenAnswer.isNotBlank() }
    val liveMarks = answers.values.sumOf { it.marksAwarded }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ruledCopyPaper(lineSpacing = 28.dp, showMarginLine = false)
            .safeDrawingPadding(),
    ) {
        Surface(color = CardSurface, border = BorderStroke(1.dp, RuleLine), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("test_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "वापस जाएँ", tint = BrandInk)
                        }
                        Column {
                            Text("${test.testNumber} • ${test.subject}", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                            Text(
                                text = "ऑटो-सेव चालू • $answeredCount/${test.questions.size} हल • अंक: $liveMarks/${test.totalMarks}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentBudh,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Always-visible button to check private result WITHOUT locking or submitting the test
                Button(
                    onClick = onViewResultAnytime,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBudh),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(48.dp).testTag("player_view_result_button"),
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("रिज़ल्ट और उत्तर देखें (टेस्ट लॉक नहीं होगा)", color = CardSurface)
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(test.questions, key = { _, q -> q.id }) { idx, q ->
                    val saved = answers[q.id]
                    CopyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TagPill("प्रश्न ${idx + 1}", SoftInkTint, BrandInk)
                            TagPill("${q.marks} अंक", SoftCtaTint, AccentCta)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = QuestionInk)
                        Spacer(modifier = Modifier.height(10.dp))

                        if (q.isWritten) {
                            OutlinedTextField(
                                value = saved?.writtenAnswer.orEmpty(),
                                onValueChange = { onEditWritten(q.id, it) },
                                label = { Text("अपना उत्तर लिखें (तुरंत ऑटो-सेव होगा)") },
                                minLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AnswerInk,
                                    unfocusedBorderColor = RuleLine,
                                    focusedContainerColor = BgPaper,
                                    unfocusedContainerColor = BgPaper,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("written_input_${q.id}"),
                            )
                        } else {
                            q.options.forEachIndexed { optIdx, optText ->
                                val selected = saved?.selectedOptionIndex == optIdx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) SoftInkTint else BgPaper,
                                    border = BorderStroke(1.dp, if (selected) BrandInk else RuleLine),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectMcq(q.id, optIdx) }
                                        .testTag("option_${q.id}_$optIdx"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onSelectMcq(q.id, optIdx) },
                                            colors = RadioButtonDefaults.colors(selectedColor = BrandInk),
                                        )
                                        Text(
                                            text = optText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (selected) BrandInk else QuestionInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(18.dp)) }
            }
        }
    }
}

/**
 * Private Result Card — STRICT PRIVACY RULE:
 * Displays ONLY study_name snapshot, test_number, subject, marks, correct/wrong counts, and explanations.
 * NEVER displays real_name or phone_number!
 */
@Composable
fun PrivateTestResultScreen(
    test: StudyTest,
    studyNameSnapshot: String,
    answers: Map<String, TestAnswerEntity>,
    onContinueTest: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val correct = answers.values.count { it.isCorrect }
    val wrong = answers.values.count { (it.selectedOptionIndex >= 0 || it.writtenAnswer.isNotBlank()) && !it.isCorrect }
    val marks = answers.values.sumOf { it.marksAwarded }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .ruledCopyPaper(lineSpacing = 28.dp, showMarginLine = true, marginOffset = 22.dp)
            .safeDrawingPadding(),
    ) {
        Surface(color = CardSurface, border = BorderStroke(1.dp, RuleLine), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("result_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "वापस जाएँ", tint = BrandInk)
                    }
                    Text("निजी रिज़ल्ट कार्ड", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                }
                TagPill("पूरी तरह निजी", SoftBudhTint, AccentBudh)
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 32.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    CopyCard(containerColor = CardSurface, borderColor = AccentBudh.copy(alpha = 0.45f)) {
                        Text(
                            text = "विद्यार्थी (Study Name): $studyNameSnapshot",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BrandInk,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${test.testNumber} • विषय: ${test.subject}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ScoreStat("प्राप्त अंक", "$marks / ${test.totalMarks}", BrandInk)
                            ScoreStat("सही उत्तर", "$correct", AccentBudh)
                            ScoreStat("गलत उत्तर", "$wrong", WrongInk)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onContinueTest,
                            border = BorderStroke(1.dp, BrandInk),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_continue_test_button"),
                        ) {
                            Text("वापस जाकर बचे हुए सवाल पूरे करें", color = BrandInk)
                        }
                    }
                }

                itemsIndexed(test.questions, key = { _, q -> q.id }) { idx, q ->
                    val ans = answers[q.id]
                    val attempted = ans != null && (ans.selectedOptionIndex >= 0 || ans.writtenAnswer.isNotBlank())
                    val isRight = ans?.isCorrect == true

                    CopyCard(
                        containerColor = when {
                            !attempted -> BgPaper
                            isRight -> SoftBudhTint.copy(alpha = 0.7f)
                            else -> SoftWrongTint.copy(alpha = 0.7f)
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("प्र. ${idx + 1}: ${q.prompt}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (attempted) {
                                Icon(
                                    imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = if (isRight) "सही" else "गलत",
                                    tint = if (isRight) AccentBudh else WrongInk,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (!q.isWritten) {
                            Text(
                                text = "सही उत्तर: ${q.options.getOrNull(q.correctIndex).orEmpty()}",
                                style = MaterialTheme.typography.bodySmall.copy(color = AccentBudh, fontWeight = FontWeight.Bold),
                            )
                        } else {
                            Text(
                                text = "आदर्श उत्तर: ${q.referenceAnswer}",
                                style = MaterialTheme.typography.bodySmall.copy(color = AnswerInk, fontWeight = FontWeight.Medium),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "व्याख्या: ${q.explanationHindi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AnswerInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedInk)
    }
}
