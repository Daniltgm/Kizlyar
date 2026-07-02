package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ENTITIES ---

@Entity(tableName = "listings")
data class Listing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val subcategory: String,
    val price: Double,
    val isNegotiable: Boolean,
    val photosCsv: String, // Comma separated identifiers for background gradients/mock images
    val location: String,
    val phoneNumber: String,
    val telegram: String,
    val whatsApp: String,
    val website: String,
    val views: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val expirationDate: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000, // 30 days
    val promotionType: String = "FREE", // FREE, VIP, PREMIUM, URGENT, HIGHLIGHTED
    val moderationStatus: String = "PENDING", // PENDING, APPROVED, REJECTED
    val rejectionReason: String? = null,
    val paymentStatus: String = "NONE", // NONE, PENDING, APPROVED, REJECTED, REFUNDED
    val isPaused: Boolean = false,
    val isDraft: Boolean = false,
    val sellerName: String,
    val sellerPhone: String,
    val sellerId: Int = 1
)

@Entity(tableName = "job_vacancies")
data class JobVacancy(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val description: String,
    val salary: String,
    val experience: String, // e.g. "No experience", "1-3 years", "3+ years"
    val employmentType: String, // e.g. "Full-time", "Part-time", "Contract"
    val schedule: String, // e.g. "Remote", "Flexible", "Shift work"
    val benefits: String,
    val contactPhone: String,
    val telegram: String,
    val location: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isModerated: Boolean = true
)

@Entity(tableName = "job_seekers")
data class JobSeeker(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String, // e.g., "Senior Android Developer"
    val name: String,
    val skills: String,
    val expectedSalary: String,
    val experience: String, // Resume experience details
    val education: String,
    val contactPhone: String,
    val telegram: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isModerated: Boolean = true
)

@Entity(tableName = "businesses")
data class Business(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "RESTAURANT", "SHOP", "SERVICE", "BEAUTY", "PHARMACY", "MEDICAL"
    val description: String,
    val address: String,
    val phone: String,
    val website: String,
    val hours: String,
    val imageUrlCsv: String = "", // gradients or illustrations
    val rating: Float = 4.5f,
    val isFeatured: Boolean = false
)

@Entity(tableName = "city_news")
data class CityNews(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String, // "NEWS", "PROMOTION", "EVENT"
    val createdAt: Long = System.currentTimeMillis(),
    val imageUrl: String = ""
)

@Entity(tableName = "lost_found")
data class LostFound(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isLost: Boolean, // true = Lost, false = Found
    val reward: String = "",
    val contactPhone: String,
    val date: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_requests")
data class SupportRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val userEmail: String,
    val subject: String,
    val message: String,
    val response: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)

@Entity(tableName = "system_notifications")
data class SystemNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_searches")
data class RecentSearch(
    @PrimaryKey val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_listings", primaryKeys = ["userId", "listingId"])
data class FavoriteListing(
    val userId: Int,
    val listingId: Int
)

// --- DAOS ---

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM listings WHERE isDraft = 0 AND isPaused = 0 ORDER BY createdAt DESC")
    fun getAllActiveListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getListingById(id: Int): Listing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: Listing): Long

    @Update
    suspend fun updateListing(listing: Listing)

    @Delete
    suspend fun deleteListing(listing: Listing)

    @Query("SELECT * FROM listings WHERE sellerId = :sellerId ORDER BY createdAt DESC")
    fun getListingsBySeller(sellerId: Int): Flow<List<Listing>>

    @Query("SELECT l.* FROM listings l INNER JOIN favorite_listings f ON l.id = f.listingId WHERE f.userId = :userId")
    fun getFavoriteListings(userId: Int): Flow<List<Listing>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteListing)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteListing)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_listings WHERE userId = :userId AND listingId = :listingId)")
    suspend fun isFavorite(userId: Int, listingId: Int): Boolean

    // Admin queries
    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    fun getAdminAllListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE moderationStatus = 'PENDING' ORDER BY createdAt DESC")
    fun getPendingListings(): Flow<List<Listing>>
}

@Dao
interface JobsDao {
    @Query("SELECT * FROM job_vacancies WHERE isModerated = 1 ORDER BY createdAt DESC")
    fun getAllVacancies(): Flow<List<JobVacancy>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVacancy(vacancy: JobVacancy): Long

    @Delete
    suspend fun deleteVacancy(vacancy: JobVacancy)

    @Query("SELECT * FROM job_seekers WHERE isModerated = 1 ORDER BY createdAt DESC")
    fun getAllResumes(): Flow<List<JobSeeker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: JobSeeker): Long

    @Delete
    suspend fun deleteResume(resume: JobSeeker)
}

@Dao
interface CityDao {
    @Query("SELECT * FROM businesses ORDER BY isFeatured DESC, rating DESC")
    fun getAllBusinesses(): Flow<List<Business>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: Business)

    @Query("SELECT * FROM city_news ORDER BY createdAt DESC")
    fun getAllNews(): Flow<List<CityNews>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: CityNews)

    @Query("SELECT * FROM lost_found ORDER BY createdAt DESC")
    fun getAllLostFound(): Flow<List<LostFound>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLostFound(item: LostFound)
}

@Dao
interface SupportDao {
    @Query("SELECT * FROM support_requests ORDER BY createdAt DESC")
    fun getAllRequests(): Flow<List<SupportRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: SupportRequest)

    @Update
    suspend fun updateRequest(request: SupportRequest)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM system_notifications ORDER BY createdAt DESC")
    fun getAllNotifications(): Flow<List<SystemNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: SystemNotification)

    @Query("UPDATE system_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("DELETE FROM system_notifications")
    suspend fun clearAll()
}

@Dao
interface SearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestamp DESC LIMIT 10")
    fun getRecentSearches(): Flow<List<RecentSearch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: RecentSearch)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteSearch(query: String)
}

@Dao
interface AdminDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getActivityLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog)
}

// --- DATABASE CLASS ---

@Database(
    entities = [
        Listing::class,
        JobVacancy::class,
        JobSeeker::class,
        Business::class,
        CityNews::class,
        LostFound::class,
        SupportRequest::class,
        SystemNotification::class,
        ActivityLog::class,
        RecentSearch::class,
        FavoriteListing::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun jobsDao(): JobsDao
    abstract fun cityDao(): CityDao
    abstract fun supportDao(): SupportDao
    abstract fun notificationDao(): NotificationDao
    abstract fun searchDao(): SearchDao
    abstract fun adminDao(): AdminDao
}
