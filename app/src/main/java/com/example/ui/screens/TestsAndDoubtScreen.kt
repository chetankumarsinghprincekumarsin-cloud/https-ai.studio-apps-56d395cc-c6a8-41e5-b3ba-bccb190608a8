package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DoubtCacheEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.TestAttemptEntity
import com.example.data.model.Board
import com.example.data.model.StudyTest
import com.example.data.model.SyllabusEdition
import com.example.data.repository.NcertSeedCatalog
import com.example.ui.DoubtUiState
import com.example.ui.components.CopyCard
import com.example.ui.components.LockStatusBadge
import com.example.ui.components.TagPill
import com.example.ui.components.ruledCopyPaper
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.AnswerInk
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HandwrittenAnswerStyle
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftWrongTint
import com.example.ui.theme.WrongInk

@Composable
fun TestsAndDoubtScreen(
    profile: ProfileEntity,
    edition: SyllabusEdition,
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    attempts: List<TestAttemptEntity>,
    isUnlocked: (String, Boolean) -> Boolean,
    onOpenTest: (StudyTest) -> Unit,
    onViewResult: (StudyTest) -> Unit,
    doubtState: DoubtUiState,
    doubtCooldownSeconds: Int,
    doubtHistory: List<DoubtCacheEntity>,
    onAskDoubt: (String) -> Unit,
) {
    val board = Board.fromCode(profile.boardCode)
    val tests = NcertSeedCatalog.testsFor(board, profile.classLevel)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("टेस्ट व AI डाउट सॉल्वर", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "पूरी तरह निजी स्कोरिंग — कोई रैंक लिस्ट या तुलना नहीं",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk,
                )
                Spacer(modifier = Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = subTab == 0,
                        onClick = { onSelectSubTab(0) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BrandInk,
                            activeContentColor = CardSurface,
                            inactiveContainerColor = CardSurface,
                            inactiveContentColor = BrandInk,
                        ),
                        modifier = Modifier.height(48.dp).testTag("subtab_tests"),
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("मेरे टेस्ट")
                    }
                    SegmentedButton(
                        selected = subTab == 1,
                        onClick = { onSelectSubTab(1) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BrandInk,
                            activeContentColor = CardSurface,
                            inactiveContainerColor = CardSurface,
                            inactiveContentColor = BrandInk,
                        ),
                        modifier = Modifier.height(48.dp).testTag("subtab_ai_doubt"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI डाउट")
                    }
                }
            }

            if (subTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(tests, key = { it.id }) { test ->
                        val attempt = attempts.firstOrNull { it.testId == test.id }
                        val unlocked = isUnlocked(test.id, test.isFreeDefault)
                        CopyCard(modifier = Modifier.testTag("test_card_${test.testNumber}")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TagPill(test.testNumber, SoftInkTint, BrandInk)
                                    TagPill(test.kind.labelHindi, SoftCtaTint, AccentCta)
                                }
                                LockStatusBadge(
                                    isUnlocked = unlocked,
                                    label = if (unlocked) {
                                        if (attempt?.status == "completed") "पूर्ण" else if (attempt != null) "जारी" else "उपलब्ध"
                                    } else {
                                        "लॉक"
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(test.title, style = MaterialTheme.typography.titleMedium, color = BrandInk)
                            Text(
                                text = "${test.subject} • ${test.monthLabel} • कुल ${test.totalMarks} अंक",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk,
                            )
                            if (attempt != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SoftBudhTint,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "ऑटो-सेव प्रगति: ${attempt.answeredCount}/${test.questions.size} प्रश्न • प्राप्त अंक: ${attempt.obtainedMarks}/${attempt.totalMarks} • सही: ${attempt.correctCount}, गलत: ${attempt.wrongCount}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = AccentBudh, fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(8.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenTest(test) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("open_test_${test.id}"),
                                ) {
                                    Text(if (attempt != null) "आगे जारी रखें" else "टेस्ट शुरू करें", color = CardSurface)
                                }
                                OutlinedButton(
                                    onClick = { onViewResult(test) },
                                    border = BorderStroke(1.dp, AccentBudh),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.25f).height(48.dp).testTag("view_result_${test.id}"),
                                ) {
                                    Text("रिज़ल्ट और उत्तर देखें", color = AccentBudh, maxLines = 1)
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                }
            } else {
                AiDoubtPane(
                    board = board,
                    classLevel = profile.classLevel,
                    edition = edition,
                    doubtState = doubtState,
                    cooldownSeconds = doubtCooldownSeconds,
                    history = doubtHistory,
                    onAskDoubt = onAskDoubt,
                )
            }
        }
    }
}

