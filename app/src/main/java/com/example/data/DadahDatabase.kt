package com.example.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY createdAtMillis DESC")
    fun observeAllListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE isMine = 1 ORDER BY createdAtMillis DESC")
    fun observeMyListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getListingById(id: Long): Listing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: Listing): Long

    @Update
    suspend fun updateListing(listing: Listing)

    @Query("UPDATE listings SET boostCount = boostCount + 1, updatedAtMillis = :now WHERE id = :id")
    suspend fun boostListing(id: Long, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM listings WHERE id = :id")
    suspend fun deleteListingById(id: Long)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE listingId = :listingId ORDER BY sentAtMillis ASC")
    fun observeMessagesForListing(listingId: Long): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long
}

@Database(
    entities = [Listing::class, UserProfile::class, ChatMessage::class],
    version = 3,
    exportSchema = false
)
abstract class DadahDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        private const val SEED_PREFS_NAME = "dadah_seed_prefs"
        private const val KEY_INITIAL_SEEDED_V1 = "initial_seed_v1"

        @Volatile
        private var INSTANCE: DadahDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE listings ADD COLUMN quantity TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE listings ADD COLUMN profilePhotoUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE listings ADD COLUMN photoUrisSerialized TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN profilePhotoUri TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        listingId INTEGER NOT NULL,
                        senderName TEXT NOT NULL,
                        messageText TEXT NOT NULL,
                        sentAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DadahDatabase {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    appContext,
                    DadahDatabase::class.java,
                    "dadah_linkup.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            seedInitialListingsIfNeeded(appContext, db)
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            seedInitialListingsIfNeeded(appContext, db)
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }

        internal fun seedInitialListingsIfNeeded(context: Context, db: SupportSQLiteDatabase) {
            val prefs = context.getSharedPreferences(SEED_PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getBoolean(KEY_INITIAL_SEEDED_V1, false)) {
                return
            }

            val existingCount = db.query("SELECT COUNT(*) FROM listings").use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
            if (existingCount > 0) {
                prefs.edit().putBoolean(KEY_INITIAL_SEEDED_V1, true).apply()
                return
            }

            val pkg = context.packageName
            val elec1 = "android.resource://$pkg/drawable/img_electrician_1"
            val elec2 = "android.resource://$pkg/drawable/img_electrician_2"
            val elec3 = "android.resource://$pkg/drawable/img_electrician_3"
            val marketImg = "android.resource://$pkg/drawable/img_market_produce"

            val now = System.currentTimeMillis()
            val hour = 3_600_000L

            val initialListings = listOf(
                Listing(
                    category = ListingCategory.JOB.name,
                    statusBadge = StatusBadge.SEEKING_JOB.name,
                    title = "Electrician",
                    subtitlePill = "1-3 Years",
                    priceText = "P 4,500",
                    quantity = "",
                    description = "I am holding :\n-Electrical Ncc\n-Maintenance Fitting Ncc\n-safety representative certificate\n-Class C\n-PRDP P4\n\nReliable, hardworking electrician. Good with wiring, maintenance, safety checks. Willing to travel anywhere in Botswana. Available immediately.",
                    town = "Serowe",
                    country = "Botswana",
                    authorName = "Lyndon Modimoosi",
                    contactPhone = "74105073",
                    profilePhotoUri = elec1,
                    photoUrisSerialized = listOf(elec1, elec2, elec3).joinToString("\n"),
                    visualTheme = VisualTheme.ELECTRICAL.name,
                    visibility = ListingVisibility.PUBLIC.name,
                    boostCount = 1L,
                    isMine = false,
                    createdAtMillis = now - 2 * hour,
                    updatedAtMillis = now - 2 * hour
                ),
                Listing(
                    category = ListingCategory.MARKET.name,
                    statusBadge = StatusBadge.FOR_SALE.name,
                    title = "Tomatoes",
                    subtitlePill = "Grade A",
                    priceText = "P 85",
                    quantity = "10 kg crate",
                    description = "Fresh ripe Grade A farm tomatoes harvested daily. Delivery available around Gaborone, Tlokweng, and Mogoditshane.",
                    town = "Gaborone",
                    country = "Botswana",
                    authorName = "Mpho Kgosi",
                    contactPhone = "72345678",
                    profilePhotoUri = marketImg,
                    photoUrisSerialized = marketImg,
                    visualTheme = VisualTheme.AGRI.name,
                    visibility = ListingVisibility.PUBLIC.name,
                    boostCount = 0L,
                    isMine = false,
                    createdAtMillis = now - 3 * hour,
                    updatedAtMillis = now - 3 * hour
                ),
                Listing(
                    category = ListingCategory.LINKUP.name,
                    statusBadge = StatusBadge.LINKUP_OPEN.name,
                    title = "",
                    subtitlePill = "",
                    priceText = "",
                    quantity = "",
                    description = "",
                    town = "",
                    country = "Botswana",
                    authorName = "",
                    contactPhone = "",
                    profilePhotoUri = "",
                    photoUrisSerialized = elec2,
                    visualTheme = VisualTheme.GENERAL.name,
                    visibility = ListingVisibility.PUBLIC.name,
                    boostCount = 0L,
                    isMine = false,
                    createdAtMillis = now - 4 * hour,
                    updatedAtMillis = now - 4 * hour
                ),
                Listing(
                    category = ListingCategory.JOB.name,
                    statusBadge = StatusBadge.HIRING.name,
                    title = "Site Supervisor Needed",
                    subtitlePill = "3+ Years",
                    priceText = "P 9,500",
                    quantity = "",
                    description = "Looking for experienced construction and electrical site supervisor for commercial projects across Gaborone and Francistown.",
                    town = "Gaborone",
                    country = "Botswana",
                    authorName = "DADAH",
                    contactPhone = "74105073",
                    profilePhotoUri = "",
                    photoUrisSerialized = "",
                    visualTheme = VisualTheme.CONSTRUCTION.name,
                    visibility = ListingVisibility.PUBLIC.name,
                    boostCount = 0L,
                    isMine = false,
                    createdAtMillis = now - 6 * hour,
                    updatedAtMillis = now - 6 * hour
                )
            )

            db.beginTransaction()
            try {
                initialListings.forEach { item ->
                    val values = ContentValues().apply {
                        put("category", item.category)
                        put("statusBadge", item.statusBadge)
                        put("title", item.title)
                        put("subtitlePill", item.subtitlePill)
                        put("priceText", item.priceText)
                        put("quantity", item.quantity)
                        put("description", item.description)
                        put("town", item.town)
                        put("country", item.country)
                        put("authorName", item.authorName)
                        put("contactPhone", item.contactPhone)
                        put("profilePhotoUri", item.profilePhotoUri)
                        put("photoUrisSerialized", item.photoUrisSerialized)
                        put("visualTheme", item.visualTheme)
                        put("visibility", item.visibility)
                        put("boostCount", item.boostCount)
                        put("isMine", if (item.isMine) 1 else 0)
                        put("createdAtMillis", item.createdAtMillis)
                        put("updatedAtMillis", item.updatedAtMillis)
                    }
                    db.insert("listings", SQLiteDatabase.CONFLICT_REPLACE, values)
                }
                db.setTransactionSuccessful()
                prefs.edit().putBoolean(KEY_INITIAL_SEEDED_V1, true).apply()
            } finally {
                db.endTransaction()
            }
        }
    }
}
