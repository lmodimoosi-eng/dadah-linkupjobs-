package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCvRepository
import com.example.ai.AiCvUiState
import com.example.data.ChatMessage
import com.example.data.DadahRepository
import com.example.data.Listing
import com.example.data.ListingCategory
import com.example.data.ListingVisibility
import com.example.data.StatusBadge
import com.example.data.UserProfile
import com.example.data.VisualTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainNavDestination {
    HOME,
    JOBS,
    MARKETS,
    LINKUP
}

class DadahViewModel(
    private val repository: DadahRepository,
    private val aiCvRepository: AiCvRepository = AiCvRepository()
) : ViewModel() {

    private val _selectedDestination = MutableStateFlow(MainNavDestination.JOBS)
    val selectedDestination: StateFlow<MainNavDestination> = _selectedDestination.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isActionInFlight = MutableStateFlow(false)
    val isActionInFlight: StateFlow<Boolean> = _isActionInFlight.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _aiCvState = MutableStateFlow<AiCvUiState>(AiCvUiState.Idle)
    val aiCvState: StateFlow<AiCvUiState> = _aiCvState.asStateFlow()
    private var aiGenerationJob: Job? = null

    val publicListingsState: StateFlow<UiState<List<Listing>>> = repository.observePublicListings()
        .map<List<Listing>, UiState<List<Listing>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.message ?: "Unable to load listings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UiState.Loading
        )

    val myListingsState: StateFlow<UiState<List<Listing>>> = repository.observeMyListings()
        .map<List<Listing>, UiState<List<Listing>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.message ?: "Unable to load your listings"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val userProfileState: StateFlow<UserProfile?> = repository.observeUserProfile()
        .catch { error ->
            if (error is CancellationException) throw error
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    fun selectDestination(destination: MainNavDestination) {
        _selectedDestination.value = destination
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showNotice(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun observeChatMessages(listingId: Long): Flow<List<ChatMessage>> =
        repository.observeChatMessages(listingId)

    fun sendChatMessage(listingId: Long, senderName: String, messageText: String) {
        viewModelScope.launch {
            repository.sendChatMessage(listingId, senderName, messageText)
                .onFailure { err -> _toastEvents.tryEmit(err.message ?: "Message failed.") }
        }
    }

    fun generateAiCvAndCoverLetter(
        listing: Listing,
        applicantName: String,
        applicantPhone: String,
        applicantLocation: String,
        extraSkills: String
    ) {
        aiGenerationJob?.cancel()
        aiGenerationJob = viewModelScope.launch {
            aiCvRepository.generateCvAndCoverLetterStream(
                listing = listing,
                applicantName = applicantName,
                applicantPhone = applicantPhone,
                applicantLocation = applicantLocation,
                extraSkills = extraSkills
            ).collect { state ->
                _aiCvState.value = state
            }
        }
    }

    fun resetAiCvState() {
        aiGenerationJob?.cancel()
        _aiCvState.value = AiCvUiState.Idle
    }

    fun postLinkupPhotos(photoUris: List<String>, onSuccess: () -> Unit = {}) {
        if (photoUris.isEmpty()) return
        viewModelScope.launch {
            _isActionInFlight.value = true
            val result = repository.createListing(
                category = ListingCategory.LINKUP,
                statusBadge = StatusBadge.LINKUP_OPEN,
                title = "",
                subtitlePill = "",
                priceText = "",
                quantity = "",
                description = "",
                town = "",
                authorName = "",
                contactPhone = "",
                profilePhotoUri = "",
                photoUris = photoUris,
                visualTheme = VisualTheme.GENERAL,
                visibility = ListingVisibility.PUBLIC
            )
            _isActionInFlight.value = false
            result
                .onSuccess {
                    _toastEvents.tryEmit("Shared to LINKUP!")
                    onSuccess()
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.message ?: "Could not share photos.")
                }
        }
    }

    fun saveListing(
        editingListingId: Long?,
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
        visibility: ListingVisibility,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isActionInFlight.value = true
            val result = if (editingListingId == null) {
                repository.createListing(
                    category = category,
                    statusBadge = statusBadge,
                    title = title,
                    subtitlePill = subtitlePill,
                    priceText = priceText,
                    quantity = quantity,
                    description = description,
                    town = town,
                    authorName = authorName,
                    contactPhone = contactPhone,
                    profilePhotoUri = profilePhotoUri,
                    photoUris = photoUris,
                    visualTheme = visualTheme,
                    visibility = visibility
                )
            } else {
                repository.updateListing(
                    listingId = editingListingId,
                    category = category,
                    statusBadge = statusBadge,
                    title = title,
                    subtitlePill = subtitlePill,
                    priceText = priceText,
                    quantity = quantity,
                    description = description,
                    town = town,
                    authorName = authorName,
                    contactPhone = contactPhone,
                    profilePhotoUri = profilePhotoUri,
                    photoUris = photoUris,
                    visualTheme = visualTheme,
                    visibility = visibility
                )
            }
            _isActionInFlight.value = false
            result
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (editingListingId == null) "Posted to ${category.label}!" else "Post updated!"
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.message ?: "Could not save post.")
                }
        }
    }

    fun boostListing(listingId: Long) {
        viewModelScope.launch {
            repository.boostListing(listingId)
                .onSuccess { _toastEvents.tryEmit("Listing boosted!") }
                .onFailure { err -> _toastEvents.tryEmit(err.message ?: "Boost failed.") }
        }
    }

    fun deleteListing(listingId: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionInFlight.value = true
            repository.deleteListing(listingId)
                .onSuccess {
                    _toastEvents.tryEmit("Listing deleted.")
                    onSuccess()
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.message ?: "Delete failed.")
                }
            _isActionInFlight.value = false
        }
    }

    fun saveUserProfile(
        displayName: String,
        contactPhone: String,
        town: String,
        profilePhotoUri: String,
        headline: String,
        bio: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isActionInFlight.value = true
            repository.saveUserProfile(
                displayName = displayName,
                contactPhone = contactPhone,
                town = town,
                profilePhotoUri = profilePhotoUri,
                headline = headline,
                bio = bio
            )
                .onSuccess {
                    _toastEvents.tryEmit("Profile saved!")
                    onSuccess()
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.message ?: "Could not save profile.")
                }
            _isActionInFlight.value = false
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
