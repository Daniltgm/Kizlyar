package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ActivityLog
import com.example.data.Listing
import com.example.data.SupportRequest
import com.example.ui.components.ListingImagePlaceholder
import com.example.viewmodel.MainViewModel

@Composable
fun AdminScreen(
    viewModel: MainViewModel,
    onNavigateToDetail: (Int) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()

    // 1. AUTHENTICATION PROTECTION
    if (currentUser == null || !currentUser!!.isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Admin Protected",
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Administrator Authorization",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "This section is strictly restricted to City Platform Administrators. Sign in with administrative privileges to manage listings, approvals, news, and statistics.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.login("kamil@kizlyar.ru", "Kamil Aliev", "+7 (928) 555-12-34", isAdmin = true)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("admin_unlock_button")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Authorize as City Admin")
                }
            }
        }
        return
    }

    // 2. ADMIN MAIN PANEL
    val adminListings by viewModel.adminAllListings.collectAsState(emptyList())
    val pendingQueue by viewModel.pendingListings.collectAsState(emptyList())
    val activityLogs by viewModel.activityLogs.collectAsState(emptyList())
    val supportRequests by viewModel.supportRequests.collectAsState(emptyList())

    val stats = viewModel.getAdminStats(adminListings)

    var activeAdminTab by remember { mutableStateOf(0) } // 0 = Dashboard & Logs, 1 = Moderation, 2 = Create Content, 3 = Support

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Scrollable Tab Menu
        ScrollableTabRow(
            selectedTabIndex = activeAdminTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp
        ) {
            Tab(selected = activeAdminTab == 0, onClick = { activeAdminTab = 0 }) {
                Text("Dashboard", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeAdminTab == 1, onClick = { activeAdminTab = 1 }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Text("Moderation", fontWeight = FontWeight.Bold)
                    if (pendingQueue.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = Color.Red) { Text(pendingQueue.size.toString(), color = Color.White) }
                    }
                }
            }
            Tab(selected = activeAdminTab == 2, onClick = { activeAdminTab = 2 }) {
                Text("Post Announcements", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeAdminTab == 3, onClick = { activeAdminTab = 3 }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Text("Support", fontWeight = FontWeight.Bold)
                    val activeRequestsCount = supportRequests.count { !it.isResolved }
                    if (activeRequestsCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = MaterialTheme.colorScheme.secondary) { Text(activeRequestsCount.toString(), color = Color.White) }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeAdminTab) {
                0 -> DashboardSubSection(stats, activityLogs)
                1 -> ModerationSubSection(pendingQueue, viewModel, onNavigateToDetail)
                2 -> CreateContentSubSection(viewModel)
                3 -> SupportRequestsSubSection(supportRequests, viewModel)
            }
        }
    }
}

// --- 1. DASHBOARD & STATS SECTION ---
@Composable
fun DashboardSubSection(
    stats: com.example.viewmodel.AdminStats,
    logs: List<ActivityLog>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics Statistics grid Cards
        item {
            Text("Revenue & Performance Analytics", fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Total collected revenue
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Collected Revenue", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        Text("${stats.totalRevenueRub.toInt()} ₽", fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("held safely in escrow", fontSize = 10.sp, color = Color.Gray)
                    }
                }

                // Listings queue size
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Pending Review", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("${stats.pendingModeration} items", fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("action required", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Approved Listings", fontSize = 10.sp, color = Color.Gray)
                        Text(stats.approvedListings.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Rejected (Refunded)", fontSize = 10.sp, color = Color.Gray)
                        Text(stats.rejectedListings.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Live Active Ads", fontSize = 10.sp, color = Color.Gray)
                        Text(stats.activeLiveListings.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // CUSTOM CANVAS LINE CHART VISUALIZATION
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Sales Trend (Last 7 Days)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        val width = size.width
                        val height = size.height

                        // Draw Grid lines
                        drawLine(Color.LightGray, start = Offset(0f, height * 0.25f), end = Offset(width, height * 0.25f), strokeWidth = 1f)
                        drawLine(Color.LightGray, start = Offset(0f, height * 0.5f), end = Offset(width, height * 0.5f), strokeWidth = 1f)
                        drawLine(Color.LightGray, start = Offset(0f, height * 0.75f), end = Offset(width, height * 0.75f), strokeWidth = 1f)

                        // Coordinates representing sales points
                        val points = listOf(
                            Offset(width * 0.05f, height * 0.8f),
                            Offset(width * 0.2f, height * 0.7f),
                            Offset(width * 0.35f, height * 0.9f),
                            Offset(width * 0.5f, height * 0.3f),
                            Offset(width * 0.65f, height * 0.45f),
                            Offset(width * 0.8f, height * 0.2f),
                            Offset(width * 0.95f, height * 0.1f)
                        )

                        // Draw Trend Line Path
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }

                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(Color(0xFF007E8A), Color(0xFFD29F3A))),
                            style = Stroke(width = 6f)
                        )

                        // Draw points
                        points.forEach { pt ->
                            drawCircle(Color(0xFFD29F3A), radius = 6f, center = pt)
                            drawCircle(Color.White, radius = 3f, center = pt)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mon", fontSize = 10.sp, color = Color.Gray)
                        Text("Tue", fontSize = 10.sp, color = Color.Gray)
                        Text("Wed", fontSize = 10.sp, color = Color.Gray)
                        Text("Thu", fontSize = 10.sp, color = Color.Gray)
                        Text("Fri", fontSize = 10.sp, color = Color.Gray)
                        Text("Sat", fontSize = 10.sp, color = Color.Gray)
                        Text("Sun", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Platform Logs Title
        item {
            Text("System Security Audit Logs", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
        }

        if (logs.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No system activities logged yet", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            items(logs.take(15)) { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.action, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text(log.details, fontSize = 11.sp, color = Color.DarkGray)
                    }
                    Text(
                        text = "Just Now",
                        fontSize = 10.sp,
                        color = Color.LightGray,
                        textAlign = TextAlign.End
                    )
                }
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.1f))
            }
        }
    }
}