@Composable
private fun AiDoubtPane(
    board: Board,
    classLevel: Int,
    edition: SyllabusEdition,
    doubtState: DoubtUiState,
    cooldownSeconds: Int,
    history: List<DoubtCacheEntity>,
    onAskDoubt: (String) -> Unit,
) {
    var question by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CopyCard(containerColor = SoftInkTint, borderColor = BrandInk.copy(alpha = 0.2f)) {
                Text("अपना NCERT डाउट हिंदी में पूछें", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                Text(
                    text = "${board.shortLabel} • कक्षा $classLevel • ${edition.labelHindi} (कोई दैनिक गिनती सीमा नहीं)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("जैसे: ओम का नियम और सूत्र सरल भाषा में समझाएँ") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandInk,
                        unfocusedBorderColor = RuleLine,
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_doubt_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onAskDoubt(question) },
                    enabled = cooldownSeconds == 0 && doubtState !is DoubtUiState.Loading && doubtState !is DoubtUiState.Streaming,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCta),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ai_doubt_ask_button"),
                ) {
                    if (doubtState is DoubtUiState.Loading || doubtState is DoubtUiState.Streaming) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CardSurface, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("हल तैयार हो रहा है...", color = CardSurface)
                    } else if (cooldownSeconds > 0) {
                        Text("कृपया $cooldownSeconds सेकंड प्रतीक्षा करें...", color = CardSurface)
                    } else {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("सरल हिंदी में हल पाएँ", color = CardSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        when (doubtState) {
            is DoubtUiState.Streaming -> item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RuleLine),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.ruledCopyPaper(lineSpacing = 26.dp, showMarginLine = true, marginOffset = 18.dp)
                            .padding(start = 26.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                    ) {
                        TagPill("AI शिक्षक लिख रहे हैं...", SoftBudhTint, AccentBudh)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(doubtState.text, style = HandwrittenAnswerStyle, color = AnswerInk)
                    }
                }
            }

            is DoubtUiState.Success -> item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RuleLine),
                    modifier = Modifier.fillMaxWidth().testTag("ai_doubt_answer_card"),
                ) {
                    Column(
                        modifier = Modifier.ruledCopyPaper(lineSpacing = 26.dp, showMarginLine = true, marginOffset = 18.dp)
                            .padding(start = 26.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagPill(
                                text = if (doubtState.provider == "cache") "Cache से तुरंत हल" else "AI सत्यापित हल",
                                containerColor = SoftBudhTint,
                                contentColor = AccentBudh,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("प्र. ${doubtState.question}", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(doubtState.answer, style = HandwrittenAnswerStyle, color = AnswerInk)
                    }
                }
            }

            is DoubtUiState.Error -> item {
                Surface(color = SoftWrongTint, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(doubtState.message, color = WrongInk, modifier = Modifier.padding(12.dp))
                }
            }

            else -> Unit
        }

        if (history.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = MutedInk, modifier = Modifier.size(18.dp))
                    Text("पहले पूछे गए डाउट (doubt_cache)", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                }
            }
            items(history, key = { it.normalizedKey }) { item ->
                CopyCard(
                    onClick = { question = item.questionText; onAskDoubt(item.questionText) },
                    containerColor = BgPaper,
                ) {
                    Text(item.questionText, style = MaterialTheme.typography.titleSmall, color = BrandInk)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.answerText.take(120) + "...", style = MaterialTheme.typography.bodySmall, color = AnswerInk)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
