package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class DadahRepository(
    private val listingDao: ListingDao,
    private val userProfileDao: UserProfileDao,
    private val chatMessageDao: ChatMessageDao? = null
) {
    fun observePublicListings(): Flow<List<Listing>> = listingDao.observeAllListings()

    fun observeMyListings(): Flow<List<Listing>> = listingDao.observeMyListings()

    fun observeUserProfile(): Flow<UserProfile?> = userProfileDao.observeProfile()

    fun observeChatMessages(listingId: Long): Flow<List<ChatMessage>> =
        requireNotNull(chatMessageDao) { "ChatMessageDao unavailable" }
            .observeMessagesForListing(listingId)

    suspend fun sendChatMessage(
        listingId: Long,
        senderName: String,
        messageText: String
    ): Result<Unit> = try {
        val cleanText = messageText.trim().take(1000)
        require(cleanText.isNotEmpty()) { "Please enter a message." }
        val dao = requireNotNull(chatMessageDao) { "Chat unavailable." }
        dao.insertMessage(
            ChatMessage(
                listingId = listingId,
                senderName = senderName.trim().ifBlank { "You" }.take(60),
                messageText = cleanText,
                sentAtMillis = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun saveUserProfile(
        displayName: String,
        contactPhone: String,
        town: String,
        profilePhotoUri: String,
        headline: String,
        bio: String
    ): Result<Unit> = try {
        val cleanName = displayName.trim().take(60)
        val cleanPhone = contactPhone.trim().take(30)
        val cleanPhoto = profilePhotoUri.trim()
        require(cleanName.length >= 2) { "Please enter your name." }
        require(cleanPhone.filter { it.isDigit() }.length >= 7) {
            "Please enter a valid Phone / WhatsApp number."
        }
        require(cleanPhoto.isNotEmpty()) {
            "Please select a Profile Photo."
        }
        userProfileDao.upsertProfile(
            UserProfile(
                id = 1,
                displayName = cleanName,
                contactPhone = cleanPhone,
                town = town.trim().ifBlank { "Gaborone" }.take(60),
                profilePhotoUri = cleanPhoto,
                headline = headline.trim().take(80),
                bio = bio.trim().take(400),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createListing(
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
        visibility: ListingVisibility = ListingVisibility.PUBLIC
    ): Result<Unit> = try {
        val cleanPhotos = photoUris.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val validated = validateForBoard(
            category = category,
            title = title,
            priceText = priceText,
            quantity = quantity,
            description = description,
            town = town,
            authorName = authorName,
            contactPhone = contactPhone,
            profilePhotoUri = profilePhotoUri,
            photoUris = cleanPhotos
        )
        val now = System.currentTimeMillis()

        listingDao.insertListing(
            Listing(
                category = category.name,
                statusBadge = statusBadge.name,
                title = validated.title,
                subtitlePill = subtitlePill.trim().take(40),
                priceText = validated.priceText,
                quantity = validated.quantity,
                description = validated.description,
                town = validated.town,
                country = "Botswana",
                authorName = validated.authorName,
                contactPhone = validated.contactPhone,
                profilePhotoUri = validated.profilePhotoUri,
                photoUrisSerialized = cleanPhotos.joinToString("\n"),
                visualTheme = visualTheme.name,
                visibility = visibility.name,
                boostCount = 0L,
                isMine = true,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )

        if (category == ListingCategory.JOB || category == ListingCategory.MARKET) {
            userProfileDao.upsertProfile(
                UserProfile(
                    id = 1,
                    displayName = validated.authorName,
                    contactPhone = validated.contactPhone,
                    town = validated.town,
                    profilePhotoUri = validated.profilePhotoUri,
                    updatedAtMillis = now
                )
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateListing(
        listingId: Long,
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
    ): Result<Unit> = try {
        val existing = listingDao.getListingById(listingId)
            ?: error("Listing not found.")
        val cleanPhotos = photoUris.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val validated = validateForBoard(
            category = category,
            title = title,
            priceText = priceText,
            quantity = quantity,
            description = description,
            town = town,
            authorName = authorName,
            contactPhone = contactPhone,
            profilePhotoUri = profilePhotoUri,
            photoUris = cleanPhotos
        )
        val now = System.currentTimeMillis()

        listingDao.updateListing(
            existing.copy(
                category = category.name,
                statusBadge = statusBadge.name,
                title = validated.title,
                subtitlePill = subtitlePill.trim().take(40),
                priceText = validated.priceText,
                quantity = validated.quantity,
                description = validated.description,
                town = validated.town,
                authorName = validated.authorName,
                contactPhone = validated.contactPhone,
                profilePhotoUri = validated.profilePhotoUri,
                photoUrisSerialized = cleanPhotos.joinToString("\n"),
                visualTheme = visualTheme.name,
                visibility = visibility.name,
                updatedAtMillis = now
            )
        )

        if (category == ListingCategory.JOB || category == ListingCategory.MARKET) {
            userProfileDao.upsertProfile(
                UserProfile(
                    id = 1,
                    displayName = validated.authorName,
                    contactPhone = validated.contactPhone,
                    town = validated.town,
                    profilePhotoUri = validated.profilePhotoUri,
                    updatedAtMillis = now
                )
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun boostListing(listingId: Long): Result<Unit> = try {
        listingDao.boostListing(listingId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteListing(listingId: Long): Result<Unit> = try {
        listingDao.deleteListingById(listingId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private data class ValidatedListingInput(
        val title: String,
        val priceText: String,
        val quantity: String,
        val description: String,
        val town: String,
        val authorName: String,
        val contactPhone: String,
        val profilePhotoUri: String
    )

    private fun validateForBoard(
        category: ListingCategory,
        title: String,
        priceText: String,
        quantity: String,
        description: String,
        town: String,
        authorName: String,
        contactPhone: String,
        profilePhotoUri: String,
        photoUris: List<String>
    ): ValidatedListingInput {
        val cleanTitle = title.trim().take(100)
        val cleanPrice = priceText.trim().take(30)
        val cleanQuantity = quantity.trim().take(40)
        val cleanDesc = description.trim().take(1500)
        val cleanTown = town.trim().take(60)
        val cleanAuthor = authorName.trim().take(60)
        val cleanPhone = contactPhone.trim().take(30)
        val cleanProfilePhoto = profilePhotoUri.trim()

        return when (category) {
            ListingCategory.JOB -> {
                require(cleanAuthor.length >= 2) { "Please enter your Name." }
                require(cleanPhone.filter { it.isDigit() }.length >= 7) {
                    "Please enter a valid Phone / WhatsApp number."
                }
                require(cleanProfilePhoto.isNotEmpty()) {
                    "Please add a Profile Photo."
                }
                require(cleanTitle.length >= 2) { "Please enter a Job Title." }
                require(cleanDesc.length >= 5) { "Please enter a Description." }
                require(cleanTown.length >= 2) { "Please enter a Location." }
                ValidatedListingInput(
                    title = cleanTitle,
                    priceText = cleanPrice,
                    quantity = "",
                    description = cleanDesc,
                    town = cleanTown,
                    authorName = cleanAuthor,
                    contactPhone = cleanPhone,
                    profilePhotoUri = cleanProfilePhoto
                )
            }

            ListingCategory.MARKET -> {
                require(cleanAuthor.length >= 2) { "Please enter your Name." }
                require(cleanPhone.filter { it.isDigit() }.length >= 7) {
                    "Please enter a valid Phone / WhatsApp number."
                }
                require(cleanProfilePhoto.isNotEmpty()) {
                    "Please add a Profile Photo."
                }
                require(cleanTitle.length >= 2) { "Please enter Product Name." }
                require(cleanPrice.isNotEmpty()) { "Please enter Price." }
                require(cleanQuantity.isNotEmpty()) { "Please enter Quantity." }
                require(cleanTown.length >= 2) { "Please enter Location." }
                require(cleanDesc.length >= 5) { "Please enter Description." }
                ValidatedListingInput(
                    title = cleanTitle,
                    priceText = cleanPrice,
                    quantity = cleanQuantity,
                    description = cleanDesc,
                    town = cleanTown,
                    authorName = cleanAuthor,
                    contactPhone = cleanPhone,
                    profilePhotoUri = cleanProfilePhoto
                )
            }

            ListingCategory.LINKUP -> {
                require(photoUris.isNotEmpty()) { "Please add at least one photo." }
                ValidatedListingInput(
                    title = "",
                    priceText = "",
                    quantity = "",
                    description = "",
                    town = "",
                    authorName = "",
                    contactPhone = "",
                    profilePhotoUri = ""
                )
            }
        }
    }
}
