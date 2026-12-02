package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Listing
import com.example.data.UserProfile
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahInk
import com.example.ui.theme.DadahMuted
import com.example.ui.theme.DadahNavyBg
import com.example.ui.theme.DadahNavyCard
import com.example.ui.theme.DadahNavyInput

@Composable
fun dadahDarkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DadahNavyInput,
    unfocusedContainerColor = DadahNavyInput,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = DadahBrightGold,
    unfocusedBorderColor = DadahGoldBorder.copy(alpha = 0.65f),
    focusedLabelColor = DadahBrightGold,
    unfocusedLabelColor = DadahMuted,
    cursorColor = DadahBrightGold
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DadahSettingsSheet(
    userProfile: UserProfile?,
    myPostsCount: Int,
    onDismiss: () -> Unit,
    onOpenProfileEditor: () -> Unit,
    onViewMyPosts: () -> Unit,
    onNotice: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var showHelpSection by remember { mutableStateOf(false) }
    var showAboutSection by remember { mutableStateOf(false) }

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
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = DadahMuted
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "SETTINGS",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DadahBrightGold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_icon")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Profile summary card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, DadahGoldBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenProfileEditor)
                    .testTag("settings_profile_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    PosterAvatar(
                        profilePhotoUri = userProfile?.profilePhotoUri.orEmpty(),
                        authorName = userProfile?.displayName.orEmpty(),
                        sizeDp = 58
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile?.displayName?.ifBlank { "Set Up Profile" } ?: "Set Up Profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DadahBrightGold
                        )
                        val subtitle = listOfNotNull(
                            userProfile?.town?.takeIf { it.isNotBlank() },
                            userProfile?.contactPhone?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ").ifBlank { "Add Name, Phone & Photo" }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "TAP TO EDIT MY PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = DadahBrightGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SettingsMenuRow(
                icon = Icons.Rounded.Person,
                iconTint = DadahMuted,
                title = "My Profile",
                trailing = "Edit ›",
                onClick = onOpenProfileEditor,
                testTag = "settings_my_profile_row"
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsMenuRow(
                icon = Icons.Rounded.Assignment,
                iconTint = DadahBrightGold,
                title = "My Posts",
                trailing = "$myPostsCount posts ›",
                onClick = onViewMyPosts,
                testTag = "settings_my_posts_row"
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsMenuRow(
                icon = Icons.Rounded.Share,
                iconTint = Color.White,
                title = "Share DADAH",
                trailing = "Share ›",
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Check out DADAH LinkupJobs and Markets in Botswana!"
                        )
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, "Share DADAH"))
                    }.onFailure {
                        onNotice("Share unavailable on this device.")
                    }
                },
                testTag = "settings_share_row"
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsMenuRow(
                icon = Icons.Rounded.HelpOutline,
                iconTint = Color(0xFFFF6B6B),
                title = "Help / How to Post",
                trailing = if (showHelpSection) "Hide" else "View ›",
                onClick = { showHelpSection = !showHelpSection },
                testTag = "settings_help_row"
            )

            if (showHelpSection) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DadahGoldBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "• JOBS: Add Profile Photo, Name, Phone/WhatsApp, Title, Location, Salary & Work Photos.\n• MARKETS: Add Profile Photo, Name, Phone/WhatsApp, Product, Price, Quantity & Photos.\n• LINKUP: Tap Camera or Gallery to share downloadable photos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SettingsMenuRow(
                icon = Icons.Rounded.Info,
                iconTint = Color(0xFF4FC3F7),
                title = "About DADAH",
                trailing = if (showAboutSection) "Hide" else "Info ›",
                onClick = { showAboutSection = !showAboutSection },
                testTag = "settings_about_row"
            )

            if (showAboutSection) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DadahGoldBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "DADAH LinkupJobs & Markets connects job seekers, skilled tradespeople, farmers, and local sellers across Botswana.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahBrightGold,
                    contentColor = DadahInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_close_button")
            ) {
                Text("Close", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailing: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DadahGoldBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DadahBrightGold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = DadahMuted
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = DadahMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullProfileSheet(
    listing: Listing,
    authorListings: List<Listing>,
    onDismiss: () -> Unit,
    onSelectListing: (Listing) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                modifier = Modifier.fillMaxWidth()
            ) {
                PosterAvatar(
                    profilePhotoUri = listing.profilePhotoUri,
                    authorName = listing.authorName,
                    sizeDp = 64
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = listing.authorName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = DadahBrightGold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = DadahMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${listing.town}, ${listing.country} • ${listing.contactPhone}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DadahMuted
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            authorListings.forEach { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, DadahGoldBorder, RoundedCornerShape(14.dp))
                        .clickable { onSelectListing(item) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${item.title} • ${item.statusBadgeEnum.displayLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DadahBrightGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            maxLines = 3
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProfileSettingsSheet(
    userProfile: UserProfile?,
    isSaving: Boolean,
    onNotice: (String) -> Unit,
    onDismiss: () -> Unit,
    onSaveProfile: (
        displayName: String,
        contactPhone: String,
        town: String,
        profilePhotoUri: String,
        headline: String,
        bio: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var displayName by remember(userProfile) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var contactPhone by remember(userProfile) { mutableStateOf(userProfile?.contactPhone.orEmpty()) }
    var town by remember(userProfile) { mutableStateOf(userProfile?.town ?: "Gaborone") }
    var profilePhotoUri by remember(userProfile) { mutableStateOf(userProfile?.profilePhotoUri.orEmpty()) }
    var headline by remember(userProfile) { mutableStateOf(userProfile?.headline.orEmpty()) }
    var bio by remember(userProfile) { mutableStateOf(userProfile?.bio.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberPhotoPickerController(
        onProfilePhotoCaptured = { uri ->
            profilePhotoUri = uri
            validationError = null
        },
        onPostPhotosAdded = {},
        onMessage = onNotice
    )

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
                Text(
                    text = stringResource(R.string.my_profile_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DadahBrightGold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PosterAvatar(
                    profilePhotoUri = profilePhotoUri,
                    authorName = displayName,
                    sizeDp = 72
                )
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedButton(
                        onClick = photoPicker.launchProfileCamera,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DadahGoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DadahNavyCard,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DadahBrightGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = photoPicker.launchProfileGallery,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DadahGoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DadahNavyCard,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = DadahEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text("Name") },
                singleLine = true,
                colors = dadahDarkFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it.take(30) },
                    label = { Text("Phone / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = dadahDarkFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = town,
                    onValueChange = { town = it.take(60) },
                    label = { Text("Location") },
                    singleLine = true,
                    colors = dadahDarkFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = headline,
                onValueChange = { headline = it.take(80) },
                label = { Text("Trade") },
                singleLine = true,
                colors = dadahDarkFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(400) },
                label = { Text("Bio") },
                minLines = 3,
                colors = dadahDarkFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = validationError.orEmpty(),
                    color = Color(0xFFFF8A8A),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val cleanName = displayName.trim()
                    val cleanPhone = contactPhone.trim()
                    when {
                        cleanName.length < 2 -> validationError = "Please enter your name."
                        cleanPhone.filter { it.isDigit() }.length < 7 -> validationError = "Please enter a valid Phone / WhatsApp number."
                        profilePhotoUri.isBlank() -> validationError = "Please add a Profile Photo."
                        else -> {
                            validationError = null
                            onSaveProfile(cleanName, cleanPhone, town, profilePhotoUri, headline, bio)
                        }
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahBrightGold,
                    contentColor = DadahInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Save", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
