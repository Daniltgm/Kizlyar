package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.data.Listing
import com.example.ui.components.KizlyarAddressAutocompleteField
import com.example.ui.components.KizlyarPhoneField
import com.example.ui.components.ListingImagePlaceholder
import com.example.viewmodel.MainViewModel

// Define categories matching our seed data
val CATEGORIES = listOf("All", "Real Estate", "Transport", "Electronics", "Services", "Fashion", "House & Garden")
val SUBCATEGORIES = mapOf(
    "Real Estate" to listOf("Apartments", "Houses", "Land", "Commercial"),
    "Transport" to listOf("Cars", "Auto parts", "Services", "Special equipment"),
    "Electronics" to listOf("Phones", "Laptops", "TV & Audio", "Appliances"),
    "Services" to listOf("Repairs", "Beauty", "Transport services", "Tutors", "Cleaning"),
    "Fashion" to listOf("Clothing", "Shoes", "Accessories", "Jewelry"),
    "House & Garden" to listOf("Furniture", "Plants", "Decorations", "Construction")
)

@Composable
fun CategoryIcon(category: String, tint: Color, modifier: Modifier = Modifier) {
    val icon = when (category) {
        "All" -> Icons.Default.GridView
        "Real Estate" -> Icons.Default.Home
        "Transport" -> Icons.Default.DirectionsCar
        "Electronics" -> Icons.Default.Devices
        "Services" -> Icons.Default.Build
        "Fashion" -> Icons.Default.Checkroom
        "House & Garden" -> Icons.Default.Yard
        else -> Icons.Default.Category
    }
    Icon(icon, contentDescription = null, modifier = modifier, tint = tint)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: MainViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit
) {
    val listings by viewModel.filteredListings.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState(emptyList())
    val favoriteListings by viewModel.favoriteListings.collectAsState(emptyList())

    var showFilterDialog by remember { mutableStateOf(false) }
    var showRecentSearchList by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.searchQuery.value = it
                        showRecentSearchList = true
                    },
                    placeholder = { Text("Search in Kizlyar...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) },
                    trailingIcon = {
                        Row {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = ""; showRecentSearchList = false }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                            IconButton(onClick = { showFilterDialog = true }) {
                                Icon(Icons.Default.Tune, contentDescription = "Filters", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, shape = RoundedCornerShape(16.dp))
                        .testTag("marketplace_search_input")
                )

                // Autocomplete suggestion dropdown / recent searches overlay
                if (showRecentSearchList && (searchQuery.isNotEmpty() || recentSearches.isNotEmpty())) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .zIndex(10f),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            // Autocomplete items
                            val suggestions = viewModel.getAutocompleteSuggestions(searchQuery)
                            if (suggestions.isNotEmpty()) {
                                Text("Suggestions", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                suggestions.take(4).forEach { suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.searchQuery.value = suggestion
                                                viewModel.recordSearch(suggestion)
                                                showRecentSearchList = false
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.ArrowOutward, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(suggestion, fontSize = 14.sp)
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }

                            // Recent Searches
                            if (recentSearches.isNotEmpty() && searchQuery.isEmpty()) {
                                Text("Recent Searches", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                recentSearches.take(4).forEach { rs ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    viewModel.searchQuery.value = rs.query
                                                    showRecentSearchList = false
                                                },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(rs.query, fontSize = 14.sp)
                                        }
                                        IconButton(onClick = { viewModel.deleteSearch(rs.query) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Delete", modifier = Modifier.size(14.dp), tint = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Horizontal Category Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(CATEGORIES) { cat ->
                val isSelected = selectedCat == cat
                val cardBackground = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                val cardBorder = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                Surface(
                    onClick = { viewModel.selectedCategory.value = cat },
                    modifier = Modifier
                        .width(96.dp)
                        .height(84.dp)
                        .shadow(if (isSelected) 6.dp else 2.dp, shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = cardBackground,
                    border = cardBorder
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CategoryIcon(
                                category = cat,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Listings grid
        if (listings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Inbox,
                        contentDescription = "Empty",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No listings found", fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("Try resetting filters or changing your query", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.8f))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .testTag("marketplace_grid"),
                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(listings, key = { it.id }) { listing ->
                    val isFav = favoriteListings.any { it.id == listing.id }
                    ListingItemCard(
                        listing = listing,
                        isFavorite = isFav,
                        onClick = { onNavigateToDetail(listing.id) },
                        onFavoriteToggle = { viewModel.toggleFavorite(listing.id) }
                    )
                }
            }
        }

        // Advanced Filters Dialog
        if (showFilterDialog) {
            AdvancedFiltersDialog(
                viewModel = viewModel,
                onDismiss = { showFilterDialog = false }
            )
        }
    }
}

@Composable
fun ListingItemCard(
    listing: Listing,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    // Determine promo border styling
    val borderStroke = when (listing.promotionType) {
        "VIP" -> BorderStroke(2.dp, Color(0xFFD29F3A))
        "PREMIUM" -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        "URGENT" -> BorderStroke(2.dp, Color(0xFFFF5252))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(4.dp, shape = RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
        ) {
            // Main image placeholder (perfect square)
            val firstPhoto = listing.photosCsv.split(",").firstOrNull() ?: "gradient_blue"
            ListingImagePlaceholder(
                photoId = firstPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
            )

            // Promo Badge overlays
            if (listing.promotionType != "FREE") {
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (listing.promotionType) {
                                "VIP" -> Color(0xFFD29F3A)
                                "PREMIUM" -> MaterialTheme.colorScheme.primary
                                "URGENT" -> Color(0xFFFF5252)
                                else -> Color.Gray
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        listing.promotionType,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Favorite button overlay (interactive ripple)
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .shadow(2.dp, CircleShape)
                    .background(Color.White.copy(alpha = 0.9f), CircleShape)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Details Column
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = "${listing.price.toInt()} ₽",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            if (listing.isNegotiable) {
                Text(
                    "Negotiable",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = listing.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = listing.location,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFiltersDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val minPrice by viewModel.minPrice.collectAsState()
    val maxPrice by viewModel.maxPrice.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val promoType by viewModel.selectedPromotionType.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filter & Sort Options") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Price Range
                Text("Price Range (₽)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = minPrice,
                        onValueChange = { viewModel.minPrice.value = it },
                        placeholder = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPrice,
                        onValueChange = { viewModel.maxPrice.value = it },
                        placeholder = { Text("Max") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Sort By selection
                Text("Sort By", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val sorts = listOf("Newest", "Oldest", "Cheapest", "Most Expensive", "Most Viewed")
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sorts.forEach { sort ->
                        val isSel = sortOrder == sort
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.sortOrder.value = sort },
                            label = { Text(sort) }
                        )
                    }
                }

                // Promotion Plan
                Text("Promotion Package", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val promos = listOf("All", "VIP", "PREMIUM", "URGENT", "FREE")
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    promos.forEach { p ->
                        val isSel = promoType == p
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.selectedPromotionType.value = p },
                            label = { Text(p) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Apply Filters") }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    viewModel.minPrice.value = ""
                    viewModel.maxPrice.value = ""
                    viewModel.sortOrder.value = "Newest"
                    viewModel.selectedPromotionType.value = "All"
                    onDismiss()
                }
            ) {
                Text("Reset All")
            }
        }
    )
}

// --- LISTING DETAIL SCREEN ---
@Composable
fun ListingDetailView(
    listingId: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    var listing by remember { mutableStateOf<Listing?>(null) }
    var isFavorite by remember { mutableStateOf(false) }

    LaunchedEffect(listingId) {
        listing = viewModel.getListingById(listingId)
        isFavorite = viewModel.isFavorite(listingId)
    }

    if (listing == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val current = listing!!
    val photos = current.photosCsv.split(",")
    var activePhotoIndex by remember { mutableStateOf(0) }
    var showGalleryModal by remember { mutableStateOf(false) }

    val user = viewModel.currentUser.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Back Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
            }
            Row {
                IconButton(onClick = {
                    viewModel.toggleFavorite(current.id)
                    isFavorite = !isFavorite
                }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(onClick = {
                    // Simulated Share Intent
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Checkout this amazing listing from Kizlyar! ${current.title} for ${current.price} RUB.")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Listing"))
                }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share")
                }
                if (user?.id == current.sellerId) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Listing")
                    }
                }
            }
        }

        // Perfect Square Photo Slider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable { showGalleryModal = true }
        ) {
            ListingImagePlaceholder(
                photoId = photos[activePhotoIndex],
                modifier = Modifier.fillMaxSize(),
                showLabel = true
            )

            // Navigation Arrows on Slider
            if (photos.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            activePhotoIndex = if (activePhotoIndex > 0) activePhotoIndex - 1 else photos.size - 1
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            activePhotoIndex = if (activePhotoIndex < photos.size - 1) activePhotoIndex + 1 else 0
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White)
                    }
                }

                // Dot Indicators
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    photos.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (idx == activePhotoIndex) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // Details Panel
        Column(modifier = Modifier.padding(16.dp)) {
            // Price & Negotiable tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${current.price.toInt()} ₽",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                if (current.isNegotiable) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Negotiable", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(current.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle info: category, location, views
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(current.category, fontSize = 12.sp, color = Color.Gray)
                Text("•", fontSize = 12.sp, color = Color.Gray)
                Text(current.location, fontSize = 12.sp, color = Color.Gray)
                Text("•", fontSize = 12.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RemoveRedEye, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(current.views.toString(), fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Admin moderation warning banners if not fully approved
            if (current.moderationStatus == "PENDING") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF9C4)) // Amber light
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Pending, contentDescription = null, tint = Color(0xFFFBC02D))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "This listing is currently under moderation. Once approved by the administrator, it will be visible to the public.",
                            fontSize = 12.sp,
                            color = Color(0xFF5D4037)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else if (current.moderationStatus == "REJECTED") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFCDD2)) // Red light
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFD32F2F))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Listing Rejected", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Reason: ${current.rejectionReason ?: "Violation of policies"}", fontSize = 12.sp, color = Color(0xFFC62828))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // CONTACT SYSTEM (NO INTERNAL CHAT)
            Text("Contact Seller", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Phone
                Button(
                    onClick = {
                        val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${current.phoneNumber}"))
                        context.startActivity(callIntent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Call")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call ${current.phoneNumber}")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // WhatsApp
                    Button(
                        onClick = {
                            val wsUrl = "https://wa.me/${current.whatsApp.filter { it.isDigit() }}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(wsUrl)))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Message, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp", color = Color.White)
                    }

                    // Telegram
                    Button(
                        onClick = {
                            val tgUrl = "https://t.me/${current.telegram}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(tgUrl)))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF24A1DE))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Telegram", color = Color.White)
                    }
                }

                if (current.website.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            val webUri = if (!current.website.startsWith("http")) "https://${current.website}" else current.website
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri)))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Visit Seller Website")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Description
            Text("Description", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                current.description,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Seller Info
            Text("Seller Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            current.sellerName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(current.sellerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Registered Local Resident", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // Fullscreen Gallery Modal View
    if (showGalleryModal) {
        Dialog(
            onDismissRequest = { showGalleryModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // Main Gallery Image Placeholder
                ListingImagePlaceholder(
                    photoId = photos[activePhotoIndex],
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .align(Alignment.Center)
                )

                // Close Button
                IconButton(
                    onClick = { showGalleryModal = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                // Swiper arrows
                if (photos.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            activePhotoIndex = if (activePhotoIndex > 0) activePhotoIndex - 1 else photos.size - 1
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Text("${activePhotoIndex + 1} / ${photos.size}", color = Color.White, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            activePhotoIndex = if (activePhotoIndex < photos.size - 1) activePhotoIndex + 1 else 0
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
        }
    }
}

// --- CREATE & EDIT LISTING SCREEN ---
@Composable
fun CreateEditListingScreen(
    viewModel: MainViewModel,
    listingId: Int? = null, // null for create, non-null for edit
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val existing = remember(listingId) {
        if (listingId != null) {
            // Wait for coroutine inside launched effect to get details
            null
        } else null
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Real Estate") }
    var subcategory by remember { mutableStateOf("Apartments") }
    var price by remember { mutableStateOf("") }
    var isNegotiable by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var telegram by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var promotionType by remember { mutableStateOf("FREE") }

    // Multi photo selection array
    val photoOptions = listOf("gradient_blue", "gradient_knife", "gradient_car", "gradient_home", "gradient_carpet", "gradient_fish", "gradient_silver", "gradient_purple", "gradient_orange", "gradient_grey")
    val selectedPhotos = remember { mutableStateListOf<String>() }

    var showCropDialog by remember { mutableStateOf(false) }
    var selectedPhotoToCrop by remember { mutableStateOf("") }
    var showEditConfirmation by remember { mutableStateOf(false) }
    var showPaymentDrawer by remember { mutableStateOf(false) }
    var showPreviewSheet by remember { mutableStateOf(false) }

    LaunchedEffect(listingId) {
        if (listingId != null) {
            val details = viewModel.getListingById(listingId)
            if (details != null) {
                title = details.title
                description = details.description
                category = details.category
                subcategory = details.subcategory
                price = details.price.toInt().toString()
                isNegotiable = details.isNegotiable
                location = details.location
                phone = details.phoneNumber.filter { it.isDigit() }.drop(1) // remove leading country code
                telegram = details.telegram
                whatsapp = details.whatsApp
                website = details.website
                promotionType = details.promotionType
                selectedPhotos.clear()
                selectedPhotos.addAll(details.photosCsv.split(","))
            }
        }
    }

    fun submitData() {
        val parsedPrice = price.toDoubleOrNull() ?: 0.0
        val finalPhotos = if (selectedPhotos.isEmpty()) listOf("gradient_blue") else selectedPhotos.toList()

        if (listingId == null) {
            viewModel.submitListing(
                title = title,
                description = description,
                category = category,
                subcategory = subcategory,
                price = parsedPrice,
                isNegotiable = isNegotiable,
                photos = finalPhotos,
                location = location,
                phoneNumber = "+7$phone",
                telegram = telegram,
                whatsApp = whatsapp,
                website = website,
                promotionType = promotionType,
                isDraft = false
            )
        } else {
            viewModel.editListing(
                id = listingId,
                title = title,
                description = description,
                category = category,
                subcategory = subcategory,
                price = parsedPrice,
                isNegotiable = isNegotiable,
                photos = finalPhotos,
                location = location,
                phoneNumber = "+7$phone",
                telegram = telegram,
                whatsApp = whatsapp,
                website = website,
                promotionType = promotionType,
                isDraft = false
            )
        }
        onSuccess()
    }

    fun handlePublishSubmit() {
        if (title.isBlank() || description.isBlank() || price.isBlank()) {
            Toast.makeText(context, "Please fill in all mandatory fields.", Toast.LENGTH_SHORT).show()
            return
        }

        // If paid promotion is requested, we intercept with simulated payment checkout
        if (promotionType != "FREE") {
            showPaymentDrawer = true
        } else {
            submitData()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (listingId == null) "Create Listing" else "Edit Listing",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onCancel) { Text("Cancel") }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Listing Title *") },
            placeholder = { Text("Original Kizlyar Supreme Knife") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Detailed Description *") },
            placeholder = { Text("Provide specifications, dimensions, condition...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // Dropdown selection category
        Text("Category Selection", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var catExpanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                Button(onClick = { catExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(category)
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    CATEGORIES.filter { it != "All" }.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                subcategory = SUBCATEGORIES[cat]?.first() ?: ""
                                catExpanded = false
                            }
                        )
                    }
                }
            }

            var subExpanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                Button(onClick = { subExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(subcategory)
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded = subExpanded, onDismissRequest = { subExpanded = false }) {
                    SUBCATEGORIES[category]?.forEach { sub ->
                        DropdownMenuItem(
                            text = { Text(sub) },
                            onClick = {
                                subcategory = sub
                                subExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Price Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (₽) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isNegotiable, onCheckedChange = { isNegotiable = it })
                Text("Negotiable", fontSize = 13.sp)
            }
        }

        // MULTI-PHOTO INTERACTIVE SELECTOR
        Text("Photos (Tap slot to choose and simulate CROP)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(10) { idx ->
                val hasPhoto = idx < selectedPhotos.size
                Card(
                    modifier = Modifier
                        .size(100.dp)
                        .clickable {
                            if (!hasPhoto) {
                                selectedPhotoToCrop = photoOptions.random()
                                showCropDialog = true
                            }
                        },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (hasPhoto) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ListingImagePlaceholder(selectedPhotos[idx], modifier = Modifier.fillMaxSize())
                            // Crop/Delete overlays
                            IconButton(
                                onClick = { selectedPhotos.removeAt(idx) },
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    .align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }

                            // Interactive Drag/Reordering buttons
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = {
                                        if (idx > 0) {
                                            val tmp = selectedPhotos[idx]
                                            selectedPhotos[idx] = selectedPhotos[idx - 1]
                                            selectedPhotos[idx - 1] = tmp
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.ChevronLeft, null, tint = Color.White)
                                }
                                IconButton(
                                    onClick = {
                                        if (idx < selectedPhotos.size - 1) {
                                            val tmp = selectedPhotos[idx]
                                            selectedPhotos[idx] = selectedPhotos[idx + 1]
                                            selectedPhotos[idx + 1] = tmp
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }

        // Smart Phone Mask Field
        KizlyarPhoneField(value = phone, onValueChange = { phone = it }, label = "Active Contact Phone *")

        KizlyarAddressAutocompleteField(value = location, onValueChange = { location = it })

        OutlinedTextField(
            value = telegram,
            onValueChange = { telegram = it },
            label = { Text("Telegram Username (e.g. m_aliev)") },
            leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = whatsapp,
            onValueChange = { whatsapp = it },
            label = { Text("WhatsApp Phone (e.g. +7928...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = website,
            onValueChange = { website = it },
            label = { Text("Optional Website / Link") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // TARIFICATION PLAN selection
        Text("Select Promotion Package", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        val packages = listOf(
            Triple("FREE", "Standard Listing", "0 ₽"),
            Triple("VIP", "Top priority, highlighted in Gold", "499 ₽"),
            Triple("PREMIUM", "Higher priority, highlighted in Teal", "299 ₽"),
            Triple("URGENT", "Eye-catching urgent badge", "199 ₽")
        )

        packages.forEach { pack ->
            val isSelected = promotionType == pack.first
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { promotionType = pack.first },
                colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(pack.second, fontWeight = FontWeight.Bold)
                        Text("Duration: 30 Days", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text(pack.third, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Preview & Publish Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { showPreviewSheet = true },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Visibility, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Live Preview")
            }

            Button(
                onClick = {
                    if (listingId != null) {
                        showEditConfirmation = true
                    } else {
                        handlePublishSubmit()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Publish, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (listingId == null) "Publish" else "Save Edits")
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // --- PHOTO CROP SIMULATION DIALOG ---
    if (showCropDialog) {
        Dialog(onDismissRequest = { showCropDialog = false }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Crop Photo (1:1 Ratio Mandate)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .border(2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        ListingImagePlaceholder(selectedPhotoToCrop, modifier = Modifier.fillMaxSize())
                        // Simulated cropping square overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(4.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(16.dp)
                                .border(2.dp, Color.White)
                        )
                    }

                    Text("Drag slide to zoom & adjust", fontSize = 12.sp, color = Color.Gray)
                    var zoomSliderValue by remember { mutableStateOf(1f) }
                    Slider(value = zoomSliderValue, onValueChange = { zoomSliderValue = it }, valueRange = 1f..3f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCropDialog = false }) { Text("Cancel") }
                        Button(onClick = {
                            selectedPhotos.add(selectedPhotoToCrop)
                            showCropDialog = false
                        }) { Text("Crop & Save") }
                    }
                }
            }
        }
    }

    // --- EDIT CONFIRMATION DIALOG ---
    if (showEditConfirmation) {
        AlertDialog(
            onDismissRequest = { showEditConfirmation = false },
            title = { Text("Moderation Warning") },
            text = { Text("Editing this listing will send it back to moderation. It will be hidden from the public feed until approved again. Continue?") },
            confirmButton = {
                Button(onClick = {
                    showEditConfirmation = false
                    handlePublishSubmit()
                }) { Text("Yes, Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showEditConfirmation = false }) { Text("Cancel") }
            }
        )
    }

    // --- PAYMENT GATEWAY DRAWER (M3 DIALOG MODAL) ---
    if (showPaymentDrawer) {
        var cardNumber by remember { mutableStateOf("") }
        var expDate by remember { mutableStateOf("") }
        var cvv by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showPaymentDrawer = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Secure Payment Gateway", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("You've selected a paid promotion package ($promotionType). Payment is securely held and only captured once an administrator approves your listing.", fontSize = 13.sp, color = Color.Gray)

                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = { if (it.length <= 16) cardNumber = it },
                        label = { Text("Card Number") },
                        placeholder = { Text("4000 1234 5678 9010") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = expDate,
                            onValueChange = { if (it.length <= 5) expDate = it },
                            label = { Text("Expiry (MM/YY)") },
                            placeholder = { Text("12/29") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cvv,
                            onValueChange = { if (it.length <= 3) cvv = it },
                            label = { Text("CVV") },
                            placeholder = { Text("123") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showPaymentDrawer = false }) { Text("Cancel") }
                        Button(onClick = {
                            showPaymentDrawer = false
                            submitData()
                        }) { Text("Pay & Submit") }
                    }
                }
            }
        }
    }

    // --- LIVE PREVIEW SHEET ---
    if (showPreviewSheet) {
        val finalPrice = price.toDoubleOrNull() ?: 0.0
        val finalPhotosCsv = if (selectedPhotos.isEmpty()) "gradient_blue" else selectedPhotos.joinToString(",")
        val previewUser = viewModel.currentUser.collectAsState().value

        Dialog(
            onDismissRequest = { showPreviewSheet = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Listing LIVE Preview", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            IconButton(onClick = { showPreviewSheet = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                    }
                }
            ) { inner ->
                Box(modifier = Modifier.padding(inner)) {
                    // Render details matching exact appearance
                    val simulatedListing = Listing(
                        id = 0,
                        title = title.ifEmpty { "Knife PP Kizlyar Taran" },
                        description = description.ifEmpty { "No description details provided yet." },
                        category = category,
                        subcategory = subcategory,
                        price = finalPrice,
                        isNegotiable = isNegotiable,
                        photosCsv = finalPhotosCsv,
                        location = location.ifEmpty { "Kizlyar, Center" },
                        phoneNumber = "+7$phone",
                        telegram = telegram,
                        whatsApp = whatsapp,
                        website = website,
                        promotionType = promotionType,
                        moderationStatus = "APPROVED",
                        sellerName = previewUser?.name ?: "Guest Seller",
                        sellerPhone = "+7$phone"
                    )
                    
                    // Render details inside simple card view to avoid viewModel database lookups
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                            ListingImagePlaceholder(selectedPhotos.firstOrNull() ?: "gradient_blue", modifier = Modifier.fillMaxSize())
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${simulatedListing.price.toInt()} ₽", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                            Text(simulatedListing.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Description", fontWeight = FontWeight.Bold)
                            Text(simulatedListing.description, fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

private val strokeSideSquare = Stroke(width = 4f)
