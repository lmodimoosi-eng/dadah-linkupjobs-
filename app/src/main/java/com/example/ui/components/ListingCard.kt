package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.ListingVisibility
import com.example.data.StatusBadge
import com.example.data.VisualTheme
import com.example.media.PhotoStorageHelper
import com.example.ui.theme.DadahAmber
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahDeepBlue
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahErrorRed
import com.example.ui.theme.DadahErrorSoft
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahInk
import com.example.ui.theme.DadahMuted
import com.example.ui.theme.DadahNavyCard
import com.example.ui.theme.DadahNavyInput
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingCard(
    listing: Listing,
    onOpenPost: () -> Unit,
    onDelete: () -> Unit,
    onNotice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val category = listing.categoryEnum
    val photos = listing.photoUris
    var fullscreenPhotoUri by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, DadahGoldBorder, RoundedCornerShape(18.dp))
            .let { base ->
                if (category == ListingCategory.LINKUP) base else base.clickable(onClick = onOpenPost)
            }
            .testTag("listing_card_${listing.id}")
    ) {
        if (category == ListingCategory.LINKUP) {
            // LINKUP: Dark navy + gold border, ONLY photos + Download button (plus Delete if mine).
            Column(modifier = Modifier.padding(12.dp)) {
                if (photos.isNotEmpty()) {
                    UnlimitedPhotoGallery(
                        listingId = listing.id,
                        photos = photos,
                        showDownloadButton = true,
                        onPhotoClick = { fullscreenPhotoUri = it },
                        onDownloadClick = { uri ->
                            scope.launch {
                                PhotoStorageHelper.savePhotoToPhone(context, uri)
                                    .onSuccess { msg -> onNotice(msg) }
                                    .onFailure { err -> onNotice(err.message ?: "Download failed.") }
                            }
                        }
                    )
                }

                if (listing.isMine) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onDelete,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DadahErrorSoft,
                                contentColor = Color(0xFFFF8A8A)
                            ),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("delete_listing_${listing.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_listing),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Feed card preview styled after DADAH dark navy screenshot — action buttons open inside PostDetailView.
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
                        color = DadahBrightGold,
                        modifier = Modifier.align(Alignment.CenterVertically)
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

                    if (listing.visibilityEnum == ListingVisibility.DRAFT) {
                        StatusPill(
                            text = "DRAFT",
                            containerColor = DadahErrorSoft,
                            contentColor = Color(0xFFFF9B9B)
                        )
                    }
                }

                if (photos.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    UnlimitedPhotoGallery(
                        listingId = listing.id,
                        photos = photos,
                        showDownloadButton = false,
                        itemHeightDp = 112,
                        onPhotoClick = { onOpenPost() },
                        onDownloadClick = {}
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = listing.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                ListingMetadataRow(
                    listing = listing,
                    photoCount = photos.size
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PosterAvatar(
                        profilePhotoUri = listing.profilePhotoUri,
                        authorName = listing.authorName,
                        sizeDp = 42,
                        modifier = Modifier.testTag("card_profile_photo_${listing.id}")
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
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
                            text = "${listing.town} • ${listing.contactPhone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DadahMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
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

                if (category == ListingCategory.LINKUP) {
                    Button(
                        onClick = {
                            scope.launch {
                                PhotoStorageHelper.savePhotoToPhone(context, activeUri)
                                    .onSuccess { msg -> onNotice(msg) }
                                    .onFailure { err -> onNotice(err.message ?: "Download failed.") }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DadahEmerald,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 20.dp)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Download")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingMetadataRow(
    listing: Listing,
    photoCount: Int
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = DadahMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = formatRelativeTimestamp(listing.createdAtMillis),
                style = MaterialTheme.typography.labelMedium,
                color = DadahMuted
            )
        }

        Text("•", color = DadahMuted, style = MaterialTheme.typography.labelMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = DadahMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = listing.country,
                style = MaterialTheme.typography.labelMedium,
                color = DadahMuted
            )
        }

        Text("•", color = DadahMuted, style = MaterialTheme.typography.labelMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = DadahEmerald,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "Verified",
                style = MaterialTheme.typography.labelMedium,
                color = DadahEmerald,
                fontWeight = FontWeight.SemiBold
            )
        }

        Text("•", color = DadahMuted, style = MaterialTheme.typography.labelMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Visibility,
                contentDescription = null,
                tint = DadahMuted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "${listing.boostCount + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = DadahMuted
            )
        }

        if (photoCount > 0) {
            Text("•", color = DadahMuted, style = MaterialTheme.typography.labelMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = DadahMuted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "$photoCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = DadahMuted
                )
            }
        }
    }
}

@Composable
fun PosterAvatar(
    profilePhotoUri: String,
    authorName: String,
    sizeDp: Int = 52,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(DadahBrightGold)
            .border(2.dp, DadahBrightGold, CircleShape)
    ) {
        if (profilePhotoUri.isNotBlank()) {
            AsyncImage(
                model = profilePhotoUri,
                contentDescription = stringResource(R.string.cd_profile_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initial = authorName.trim().firstOrNull()?.uppercaseChar()
            if (initial != null) {
                Text(
                    text = initial.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = DadahInk
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = stringResource(R.string.cd_profile_photo),
                    tint = DadahInk
                )
            }
        }
    }
}

@Composable
fun UnlimitedPhotoGallery(
    listingId: Long,
    photos: List<String>,
    showDownloadButton: Boolean,
    itemHeightDp: Int = 128,
    onPhotoClick: (String) -> Unit,
    onDownloadClick: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val spacing = 8.dp
        val threeUpWidth = ((maxWidth - spacing * 2) / 3).coerceAtLeast(94.dp)

        if (photos.size == 1 && showDownloadButton) {
            val uri = photos.first()
            PhotoFrame(
                uri = uri,
                showDownloadButton = true,
                downloadTag = "download_photo_${listingId}_0",
                onClick = { onPhotoClick(uri) },
                onDownload = { onDownloadClick(uri) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(photos) { index, uri ->
                    PhotoFrame(
                        uri = uri,
                        showDownloadButton = showDownloadButton,
                        downloadTag = "download_photo_${listingId}_$index",
                        onClick = { onPhotoClick(uri) },
                        onDownload = { onDownloadClick(uri) },
                        modifier = Modifier
                            .width(if (showDownloadButton) 180.dp else threeUpWidth)
                            .height(if (showDownloadButton) 170.dp else itemHeightDp.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoFrame(
    uri: String,
    showDownloadButton: Boolean,
    downloadTag: String,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DadahNavyInput)
            .border(1.dp, DadahGoldBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = uri,
            contentDescription = stringResource(R.string.cd_listing_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (showDownloadButton) {
            Button(
                onClick = onDownload,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahEmerald,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .height(40.dp)
                    .testTag(downloadTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.cd_download_photo),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Download", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun launchDialer(context: Context, phone: String, onNotice: (String) -> Unit) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
    runCatching { context.startActivity(intent) }
        .onFailure { onNotice("Phone dialer unavailable: $phone") }
}

fun launchWhatsApp(
    context: Context,
    phone: String,
    listingTitle: String,
    onNotice: (String) -> Unit,
    customMessage: String? = null
) {
    val digits = phone.filter { it.isDigit() }
    if (digits.isBlank()) return
    val normalized = when {
        digits.startsWith("00") -> digits.drop(2)
        digits.length == 8 && digits.startsWith("7") -> "267$digits"
        else -> digits
    }
    val text = customMessage ?: "Dumela! I saw \"$listingTitle\" on DADAH LinkupJobs."
    val encoded = URLEncoder.encode(text, "UTF-8")
    val url = "https://wa.me/$normalized?text=$encoded"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
        .onFailure { onNotice("WhatsApp unavailable: $phone") }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun VisualThemeStrip(theme: VisualTheme, heightDp: Int = 68) {
    val icons: List<ImageVector> = when (theme) {
        VisualTheme.ELECTRICAL -> listOf(Icons.Rounded.Engineering, Icons.Rounded.Bolt, Icons.Rounded.Build)
        VisualTheme.CONSTRUCTION -> listOf(Icons.Rounded.Foundation, Icons.Rounded.Construction, Icons.Rounded.VerifiedUser)
        VisualTheme.TECH -> listOf(Icons.Rounded.PhoneAndroid, Icons.Rounded.Hub, Icons.Rounded.Code)
        VisualTheme.MARKET -> listOf(Icons.Rounded.Storefront, Icons.Rounded.LocalOffer, Icons.Rounded.Inventory2)
        VisualTheme.FASHION -> listOf(Icons.Rounded.Checkroom, Icons.Rounded.Spa, Icons.Rounded.LocalOffer)
        VisualTheme.AGRI -> listOf(Icons.Rounded.Agriculture, Icons.Rounded.Spa, Icons.Rounded.LocalShipping)
        VisualTheme.TRANSPORT -> listOf(Icons.Rounded.LocalShipping, Icons.Rounded.Route, Icons.Rounded.VerifiedUser)
        VisualTheme.GENERAL -> listOf(Icons.Rounded.Groups, Icons.Rounded.Handshake, Icons.Rounded.Hardware)
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        icons.forEachIndexed { idx, icon ->
            val label = theme.tags.getOrElse(idx) { "" }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(heightDp.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DadahBrightGold, DadahAmber)
                        )
                    )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = DadahDeepBlue,
                        modifier = Modifier.size(26.dp)
                    )
                    if (label.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = DadahInk,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

fun formatRelativeTimestamp(timestampMillis: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)
    return when {
        minutes < 2 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 30 -> "${days}d ago"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestampMillis))
    }
}
