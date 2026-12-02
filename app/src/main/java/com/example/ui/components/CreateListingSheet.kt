package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Listing
import com.example.data.ListingCategory
import com.example.data.ListingVisibility
import com.example.data.StatusBadge
import com.example.data.UserProfile
import com.example.data.VisualTheme
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahDeepBlue
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahInk
import com.example.ui.theme.DadahNavyBg
import com.example.ui.theme.DadahNavyCard

private val botswanaTowns = listOf(
    "Gaborone",
    "Francistown",
    "Serowe",
    "Maun",
    "Palapye",
    "Molepolole",
    "Selebi-Phikwe",
    "Lobatse"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrEditListingSheet(
    editingListing: Listing?,
    defaultCategory: ListingCategory,
    userProfile: UserProfile?,
    isSaving: Boolean,
    onNotice: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmitLinkupPhotos: (List<String>) -> Unit,
    onSubmit: (
        category: ListingCategory,
        statusBadge: StatusBadge,
        title: String,
        subtitlePill: String,
        priceText: String,
        quantity: String,
        description: String,
        town: String,
        authorName: String,
        contactPhone: String,
        profilePhotoUri: String,
        photoUris: List<String>,
        visualTheme: VisualTheme,
        visibility: ListingVisibility
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var authorName by remember(editingListing) {
        mutableStateOf(editingListing?.authorName ?: userProfile?.displayName.orEmpty())
    }
    var contactPhone by remember(editingListing) {
        mutableStateOf(editingListing?.contactPhone ?: userProfile?.contactPhone.orEmpty())
    }
    var profilePhotoUri by remember(editingListing) {
        mutableStateOf(editingListing?.profilePhotoUri ?: userProfile?.profilePhotoUri.orEmpty())
    }
    var category by remember(editingListing) {
        mutableStateOf(editingListing?.categoryEnum ?: defaultCategory)
    }
    var statusBadge by remember(editingListing) {
        mutableStateOf(
            editingListing?.statusBadgeEnum ?: when (defaultCategory) {
                ListingCategory.JOB -> StatusBadge.SEEKING_JOB
                ListingCategory.MARKET -> StatusBadge.FOR_SALE
                ListingCategory.LINKUP -> StatusBadge.LINKUP_OPEN
            }
        )
    }
    var title by remember(editingListing) { mutableStateOf(editingListing?.title.orEmpty()) }
    var subtitlePill by remember(editingListing) { mutableStateOf(editingListing?.subtitlePill.orEmpty()) }
    var priceText by remember(editingListing) { mutableStateOf(editingListing?.priceText.orEmpty()) }
    var quantity by remember(editingListing) { mutableStateOf(editingListing?.quantity.orEmpty()) }
    var description by remember(editingListing) { mutableStateOf(editingListing?.description.orEmpty()) }
    var town by remember(editingListing) {
        mutableStateOf(editingListing?.town ?: userProfile?.town?.ifBlank { "Gaborone" } ?: "Gaborone")
    }
    var visualTheme by remember(editingListing) {
        mutableStateOf(
            editingListing?.visualThemeEnum ?: when (defaultCategory) {
                ListingCategory.JOB -> VisualTheme.ELECTRICAL
                ListingCategory.MARKET -> VisualTheme.MARKET
                ListingCategory.LINKUP -> VisualTheme.GENERAL
            }
        )
    }
    val photoUris = remember(editingListing) {
        mutableStateListOf<String>().apply {
            addAll(editingListing?.photoUris.orEmpty())
        }
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberPhotoPickerController(
        onProfilePhotoCaptured = { uri ->
            profilePhotoUri = uri
            validationError = null
        },
        onPostPhotosAdded = { newUris ->
            if (category == ListingCategory.LINKUP && editingListing == null) {
                onSubmitLinkupPhotos(newUris)
            } else {
                newUris.forEach { uri ->
                    if (!photoUris.contains(uri)) {
                        photoUris.add(uri)
                    }
                }
                validationError = null
            }
        },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListingCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                validationError = null
                                statusBadge = when (cat) {
                                    ListingCategory.JOB -> StatusBadge.SEEKING_JOB
                                    ListingCategory.MARKET -> StatusBadge.FOR_SALE
                                    ListingCategory.LINKUP -> StatusBadge.LINKUP_OPEN
                                }
                                visualTheme = when (cat) {
                                    ListingCategory.JOB -> VisualTheme.ELECTRICAL
                                    ListingCategory.MARKET -> VisualTheme.MARKET
                                    ListingCategory.LINKUP -> VisualTheme.GENERAL
                                }
                            },
                            label = { Text(cat.label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DadahNavyCard,
                                labelColor = Color.White,
                                selectedContainerColor = DadahBrightGold,
                                selectedLabelColor = DadahInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = category == cat,
                                borderColor = DadahGoldBorder
                            ),
                            modifier = Modifier.testTag("board_chip_${cat.name.lowercase()}")
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (category) {
                ListingCategory.JOB -> {
                    ProfileRequiredCard(
                        authorName = authorName,
                        onAuthorNameChange = { authorName = it.take(60) },
                        contactPhone = contactPhone,
                        onContactPhoneChange = { contactPhone = it.take(30) },
                        profilePhotoUri = profilePhotoUri,
                        onTakeProfilePhoto = photoPicker.launchProfileCamera,
                        onPickProfileGallery = photoPicker.launchProfileGallery
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(StatusBadge.SEEKING_JOB, StatusBadge.HIRING, StatusBadge.SERVICE).forEach { badge ->
                            FilterChip(
                                selected = statusBadge == badge,
                                onClick = { statusBadge = badge },
                                label = { Text(badge.displayLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DadahNavyCard,
                                    labelColor = Color.White,
                                    selectedContainerColor = DadahEmerald,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(100) },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = dadahDarkFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listing_title_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(1500) },
                        label = { Text("Description") },
                        minLines = 4,
                        maxLines = 8,
                        colors = dadahDarkFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listing_description_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    TownPickerField(town = town, onTownChange = { town = it })

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.take(30) },
                            label = { Text("Salary / Price") },
                            singleLine = true,
                            colors = dadahDarkFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("listing_price_input")
                        )
                        OutlinedTextField(
                            value = subtitlePill,
                            onValueChange = { subtitlePill = it.take(40) },
                            label = { Text("Experience") },
                            singleLine = true,
                            colors = dadahDarkFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    CameraGalleryButtonsAndStrip(
                        photoUris = photoUris,
                        onAddCamera = photoPicker.launchPostCamera,
                        onAddGallery = photoPicker.launchPostGalleryMultiple,
                        onRemovePhoto = { idx -> photoUris.removeAt(idx) }
                    )
                }

                ListingCategory.MARKET -> {
                    ProfileRequiredCard(
                        authorName = authorName,
                        onAuthorNameChange = { authorName = it.take(60) },
                        contactPhone = contactPhone,
                        onContactPhoneChange = { contactPhone = it.take(30) },
                        profilePhotoUri = profilePhotoUri,
                        onTakeProfilePhoto = photoPicker.launchProfileCamera,
                        onPickProfileGallery = photoPicker.launchProfileGallery
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(100) },
                        label = { Text("Product Name") },
                        placeholder = { Text("Tomatoes") },
                        singleLine = true,
                        colors = dadahDarkFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listing_title_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.take(30) },
                            label = { Text("Price") },
                            singleLine = true,
                            colors = dadahDarkFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("listing_price_input")
                        )
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it.take(40) },
                            label = { Text("Quantity") },
                            singleLine = true,
                            colors = dadahDarkFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("listing_quantity_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TownPickerField(town = town, onTownChange = { town = it })

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(1500) },
                        label = { Text("Description") },
                        minLines = 4,
                        maxLines = 8,
                        colors = dadahDarkFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listing_description_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    CameraGalleryButtonsAndStrip(
                        photoUris = photoUris,
                        onAddCamera = photoPicker.launchPostCamera,
                        onAddGallery = photoPicker.launchPostGalleryMultiple,
                        onRemovePhoto = { idx -> photoUris.removeAt(idx) }
                    )
                }

                ListingCategory.LINKUP -> {
                    // LINKUP: NO profile, NO profile photo, NO form, NO text, NO info. ONLY Camera & Gallery.
                    CameraGalleryButtonsAndStrip(
                        photoUris = photoUris,
                        onAddCamera = photoPicker.launchPostCamera,
                        onAddGallery = photoPicker.launchPostGalleryMultiple,
                        onRemovePhoto = { idx -> photoUris.removeAt(idx) }
                    )
                }
            }

            if (!validationError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = validationError.orEmpty(),
                    color = Color(0xFFFF8A8A),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (category != ListingCategory.LINKUP || editingListing != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        val cleanAuthor = authorName.trim()
                        val cleanPhone = contactPhone.trim()
                        val cleanTitle = title.trim()
                        val cleanPrice = priceText.trim()
                        val cleanQty = quantity.trim()
                        val cleanDesc = description.trim()
                        val cleanTown = town.trim()

                        val err = when (category) {
                            ListingCategory.JOB -> when {
                                cleanAuthor.length < 2 -> "Please enter your Name."
                                cleanPhone.filter { it.isDigit() }.length < 7 -> "Please enter a valid Phone / WhatsApp number."
                                profilePhotoUri.isBlank() -> "Please add a Profile Photo."
                                cleanTitle.length < 2 -> "Please enter a Title."
                                cleanTown.length < 2 -> "Please enter a Location."
                                cleanDesc.length < 5 -> "Please enter a Description."
                                else -> null
                            }

                            ListingCategory.MARKET -> when {
                                cleanAuthor.length < 2 -> "Please enter your Name."
                                cleanPhone.filter { it.isDigit() }.length < 7 -> "Please enter a valid Phone / WhatsApp number."
                                profilePhotoUri.isBlank() -> "Please add a Profile Photo."
                                cleanTitle.length < 2 -> "Please enter Product Name."
                                cleanPrice.isBlank() -> "Please enter Price."
                                cleanQty.isBlank() -> "Please enter Quantity."
                                cleanTown.length < 2 -> "Please enter Location."
                                cleanDesc.length < 5 -> "Please enter Description."
                                else -> null
                            }

                            ListingCategory.LINKUP -> when {
                                photoUris.isEmpty() -> "Please add a photo."
                                else -> null
                            }
                        }

                        if (err != null) {
                            validationError = err
                        } else {
                            validationError = null
                            onSubmit(
                                category,
                                statusBadge,
                                if (category == ListingCategory.LINKUP) "" else cleanTitle,
                                subtitlePill.trim(),
                                cleanPrice,
                                cleanQty,
                                if (category == ListingCategory.LINKUP) "" else cleanDesc,
                                if (category == ListingCategory.LINKUP) "" else cleanTown,
                                if (category == ListingCategory.LINKUP) "" else cleanAuthor,
                                if (category == ListingCategory.LINKUP) "" else cleanPhone,
                                if (category == ListingCategory.LINKUP) "" else profilePhotoUri,
                                photoUris.toList(),
                                visualTheme,
                                ListingVisibility.PUBLIC
                            )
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
                        .height(52.dp)
                        .testTag("submit_listing_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = DadahInk, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (editingListing == null) "Post" else "Save",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRequiredCard(
    authorName: String,
    onAuthorNameChange: (String) -> Unit,
    contactPhone: String,
    onContactPhoneChange: (String) -> Unit,
    profilePhotoUri: String,
    onTakeProfilePhoto: () -> Unit,
    onPickProfileGallery: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DadahNavyCard),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DadahGoldBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(DadahBrightGold)
                        .border(2.dp, DadahBrightGold, CircleShape)
                        .testTag("profile_photo_preview")
                ) {
                    if (profilePhotoUri.isNotBlank()) {
                        AsyncImage(
                            model = profilePhotoUri,
                            contentDescription = stringResource(R.string.cd_profile_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.cd_profile_photo),
                            tint = DadahDeepBlue,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedButton(
                        onClick = onTakeProfilePhoto,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DadahGoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DadahNavyBg,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_camera_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DadahBrightGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Camera", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onPickProfileGallery,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DadahGoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DadahNavyBg,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_gallery_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = DadahEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery", maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = authorName,
                onValueChange = onAuthorNameChange,
                label = { Text("Name") },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = DadahBrightGold) },
                singleLine = true,
                colors = dadahDarkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_author_name_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contactPhone,
                onValueChange = onContactPhoneChange,
                label = { Text("Phone / WhatsApp") },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = DadahBrightGold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = dadahDarkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_phone_input")
            )
        }
    }
}

@Composable
private fun TownPickerField(
    town: String,
    onTownChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            botswanaTowns.forEach { preset ->
                FilterChip(
                    selected = town.equals(preset, ignoreCase = true),
                    onClick = { onTownChange(preset) },
                    label = { Text(preset) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DadahNavyCard,
                        labelColor = Color.White,
                        selectedContainerColor = DadahBrightGold,
                        selectedLabelColor = DadahInk
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = town,
            onValueChange = { onTownChange(it.take(60)) },
            label = { Text("Location") },
            singleLine = true,
            colors = dadahDarkFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("listing_location_input")
        )
    }
}

@Composable
fun CameraGalleryButtonsAndStrip(
    photoUris: List<String>,
    onAddCamera: () -> Unit,
    onAddGallery: () -> Unit,
    onRemovePhoto: ((Int) -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onAddCamera,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, DadahGoldBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = DadahNavyCard,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("post_camera_button")
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DadahBrightGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Camera", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onAddGallery,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahEmerald,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("post_gallery_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Gallery", fontWeight = FontWeight.Bold)
            }
        }

        if (photoUris.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(photoUris) { index, uri ->
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, DadahBrightGold, RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "${stringResource(R.string.cd_listing_photo)} ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (onRemovePhoto != null) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.7f))
                                    .clickable { onRemovePhoto(index) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_remove_photo),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
