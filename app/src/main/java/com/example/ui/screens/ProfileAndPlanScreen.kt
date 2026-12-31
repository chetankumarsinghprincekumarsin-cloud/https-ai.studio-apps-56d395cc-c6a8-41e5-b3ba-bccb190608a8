package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AiJobEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.SubscriptionEntity
import com.example.data.local.UpiPaymentEntity
import com.example.data.model.Board
import com.example.data.model.PaidReferralSlabs
import com.example.data.model.SyllabusEdition
import com.example.data.model.UnpaidReferralSlabs
import com.example.data.remote.SupabaseConfig
import com.example.data.upi.UpiOrder
import com.example.data.upi.UpiPaymentHelper
import com.example.ui.components.CopyCard
import com.example.ui.components.OfficialPortalsCard
import com.example.ui.components.SyllabusEditionBadge
import com.example.ui.components.TagPill
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileAndPlanScreen(
    profile: ProfileEntity,
    isPaidActive: Boolean,
    subscription: SubscriptionEntity?,
    payments: List<UpiPaymentEntity>,
    upiOrder: UpiOrder,
    officialAppLink: String,
    aiJobs: List<AiJobEntity>,
    isRunningAutopilot: Boolean,
    supabaseConfig: SupabaseConfig,
    effectiveEdition: (String, Int) -> SyllabusEdition,
    onUpdateProfile: (String, String, Board, Int) -> Unit,
    onVerifyUtr: (String, (Boolean, String) -> Unit) -> Unit,
    onAddReferral: (String, (Boolean, String) -> Unit) -> Unit,
    onToggleSyllabusEdition: (Board, Int) -> Unit,
    onRunNextJob: () -> Unit,
    onQueueJob: (String) -> Unit,
    onSaveConfig: (upiId: String, payNumber: String, officialLink: String, sbUrl: String, sbAnon: String) -> Unit,
) {
    val context = LocalContext.current
    var realNameEdit by remember(profile.realName) { mutableStateOf(profile.realName) }
    var studyNameEdit by remember(profile.studyName) { mutableStateOf(profile.studyName) }
    var boardEdit by remember(profile.boardCode) { mutableStateOf(Board.fromCode(profile.boardCode)) }
    var classEdit by remember(profile.classLevel) { mutableIntStateOf(profile.classLevel) }

    var utrInput by remember { mutableStateOf("") }
    var utrStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var friendPhone by remember { mutableStateOf("") }
    var referralStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var showAdmin by remember { mutableStateOf(false) }
    val isUpiConfigured = UpiPaymentHelper.isConfiguredForRealPayments(upiOrder.upiId)
    var upiIdEdit by remember(upiOrder.upiId) {
        mutableStateOf(if (isUpiConfigured) upiOrder.upiId else "")
    }
    var payNumberEdit by remember(upiOrder.payNumber) { mutableStateOf(upiOrder.payNumber) }
    var officialLinkEdit by remember(officialAppLink) { mutableStateOf(officialAppLink) }
    var sbUrlEdit by remember(supabaseConfig.url) { mutableStateOf(supabaseConfig.url) }
    var sbAnonEdit by remember(supabaseConfig.anonKey) { mutableStateOf(supabaseConfig.anonKey) }

    fun copyToClipboard(label: String, text: String, feedback: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
    }

    val qrMatrix = remember(upiOrder.upiDeepLink) { UpiPaymentHelper.generateMatrix(upiOrder.upiDeepLink) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandInk,
        unfocusedBorderColor = RuleLine,
        focusedContainerColor = CardSurface,
        unfocusedContainerColor = CardSurface,
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text("प्रोफाइल व सालाना प्लान", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "पंजीकृत फोन: ••••••${profile.phoneNumber.takeLast(4)} (निजी)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedInk,
                )
            }

            // Two Distinct Names & Academic Profile
            item {
                CopyCard {
                    Text("दो अलग नाम और बोर्ड सेटिंग", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = realNameEdit,
                        onValueChange = { realNameEdit = it },
                        label = { Text("असली नाम (निजी — केवल रसीद पर)") },
                        singleLine = true,
                        colors = tfColors,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_real_name_input"),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = studyNameEdit,
                        onValueChange = { studyNameEdit = it },
                        label = { Text("Study Name (केवल टेस्ट रिज़ल्ट पर)") },
                        singleLine = true,
                        colors = tfColors,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_study_name_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Board.entries.forEach { b ->
                            FilterChip(
                                selected = boardEdit == b,
                                onClick = { boardEdit = b },
                                label = { Text(b.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandInk,
                                    selectedLabelColor = CardSurface,
                                ),
                                modifier = Modifier.weight(1f).height(48.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((5..12).toList()) { lvl ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (classEdit == lvl) AccentCta else BgPaper,
                                border = BorderStroke(1.dp, if (classEdit == lvl) AccentCta else RuleLine),
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).clickable { classEdit = lvl },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("$lvl", color = if (classEdit == lvl) CardSurface else BrandInk, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onUpdateProfile(realNameEdit, studyNameEdit, boardEdit, classEdit) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_button"),
                    ) {
                        Text("प्रोफाइल सुरक्षित करें", color = CardSurface)
                    }
                }
            }

            // Yearly Plan & Zero-Fee Direct UPI Auto-Unlock (NO Razorpay/Cashfree)
            item {
                CopyCard(
                    containerColor = if (isPaidActive) SoftBudhTint else CardSurface,
                    borderColor = if (isPaidActive) AccentBudh.copy(alpha = 0.5f) else AccentCta.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (isPaidActive) Icons.Rounded.CheckCircle else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (isPaidActive) AccentBudh else AccentCta,
                            )
                            Text("वार्षिक प्लान — सीधी UPI ऑटो-अनलॉक", style = MaterialTheme.typography.titleMedium)
                        }
                        TagPill("ज़ीरो फीस", SoftBudhTint, AccentBudh)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "कक्षा 5–9: ₹99/वर्ष  •  कक्षा 10 व 11: ₹199/वर्ष  •  कक्षा 12: ₹299/वर्ष",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk,
                    )

                    if (isPaidActive && subscription != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = CardSurface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "कक्षा ${subscription.classLevel} का कोर्स सक्रिय है (विज्ञापन मुक्त!)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AccentBudh,
                                )
                                Text(
                                    text = "वैधता: ${dateFmt.format(Date(subscription.expiresAt))} तक • UTR: ${subscription.utrNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk,
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        if (!isUpiConfigured) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SoftCtaTint,
                                border = BorderStroke(1.dp, AccentCta.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.Rounded.Info, contentDescription = null, tint = AccentCta, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "एडमिन: अभी असली UPI ID और Pay Number सेट नहीं है",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentCta,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = "सभी स्टूडेंट पेमेंट सीधे आपके खाते में आएँ, इसके लिए नीचे एडमिन पैनल में अपनी असली UPI ID और 10 अंकों का Pay Number सेव करें।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = QuestionInk,
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            showAdmin = true
                                            Toast.makeText(context, "नीचे एडमिन पैनल खुल गया है — वहाँ UPI ID व Pay Number भरें।", Toast.LENGTH_SHORT).show()
                                        },
                                        border = BorderStroke(1.dp, AccentCta),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(48.dp).testTag("configure_upi_quick_button"),
                                    ) {
                                        Text("UPI ID व Pay Number जोड़ें", color = AccentCta, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BgPaper,
                            border = BorderStroke(1.dp, RuleLine),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    // QR Matrix rendered on Compose Canvas
                                    Box(
                                        modifier = Modifier
                                            .size(104.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CardSurface)
                                            .padding(6.dp),
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val n = qrMatrix.size
                                            val cell = size.width / n
                                            for (r in 0 until n) {
                                                for (c in 0 until n) {
                                                    if (qrMatrix[r][c]) {
                                                        drawRect(
                                                            color = QuestionInk,
                                                            topLeft = Offset(c * cell, r * cell),
                                                            size = Size(cell, cell),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TagPill("यूनिक राशि ऑर्डर", SoftCtaTint, AccentCta)
                                        Text(
                                            text = "₹${upiOrder.exactAmount}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = BrandInk,
                                        )
                                        Text(
                                            text = "100% सीधा पेमेंट • ₹0 गेटवे शुल्क",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AccentBudh,
                                        )
                                    }
                                }

                                // Copyable UPI ID row
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CardSurface,
                                    border = BorderStroke(1.dp, RuleLine),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("UPI ID", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                            Text(
                                                text = if (isUpiConfigured) upiOrder.upiId else "सेट करना बाकी (एडमिन पैनल)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isUpiConfigured) BrandInk else AccentCta,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (isUpiConfigured) {
                                                    copyToClipboard("Vidya Path UPI ID", upiOrder.upiId, "UPI ID कॉपी हो गई: ${upiOrder.upiId}")
                                                } else {
                                                    showAdmin = true
                                                    Toast.makeText(context, "पहले अपनी असली UPI ID सेव करें।", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.testTag("copy_upi_id_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "UPI ID कॉपी करें",
                                                tint = if (isUpiConfigured) BrandInk else MutedInk,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }

                                // Copyable Pay / UPI Mobile Number row (shown when configured)
                                if (upiOrder.payNumber.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CardSurface,
                                        border = BorderStroke(1.dp, RuleLine),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Pay / UPI मोबाइल नंबर", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                                Text(
                                                    text = upiOrder.payNumber,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = BrandInk,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    copyToClipboard("Vidya Path Pay Number", upiOrder.payNumber, "Pay Number कॉपी हो गया: ${upiOrder.payNumber}")
                                                },
                                                modifier = Modifier.testTag("copy_pay_number_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "Pay Number कॉपी करें",
                                                    tint = BrandInk,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (!UpiPaymentHelper.launchUpiApp(context, upiOrder) && !isUpiConfigured) {
                                    showAdmin = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUpiConfigured) AccentCta else BrandInk,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("upi_pay_deeplink_button"),
                        ) {
                            Icon(Icons.Rounded.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isUpiConfigured) "UPI ऐप से ₹${upiOrder.exactAmount} भुगतान करें" else "UPI ID सेट करने के लिए एडमिन पैनल खोलें",
                                color = CardSurface,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = utrInput,
                            onValueChange = { if (it.length <= 12) utrInput = it.filter { ch -> ch.isDigit() }; utrStatus = null },
                            label = { Text("12 अंकों का UTR नंबर (UNIQUE)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("upi_utr_input"),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                onVerifyUtr(utrInput) { ok, msg ->
                                    utrStatus = ok to msg
                                    if (ok) utrInput = ""
                                }
                            },
                            border = BorderStroke(1.dp, AccentBudh),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upi_verify_utr_button"),
                        ) {
                            Text("UTR सत्यापित करें और 365 दिन अनलॉक करें", color = AccentBudh, fontWeight = FontWeight.Bold)
                        }
                        if (utrStatus != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = if (utrStatus!!.first) SoftBudhTint else SoftWrongTint,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = utrStatus!!.second,
                                    color = if (utrStatus!!.first) AccentBudh else WrongInk,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Share & Verified Install Rewards
            item {
                CopyCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = AccentBudh)
                        Text("शेयर व Verified Install रिवॉर्ड", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftInkTint,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("आपका यूनिक रेफरल कोड", style = MaterialTheme.typography.labelSmall, color = MutedInk)
                                Text(profile.referralCode, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = BrandInk)
                                Text("Verified Install: ${profile.verifiedInstalls}", style = MaterialTheme.typography.bodySmall, color = AccentBudh)
                            }
                            Button(
                                onClick = {
                                    val linkPart = if (officialAppLink.isNotBlank()) " $officialAppLink" else ""
                                    val shareText = "मैं Vidya Path से NCERT, 10 साल PYQ, Formula नोट्स व AI गेस पेपर की तैयारी कर रहा हूँ। मेरा कोड ${profile.referralCode} उपयोग करें।$linkPart"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Vidya Path साझा करें"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp).testTag("referral_share_button"),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("शेयर करें", color = CardSurface)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val slabs = if (isPaidActive) PaidReferralSlabs else UnpaidReferralSlabs
                    slabs.forEach { slab ->
                        Text(
                            text = "• ${slab.requiredInstalls} Install → ${slab.rewardTitle}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = BrandInk),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = friendPhone,
                            onValueChange = { if (it.length <= 10) friendPhone = it.filter { ch -> ch.isDigit() } },
                            label = { Text("दोस्त का फोन (Verified)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("referral_phone_input"),
                        )
                        Button(
                            onClick = {
                                onAddReferral(friendPhone) { ok, msg ->
                                    referralStatus = ok to msg
                                    if (ok) friendPhone = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBudh),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(52.dp).testTag("referral_verify_button"),
                        ) {
                            Text("जोड़ें", color = CardSurface)
                        }
                    }
                    if (referralStatus != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = referralStatus!!.second,
                            color = if (referralStatus!!.first) AccentBudh else WrongInk,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            // Official App Link (1-tap Copy, Share & Open in Browser)
            item {
                val hasOfficialLink = officialAppLink.isNotBlank()
                CopyCard(borderColor = BrandInk.copy(alpha = 0.25f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = BrandInk)
                        Text("आधिकारिक Vidya Path लिंक (सेव व कॉपी)", style = MaterialTheme.typography.titleMedium, color = BrandInk)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (hasOfficialLink) {
                            "जब चाहें एक टैप में लिंक कॉपी व शेयर करें। भविष्य में Play Store पर पब्लिश होने पर एडमिन पैनल से यही लिंक बदल दें।"
                        } else {
                            "अभी आपका असली पब्लिक लिंक (GitHub Pages / Netlify / Indus Appstore / Play Store) जोड़ा नहीं गया है। एडमिन पैनल में अपना लिंक सेव करें।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (hasOfficialLink) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BgPaper,
                            border = BorderStroke(1.dp, RuleLine),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = officialAppLink,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = BrandInk,
                                    maxLines = 2,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = {
                                        copyToClipboard("Vidya Path Link", officialAppLink, "Vidya Path लिंक कॉपी हो गया!")
                                    },
                                    modifier = Modifier.testTag("copy_official_app_link_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "ऐप लिंक कॉपी करें",
                                        tint = BrandInk,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Vidya Path — कक्षा 5 से 12 हिंदी मीडियम NCERT व बोर्ड स्टडी ऐप: $officialAppLink",
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Vidya Path लिंक साझा करें"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("share_official_app_link_button"),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("शेयर करें", color = CardSurface, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val safeUri = Uri.parse(officialAppLink)
                                        context.startActivity(Intent(Intent.ACTION_VIEW, safeUri))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "ब्राउज़र में लिंक नहीं खुल सका।", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, BrandInk),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("open_official_app_link_button"),
                            ) {
                                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, tint = BrandInk, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("खोलें", color = BrandInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                showAdmin = true
                                Toast.makeText(context, "नीचे एडमिन पैनल खुल गया है — वहाँ अपना असली ऐप लिंक पेस्ट करें।", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, BrandInk),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_official_app_link_button"),
                        ) {
                            Text("एडमिन पैनल में अपना लिंक जोड़ें", color = BrandInk, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Official NCERT & Board Links
            item {
                OfficialPortalsCard(activeBoardCode = profile.boardCode)
            }

            // Payment Receipts (real_name shown ONLY here!)
            if (payments.isNotEmpty()) {
                item {
                    CopyCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = BrandInk)
                            Text("भुगतान रसीदें (केवल निजी)", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        payments.forEach { pay ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BgPaper,
                                border = BorderStroke(1.dp, RuleLine),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("नाम (रसीद): ${pay.realNameReceipt}", style = MaterialTheme.typography.titleSmall)
                                    Text("राशि: ₹${pay.exactAmountDisplay} • कक्षा ${pay.classLevel} • UTR: ${pay.utrNumber}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                }
                            }
                        }
                    }
                }
            }

            // Collapsible Admin & Full Auto-Pilot Panel
            item {
                CopyCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdmin = !showAdmin }
                            .padding(vertical = 4.dp)
                            .testTag("admin_panel_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = BrandInk)
                            Text("एडमिन पैनल व AI ऑटो-पायलट", style = MaterialTheme.typography.titleSmall, color = BrandInk)
                        }
                        Icon(if (showAdmin) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null, tint = BrandInk)
                    }

                    if (showAdmin) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "पेमेंट प्राप्ति (UPI ID व Pay Number)",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandInk,
                                fontWeight = FontWeight.Bold,
                            )
                            TagPill(
                                text = if (isUpiConfigured) "सेट है" else "सेट करें",
                                containerColor = if (isUpiConfigured) SoftBudhTint else SoftCtaTint,
                                contentColor = if (isUpiConfigured) AccentBudh else AccentCta,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = upiIdEdit,
                            onValueChange = { upiIdEdit = it.trim() },
                            label = { Text("UPI ID (जैसे: name@ybl / name@okaxis)") },
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_upi_id_input"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = payNumberEdit,
                            onValueChange = { value -> payNumberEdit = value.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("Pay / UPI मोबाइल नंबर (10 अंक)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_pay_number_input"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BgPaper,
                            border = BorderStroke(1.dp, RuleLine),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "स्टूडेंट सब्सक्रिप्शन पेमेंट (₹99 / ₹199 / ₹299) 100% सीधे इसी UPI ID व Pay Number पर जाएगा। Google AdMob / AdSense से होने वाली विज्ञापन कमाई AdMob कंसोल में जुड़े आपके बैंक खाते में आती है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = officialLinkEdit,
                            onValueChange = { officialLinkEdit = it.trim() },
                            label = { Text("आधिकारिक ऐप / वेबसाइट / Play Store लिंक") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_official_link_input"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = sbUrlEdit,
                            onValueChange = { sbUrlEdit = it },
                            label = { Text("Supabase URL (वैकल्पिक)") },
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = sbAnonEdit,
                            onValueChange = { sbAnonEdit = it },
                            label = { Text("Supabase Anon Key (वैकल्पिक)") },
                            singleLine = true,
                            colors = tfColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onSaveConfig(upiIdEdit, payNumberEdit, officialLinkEdit, sbUrlEdit, sbAnonEdit) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandInk),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_payment_config_button"),
                        ) {
                            Text("पेमेंट, लिंक व सेटिंग्स सेव करें", color = CardSurface, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("सिलेबस संस्करण टैग बदलें (ncf_new / existing_2027)", style = MaterialTheme.typography.labelMedium, color = BrandInk)
                        Spacer(modifier = Modifier.height(6.dp))
                        val ed = effectiveEdition(profile.boardCode, profile.classLevel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SyllabusEditionBadge(ed.code, 2027)
                            OutlinedButton(
                                onClick = { onToggleSyllabusEdition(Board.fromCode(profile.boardCode), profile.classLevel) },
                                border = BorderStroke(1.dp, BrandInk),
                                modifier = Modifier.height(48.dp).testTag("admin_toggle_edition_button"),
                            ) {
                                Text("टैग बदलें", color = BrandInk)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("AI Auto-Pilot कतार (ai_jobs)", style = MaterialTheme.typography.labelMedium, color = BrandInk)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRunNextJob,
                                enabled = !isRunningAutopilot,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBudh),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("admin_run_autopilot_button"),
                            ) {
                                if (isRunningAutopilot) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CardSurface, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("1 जॉब चलाएँ", color = CardSurface)
                            }
                            OutlinedButton(
                                onClick = { onQueueJob("guess_sheet_2027") },
                                border = BorderStroke(1.dp, AccentCta),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("+ नया गेस जॉब", color = AccentCta)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        aiJobs.take(5).forEach { job ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BgPaper,
                                border = BorderStroke(1.dp, RuleLine),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${job.jobType} • ${job.boardCode} कक्षा ${job.classLevel}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        TagPill(
                                            text = job.status,
                                            containerColor = if (job.status == "published") SoftBudhTint else SoftCtaTint,
                                            contentColor = if (job.status == "published") AccentBudh else AccentCta,
                                        )
                                    }
                                    Text("retry: ${job.retryCount}/3 • ${job.verificationNote}", style = MaterialTheme.typography.bodySmall, color = MutedInk)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
