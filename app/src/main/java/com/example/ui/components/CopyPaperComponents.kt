package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MarginLineRed
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftPaperTint

/**
 * Draws gentle horizontal notebook ruled lines (#E3DEC9) and an optional left margin line.
 */
fun Modifier.ruledCopyPaper(
    lineSpacing: Dp = 28.dp,
    showMarginLine: Boolean = true,
    marginOffset: Dp = 28.dp,
    backgroundColor: Color = BgPaper,
    ruleColor: Color = RuleLine,
): Modifier = this
    .background(backgroundColor)
    .drawBehind {
        val spacingPx = lineSpacing.toPx().coerceAtLeast(16f)
        var y = spacingPx
        while (y < size.height) {
            drawLine(
                color = ruleColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
            y += spacingPx
        }
        if (showMarginLine) {
            val x = marginOffset.toPx()
            drawLine(
                color = MarginLineRed.copy(alpha = 0.65f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.2.dp.toPx(),
            )
            drawLine(
                color = MarginLineRed.copy(alpha = 0.3f),
                start = Offset(x + 3.dp.toPx(), 0f),
                end = Offset(x + 3.dp.toPx(), size.height),
                strokeWidth = 0.8.dp.toPx(),
            )
        }
    }

@Composable
fun CopyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = CardSurface,
    borderColor: Color = RuleLine,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun TagPill(
    text: String,
    containerColor: Color = SoftInkTint,
    contentColor: Color = BrandInk,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, contentColor.copy(alpha = 0.2f)),
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SyllabusEditionBadge(
    editionCode: String,
    examYear: Int = 2027,
    modifier: Modifier = Modifier,
) {
    val label = if (editionCode == "ncf_new") "NCF-SE नई किताब • $examYear" else "परीक्षा $examYear पैटर्न"
    val bg = if (editionCode == "ncf_new") SoftBudhTint else SoftCtaTint
    val fg = if (editionCode == "ncf_new") AccentBudh else AccentCta
    TagPill(text = label, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun LockStatusBadge(
    isUnlocked: Boolean,
    label: String,
    modifier: Modifier = Modifier,
) {
    val bg = if (isUnlocked) SoftBudhTint else SoftPaperTint
    val fg = if (isUnlocked) AccentBudh else MutedInk
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

/**
 * Calm, non-intrusive Family-Safe Banner Ad Slot displayed ONLY to Unpaid users.
 * Never rendered or loaded for active Paid subscribers.
 */
@Composable
fun FamilySafeBannerAdSlot(
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("family_safe_banner_ad"),
        shape = RoundedCornerShape(10.dp),
        color = SoftPaperTint,
        border = BorderStroke(1.dp, RuleLine),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BrandInk.copy(alpha = 0.1f),
                ) {
                    Text(
                        text = "विज्ञापन",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = BrandInk,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Family-Safe शैक्षणिक बैनर स्लॉट",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = BrandInk,
                    )
                    Text(
                        text = "सालाना प्लान लें और सभी विज्ञापन हटाएँ",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MutedInk,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "हटाएँ",
                color = AccentCta,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onUpgradeClick)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("banner_ad_upgrade_button"),
            )
        }
    }
}

/**
 * Clean labeled Native Ad Card placed gently between chapters for Unpaid users only.
 */
@Composable
fun FamilySafeNativeAdCard(
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CopyCard(
        modifier = modifier.testTag("family_safe_native_ad"),
        containerColor = SoftPaperTint,
        borderColor = RuleLine,
        contentPadding = 12.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "विज्ञापन सूचना",
                tint = MutedInk,
                modifier = Modifier.size(16.dp),
            )
            TagPill(
                text = "प्रायोजित • Family-Safe",
                containerColor = CardSurface,
                contentColor = MutedInk,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "बच्चों के अनुकूल सुरक्षित विज्ञापन स्थान (AdMob Child-Directed Mode)",
            style = MaterialTheme.typography.bodySmall.copy(color = BrandInk, fontWeight = FontWeight.Medium),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "नोट्स व टेस्ट के समय कोई पॉप-अप विज्ञापन नहीं",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MutedInk,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onUpgradeClick)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AccentCta,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "विज्ञापन मुक्त",
                    style = MaterialTheme.typography.labelSmall.copy(color = AccentCta, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
fun OfficialPortalsCard(
    activeBoardCode: String,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val portals = com.example.data.model.OfficialStudyPortals
    CopyCard(
        modifier = modifier.testTag("official_portals_card"),
        containerColor = CardSurface,
        borderColor = RuleLine,
    ) {
        Text(
            text = "आधिकारिक NCERT एवं बोर्ड साइट लिंक",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = BrandInk,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "पाठ्यपुस्तक PDF, सिलेबस, मॉडल पेपर व वार्षिक पैटर्न सीधे देखें",
            style = MaterialTheme.typography.bodySmall,
            color = MutedInk,
        )
        Spacer(modifier = Modifier.height(8.dp))
        portals.forEach { portal ->
            val isActiveBoard = portal.boardCode == activeBoardCode
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isActiveBoard) SoftBudhTint else BgPaper,
                border = BorderStroke(1.dp, if (isActiveBoard) AccentBudh.copy(alpha = 0.4f) else RuleLine),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        runCatching {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(portal.url),
                            )
                            context.startActivity(intent)
                        }
                    }
                    .testTag("portal_link_${portal.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = portal.titleHindi + if (isActiveBoard) " ★" else "",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (isActiveBoard) AccentBudh else BrandInk,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        Text(
                            text = portal.url,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MutedInk,
                        )
                    }
                    TagPill(
                        text = "खोलें ↗",
                        containerColor = if (isActiveBoard) CardSurface else SoftInkTint,
                        contentColor = if (isActiveBoard) AccentBudh else BrandInk,
                    )
                }
            }
        }
    }
}

