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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ProfileEntity
import com.example.data.model.Board
import com.example.data.model.ChapterContent
import com.example.data.model.ExamYearHelper
import com.example.data.model.SyllabusEdition
import com.example.data.repository.NcertSeedCatalog
import com.example.ui.components.CopyCard
import com.example.ui.components.FamilySafeBannerAdSlot
import com.example.ui.components.FamilySafeNativeAdCard
import com.example.ui.components.LockStatusBadge
import com.example.ui.components.OfficialPortalsCard
import com.example.ui.components.SyllabusEditionBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint

@Composable
fun NotesAndGuessScreen(
    profile: ProfileEntity,
    edition: SyllabusEdition,
    selectedSubject: String,
    isPaidActive: Boolean,
    isUnlocked: (String, Boolean) -> Boolean,
    remainingHours: (String) -> Int,
    onSelectSubject: (String) -> Unit,
    onOpenChapter: (ChapterContent) -> Unit,
    onOpenGuessSheet: () -> Unit,
    onUpgradeClick: () -> Unit,
) {
    val board = Board.fromCode(profile.boardCode)
    val subjects = NcertSeedCatalog.subjectsForClass(profile.classLevel)
    val chapters = NcertSeedCatalog.chaptersFor(profile.classLevel, selectedSubject)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("नोट्स व 2027 गेस शीट", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${board.shortLabel} • कक्षा ${profile.classLevel} • हिंदी मीडियम",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedInk,
                        )
                    }
                    SyllabusEditionBadge(edition.code, examYear = 2027)
                }
            }

            // Subject Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects) { subject ->
                        val active = subject == selectedSubject
                        FilterChip(
                            selected = active,
                            onClick = { onSelectSubject(subject) },
                            label = { Text(subject) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandInk,
                                selectedLabelColor = CardSurface,
                                containerColor = CardSurface,
                                labelColor = BrandInk,
                            ),
                            modifier = Modifier.height(48.dp).testTag("subject_chip_$subject"),
                        )
                    }
                }
            }

            // Combined Guess Paper (ALL classes 5-12: 10-Year PYQ + Model Set + Important)
            item {
                val yr = ExamYearHelper.currentTargetExamYear()
                val pyqRange = ExamYearHelper.tenYearPyqShortRange(yr)
                CopyCard(
                    onClick = onOpenGuessSheet,
                    containerColor = SoftCtaTint,
                    borderColor = AccentCta.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("notes_open_guess_sheet_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = AccentCta, modifier = Modifier.size(22.dp))
                            TagPill(
                                text = "वार्षिक $yr • 10 साल PYQ ($pyqRange)",
                                containerColor = CardSurface,
                                contentColor = AccentCta,
                            )
                        }
                        TagPill("Auto पैटर्न", SoftBudhTint, AccentBudh)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$selectedSubject — AI Combined Guess Paper",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandInk,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "मॉडल सेट + 10 साल PYQ + Important प्रश्न मिलाकर हर साल नए बोर्ड पैटर्न अनुसार",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenGuessSheet,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCta),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("open_guess_sheet_button"),
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Handwritten गेस पेपर खोलें", color = CardSurface)
                    }
                }
            }

            item {
                Text(
                    text = "अध्याय सूची ($selectedSubject)",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandInk,
                )
            }

            itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                val unlocked = isUnlocked(chapter.id, chapter.isFreeDefault)
                val hoursLeft = remainingHours(chapter.id)
                val statusLabel = when {
                    chapter.isFreeDefault -> "मुफ्त अध्याय"
                    isPaidActive -> "Paid अनलॉक"
                    hoursLeft > 0 -> "${hoursLeft}h अनलॉक"
                    unlocked -> "रेफरल अनलॉक"
                    else -> "लॉक"
                }

                CopyCard(
                    onClick = { onOpenChapter(chapter) },
                    modifier = Modifier.testTag("chapter_card_${chapter.chapterNumber}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (unlocked) SoftInkTint else BgPaper,
                                border = BorderStroke(1.dp, RuleLine),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${chapter.chapterNumber}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrandInk,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandInk,
                                )
                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk,
                                    maxLines = 2,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LockStatusBadge(isUnlocked = unlocked, label = statusLabel)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagPill("Line-by-Line", BgPaper, MutedInk)
                            TagPill("Formula", SoftBudhTint, AccentBudh)
                            TagPill("10Yr PYQ", BgPaper, MutedInk)
                            TagPill("PDF", SoftInkTint, BrandInk)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrandInk, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (unlocked) "पढ़ें" else "खोलें",
                                style = MaterialTheme.typography.labelMedium.copy(color = BrandInk, fontWeight = FontWeight.Bold),
                            )
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = BrandInk, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // ONE clean labeled Native Ad card between chapters ONLY for Unpaid users
                if (!isPaidActive && index == 0 && chapters.size > 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    FamilySafeNativeAdCard(onUpgradeClick = onUpgradeClick)
                }
            }

            // Official NCERT & Board Links
            item {
                OfficialPortalsCard(activeBoardCode = board.code)
            }

            // Bottom Banner Ad ONLY for Unpaid users
            if (!isPaidActive) {
                item {
                    FamilySafeBannerAdSlot(onUpgradeClick = onUpgradeClick)
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
