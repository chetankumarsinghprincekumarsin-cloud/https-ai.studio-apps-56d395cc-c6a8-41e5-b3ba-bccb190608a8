package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.UnlockRequest
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftCtaTint
import kotlinx.coroutines.delay

@Composable
fun UnlockChoiceDialog(
    request: UnlockRequest,
    yearlyPrice: Int,
    onWatchAdComplete: () -> Unit,
    onOpenReferral: () -> Unit,
    onOpenPlan: () -> Unit,
    onDismiss: () -> Unit,
) {
    var playingRewardAd by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(3) }

    LaunchedEffect(playingRewardAd) {
        if (playingRewardAd) {
            for (i in 3 downTo 1) {
                countdown = i
                delay(1000L)
            }
            playingRewardAd = false
            onWatchAdComplete()
        }
    }

    Dialog(onDismissRequest = { if (!playingRewardAd) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BgPaper,
            border = BorderStroke(1.dp, RuleLine),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandInk,
                )

                if (playingRewardAd) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftBudhTint,
                        border = BorderStroke(1.dp, AccentBudh.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Family-Safe शैक्षणिक विज्ञापन चल रहा है...",
                                style = MaterialTheme.typography.titleSmall,
                                color = AccentBudh,
                            )
                            Text(
                                text = "अनलॉक पूरा होने में $countdown सेकंड",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandInk,
                            )
                            LinearProgressIndicator(
                                progress = { (4 - countdown) / 3f },
                                modifier = Modifier.fillMaxWidth(),
                                color = AccentBudh,
                                trackColor = CardSurface,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "इस सामग्री को खोलने का अपना पसंदीदा विकल्प चुनें:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk,
                    )

                    Button(
                        onClick = { playingRewardAd = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBudh, contentColor = CardSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("unlock_watch_ad_button"),
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1 छोटा विज्ञापन देखें • 24 घंटे मुफ्त खोलें",
                            style = MaterialTheme.typography.labelLarge.copy(color = CardSurface),
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenReferral()
                        },
                        border = BorderStroke(1.dp, BrandInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("unlock_referral_button"),
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandInk, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("5 दोस्तों से Verified Install कराकर खोलें", color = BrandInk)
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onOpenPlan()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftCtaTint, contentColor = AccentCta),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentCta.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("unlock_yearly_plan_button"),
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "सालाना प्लान चुनें (₹$yearlyPrice/वर्ष • विज्ञापन मुक्त)",
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) {
                            Text("बंद करें", color = MutedInk)
                        }
                    }
                }
            }
        }
    }
}