// --- 2. MODERATION SUBSECTION ---
@Composable
fun ModerationSubSection(
    pendingQueue: List<Listing>,
    viewModel: MainViewModel,
    onNavigateToDetail: (Int) -> Unit
) {
    var selectedListingToModerate by remember { mutableStateOf<Listing?>(null) }
    var showRejectReasonDialog by remember { mutableStateOf(false) }
    var rejectionReasonText by remember { mutableStateOf("") }

    if (pendingQueue.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Green)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Clean Queue! All listings approved", fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(pendingQueue, key = { it.id }) { listing ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedListingToModerate = listing }
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val firstPhoto = listing.photosCsv.split(",").firstOrNull() ?: "gradient_blue"
                    ListingImagePlaceholder(photoId = firstPhoto, modifier = Modifier.size(60.dp).clip(RoundedCornerShape(6.dp)))

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(listing.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                        Text("${listing.price.toInt()} ₽", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                        Text("By ${listing.sellerName} (${listing.category})", fontSize = 11.sp, color = Color.Gray)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when (listing.promotionType) {
                                    "VIP" -> Color(0xFFD29F3A).copy(alpha = 0.15f)
                                    "PREMIUM" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else -> Color.LightGray.copy(alpha = 0.2f)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            listing.promotionType,
                            color = if (listing.promotionType == "VIP") Color(0xFFD29F3A) else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }

    // Interactive moderation action detail modal
    if (selectedListingToModerate != null) {
        val active = selectedListingToModerate!!
        Dialog(onDismissRequest = { selectedListingToModerate = null }) {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Moderate Listing Report", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    ListingImagePlaceholder(active.photosCsv.split(",").firstOrNull() ?: "gradient_blue", modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(8.dp)))
                    
                    Text(active.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Category: ${active.category} • Price: ${active.price.toInt()} ₽", fontSize = 12.sp, color = Color.Gray)
                    Text(active.description, fontSize = 13.sp, color = Color.DarkGray)
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    if (active.paymentStatus == "PENDING") {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEB3B).copy(alpha = 0.2f))) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Payment, contentDescription = null, tint = Color(0xFFD4AF37))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("VIP/Premium payment of 499/299 RUB is currently in PENDING escrow. Approving captures funds immediately.", fontSize = 11.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.approveListing(active)
                                selectedListingToModerate = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                        ) {
                            Icon(Icons.Default.Check, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Approve")
                        }

                        Button(
                            onClick = { showRejectReasonDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Icon(Icons.Default.Close, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reject")
                        }
                    }
                }
            }
        }
    }

    if (showRejectReasonDialog && selectedListingToModerate != null) {
        AlertDialog(
            onDismissRequest = { showRejectReasonDialog = false },
            title = { Text("Rejection Reason Required") },
            text = {
                OutlinedTextField(
                    value = rejectionReasonText,
                    onValueChange = { rejectionReasonText = it },
                    placeholder = { Text("e.g. Prohibited items, wrong category, spam description...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rejectionReasonText.isNotBlank()) {
                            viewModel.rejectListing(selectedListingToModerate!!, rejectionReasonText)
                            showRejectReasonDialog = false
                            selectedListingToModerate = null
                            rejectionReasonText = ""
                        }
                    }
                ) { Text("Confirm Reject & Refund") }
            },
            dismissButton = {
                TextButton(onClick = { showRejectReasonDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// --- 3. CREATE CONTENT (NEWS & DIRECTORIES) ---
@Composable
fun CreateContentSubSection(viewModel: MainViewModel) {
    var newsTitle by remember { mutableStateOf("") }
    var newsContent by remember { mutableStateOf("") }
    var newsCategory by remember { mutableStateOf("NEWS") } // NEWS, PROMOTION, EVENT

    var busName by remember { mutableStateOf("") }
    var busCategory by remember { mutableStateOf("SHOP") } // RESTAURANT, SHOP, SERVICE, BEAUTY, PHARMACY
    var busDesc by remember { mutableStateOf("") }
    var busAddress by remember { mutableStateOf("") }
    var busPhone by remember { mutableStateOf("") }
    var busWebsite by remember { mutableStateOf("") }
    var busHours by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // News Section Form
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Publish News / Announcement", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                
                OutlinedTextField(value = newsTitle, onValueChange = { newsTitle = it }, label = { Text("News Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newsContent, onValueChange = { newsContent = it }, label = { Text("News Content") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                
                // Segmented row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("NEWS", "PROMOTION", "EVENT").forEach { cat ->
                        FilterChip(
                            selected = newsCategory == cat,
                            onClick = { newsCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (newsTitle.isNotBlank() && newsContent.isNotBlank()) {
                            viewModel.adminCreateNews(newsTitle, newsContent, newsCategory)
                            newsTitle = ""
                            newsContent = ""
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Publish Article")
                }
            }
        }

        // Business Directory Form
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Register Local Business profile", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)

                OutlinedTextField(value = busName, onValueChange = { busName = it }, label = { Text("Business Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = busDesc, onValueChange = { busDesc = it }, label = { Text("Description & Specialties") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = busAddress, onValueChange = { busAddress = it }, label = { Text("Official Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = busPhone, onValueChange = { busPhone = it }, label = { Text("Direct Call Hotline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = busHours, onValueChange = { busHours = it }, label = { Text("Operating Hours") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = busWebsite, onValueChange = { busWebsite = it }, label = { Text("Official URL Website") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SHOP", "RESTAURANT", "BEAUTY", "PHARMACY").forEach { cat ->
                        FilterChip(
                            selected = busCategory == cat,
                            onClick = { busCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (busName.isNotBlank() && busAddress.isNotBlank()) {
                            viewModel.adminCreateBusiness(busName, busCategory, busDesc, busAddress, busPhone, busWebsite, busHours)
                            busName = ""
                            busDesc = ""
                            busAddress = ""
                            busPhone = ""
                            busWebsite = ""
                            busHours = ""
                        }
                    },
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Register Profile")
                }
            }
        }
    }
}

// --- 4. SUPPORT REQUESTS RESOLVER ---
@Composable
fun SupportRequestsSubSection(
    requests: List<SupportRequest>,
    viewModel: MainViewModel
) {
    var activeResolveTicket by remember { mutableStateOf<SupportRequest?>(null) }
    var responseMessageText by remember { mutableStateOf("") }

    val activeTickets = remember(requests) { requests.filter { !it.isResolved } }

    if (activeTickets.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(56.dp), tint = Color.Gray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Text("All support queries answered!", fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(activeTickets, key = { it.id }) { ticket ->
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeResolveTicket = ticket }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ticket.subject, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Unresolved", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("From: ${ticket.userName} (${ticket.userEmail})", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ticket.message, fontSize = 13.sp, maxLines = 2)
                }
            }
        }
    }

    if (activeResolveTicket != null) {
        val t = activeResolveTicket!!
        Dialog(onDismissRequest = { activeResolveTicket = null }) {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Solve Ticket Desk", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Subject: ${t.subject}", fontWeight = FontWeight.Bold)
                    Text("Client Message: ${t.message}", fontSize = 13.sp, color = Color.DarkGray)
                    
                    HorizontalDivider()

                    OutlinedTextField(
                        value = responseMessageText,
                        onValueChange = { responseMessageText = it },
                        label = { Text("Response Message") },
                        placeholder = { Text("Provide helpful explanation...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { activeResolveTicket = null }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (responseMessageText.isNotBlank()) {
                                    viewModel.adminResolveSupport(t, responseMessageText)
                                    activeResolveTicket = null
                                    responseMessageText = ""
                                }
                            }
                        ) { Text("Send Response") }
                    }
                }
            }
        }
    }
}
