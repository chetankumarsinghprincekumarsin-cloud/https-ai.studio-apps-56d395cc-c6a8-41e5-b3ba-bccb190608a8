package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Board
import com.example.data.model.SyllabusEdition
import com.example.ui.components.CopyCard
import com.example.ui.components.SyllabusEditionBadge
import com.example.ui.components.ruledCopyPaper
import com.example.ui.theme.AccentBudh
import com.example.ui.theme.AccentCta
import com.example.ui.theme.BgPaper
import com.example.ui.theme.BrandInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedInk
import com.example.ui.theme.RuleLine
import com.example.ui.theme.SoftBudhTint
import com.example.ui.theme.SoftInkTint
import com.example.ui.theme.SoftWrongTint
import com.example.ui.theme.WrongInk

@Composable
fun OnboardingScreen(
    onRegister: (phone: String, realName: String, studyName: String, board: Board, classLevel: Int, onError: (String) -> Unit) -> Unit,
) {
    var phone by remember { mutableStateOf("") }
    var realName by remember { mutableStateOf("") }
    var studyName by remember { mutableStateOf("") }
    var selectedBoard by remember { mutableStateOf(Board.BSEB) }
    var selectedClass by remember { mutableIntStateOf(10) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_onboarding_copy) else null
    val defaultEdition = SyllabusEdition.defaultForClass(selectedClass)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .ruledCopyPaper(lineSpacing = 32.dp, showMarginLine = false)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Editorial header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandInk,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = "Vidya Path लोगो",
                            tint = BgPaper,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = "Vidya Path",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrandInk,
                    )
                    Text(
                        text = "हिंदी मीडियम NCERT • 10 साल PYQ • AI गेस पेपर",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk,
                    )
                }
            }

            // Generated warm notebook illustration
            AsyncImage(
                model = R.drawable.img_onboarding_copy,
                contentDescription = "अध्ययन कॉपी और कलम",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp)),
            )

            CopyCard {
                Text(
                    text = "छात्र पंजीकरण (पूरी तरह निजी)",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandInk,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SoftBudhTint,
                    border = BorderStroke(0.5.dp, AccentBudh.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = AccentBudh,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "असली नाम व मोबाइल नंबर पूरी तरह निजी रहते हैं। टेस्ट रिज़ल्ट कार्ड पर केवल आपका पढ़ाई करने वाला नाम (Study Name) दिखेगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBudh,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val tfColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandInk,
                    unfocusedBorderColor = RuleLine,
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 10) phone = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                    label = { Text("मोबाइल नंबर (UNIQUE • 10 अंक)") },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = BrandInk) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = realName,
                    onValueChange = { realName = it; errorMsg = null },
                    label = { Text("असली नाम (निजी — केवल रसीद के लिए)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = MutedInk) },
                    singleLine = true,
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_real_name_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = studyName,
                    onValueChange = { studyName = it; errorMsg = null },
                    label = { Text("पढ़ाई का नाम / Study Name (रिज़ल्ट कार्ड पर)") },
                    leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null, tint = AccentBudh) },
                    singleLine = true,
                    colors = tfColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_study_name_input"),
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("बोर्ड चुनें", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Board.entries.forEach { board ->
                        val selected = selectedBoard == board
                        FilterChip(
                            selected = selected,
                            onClick = { selectedBoard = board },
                            label = { Text(board.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandInk,
                                selectedLabelColor = CardSurface,
                                containerColor = BgPaper,
                                labelColor = BrandInk,
                            ),
                            modifier = Modifier.weight(1f).testTag("reg_board_${board.code}"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("कक्षा चुनें (5 से 12)", style = MaterialTheme.typography.titleSmall)
                    SyllabusEditionBadge(defaultEdition.code, examYear = 2027)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items((5..12).toList()) { lvl ->
                        val selected = selectedClass == lvl
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) AccentCta else BgPaper,
                            border = BorderStroke(1.dp, if (selected) AccentCta else RuleLine),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedClass = lvl }
                                .testTag("reg_class_$lvl"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$lvl",
                                    color = if (selected) CardSurface else BrandInk,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = SoftWrongTint,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = WrongInk,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onRegister(phone, realName, studyName, selectedBoard, selectedClass) { msg ->
                            errorMsg = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCta, contentColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("reg_submit_button"),
                ) {
                    Text(
                        text = "अपनी अध्ययन कॉपी शुरू करें",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = CardSurface),
                    )
                }
            }

            Text(
                text = "मध्यम: हिंदी (भविष्य में English के लिए medium='en' तैयार)",
                style = MaterialTheme.typography.bodySmall,
                color = MutedInk,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp),
            )
        }
    }
}
