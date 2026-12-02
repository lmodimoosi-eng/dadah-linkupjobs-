package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Listing
import com.example.data.ListingCategory
import com.example.ui.components.AiCvCoverLetterSheet
import com.example.ui.components.CreateOrEditListingSheet
import com.example.ui.components.DadahSettingsSheet
import com.example.ui.components.FullProfileSheet
import com.example.ui.components.ListingCard
import com.example.ui.components.ListingChatSheet
import com.example.ui.components.MyProfileSettingsSheet
import com.example.ui.components.PostDetailView
import com.example.ui.components.rememberPhotoPickerController
import com.example.ui.theme.DadahBrightGold
import com.example.ui.theme.DadahDeepBlue
import com.example.ui.theme.DadahEmerald
import com.example.ui.theme.DadahGoldBorder
import com.example.ui.theme.DadahInk
import com.example.ui.theme.DadahMuted
import com.example.ui.theme.DadahNavyBg
import com.example.ui.theme.DadahNavyCard
import com.example.ui.theme.DadahNavyInput
import com.example.ui.theme.DadahRoyalBlue

@Composable
fun DadahAppScreen(
    viewModel: DadahViewModel
) {
    val selectedDestination by viewModel.selectedDestination.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val publicListingsState by viewModel.publicListingsState.collectAsStateWithLifecycle()
    val myListingsState by viewModel.myListingsState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfileState.collectAsStateWithLifecycle()
    val isActionInFlight by viewModel.isActionInFlight.collectAsStateWithLifecycle()
    val aiCvState by viewModel.aiCvState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingListing by remember { mutableStateOf<Listing?>(null) }
    var openedPostId by remember { mutableStateOf<Long?>(null) }
    var chatTargetListing by remember { mutableStateOf<Listing?>(null) }
    var aiCvTargetListing by remember { mutableStateOf<Listing?>(null) }
    var selectedProfileListing by remember { mutableStateOf<Listing?>(null) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showProfileSettings by remember { mutableStateOf(false) }
    var showMyDraftsFilter by remember { mutableStateOf(false) }

    val directLinkupPicker = rememberPhotoPickerController(
        onProfilePhotoCaptured = {},
        onPostPhotosAdded = { uris ->
            viewModel.postLinkupPhotos(uris)
        },
        onMessage = viewModel::showNotice
    )

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val publicListings = (publicListingsState as? UiState.Success)?.data.orEmpty()
    val myListings = (myListingsState as? UiState.Success)?.data.orEmpty()
    val openedPost = remember(openedPostId, publicListings, myListings) {
        openedPostId?.let { id ->
            publicListings.firstOrNull { it.id == id } ?: myListings.firstOrNull { it.id == id }
        }
    }

    BackHandler(
        enabled = openedPost == null && (selectedDestination != MainNavDestination.JOBS || showMyDraftsFilter)
    ) {
        if (showMyDraftsFilter) {
            showMyDraftsFilter = false
        } else {
            viewModel.selectDestination(MainNavDestination.JOBS)
        }
    }

    val baseListings = if (showMyDraftsFilter) myListings else publicListings
    val filteredListings = remember(baseListings, selectedDestination, searchQuery) {
        val categoryFiltered = when (selectedDestination) {
            MainNavDestination.HOME -> baseListings
            MainNavDestination.JOBS -> baseListings.filter { it.categoryEnum == ListingCategory.JOB }
            MainNavDestination.MARKETS -> baseListings.filter { it.categoryEnum == ListingCategory.MARKET }
            MainNavDestination.LINKUP -> baseListings.filter { it.categoryEnum == ListingCategory.LINKUP }
        }
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            categoryFiltered
        } else {
            categoryFiltered.filter { item ->
                item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true) ||
                    item.town.contains(query, ignoreCase = true) ||
                    item.authorName.contains(query, ignoreCase = true) ||
                    item.contactPhone.contains(query, ignoreCase = true) ||
                    item.quantity.contains(query, ignoreCase = true) ||
                    item.subtitlePill.contains(query, ignoreCase = true)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = DadahNavyBg,
            floatingActionButton = {
                if (openedPost == null && selectedDestination != MainNavDestination.LINKUP) {
                    FloatingActionButton(
                        onClick = {
                            editingListing = null
                            showCreateSheet = true
                        },
                        shape = CircleShape,
                        containerColor = DadahBrightGold,
                        contentColor = DadahDeepBlue,
                        modifier = Modifier
                            .border(2.5.dp, DadahDeepBlue, CircleShape)
                            .testTag("create_listing_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_listing),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    DadahBottomBar(
                        selected = selectedDestination,
                        onSelect = {
                            openedPostId = null
                            viewModel.selectDestination(it)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DadahNavyBg)
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    DadahNavRail(
                        selected = selectedDestination,
                        onSelect = {
                            openedPostId = null
                            viewModel.selectDestination(it)
                        }
                    )
                }

                if (openedPost != null) {
                    PostDetailView(
                        listing = openedPost,
                        onBack = { openedPostId = null },
                        onViewProfile = { selectedProfileListing = openedPost },
                        onEdit = {
                            editingListing = openedPost
                            showCreateSheet = true
                        },
                        onDelete = {
                            viewModel.deleteListing(openedPost.id) {
                                openedPostId = null
                            }
                        },
                        onBoost = { viewModel.boostListing(openedPost.id) },
                        onOpenChat = { chatTargetListing = openedPost },
                        onOpenAiCv = {
                            viewModel.resetAiCvState()
                            aiCvTargetListing = openedPost
                        },
                        onCreateNewPost = {
                            editingListing = null
                            showCreateSheet = true
                        },
                        onNotice = viewModel::showNotice,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(DadahNavyBg)
                    ) {
                        DadahBrandedTopHeader(
                            showMyListingsOnly = showMyDraftsFilter,
                            selectedDestination = selectedDestination,
                            searchQuery = searchQuery,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectDestination = viewModel::selectDestination,
                            onToggleMyListings = { showMyDraftsFilter = !showMyDraftsFilter },
                            onOpenSettings = { showSettingsMenu = true }
                        )

                        if (selectedDestination == MainNavDestination.LINKUP) {
                            // LINKUP: ONLY Camera and Gallery buttons, styled in dark navy & gold.
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = directLinkupPicker.launchPostCamera,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.2.dp, DadahGoldBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = DadahNavyCard,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("linkup_camera_button")
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DadahBrightGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Camera", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = directLinkupPicker.launchPostGalleryMultiple,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DadahEmerald,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("linkup_gallery_button")
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Gallery", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        val activeState = if (showMyDraftsFilter) myListingsState else publicListingsState
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (activeState) {
                                is UiState.Loading -> {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        CircularProgressIndicator(color = DadahBrightGold)
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp)
                                    ) {
                                        Text(
                                            text = activeState.message,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color(0xFFFF8A8A),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                is UiState.Success -> {
                                    if (filteredListings.isEmpty()) {
                                        if (selectedDestination != MainNavDestination.LINKUP) {
                                            EmptyFeedState(
                                                destination = selectedDestination,
                                                hasSearch = searchQuery.isNotBlank(),
                                                showingMine = showMyDraftsFilter,
                                                onCreateClick = {
                                                    editingListing = null
                                                    showCreateSheet = true
                                                },
                                                onClearSearch = { viewModel.updateSearchQuery("") }
                                            )
                                        }
                                    } else {
                                        LazyColumn(
                                            contentPadding = PaddingValues(
                                                start = 12.dp,
                                                end = 12.dp,
                                                top = 8.dp,
                                                bottom = 88.dp
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(filteredListings, key = { it.id }) { listing ->
                                                ListingCard(
                                                    listing = listing,
                                                    onOpenPost = { openedPostId = listing.id },
                                                    onDelete = { viewModel.deleteListing(listing.id) },
                                                    onNotice = viewModel::showNotice,
                                                    modifier = Modifier.widthIn(max = 640.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        val defaultCategory = when {
            editingListing != null -> editingListing!!.categoryEnum
            openedPost != null -> openedPost.categoryEnum
            selectedDestination == MainNavDestination.MARKETS -> ListingCategory.MARKET
            selectedDestination == MainNavDestination.LINKUP -> ListingCategory.LINKUP
            else -> ListingCategory.JOB
        }
        CreateOrEditListingSheet(
            editingListing = editingListing,
            defaultCategory = defaultCategory,
            userProfile = userProfile,
            isSaving = isActionInFlight,
            onNotice = viewModel::showNotice,
            onDismiss = {
                showCreateSheet = false
                editingListing = null
            },
            onSubmitLinkupPhotos = { uris ->
                viewModel.postLinkupPhotos(uris) {
                    showCreateSheet = false
                    editingListing = null
                }
            },
            onSubmit = { cat, badge, title, pill, price, qty, desc, town, author, phone, profilePhoto, photos, theme, vis ->
                viewModel.saveListing(
                    editingListingId = editingListing?.id,
                    category = cat,
                    statusBadge = badge,
                    title = title,
                    subtitlePill = pill,
                    priceText = price,
                    quantity = qty,
                    description = desc,
                    town = town,
                    authorName = author,
                    contactPhone = phone,
                    profilePhotoUri = profilePhoto,
                    photoUris = photos,
                    visualTheme = theme,
                    visibility = vis,
                    onSuccess = {
                        showCreateSheet = false
                        editingListing = null
                    }
                )
            }
        )
    }

    chatTargetListing?.let { chatListing ->
        val messages by viewModel.observeChatMessages(chatListing.id)
            .collectAsStateWithLifecycle(initialValue = emptyList())
        ListingChatSheet(
            listing = chatListing,
            messages = messages,
            senderName = userProfile?.displayName.orEmpty(),
            onSendMessage = { text ->
                viewModel.sendChatMessage(
                    listingId = chatListing.id,
                    senderName = userProfile?.displayName?.ifBlank { "Buyer" } ?: "Buyer",
                    messageText = text
                )
            },
            onDismiss = { chatTargetListing = null }
        )
    }

    aiCvTargetListing?.let { jobListing ->
        AiCvCoverLetterSheet(
            listing = jobListing,
            userProfile = userProfile,
            aiState = aiCvState,
            onGenerate = { name, phone, location, skills ->
                viewModel.generateAiCvAndCoverLetter(
                    listing = jobListing,
                    applicantName = name,
                    applicantPhone = phone,
                    applicantLocation = location,
                    extraSkills = skills
                )
            },
            onNotice = viewModel::showNotice,
            onDismiss = {
                viewModel.resetAiCvState()
                aiCvTargetListing = null
            }
        )
    }

    selectedProfileListing?.let { profileTarget ->
        val authorListings = publicListings.filter {
            it.authorName.equals(profileTarget.authorName, ignoreCase = true) &&
                it.contactPhone == profileTarget.contactPhone
        }.ifEmpty { listOf(profileTarget) }

        FullProfileSheet(
            listing = profileTarget,
            authorListings = authorListings,
            onDismiss = { selectedProfileListing = null },
            onSelectListing = { clicked ->
                selectedProfileListing = null
                openedPostId = clicked.id
            }
        )
    }

    if (showSettingsMenu) {
        DadahSettingsSheet(
            userProfile = userProfile,
            myPostsCount = myListings.size,
            onDismiss = { showSettingsMenu = false },
            onOpenProfileEditor = {
                showSettingsMenu = false
                showProfileSettings = true
            },
            onViewMyPosts = {
                showMyDraftsFilter = true
                showSettingsMenu = false
            },
            onNotice = viewModel::showNotice
        )
    }

    if (showProfileSettings) {
        MyProfileSettingsSheet(
            userProfile = userProfile,
            isSaving = isActionInFlight,
            onNotice = viewModel::showNotice,
            onDismiss = { showProfileSettings = false },
            onSaveProfile = { name, phone, town, profilePhoto, headline, bio ->
                viewModel.saveUserProfile(
                    displayName = name,
                    contactPhone = phone,
                    town = town,
                    profilePhotoUri = profilePhoto,
                    headline = headline,
                    bio = bio,
                    onSuccess = { showProfileSettings = false }
                )
            }
        )
    }
}

@Composable
private fun DadahBrandedTopHeader(
    showMyListingsOnly: Boolean,
    selectedDestination: MainNavDestination,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectDestination: (MainNavDestination) -> Unit,
    onToggleMyListings: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DadahNavyBg)
    ) {
        // Royal navy header banner matching screenshot
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DadahRoyalBlue, DadahDeepBlue)
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dadah_logo_banner),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 68.dp, height = 46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.5.dp, DadahBrightGold, RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DADAH",
                        color = DadahBrightGold,
                        fontSize = 21.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "LinkupJobs",
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "AND MARKETS 🇧🇼",
                        color = DadahBrightGold,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Green pill button: • SHARED (toggles My Posts filter)
                Surface(
                    color = if (showMyListingsOnly) DadahBrightGold else DadahEmerald,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleMyListings)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_my_listings_chip")
                ) {
                    Text(
                        text = if (showMyListingsOnly) "• MY POSTS" else "• SHARED",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (showMyListingsOnly) DadahInk else Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Yellow circle gear settings button
                Surface(
                    color = DadahBrightGold,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .testTag("open_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = DadahDeepBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = DadahGoldBorder, thickness = 1.dp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3 rounded tabs in one row: JOBS - MARKETS - LINKUP
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            val tabItems = listOf(
                MainNavDestination.JOBS to "JOBS",
                MainNavDestination.MARKETS to "MARKETS",
                MainNavDestination.LINKUP to "LINKUP"
            )
            tabItems.forEach { (dest, label) ->
                val isSelected = selectedDestination == dest
                Surface(
                    color = if (isSelected) DadahBrightGold else DadahNavyCard,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.4.dp,
                            color = DadahBrightGold,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onSelectDestination(dest)
                        }
                        .testTag("top_tab_${label.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) DadahInk else Color.White
                        )
                    }
                }
            }
        }

        if (selectedDestination != MainNavDestination.LINKUP) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DadahMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = DadahBrightGold
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = DadahMuted
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DadahNavyInput,
                    unfocusedContainerColor = DadahNavyInput,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = DadahBrightGold,
                    unfocusedBorderColor = DadahGoldBorder.copy(alpha = 0.7f),
                    cursorColor = DadahBrightGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("search_input")
            )
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DadahBottomBar(
    selected: MainNavDestination,
    onSelect: (MainNavDestination) -> Unit
) {
    NavigationBar(
        containerColor = DadahEmerald,
        contentColor = Color.White,
        windowInsets = WindowInsets.navigationBars
    ) {
        val items = listOf(
            Triple(MainNavDestination.HOME, R.string.tab_home, Icons.Rounded.Home),
            Triple(MainNavDestination.JOBS, R.string.tab_jobs, Icons.Rounded.Work),
            Triple(MainNavDestination.MARKETS, R.string.tab_markets, Icons.Rounded.Storefront),
            Triple(MainNavDestination.LINKUP, R.string.tab_linkup, Icons.Rounded.Groups)
        )
        items.forEach { (dest, labelRes, icon) ->
            val isSelected = selected == dest
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(dest) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DadahDeepBlue,
                    selectedTextColor = DadahInk,
                    indicatorColor = DadahBrightGold,
                    unselectedIconColor = Color.White,
                    unselectedTextColor = Color.White
                ),
                modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun DadahNavRail(
    selected: MainNavDestination,
    onSelect: (MainNavDestination) -> Unit
) {
    NavigationRail(
        containerColor = DadahDeepBlue,
        contentColor = Color.White,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        val items = listOf(
            Triple(MainNavDestination.HOME, R.string.tab_home, Icons.Rounded.Home),
            Triple(MainNavDestination.JOBS, R.string.tab_jobs, Icons.Rounded.Work),
            Triple(MainNavDestination.MARKETS, R.string.tab_markets, Icons.Rounded.Storefront),
            Triple(MainNavDestination.LINKUP, R.string.tab_linkup, Icons.Rounded.Groups)
        )
        items.forEach { (dest, labelRes, icon) ->
            NavigationRailItem(
                selected = selected == dest,
                onClick = { onSelect(dest) },
                icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                label = { Text(stringResource(labelRes)) }
            )
        }
    }
}

@Composable
private fun EmptyFeedState(
    destination: MainNavDestination,
    hasSearch: Boolean,
    showingMine: Boolean,
    onCreateClick: () -> Unit,
    onClearSearch: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp)
    ) {
        Icon(
            imageVector = when (destination) {
                MainNavDestination.JOBS -> Icons.Rounded.Work
                MainNavDestination.MARKETS -> Icons.Rounded.Storefront
                MainNavDestination.LINKUP -> Icons.Rounded.Groups
                MainNavDestination.HOME -> Icons.Rounded.Home
            },
            contentDescription = null,
            tint = DadahBrightGold,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = when {
                hasSearch -> "No results"
                showingMine -> "No posts yet"
                destination == MainNavDestination.JOBS -> "No jobs yet"
                destination == MainNavDestination.MARKETS -> "No market posts yet"
                else -> "DADAH LinkupJobs"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DadahBrightGold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (hasSearch) {
            Button(
                onClick = onClearSearch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahBrightGold,
                    contentColor = DadahInk
                )
            ) {
                Text("Clear", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DadahBrightGold,
                    contentColor = DadahInk
                ),
                modifier = Modifier.testTag("empty_post_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Post", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
