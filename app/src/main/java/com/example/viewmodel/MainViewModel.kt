package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FilterCriteria(
    val minPrice: String,
    val maxPrice: String,
    val sortOrder: String,
    val promotionType: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    // --- REPOSITORIES / STATE FLOWS FROM SYSTEM ---
    val currentUser = repository.currentUserState
    val isDarkTheme = repository.isDarkTheme
    val jobVacancies = repository.jobVacancies
    val jobResumes = repository.jobResumes
    val businesses = repository.businesses
    val news = repository.news
    val lostFound = repository.lostFound
    val systemNotifications = repository.systemNotifications
    val recentSearches = repository.recentSearches
    val activityLogs = repository.activityLogs
    val supportRequests = repository.supportRequests
    val adminAllListings = repository.adminAllListings
    val pendingListings = repository.pendingListings
    val favoriteListings = repository.favoriteListings

    // --- SEARCH & FILTER CONTROLS ---
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val minPrice = MutableStateFlow("")
    val maxPrice = MutableStateFlow("")
    val sortOrder = MutableStateFlow("Newest") // "Newest", "Oldest", "Cheapest", "Most Expensive", "Most Viewed"
    val selectedPromotionType = MutableStateFlow("All")

    // Combined criteria flow to avoid exceeding combine()'s 5-flow limit in Kotlin Coroutines
    private val filterCriteria: Flow<FilterCriteria> = combine(
        minPrice,
        maxPrice,
        sortOrder,
        selectedPromotionType
    ) { minP, maxP, sort, promo ->
        FilterCriteria(minP, maxP, sort, promo)
    }

    // --- REACTIVE LISTING FLOW ---
    val filteredListings: StateFlow<List<Listing>> = combine(
        repository.activeListings,
        searchQuery,
        selectedCategory,
        filterCriteria
    ) { listings, query, category, criteria ->
        var result = listings

        // Search Query (Title, Description, Location, Seller)
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            result = result.filter {
                it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.location.lowercase().contains(q) ||
                it.sellerName.lowercase().contains(q)
            }
        }

        // Category Filter
        if (category != "All") {
            result = result.filter { it.category == category }
        }

        // Price Filter
        val minVal = criteria.minPrice.toDoubleOrNull()
        if (minVal != null) {
            result = result.filter { it.price >= minVal }
        }
        val maxVal = criteria.maxPrice.toDoubleOrNull()
        if (maxVal != null) {
            result = result.filter { it.price <= maxVal }
        }

        // Promotion Type Filter
        if (criteria.promotionType != "All") {
            result = result.filter { it.promotionType == criteria.promotionType }
        }

        // Sort Order
        result = when (criteria.sortOrder) {
            "Newest" -> result.sortedByDescending { it.createdAt }
            "Oldest" -> result.sortedBy { it.createdAt }
            "Cheapest" -> result.sortedBy { it.price }
            "Most Expensive" -> result.sortedByDescending { it.price }
            "Most Viewed" -> result.sortedByDescending { it.views }
            else -> result.sortedByDescending { it.createdAt }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- POPULAR & AUTOCOMPLETE SEARCH SUGGESTIONS ---
    val popularSearches = listOf("Lada Priora", "Kizlyar Knife", "Apartment Moskovskaya", "Chudu", "Job", "Carpet")

    fun getAutocompleteSuggestions(query: String): List<String> {
        if (query.trim().isEmpty()) return emptyList()
        val q = query.lowercase().trim()

        // Typo correction map
        val typoMap = mapOf(
            "piora" to "Priora",
            "prioa" to "Priora",
            "knif" to "Knife",
            "kizlar" to "Kizlyar",
            "apartmnt" to "Apartment",
            "chdu" to "Chudu",
            "huse" to "House"
        )

        val correctedQuery = typoMap[q] ?: q
        val baseList = popularSearches + listOf("Lada Granta", "Kizlyar Supreme Taran", "Fresh Catfish", "Kubachi Silver", "Accountant Resume")
        
        return baseList.filter { it.lowercase().contains(correctedQuery.lowercase()) }
    }

    // --- AUTH ACTIONS ---
    fun login(email: String, name: String, phone: String, isAdmin: Boolean): Boolean {
        viewModelScope.launch {
            repository.logAdminAction("USER_LOGIN", "User $name logged in as ${if (isAdmin) "Admin" else "User"}")
            repository.createNotification("Welcome, $name!", "You have successfully logged in to Kizlyar community.")
        }
        return repository.login(email, name, phone, isAdmin)
    }

    fun register(name: String, email: String, phone: String): Boolean {
        viewModelScope.launch {
            repository.logAdminAction("USER_REGISTER", "New user registered: $name ($email)")
            repository.createNotification("Welcome, $name!", "Enjoy using the primary digital platform for the city of Kizlyar.")
        }
        return repository.register(name, email, phone)
    }

    fun logout() {
        val user = currentUser.value
        viewModelScope.launch {
            if (user != null) {
                repository.logAdminAction("USER_LOGOUT", "User ${user.name} logged out")
            }
        }
        repository.logout()
    }

    fun updateProfile(name: String, email: String, phone: String, city: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email, phone, city)
            repository.createNotification("Profile Updated", "Your profile details have been successfully saved.")
        }
    }

    fun toggleTheme(dark: Boolean) {
        repository.toggleTheme(dark)
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val user = currentUser.value
            if (user != null) {
                repository.logAdminAction("ACCOUNT_DELETED", "User ${user.name} deleted their account")
            }
            logout()
        }
    }

    // --- MARKETPLACE ACTIONS ---
    fun listingsBySeller(sellerId: Int): Flow<List<Listing>> {
        return repository.listingsBySeller(sellerId)
    }

    suspend fun getListingById(id: Int): Listing? {
        return repository.getListingById(id)
    }

    suspend fun isFavorite(listingId: Int): Boolean {
        return repository.isFavorite(listingId)
    }

    fun submitListing(
        title: String,
        description: String,
        category: String,
        subcategory: String,
        price: Double,
        isNegotiable: Boolean,
        photos: List<String>,
        location: String,
        phoneNumber: String,
        telegram: String,
        whatsApp: String,
        website: String,
        promotionType: String,
        isDraft: Boolean = false
    ) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            val photosCsv = if (photos.isEmpty()) "gradient_blue" else photos.joinToString(",")

            // If it's a paid promotion, we configure payment flow:
            val paymentStatus = if (promotionType != "FREE" && !isDraft) "PENDING" else "NONE"

            val newListing = Listing(
                title = title,
                description = description,
                category = category,
                subcategory = subcategory,
                price = price,
                isNegotiable = isNegotiable,
                photosCsv = photosCsv,
                location = location.ifEmpty { "Kizlyar" },
                phoneNumber = phoneNumber,
                telegram = telegram,
                whatsApp = whatsApp,
                website = website,
                promotionType = promotionType,
                moderationStatus = if (isDraft) "APPROVED" else "PENDING", // drafts don't need moderation until publish
                paymentStatus = paymentStatus,
                isDraft = isDraft,
                sellerName = user.name,
                sellerPhone = user.phone,
                sellerId = user.id
            )

            repository.insertListing(newListing)

            if (!isDraft) {
                repository.createNotification(
                    "Listing Submitted",
                    "Your listing '$title' has been submitted and is currently undergoing moderation."
                )
                repository.logAdminAction(
                    "LISTING_CREATED",
                    "User ${user.name} submitted listing '$title' (Category: $category, Promo: $promotionType)"
                )
            } else {
                repository.createNotification("Draft Saved", "Listing draft '$title' has been saved.")
            }
        }
    }

    fun editListing(
        id: Int,
        title: String,
        description: String,
        category: String,
        subcategory: String,
        price: Double,
        isNegotiable: Boolean,
        photos: List<String>,
        location: String,
        phoneNumber: String,
        telegram: String,
        whatsApp: String,
        website: String,
        promotionType: String,
        isDraft: Boolean = false
    ) {
        viewModelScope.launch {
            val existing = repository.getListingById(id) ?: return@launch
            val photosCsv = if (photos.isEmpty()) "gradient_blue" else photos.joinToString(",")

            // Check if we need to send back to moderation
            // Editing a published listing returns it to moderation
            val newStatus = if (isDraft) "APPROVED" else "PENDING"

            val updated = existing.copy(
                title = title,
                description = description,
                category = category,
                subcategory = subcategory,
                price = price,
                isNegotiable = isNegotiable,
                photosCsv = photosCsv,
                location = location,
                phoneNumber = phoneNumber,
                telegram = telegram,
                whatsApp = whatsApp,
                website = website,
                promotionType = promotionType,
                moderationStatus = newStatus,
                isDraft = isDraft
            )

            repository.updateListing(updated)

            if (!isDraft) {
                repository.createNotification(
                    "Listing Edited",
                    "Listing '$title' was edited and sent back for administrator approval."
                )
                repository.logAdminAction(
                    "LISTING_EDITED",
                    "Listing '$title' (ID: $id) was edited and returned to moderation"
                )
            }
        }
    }

    fun deleteListing(listing: Listing) {
        viewModelScope.launch {
            repository.deleteListing(listing)
            repository.createNotification("Listing Deleted", "Your listing '${listing.title}' was successfully removed.")
            repository.logAdminAction("LISTING_DELETED", "Listing '${listing.title}' (ID: ${listing.id}) was deleted")
        }
    }

    fun toggleListingPause(listing: Listing) {
        viewModelScope.launch {
            val updated = listing.copy(isPaused = !listing.isPaused)
            repository.updateListing(updated)
            val action = if (updated.isPaused) "paused" else "republished"
            repository.createNotification(
                "Listing ${action.replaceFirstChar { it.uppercase() }}",
                "Your listing '${listing.title}' has been $action."
            )
            repository.logAdminAction("LISTING_STATE_CHANGE", "Listing '${listing.title}' was $action")
        }
    }

    fun toggleFavorite(listingId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(listingId)
        }
    }

    fun recordSearch(query: String) {
        viewModelScope.launch {
            repository.addSearchQuery(query)
        }
    }

    fun deleteSearch(query: String) {
        viewModelScope.launch {
            repository.deleteSearchQuery(query)
        }
    }

    // --- JOBS ACTIONS ---
    fun postVacancy(
        title: String,
        company: String,
        description: String,
        salary: String,
        experience: String,
        employmentType: String,
        schedule: String,
        benefits: String,
        phone: String,
        telegram: String,
        location: String
    ) {
        viewModelScope.launch {
            val vacancy = JobVacancy(
                title = title,
                company = company,
                description = description,
                salary = salary.ifEmpty { "Negotiable" },
                experience = experience,
                employmentType = employmentType,
                schedule = schedule,
                benefits = benefits,
                contactPhone = phone,
                telegram = telegram,
                location = location.ifEmpty { "Kizlyar" }
            )
            repository.insertVacancy(vacancy)
            repository.createNotification("Vacancy Posted", "Your vacancy '$title' is active in the Jobs section.")
            repository.logAdminAction("VACANCY_POSTED", "New job vacancy posted: '$title' at '$company'")
        }
    }

    fun deleteVacancy(vacancy: JobVacancy) {
        viewModelScope.launch {
            repository.deleteVacancy(vacancy)
            repository.logAdminAction("VACANCY_DELETED", "Job vacancy deleted: '${vacancy.title}' at '${vacancy.company}'")
        }
    }

    fun postResume(
        title: String,
        name: String,
        skills: String,
        salary: String,
        experience: String,
        education: String,
        phone: String,
        telegram: String
    ) {
        viewModelScope.launch {
            val resume = JobSeeker(
                title = title,
                name = name,
                skills = skills,
                expectedSalary = salary.ifEmpty { "Negotiable" },
                experience = experience,
                education = education,
                contactPhone = phone,
                telegram = telegram
            )
            repository.insertResume(resume)
            repository.createNotification("Resume Published", "Your resume '$title' has been published in the Job Seekers section.")
            repository.logAdminAction("RESUME_POSTED", "New job seeker resume posted: '$title' by '$name'")
        }
    }

    fun deleteResume(resume: JobSeeker) {
        viewModelScope.launch {
            repository.deleteResume(resume)
            repository.logAdminAction("RESUME_DELETED", "Job seeker resume deleted: '${resume.title}' by '${resume.name}'")
        }
    }

    // --- CITY FEATURES ---
    fun addLostFound(title: String, description: String, isLost: Boolean, reward: String, phone: String) {
        viewModelScope.launch {
            val item = LostFound(
                title = title,
                description = description,
                isLost = isLost,
                reward = reward,
                contactPhone = phone,
                date = "Today"
            )
            repository.insertLostFound(item)
            val type = if (isLost) "Lost" else "Found"
            repository.createNotification("$type Item Registered", "Your announcement '$title' has been added.")
            repository.logAdminAction("LOST_FOUND_CREATED", "New Lost & Found item: '$title' ($type)")
        }
    }

    // --- SUPPORT REQUESTS ---
    fun submitSupport(subject: String, message: String) {
        viewModelScope.launch {
            repository.createSupportRequest(subject, message)
            repository.createNotification(
                "Support Ticket Opened",
                "Your support request has been received. Our team will review it shortly."
            )
        }
    }

    // --- NOTIFICATIONS ---
    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    // --- ADMIN PANEL CONTROLS ---
    fun approveListing(listing: Listing) {
        viewModelScope.launch {
            // Money is captured only after approval: if it was PENDING payment, now it's APPROVED
            val nextPaymentStatus = if (listing.paymentStatus == "PENDING") "APPROVED" else listing.paymentStatus
            val updated = listing.copy(
                moderationStatus = "APPROVED",
                rejectionReason = null,
                paymentStatus = nextPaymentStatus
            )
            repository.updateListing(updated)
            
            // Send notification to seller
            repository.createNotification(
                "Listing Approved!",
                "Great news! Your listing '${listing.title}' has been approved and is now active."
            )
            repository.logAdminAction(
                "LISTING_APPROVED",
                "Admin approved listing '${listing.title}' (ID: ${listing.id}). Payment capture status: $nextPaymentStatus"
            )
        }
    }

    fun rejectListing(listing: Listing, reason: String) {
        viewModelScope.launch {
            // Automatic refund if rejected
            val nextPaymentStatus = if (listing.paymentStatus == "PENDING") "REFUNDED" else listing.paymentStatus
            val updated = listing.copy(
                moderationStatus = "REJECTED",
                rejectionReason = reason,
                paymentStatus = nextPaymentStatus
            )
            repository.updateListing(updated)
            
            // Send notification to seller
            repository.createNotification(
                "Listing Moderation Update",
                "Your listing '${listing.title}' was rejected during moderation. Reason: $reason. ${if (nextPaymentStatus == "REFUNDED") "Your payment has been refunded." else ""}"
            )
            repository.logAdminAction(
                "LISTING_REJECTED",
                "Admin rejected listing '${listing.title}' (ID: ${listing.id}). Reason: $reason. Payment refund: $nextPaymentStatus"
            )
        }
    }

    fun adminCreateNews(title: String, content: String, category: String) {
        viewModelScope.launch {
            val newNews = CityNews(
                title = title,
                content = content,
                category = category,
                imageUrl = when (category) {
                    "NEWS" -> "gradient_park"
                    "PROMOTION" -> "gradient_exhibition"
                    else -> "gradient_sports"
                }
            )
            repository.insertNews(newNews)
            repository.logAdminAction("NEWS_CREATED", "Admin published news article: '$title'")
            repository.createNotification("City Announcement", "New city update: $title")
        }
    }

    fun adminCreateBusiness(name: String, category: String, desc: String, address: String, phone: String, website: String, hours: String) {
        viewModelScope.launch {
            val newBus = Business(
                name = name,
                category = category,
                description = desc,
                address = address,
                phone = phone,
                website = website,
                hours = hours,
                imageUrlCsv = "gradient_blue",
                rating = 5.0f,
                isFeatured = true
            )
            repository.insertBusiness(newBus)
            repository.logAdminAction("BUSINESS_CREATED", "Admin registered business: '$name'")
        }
    }

    fun adminResolveSupport(request: SupportRequest, responseText: String) {
        viewModelScope.launch {
            val updated = request.copy(
                response = responseText,
                isResolved = true
            )
            repository.database.supportDao().updateRequest(updated)
            repository.logAdminAction("SUPPORT_RESOLVED", "Admin responded to ticket: '${request.subject}'")
        }
    }

    // --- STATISTICS HELPER ---
    fun getAdminStats(listings: List<Listing>): AdminStats {
        val total = listings.size
        val pending = listings.count { it.moderationStatus == "PENDING" }
        val approved = listings.count { it.moderationStatus == "APPROVED" }
        val rejected = listings.count { it.moderationStatus == "REJECTED" }
        val active = listings.count { it.moderationStatus == "APPROVED" && !it.isPaused && !it.isDraft }
        
        // Calculate simulated revenue based on promotion types
        // VIP = 499 RUB, PREMIUM = 299 RUB, URGENT = 199 RUB, HIGHLIGHTED = 99 RUB
        var totalRevenue = 0.0
        listings.forEach {
            if (it.paymentStatus == "APPROVED") {
                val cost = when (it.promotionType) {
                    "VIP" -> 499.0
                    "PREMIUM" -> 299.0
                    "URGENT" -> 199.0
                    "HIGHLIGHTED" -> 99.0
                    else -> 0.0
                }
                totalRevenue += cost
            }
        }

        return AdminStats(
            totalListings = total,
            pendingModeration = pending,
            approvedListings = approved,
            rejectedListings = rejected,
            activeLiveListings = active,
            totalRevenueRub = totalRevenue
        )
    }
}

data class AdminStats(
    val totalListings: Int,
    val pendingModeration: Int,
    val approvedListings: Int,
    val rejectedListings: Int,
    val activeLiveListings: Int,
    val totalRevenueRub: Double
)
