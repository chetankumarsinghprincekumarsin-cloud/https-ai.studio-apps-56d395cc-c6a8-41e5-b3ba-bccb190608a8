package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppTab
import com.example.data.model.ExamYearHelper
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepBlueHighlight
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftYellowBorder
import com.example.ui.theme.SoftYellowTint

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppLaunchPanelScreen(
    studyName: String?,
    onOpenApp: (AppTab) -> Unit,
) {
    val examYear = ExamYearHelper.currentTargetExamYear()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgPaper, SoftYellowTint.copy(alpha = 0.55f), CardSurface),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Subtle status pill
            Surface(
                shape = RoundedCornerShape(50),
                color = CardSurface,
                border = BorderStroke(1.dp, SoftYellowBorder),
            ) {
                Text(
                    text = "हिंदी मीडियम • बोर्ड परीक्षा $examYear",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrandInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            // Main Tap-to-Open App Panel Card (Deep Blue + Light Yellow + White)
            Surface(
                onClick = { onOpenApp(AppTab.HOME) },
                shape = RoundedCornerShape(24.dp),
                color = BrandInk,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth().testTag("app_panel_open_card"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrandInk, DeepBlueHighlight),
                            ),
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Glowing Light Yellow Emblem
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(SoftYellowTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CardSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "Vidya Path ऐप लोगो",
                                tint = BrandInk,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }

                    Text(
                        text = "Vidya Path",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = CardSurface,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = if (!studyName.isNullOrBlank()) {
                            "स्वागत है, $studyName\nपढ़ाई शुरू करने के लिए यहाँ टैप करें"
                        } else {
                            "कक्षा 5 से 12 तक NCERT व बोर्ड स्टडी ऐप\nटैप करके तुरंत पढ़ाई शुरू करें"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftYellowTint,
                        textAlign = TextAlign.Center,
                    )

                    // White tap indicator pill inside panel
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = BrandInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "टैप करें • ऐप खोलें",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandInk,
                            )
                        }
                    }
                }
            }

            // Quick App Shortcut Panel (4 Tap Tiles)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, RuleLine),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "सीधे किसी भी सेक्शन को खोलें",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = BrandInk,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LaunchTile(
                            title = "होम",
                            subtitle = "डैशबोर्ड",
                            icon = Icons.Rounded.Home,
                            badgeColor = SoftYellowTint,
                            modifier = Modifier.weight(1f).testTag("app_panel_tile_home"),
                            onClick = { onOpenApp(AppTab.HOME) },
                        )
                        LaunchTile(
                            title = "नोट्स व गेस",
                            subtitle = "10 साल PYQ",
                            icon = Icons.Rounded.MenuBook,
                            badgeColor = SoftInkTint,
                            modifier = Modifier.weight(1f).testTag("app_panel_tile_notes"),
                            onClick = { onOpenApp(AppTab.NOTES) },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LaunchTile(
                            title = "टेस्ट व AI",
                            subtitle = "डाउट सॉल्वर",
                            icon = Icons.Rounded.Quiz,
                            badgeColor = SoftInkTint,
                            modifier = Modifier.weight(1f).testTag("app_panel_tile_tests"),
                            onClick = { onOpenApp(AppTab.TESTS_AI) },
                        )
                        LaunchTile(
                            title = "प्रोफाइल व प्लान",
                            subtitle = "सीधा UPI",
                            icon = Icons.Rounded.Person,
                            badgeColor = SoftYellowTint,
                            modifier = Modifier.weight(1f).testTag("app_panel_tile_profile"),
                            onClick = { onOpenApp(AppTab.PROFILE) },
                        )
                    }
                }
            }

            // Highlight pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("BSEB", "UPMSP", "MPBSE", "Handwritten PDF", "मॉडल सेट").forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftYellowTint,
                        border = BorderStroke(1.dp, SoftYellowBorder),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            // Primary Deep Blue Open Button
            Button(
                onClick = { onOpenApp(AppTab.HOME) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandInk, contentColor = CardSurface),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 24.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("app_panel_open_button"),
            ) {
                Text(
                    text = "Vidya Path खोलें",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CardSurface,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun LaunchTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = BgPaper,
        border = BorderStroke(1.dp, RuleLine),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BrandInk,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrandInk,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk,
                    maxLines = 1,
                )
            }
        }
    }
}
