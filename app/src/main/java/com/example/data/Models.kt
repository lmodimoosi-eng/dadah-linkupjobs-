package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ListingCategory(val label: String) {
    JOB("JOBS"),
    MARKET("MARKETS"),
    LINKUP("LINKUP");

    companion object {
        fun fromRaw(raw: String?): ListingCategory =
            entries.firstOrNull { it.name == raw } ?: JOB
    }
}

enum class StatusBadge(val displayLabel: String) {
    SEEKING_JOB("SEEKING JOB"),
    HIRING("HIRING"),
    FOR_SALE("FOR SALE"),
    SERVICE("SERVICE"),
    LINKUP_OPEN("LINKUP");

    companion object {
        fun fromRaw(raw: String?): StatusBadge =
            entries.firstOrNull { it.name == raw } ?: SEEKING_JOB
    }
}

enum class VisualTheme(val displayName: String, val tags: List<String>) {
    ELECTRICAL("Electrical & Trades", listOf("Trades", "Power", "Tools")),
    CONSTRUCTION("Building & Fitting", listOf("Site", "Build", "Safety")),
    TECH("Tech & Digital", listOf("Apps", "IT", "Network")),
    MARKET("Market & Retail", listOf("Goods", "Deal", "Stock")),
    FASHION("Fashion & Beauty", listOf("Style", "Craft", "Design")),
    AGRI("Farming & Agri", listOf("Farm", "Produce", "Fresh")),
    TRANSPORT("Transport & Delivery", listOf("PRDP", "Freight", "Fleet")),
    GENERAL("Botswana Linkup", listOf("Local", "Skill", "Connect"));

    companion object {
        fun fromRaw(raw: String?): VisualTheme =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class ListingVisibility {
    PUBLIC,
    DRAFT;

    companion object {
        fun fromRaw(raw: String?): ListingVisibility =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

@Entity(tableName = "listings")
data class Listing(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String = ListingCategory.JOB.name,
    val statusBadge: String = StatusBadge.SEEKING_JOB.name,
    val title: String = "",
    val subtitlePill: String = "",
    val priceText: String = "",
    val quantity: String = "",
    val description: String = "",
    val town: String = "Gaborone",
    val country: String = "Botswana",
    val authorName: String = "",
    val contactPhone: String = "",
    val profilePhotoUri: String = "",
    val photoUrisSerialized: String = "",
    val visualTheme: String = VisualTheme.GENERAL.name,
    val visibility: String = ListingVisibility.PUBLIC.name,
    val boostCount: Long = 0L,
    val isMine: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val categoryEnum: ListingCategory get() = ListingCategory.fromRaw(category)
    val statusBadgeEnum: StatusBadge get() = StatusBadge.fromRaw(statusBadge)
    val visualThemeEnum: VisualTheme get() = VisualTheme.fromRaw(visualTheme)
    val visibilityEnum: ListingVisibility get() = ListingVisibility.fromRaw(visibility)
    val photoUris: List<String>
        get() = photoUrisSerialized
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val contactPhone: String = "",
    val town: String = "Gaborone",
    val profilePhotoUri: String = "",
    val headline: String = "",
    val bio: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val listingId: Long,
    val senderName: String,
    val messageText: String,
    val sentAtMillis: Long = System.currentTimeMillis()
)
