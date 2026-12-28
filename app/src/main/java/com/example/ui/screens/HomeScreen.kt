package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProfileEntity
import com.example.data.local.TestAttemptEntity
import com.example.data.model.AppTab
import com.example.data.model.Board
import com.example.data.model.ExamYearHelper
import com.example.data.model.PlanPricing
import com.example.data.model.StudyTest
import com.example.data.model.SyllabusEdition
import com.example.data.repository.NcertSeedCatalog
import com.example.ui.components.CopyCard
import com.example.ui.components.FamilySafeBannerAdSlot
import com.example.ui.components.OfficialPortalsCard
import com.example.ui.components.SyllabusEditionBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepBlueHighlight
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftPaperTint
import com.example.ui.theme.SoftYellowBorder
import com.example.ui.theme.SoftYellowTint

@Composable
fun HomeScreen(
    profile: ProfileEntity,
    edition: SyllabusEdition,
    isPaidActive: Boolean,
    attempts: List<TestAttemptEntity>,
    onNavigateTab: (AppTab) -> Unit,
    onOpenGuessSheet: () -> Unit,
    onOpenAiDoubt: () -> Unit,
    onOpenFirstChapter: () -> Unit,
    onViewTestResult: (StudyTest) -> Unit,
    onResumeTest: (StudyTest) -> Unit,
) {
    val board = Board.fromCode(profile.boardCode)
    val tests = NcertSeedCatalog.testsFor(board, profile.classLevel)
    val completedCount = attempts.count { it.status == "completed" }
    val progressFraction = (completedCount.toFloat() / tests.size.coerceAtLeast(1)).coerceIn(0f, 1f)
    val targetExamYear = ExamYearHelper.currentTargetExamYear()
    val yearlyPrice = PlanPricing.priceForClass(profile.classLevel)
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_study_desk_hero) else null

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Deep Blue + Light Yellow + White Welcome Home Panel
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BrandInk,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth().testTag("home_welcome_panel"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BrandInk, DeepBlueHighlight),
                                ),
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SoftYellowTint),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = "Vidya Path",
                                        tint = BrandInk,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Vidya Path",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = CardSurface,
                                    )
                                    Text(
                                        text = "नमस्ते, ${profile.studyName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftYellowTint,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isPaidActive) SoftBudhTint else SoftYellowTint,
                            ) {
                                Text(
                                    text = if (isPaidActive) "Paid सक्रिय" else "परीक्षा $targetExamYear",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPaidActive) AccentBudh else BrandInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        // Compact white & yellow info strip inside deep-blue header panel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HomeStatChip(
                                label = "${board.code} • कक्षा ${profile.classLevel}",
                                sub = "हिंदी मीडियम",
                                modifier = Modifier.weight(1.2f),
                            )
                            HomeStatChip(
                                label = "$completedCount / ${tests.size}",
                                sub = "पूर्ण टेस्ट",
                                modifier = Modifier.weight(0.9f),
                            )
                            HomeStatChip(
                                label = "10 साल",
                                sub = "PYQ व गेस",
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                    }
                }
            }

            // 2. Clean White Editorial Study Hero Card with soft light-yellow gradient scrim
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SoftYellowBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box {
                        AsyncImage(
                            model = R.drawable.img_study_desk_hero,
                            contentDescription = "Vidya Path अध्ययन बैनर",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.2f),
                        )
                        // Soft white & light-yellow readability scrim on the left side
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to CardSurface.copy(alpha = 0.96f),
                                        0.52f to SoftPaperTint.copy(alpha = 0.88f),
                                        1f to Color.Transparent,
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.66f)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SyllabusEditionBadge(edition.code, examYear = targetExamYear)
                            Text(
                                text = "शांत पढ़ाई,\nकॉपी-स्टाइल नोट्स के साथ",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandInk,
                            )
                            Button(
                                onClick = onOpenFirstChapter,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandInk, contentColor = CardSurface),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.height(48.dp).testTag("home_continue_chapter_button"),
                            ) {
                                Text("पढ़ाई जारी रखें", color = CardSurface, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // 3. Home Panel 2×2 Quick Actions Grid (Light Yellow, Soft Blue & White)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "त्वरित अध्ययन पैनल",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandInk,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickPanelCard(
                            title = "$targetExamYear गेस पेपर",
                            subtitle = "10 साल PYQ (${ExamYearHelper.tenYearPyqShortRange(targetExamYear)}) + मॉडल सेट",
                            icon = Icons.Rounded.Star,
                            containerColor = SoftYellowTint,
                            borderColor = SoftYellowBorder,
                            iconBg = CardSurface,
                            iconTint = BrandInk,
                            modifier = Modifier.weight(1f).testTag("home_guess_sheet_card"),
                            onClick = onOpenGuessSheet,
                        )
                        QuickPanelCard(
                            title = "AI डाउट सॉल्वर",
                            subtitle = "आसान हिंदी में तुरंत कॉपी-स्टाइल हल",
                            icon = Icons.Rounded.AutoAwesome,
                            containerColor = SoftInkTint,
                            borderColor = BrandInk.copy(alpha = 0.2f),
                            iconBg = CardSurface,
                            iconTint = BrandInk,
                            modifier = Modifier.weight(1f).testTag("home_ai_doubt_card"),
                            onClick = onOpenAiDoubt,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QuickPanelCard(
                            title = "नोट्स व अध्याय",
                            subtitle = "Line-by-Line पाठ, फ़ॉर्मूला व प्रश्न-उत्तर",
                            icon = Icons.Rounded.MenuBook,
                            containerColor = CardSurface,
                            borderColor = RuleLine,
                            iconBg = SoftYellowTint,
                            iconTint = BrandInk,
                            modifier = Modifier.weight(1f).testTag("home_notes_card"),
                            onClick = { onNavigateTab(AppTab.NOTES) },
                        )
                        QuickPanelCard(
                            title = if (isPaidActive) "प्रोफाइल व रसीद" else "प्लान व UPI",
                            subtitle = if (isPaidActive) "आपका वार्षिक प्लान सक्रिय है" else "₹$yearlyPrice/साल • सीधा UPI अनलॉक",
                            icon = Icons.Rounded.WorkspacePremium,
                            containerColor = CardSurface,
                            borderColor = BrandInk.copy(alpha = 0.2f),
                            iconBg = SoftInkTint,
                            iconTint = BrandInk,
                            modifier = Modifier.weight(1f).testTag("home_plan_card"),
                            onClick = { onNavigateTab(AppTab.PROFILE) },
                        )
                    }
                }
            }

            // 4. Progress & Board Readiness Card (White + Light Yellow track)
            item {
                CopyCard(
                    containerColor = CardSurface,
                    borderColor = SoftYellowBorder,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandInk, modifier = Modifier.size(20.dp))
                            Text("मेरी निजी प्रगति (कोई रैंक लिस्ट नहीं)", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                        }
                        TagPill(
                            text = "$completedCount / ${tests.size} टेस्ट",
                            containerColor = SoftYellowTint,
                            contentColor = BrandInk,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                        color = BrandInk,
                        trackColor = SoftYellowTint,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "बोर्ड पैटर्न $targetExamYear: ${board.examPatternSummary}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk,
                    )
                }
            }

            // 5. My Tests Snapshot (White Card + Light Yellow Test Box)
            item {
                CopyCard(
                    containerColor = CardSurface,
                    borderColor = RuleLine,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, tint = BrandInk, modifier = Modifier.size(20.dp))
                            Text("मेरे टेस्ट (ऑटो-सेव)", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                        }
                        TagPill("निजी स्कोरिंग", SoftInkTint, BrandInk)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val firstTest = tests.first()
                    val firstAttempt = attempts.firstOrNull { it.testId == firstTest.id }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftPaperTint,
                        border = BorderStroke(1.dp, SoftYellowBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${firstTest.testNumber} • ${firstTest.subject}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandInk,
                                )
                                TagPill(
                                    text = if (firstAttempt?.status == "completed") "पूर्ण" else "जारी रखें",
                                    containerColor = if (firstAttempt?.status == "completed") SoftBudhTint else CardSurface,
                                    contentColor = if (firstAttempt?.status == "completed") AccentBudh else BrandInk,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = firstTest.title + (firstAttempt?.let { " • अंक: ${it.obtainedMarks}/${it.totalMarks}" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onResumeTest(firstTest) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Text("टेस्ट खोलें", color = CardSurface, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onViewTestResult(firstTest) },
                                    border = BorderStroke(1.dp, BrandInk),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.25f).height(48.dp).testTag("home_view_result_button"),
                                ) {
                                    Text("रिज़ल्ट और उत्तर देखें", color = BrandInk, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 6. Handwritten Copy Mode Banner (White + Yellow Icon Badge)
            item {
                CopyCard(
                    onClick = { onNavigateTab(AppTab.NOTES) },
                    containerColor = CardSurface,
                    borderColor = SoftYellowBorder,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SoftYellowTint,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = BrandInk)
                                }
                            }
                            Column {
                                Text("Handwritten कॉपी मोड व PDF", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                                Text(
                                    text = "Kalam फ़ॉन्ट, नीली स्याही और हल्के पीले लाइन वाले नोट्स",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk,
                                )
                            }
                        }
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrandInk)
                    }
                }
            }

            // 7. Official NCERT & Board Links (BSEB, UPMSP, MPBSE)
            item {
                OfficialPortalsCard(activeBoardCode = board.code)
            }

            // 8. Bottom Family-Safe Banner Ad ONLY for Unpaid users
            if (!isPaidActive) {
                item {
                    FamilySafeBannerAdSlot(onUpgradeClick = { onNavigateTab(AppTab.PROFILE) })
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun HomeStatChip(
    label: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, SoftYellowTint.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CardSurface,
                maxLines = 1,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = SoftYellowTint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun QuickPanelCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    CopyCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = iconBg,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = BrandInk,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MutedInk,
            minLines = 2,
            maxLines = 2,
        )
    }
}
