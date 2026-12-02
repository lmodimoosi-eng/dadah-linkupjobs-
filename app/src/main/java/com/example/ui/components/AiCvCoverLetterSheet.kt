package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiCvUiState
import com.example.data.Listing
import com.example.data.UserProfile
import com.example.ui.theme.DadahAiPurple
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahErrorSoft
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahNavyBg
import com.example.ui.theme.DadahNavyCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCvCoverLetterSheet(
    listing: Listing,
    userProfile: UserProfile?,
    aiState: AiCvUiState,
    onGenerate: (name: String, phone: String, location: String, skills: String) -> Unit,
    onNotice: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var applicantName by remember(userProfile) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var applicantPhone by remember(userProfile) { mutableStateOf(userProfile?.contactPhone.orEmpty()) }
    var applicantLocation by remember(userProfile) {
        mutableStateOf(userProfile?.town?.ifBlank { "Gaborone" } ?: "Gaborone")
    }
    var extraSkills by remember(userProfile) { mutableStateOf(userProfile?.headline.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DadahNavyBg,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = DadahBrightGold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "AI CV & Cover Letter",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DadahBrightGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it.take(60) },
                label = { Text("Your Name") },
                singleLine = true,
                colors = dadahDarkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_cv_name_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = applicantPhone,
                    onValueChange = { applicantPhone = it.take(30) },
                    label = { Text("Phone / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = dadahDarkFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = applicantLocation,
                    onValueChange = { applicantLocation = it.take(60) },
                    label = { Text("Location") },
                    singleLine = true,
                    colors = dadahDarkFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = extraSkills,
                onValueChange = { extraSkills = it.take(400) },
                label = { Text("Skills / Certificates / Experience") },
                minLines = 2,
                colors = dadahDarkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_cv_skills_input")
            )

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    onGenerate(
                        applicantName.trim(),
                        applicantPhone.trim(),
                        applicantLocation.trim(),
                        extraSkills.trim()
                    )
                },
                enabled = aiState !is AiCvUiState.Loading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahAiPurple,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ai_cv_generate_button")
            ) {
                if (aiState is AiCvUiState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate CV & Cover Letter", fontWeight = FontWeight.Bold)
                }
            }

            when (aiState) {
                is AiCvUiState.Idle -> Unit
                is AiCvUiState.Loading -> {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(color = DadahBrightGold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Generating…", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }

                is AiCvUiState.Error -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = DadahErrorSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiState.message,
                            color = Color(0xFFFF8A8A),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                is AiCvUiState.Streaming, is AiCvUiState.Success -> {
                    val generatedText = when (aiState) {
                        is AiCvUiState.Streaming -> aiState.text
                        is AiCvUiState.Success -> aiState.text
                        else -> ""
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = DadahNavyCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DadahGoldBorder, RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = generatedText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            modifier = Modifier
                                .padding(14.dp)
                                .testTag("ai_cv_output_text")
                        )
                    }

                    if (aiState is AiCvUiState.Success) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(generatedText))
                                    onNotice("Copied to clipboard")
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DadahGoldBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DadahNavyCard,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }

                            Button(
                                onClick = {
                                    launchWhatsApp(
                                        context = context,
                                        phone = listing.contactPhone,
                                        listingTitle = listing.title,
                                        onNotice = onNotice,
                                        customMessage = generatedText.take(1200)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DadahEmerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Send WhatsApp")
                            }
                        }
                    }
                }
            }
        }
    }
}
