package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Listing
import com.example.data.ListingCategory
import com.example.data.StatusBadge
import com.example.ui.theme.DadahAiPurple
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahDeepBlue
import com.example.ui.theme.DadahDeepGreen
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahErrorRed
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahInk
import com.example.ui.theme.DadahMuted
import com.example.ui.theme.DadahNavyBg
import com.example.ui.theme.DadahNavyCard
import com.example.ui.theme.DadahNavyInput
import com.example.ui.theme.DadahRoyalBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostDetailView(
    listing: Listing,
    onBack: () -> Unit,
    onViewProfile: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBoost: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenAiCv: () -> Unit,
    onCreateNewPost: () -> Unit,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isJob = listing.categoryEnum == ListingCategory.JOB
    val photos = listing.photoUris
    var fullscreenPhotoUri by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DadahNavyBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact dark navy top bar with Back button + Poster Profile Photo + Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DadahRoyalBlue, DadahDeepBlue)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = DadahBrightGold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onViewProfile)
                        .padding(vertical = 2.dp)
                        .testTag("detail_profile_row")
                ) {
                    PosterAvatar(
                        profilePhotoUri = listing.profilePhotoUri,
                        authorName = listing.authorName,
                        sizeDp = 42
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = listing.authorName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DadahBrightGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DadahEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "${listing.town} • ${listing.contactPhone} • TAP TO VIEW FULL PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = DadahMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = DadahGoldBorder, thickness = 1.dp)

            // Compact scrollable DADAH card body so action buttons sit cleanly above bottom navigation
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, DadahGoldBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = DadahBrightGold
                            )

                            if (listing.subtitlePill.isNotBlank()) {
                                StatusPill(
                                    text = listing.subtitlePill,
                                    containerColor = DadahBrightGold,
                                    contentColor = DadahInk
                                )
                            }

                            if (listing.priceText.isNotBlank()) {
                                StatusPill(
                                    text = listing.priceText,
                                    containerColor = DadahBrightGold,
                                    contentColor = DadahInk
                                )
                            }

                            if (listing.quantity.isNotBlank()) {
                                StatusPill(
                                    text = listing.quantity,
                                    containerColor = DadahBrightGold,
                                    contentColor = DadahInk
                                )
                            }

                            val badge = listing.statusBadgeEnum
                            val badgeIcon = when (badge) {
                                StatusBadge.FOR_SALE -> Icons.Rounded.ShoppingCart
                                StatusBadge.SERVICE -> Icons.Rounded.Build
                                else -> Icons.Rounded.Work
                            }
                            StatusPill(
                                text = badge.displayLabel,
                                containerColor = DadahEmerald,
                                contentColor = Color.White,
                                icon = badgeIcon
                            )
                        }

                        if (photos.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            UnlimitedPhotoGallery(
                                listingId = listing.id,
                                photos = photos,
                                showDownloadButton = false,
                                itemHeightDp = 114,
                                onPhotoClick = { fullscreenPhotoUri = it },
                                onDownloadClick = {}
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = listing.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ListingMetadataRow(
                            listing = listing,
                            photoCount = photos.size
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // 1. TOP ROW: CALL - EDIT - BOOST - DELETE (Delete only for owner)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { launchDialer(context, listing.contactPhone, onNotice) },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DadahBrightGold,
                                    contentColor = DadahInk
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("detail_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = stringResource(R.string.cd_call_poster),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("CALL", maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }

                            OutlinedButton(
                                onClick = onEdit,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, DadahGoldBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DadahNavyInput,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("detail_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_listing),
                                    tint = DadahBrightGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("EDIT", maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                            }

                            Button(
                                onClick = onBoost,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DadahBrightGold,
                                    contentColor = DadahInk
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("detail_boost_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = stringResource(R.string.cd_boost_listing),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (listing.boostCount > 0) "BOOST (${listing.boostCount})" else "BOOST",
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            if (listing.isMine) {
                                Button(
                                    onClick = onDelete,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DadahErrorRed,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .width(46.dp)
                                        .height(46.dp)
                                        .testTag("detail_delete_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_listing),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // 2. MIDDLE: CHAT - big green button
                        Button(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DadahEmerald,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detail_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "CHAT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // 3. BOTTOM: WHATSAPP - full-width green button
                        Button(
                            onClick = { launchWhatsApp(context, listing.contactPhone, listing.title, onNotice) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DadahDeepGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detail_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Chat,
                                contentDescription = stringResource(R.string.cd_whatsapp_poster),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "WHATSAPP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // 4. BELOW THAT: AI CV & Cover Letter - purple button (JOBS ONLY)
                        if (isJob) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onOpenAiCv,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DadahAiPurple,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("detail_ai_cv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "AI CV & Cover Letter",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // FLOATING: Yellow + circle button overlapping bottom right (on top of AI button on Jobs, bottom right on Markets)
        FloatingActionButton(
            onClick = onCreateNewPost,
            shape = CircleShape,
            containerColor = DadahBrightGold,
            contentColor = DadahDeepBlue,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 10.dp)
                .border(2.5.dp, DadahDeepBlue, CircleShape)
                .testTag("detail_yellow_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_listing),
                modifier = Modifier.size(30.dp)
            )
        }
    }

    fullscreenPhotoUri?.let { activeUri ->
        Dialog(
            onDismissRequest = { fullscreenPhotoUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = activeUri,
                    contentDescription = stringResource(R.string.cd_listing_photo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
                IconButton(
                    onClick = { fullscreenPhotoUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
            }
        }
    }
}
