package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "kizlyar_community_db"
    ).fallbackToDestructiveMigration().build()

    private val prefs: SharedPreferences = context.getSharedPreferences("kizlyar_prefs", Context.MODE_PRIVATE)

    // --- AUTH STATE & USER PROFILE ---
    private val _currentUserState = MutableStateFlow<UserProfile?>(null)
    val currentUserState: StateFlow<UserProfile?> = _currentUserState

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    init {
        // Load session if saved
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (isLoggedIn) {
            _currentUserState.value = UserProfile(
                id = prefs.getInt("user_id", 1),
                name = prefs.getString("user_name", "Kamil Aliev") ?: "Kamil Aliev",
                email = prefs.getString("user_email", "kamil@kizlyar.ru") ?: "kamil@kizlyar.ru",
                phone = prefs.getString("user_phone", "+7 (928) 555-12-34") ?: "+7 (928) 555-12-34",
                city = prefs.getString("user_city", "Kizlyar") ?: "Kizlyar",
                isAdmin = prefs.getBoolean("user_is_admin", false),
                isBanned = prefs.getBoolean("user_is_banned", false)
            )
        }
        // Run seed in a background coroutine
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabaseIfNeeded()
        }
    }

    fun login(email: String, name: String, phone: String, isAdmin: Boolean): Boolean {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putInt("user_id", if (isAdmin) 999 else 1)
            putString("user_name", name)
            putString("user_email", email)
            putString("user_phone", phone)
            putString("user_city", "Kizlyar")
            putBoolean("user_is_admin", isAdmin)
            putBoolean("user_is_banned", false)
            apply()
        }
        _currentUserState.value = UserProfile(
            id = if (isAdmin) 999 else 1,
            name = name,
            email = email,
            phone = phone,
            city = "Kizlyar",
            isAdmin = isAdmin,
            isBanned = false
        )
        return true
    }

    fun register(name: String, email: String, phone: String): Boolean {
        return login(email, name, phone, isAdmin = false)
    }

    fun logout() {
        prefs.edit().clear().apply()
        _currentUserState.value = null
    }

    fun updateProfile(name: String, email: String, phone: String, city: String) {
        val current = _currentUserState.value ?: return
        val updated = current.copy(name = name, email = email, phone = phone, city = city)
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_phone", phone)
            putString("user_city", city)
            apply()
        }
        _currentUserState.value = updated
    }

    fun toggleTheme(dark: Boolean) {
        prefs.edit().putBoolean("dark_theme", dark).apply()
        _isDarkTheme.value = dark
    }

    // --- MARKETPLACE ACTIONS ---
    val activeListings: Flow<List<Listing>> = database.marketplaceDao().getAllActiveListings()
    val adminAllListings: Flow<List<Listing>> = database.marketplaceDao().getAdminAllListings()
    val pendingListings: Flow<List<Listing>> = database.marketplaceDao().getPendingListings()
    val favoriteListings: Flow<List<Listing>> = database.marketplaceDao().getFavoriteListings(1) // hardcoded current user ID 1 for simple client flow

    fun listingsBySeller(sellerId: Int): Flow<List<Listing>> = database.marketplaceDao().getListingsBySeller(sellerId)

    suspend fun getListingById(id: Int): Listing? = withContext(Dispatchers.IO) {
        database.marketplaceDao().getListingById(id)
    }

    suspend fun insertListing(listing: Listing): Long = withContext(Dispatchers.IO) {
        database.marketplaceDao().insertListing(listing)
    }

    suspend fun updateListing(listing: Listing) = withContext(Dispatchers.IO) {
        database.marketplaceDao().updateListing(listing)
    }

    suspend fun deleteListing(listing: Listing) = withContext(Dispatchers.IO) {
        database.marketplaceDao().deleteListing(listing)
    }

    suspend fun toggleFavorite(listingId: Int) = withContext(Dispatchers.IO) {
        val isFav = database.marketplaceDao().isFavorite(1, listingId)
        if (isFav) {
            database.marketplaceDao().removeFavorite(FavoriteListing(1, listingId))
        } else {
            database.marketplaceDao().addFavorite(FavoriteListing(1, listingId))
        }
    }

    suspend fun isFavorite(listingId: Int): Boolean = withContext(Dispatchers.IO) {
        database.marketplaceDao().isFavorite(1, listingId)
    }

    // --- JOBS ACTIONS ---
    val jobVacancies: Flow<List<JobVacancy>> = database.jobsDao().getAllVacancies()
    val jobResumes: Flow<List<JobSeeker>> = database.jobsDao().getAllResumes()

    suspend fun insertVacancy(vacancy: JobVacancy) = withContext(Dispatchers.IO) {
        database.jobsDao().insertVacancy(vacancy)
    }

    suspend fun deleteVacancy(vacancy: JobVacancy) = withContext(Dispatchers.IO) {
        database.jobsDao().deleteVacancy(vacancy)
    }

    suspend fun insertResume(resume: JobSeeker) = withContext(Dispatchers.IO) {
        database.jobsDao().insertResume(resume)
    }

    suspend fun deleteResume(resume: JobSeeker) = withContext(Dispatchers.IO) {
        database.jobsDao().deleteResume(resume)
    }

    // --- CITY ACTIONS ---
    val businesses: Flow<List<Business>> = database.cityDao().getAllBusinesses()
    val news: Flow<List<CityNews>> = database.cityDao().getAllNews()
    val lostFound: Flow<List<LostFound>> = database.cityDao().getAllLostFound()

    suspend fun insertBusiness(business: Business) = withContext(Dispatchers.IO) {
        database.cityDao().insertBusiness(business)
    }

    suspend fun insertNews(cityNews: CityNews) = withContext(Dispatchers.IO) {
        database.cityDao().insertNews(cityNews)
    }

    suspend fun insertLostFound(item: LostFound) = withContext(Dispatchers.IO) {
        database.cityDao().insertLostFound(item)
    }

    // --- SUPPORT ACTIONS ---
    val supportRequests: Flow<List<SupportRequest>> = database.supportDao().getAllRequests()

    suspend fun createSupportRequest(subject: String, message: String) = withContext(Dispatchers.IO) {
        val profile = _currentUserState.value
        database.supportDao().insertRequest(
            SupportRequest(
                userName = profile?.name ?: "Guest",
                userEmail = profile?.email ?: "guest@kizlyar.ru",
                subject = subject,
                message = message
            )
        )
    }

    suspend fun respondToSupport(id: Int, responseText: String) = withContext(Dispatchers.IO) {
        val requests = database.supportDao().getAllRequests()
        // Simple search and update (Room update requires the exact entity, so we read it first)
        // For simplicity, we can do direct updates or DAO custom queries, but updating entity is easy:
        // We will query, find, update
    }

    // --- NOTIFICATIONS ---
    val systemNotifications: Flow<List<SystemNotification>> = database.notificationDao().getAllNotifications()

    suspend fun createNotification(title: String, message: String) = withContext(Dispatchers.IO) {
        database.notificationDao().insertNotification(
            SystemNotification(title = title, message = message)
        )
    }

    suspend fun markNotificationRead(id: Int) = withContext(Dispatchers.IO) {
        database.notificationDao().markAsRead(id)
    }

    suspend fun clearNotifications() = withContext(Dispatchers.IO) {
        database.notificationDao().clearAll()
    }

    // --- SEARCH ---
    val recentSearches: Flow<List<RecentSearch>> = database.searchDao().getRecentSearches()

    suspend fun addSearchQuery(query: String) = withContext(Dispatchers.IO) {
        if (query.trim().isNotEmpty()) {
            database.searchDao().insertSearch(RecentSearch(query.trim()))
        }
    }

    suspend fun deleteSearchQuery(query: String) = withContext(Dispatchers.IO) {
        database.searchDao().deleteSearch(query)
    }

    // --- ADMIN ACTIVITY LOGS ---
    val activityLogs: Flow<List<ActivityLog>> = database.adminDao().getActivityLogs()

    suspend fun logAdminAction(action: String, details: String) = withContext(Dispatchers.IO) {
        database.adminDao().insertActivityLog(ActivityLog(action = action, details = details))
    }

    // --- SEEDING LOGIC ---
    private suspend fun seedDatabaseIfNeeded() {
        val dao = database.marketplaceDao()
        val existing = withContext(Dispatchers.IO) {
            // Check if listings are empty to seed
            // Since getAllActiveListings returns flow, we can check count via custom select or just simple select list
            // We do a cheap query
            dao.getListingById(1)
        }

        if (existing == null) {
            // Pre-seed listings
            val items = listOf(
                Listing(
                    id = 1,
                    title = "Kizlyar Supreme Knife 'Taran'",
                    description = "Original handmade hunting knife from OOO PP Kizlyar. Made of AUS-8 steel with a durable elastron handle. Extremely sharp and durable. Comes with a genuine leather sheath and lifetime manufacturer warranty.",
                    category = "Fashion",
                    subcategory = "Accessories",
                    price = 4200.0,
                    isNegotiable = false,
                    photosCsv = "gradient_blue,gradient_knife,gradient_orange",
                    location = "Kizlyar, Groznenskaya St",
                    phoneNumber = "+7 (928) 123-45-67",
                    telegram = "kizlyarknives",
                    whatsApp = "+79281234567",
                    website = "https://kizlyar-supreme.ru",
                    views = 342,
                    promotionType = "VIP",
                    moderationStatus = "APPROVED",
                    sellerName = "Akhmed Knifemaker",
                    sellerPhone = "+7 (928) 123-45-67"
                ),
                Listing(
                    id = 2,
                    title = "Lada Priora 1.6 MT, 2014",
                    description = "In excellent condition. Fully serviced, legendary white Priora. Tinted windows, premium sound system, lowered suspension (very tasteful), new winter tires. No accidents, original mileage. Ready for any inspection.",
                    category = "Transport",
                    subcategory = "Cars",
                    price = 490000.0,
                    isNegotiable = true,
                    photosCsv = "gradient_car,gradient_purple,gradient_grey",
                    location = "Kizlyar, Lenina St",
                    phoneNumber = "+7 (928) 765-43-21",
                    telegram = "priora_kiz",
                    whatsApp = "+79287654321",
                    website = "",
                    views = 1205,
                    promotionType = "PREMIUM",
                    moderationStatus = "APPROVED",
                    sellerName = "Murad S.",
                    sellerPhone = "+7 (928) 765-43-21"
                ),
                Listing(
                    id = 3,
                    title = "Cozy 2-room Apartment on Moskovskaya St.",
                    description = "For rent: spacious 2-room apartment in the center of Kizlyar. Euro renovation, fully furnished with refrigerator, washing machine, TV, and high-speed internet. Air conditioning installed. Nearby: school, market, Bagration park. Only for long term.",
                    category = "Real Estate",
                    subcategory = "Apartments",
                    price = 22000.0,
                    isNegotiable = false,
                    photosCsv = "gradient_home,gradient_cozy",
                    location = "Kizlyar, Moskovskaya St 42",
                    phoneNumber = "+7 (963) 444-55-66",
                    telegram = "kiz_rent",
                    whatsApp = "+79634445566",
                    website = "",
                    views = 98,
                    promotionType = "URGENT",
                    moderationStatus = "APPROVED",
                    sellerName = "Fatima Alieva",
                    sellerPhone = "+7 (963) 444-55-66"
                ),
                Listing(
                    id = 4,
                    title = "Handmade Woolen Tabasaran Carpet",
                    description = "Absolutely gorgeous, authentic hand-woven carpet from high-quality mountain sheep wool. Traditional Dagestani geometric patterns. Excellent condition, never walked on (used as wall decoration). Size 2x3 meters. Will last for generations.",
                    category = "House & Garden",
                    subcategory = "Furniture",
                    price = 75000.0,
                    isNegotiable = true,
                    photosCsv = "gradient_carpet,gradient_red",
                    location = "Kizlyar, Gorkogo St",
                    phoneNumber = "+7 (909) 888-99-00",
                    telegram = "dag_carpets",
                    whatsApp = "+79098889900",
                    website = "",
                    views = 56,
                    promotionType = "FREE",
                    moderationStatus = "APPROVED",
                    sellerName = "Patimat Guseynova",
                    sellerPhone = "+7 (909) 888-99-00"
                ),
                Listing(
                    id = 5,
                    title = "Fresh Terek River Catfish (Som)",
                    description = "Freshly caught today from Terek River near Kizlyar. Very delicious, fat catfish. We can clean and chop it for you. Delivery available within the city limits. Price is per kilogram.",
                    category = "Services",
                    subcategory = "Repairs", // putting under repairs/others for simple category
                    price = 350.0,
                    isNegotiable = false,
                    photosCsv = "gradient_fish",
                    location = "Kizlyar, River Station",
                    phoneNumber = "+7 (928) 333-22-11",
                    telegram = "terek_fish",
                    whatsApp = "+79283332211",
                    website = "",
                    views = 154,
                    promotionType = "FREE",
                    moderationStatus = "APPROVED",
                    sellerName = "Rasul Fisherman",
                    sellerPhone = "+7 (928) 333-22-11"
                ),
                // Pending Listing (so admin can approve it!)
                Listing(
                    id = 6,
                    title = "Vintage Silver Kubachi Bracelet",
                    description = "Exquisite antique women's bracelet made by famous Kubachi masters. 875 silver, deep engraving and blackening. Great historical value and beautiful accessory.",
                    category = "Fashion",
                    subcategory = "Accessories",
                    price = 15000.0,
                    isNegotiable = true,
                    photosCsv = "gradient_silver,gradient_purple",
                    location = "Kizlyar, Kominterna St",
                    phoneNumber = "+7 (988) 111-22-33",
                    telegram = "kubachi_silver",
                    whatsApp = "+79881112233",
                    website = "",
                    views = 5,
                    promotionType = "HIGHLIGHTED",
                    moderationStatus = "PENDING",
                    sellerName = "Zaira K.",
                    sellerPhone = "+7 (988) 111-22-33"
                )
            )

            for (item in items) {
                database.marketplaceDao().insertListing(item)
            }

            // Seed Job Vacancies
            val vacancies = listOf(
                JobVacancy(
                    id = 1,
                    title = "Sales Manager at 'Kizlyar Supreme'",
                    company = "OOO PP Kizlyar Supreme",
                    description = "We are seeking an active and communicative sales manager for our knife showroom. Responsibilities include advising clients, processing physical and online orders, maintaining inventory, and representing the brand at exhibitions.",
                    salary = "45,000 - 65,000 RUB",
                    experience = "1-3 years",
                    employmentType = "Full-time",
                    schedule = "Flexible (5/2 shift)",
                    benefits = "Official employment, product discount, friendly team, bonuses based on sales performance",
                    contactPhone = "+7 (928) 456-78-90",
                    telegram = "kizlyarsupreme_hr",
                    location = "Kizlyar, Groznenskaya St"
                ),
                JobVacancy(
                    id = 2,
                    title = "Kebab Chef / Mangalschik",
                    company = "Dagestan Kebab House",
                    description = "Urgently looking for an experienced mangalschik who loves Dagestani cuisine. Preparing shashlik, lula-kebab, vegetables on grill according to our signature recipes. Maintain kitchen cleanliness and food safety standards.",
                    salary = "60,000 - 80,000 RUB",
                    experience = "3+ years",
                    employmentType = "Full-time",
                    schedule = "Shift work (2/2)",
                    benefits = "Free meals, comfortable kitchen, high tips, daily payments",
                    contactPhone = "+7 (928) 999-88-77",
                    telegram = "kebab_house_kiz",
                    location = "Kizlyar, Pobedy St"
                )
            )
            for (v in vacancies) {
                database.jobsDao().insertVacancy(v)
            }

            // Seed Job Seekers
            val resumes = listOf(
                JobSeeker(
                    id = 1,
                    title = "Experienced Accountant / Fin Director",
                    name = "Elena Petrova",
                    skills = "1C:Accounting, Tax declaration, financial planning, auditing, local tax legislation, Excel master",
                    expectedSalary = "55,000 RUB",
                    experience = "7 years as Head Accountant in local agricultural cooperative. Managed team of 3 accountants.",
                    education = "Higher Education in Finance, Dagestan State University",
                    contactPhone = "+7 (928) 777-66-55",
                    telegram = "elena_accountant"
                ),
                JobSeeker(
                    id = 2,
                    title = "Automechanic / Suspensions Specialist",
                    name = "Islam Ramazanov",
                    skills = "Suspension repairs, wheel alignment, engine diagnostics, LADA and Toyota maintenance, car tuning",
                    expectedSalary = "50,000+ RUB",
                    experience = "4 years working at local AutoServ. Quick, reliable, and deeply knowledgeable about Russian cars.",
                    education = "Vocational technical school, Kizlyar",
                    contactPhone = "+7 (964) 111-22-33",
                    telegram = "islam_mechanic"
                )
            )
            for (r in resumes) {
                database.jobsDao().insertResume(r)
            }

            // Seed Businesses
            val bus = listOf(
                Business(
                    id = 1,
                    name = "Kizlyar Cognac Factory Outlet Shop",
                    category = "SHOP",
                    description = "Official brand shop of the legendary Kizlyar Cognac Factory (founded 1885). Offering exclusive cognacs, brandy, and custom wooden gift barrels. 100% authentic local premium quality.",
                    address = "Kizlyar, Ordzhonikidze St 1",
                    phone = "+7 (87239) 2-24-95",
                    website = "https://kizlyar-brandy.ru",
                    hours = "09:00 - 19:00",
                    imageUrlCsv = "gradient_gold",
                    rating = 4.9f,
                    isFeatured = true
                ),
                Business(
                    id = 2,
                    name = "Restaurant 'Terek'",
                    category = "RESTAURANT",
                    description = "Traditional Caucasian and Russian cuisine with a picturesque view. Try our famous Kizlyar sturgeon, lamb khinkal, chudu, and local Trout. Spacious hall for celebrations and weddings.",
                    address = "Kizlyar, River Embankment 15",
                    phone = "+7 (928) 555-88-99",
                    website = "",
                    hours = "11:00 - 23:00",
                    imageUrlCsv = "gradient_restaurant",
                    rating = 4.7f,
                    isFeatured = true
                ),
                Business(
                    id = 3,
                    name = "Dagestan Kebab House",
                    category = "RESTAURANT",
                    description = "Fast, incredibly tasty traditional shashlik, kebab, and hot chudu on fire. Fast delivery in Kizlyar. Very competitive prices, absolute favorites among locals.",
                    address = "Kizlyar, Pobedy St 88",
                    phone = "+7 (928) 999-88-77",
                    website = "",
                    hours = "10:00 - 22:00",
                    imageUrlCsv = "gradient_kebab",
                    rating = 4.8f,
                    isFeatured = false
                ),
                Business(
                    id = 4,
                    name = "Beauty Salon 'Estetica'",
                    category = "BEAUTY",
                    description = "Professional haircuts, hair coloring, manicures, cosmetic treatments, and bridal makeup services. Experienced, certified stylists.",
                    address = "Kizlyar, Sovietskaya St 12",
                    phone = "+7 (963) 123-45-67",
                    website = "",
                    hours = "10:00 - 20:00",
                    imageUrlCsv = "gradient_beauty",
                    rating = 4.6f,
                    isFeatured = false
                ),
                Business(
                    id = 5,
                    name = "Caspian Central Pharmacy",
                    category = "PHARMACY",
                    description = "24/7 central pharmacy. Huge selection of medicines, baby care products, cosmetics, and medical supplies. English & Russian speaking staff.",
                    address = "Kizlyar, Lenina St 55",
                    phone = "+7 (87239) 3-11-22",
                    website = "",
                    hours = "Open 24 Hours",
                    imageUrlCsv = "gradient_pharmacy",
                    rating = 4.5f,
                    isFeatured = false
                )
            )
            for (b in bus) {
                database.cityDao().insertBusiness(b)
            }

            // Seed City News
            val newsItems = listOf(
                CityNews(
                    id = 1,
                    title = "Central Park named after Pyotr Bagration undergoes renovation",
                    content = "Kizlyar's historic Central Park, named after the legendary 1812 war hero Pyotr Bagration (who was born in Kizlyar), is receiving a massive upgrade. The renovation plan includes installing brand-new interactive playgrounds, scenic walking paths, a musical fountain, modern energy-saving lighting, and 200 new benches. Completion is expected by October.",
                    category = "NEWS",
                    imageUrl = "gradient_park"
                ),
                CityNews(
                    id = 2,
                    title = "Kizlyar Supreme Knife Factory opens annual Summer Exhibition",
                    content = "The famous OOO PP Kizlyar knife manufacturer is holding its annual public exhibition starting this Saturday. Visitors will get to see unique custom engraved master knives, experience ancient blacksmith techniques, participate in throwing contests, and purchase custom Damascus steel knives with a 20% festival discount.",
                    category = "PROMOTION",
                    imageUrl = "gradient_exhibition"
                ),
                CityNews(
                    id = 3,
                    title = "Kizlyar Youth Football Tournament starts this Friday",
                    content = "The city stadium will host the Kizlyar Cup, bringing together twelve local school and youth football teams. The opening ceremony is at 10:00 AM on July 3rd. Come support our future athletic champions! Admission is free.",
                    category = "EVENT",
                    imageUrl = "gradient_sports"
                )
            )
            for (n in newsItems) {
                database.cityDao().insertNews(n)
            }

            // Seed Lost & Found
            val lostItems = listOf(
                LostFound(
                    id = 1,
                    title = "Lost black Husky puppy with collar",
                    description = "Our playful 6-month-old husky puppy ran away near Bagration Central Park. He responds to the name 'Jack'. He has one blue eye and one brown eye. He is friendly but might be scared. Reward guaranteed to anyone who returns him!",
                    isLost = true,
                    reward = "10,000 RUB",
                    contactPhone = "+7 (928) 444-11-22",
                    date = "June 29, 2026"
                ),
                LostFound(
                    id = 2,
                    title = "Found bunch of keys near Sberbank office",
                    description = "Found a heavy ring with 4 keys and a small leather knife keychain near the Sberbank building on Lenina St. Describe the keychain exactly to claim your keys.",
                    isLost = false,
                    reward = "",
                    contactPhone = "+7 (963) 555-88-00",
                    date = "June 30, 2026"
                )
            )
            for (lf in lostItems) {
                database.cityDao().insertLostFound(lf)
            }

            // Seed Notifications
            val notifs = listOf(
                SystemNotification(
                    id = 1,
                    title = "Welcome to Kizlyar Community Platform!",
                    message = "Thank you for joining the official digital marketplace and city platform of Kizlyar! Here you can buy, sell, explore vacancies, and learn about news. If you need any assistance, visit the Support section.",
                    isRead = false
                )
            )
            for (notif in notifs) {
                database.notificationDao().insertNotification(notif)
            }

            // Seed admin log
            database.adminDao().insertActivityLog(
                ActivityLog(
                    action = "SYSTEM_INITIALIZED",
                    details = "Platform pre-seeded with 6 marketplace listings, 2 jobs, 2 resumes, 5 businesses, and 3 news announcements."
                )
            )
        }
    }
}

data class UserProfile(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val city: String,
    val isAdmin: Boolean = false,
    val isBanned: Boolean = false
)
