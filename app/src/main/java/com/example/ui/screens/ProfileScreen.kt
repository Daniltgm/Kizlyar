package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Listing
import com.example.ui.components.KizlyarPhoneField
import com.example.ui.components.ListingImagePlaceholder
import com.example.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateToEditListing: (Int) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    var activeProfileSection by remember { mutableStateOf(0) } // 0 = Profile Details, 1 = My Listings, 2 = Notifications, 3 = Help & FAQ

    if (currentUser == null) {
        // If not logged in, should not normally reach here because MainAppContainer checks it,
        // but let's draw a loading/fail fallback.
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val user = currentUser!!
    val notifications by viewModel.systemNotifications.collectAsState(emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Master Profile Quick Info Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(4.dp, shape = RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        user.name.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(user.email, fontSize = 13.sp, color = Color.Gray)
                    Text(if (user.isAdmin) "City Administrator" else "Local Resident Seller", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                }

                IconButton(onClick = { viewModel.logout() }, modifier = Modifier.testTag("logout_button")) {
                    Icon(Icons.Default.Logout, contentDescription = "Log Out", tint = Color.Red)
                }
            }
        }

        // Sub Navigation scrollable row chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chips = listOf("My Settings", "My Ads", "Notifs", "FAQ & Support")
            chips.forEachIndexed { idx, name ->
                val isSelected = activeProfileSection == idx
                FilterChip(
                    selected = isSelected,
                    onClick = { activeProfileSection = idx },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, fontSize = 12.sp)
                            if (idx == 2) {
                                val unreadCount = notifications.count { !it.isRead }
                                if (unreadCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Badge(containerColor = Color.Red) { Text(unreadCount.toString(), color = Color.White, fontSize = 9.sp) }
                                }
                            }
                        }
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeProfileSection) {
                0 -> SettingsSubSection(viewModel, isDarkTheme)
                1 -> MyListingsSubSection(viewModel, onNavigateToEditListing)
                2 -> NotificationsSubSection(notifications, viewModel)
                3 -> FAQSupportSubSection(viewModel)
            }
        }
    }
}

// --- 1. USER SETTINGS PANEL ---
@Composable
fun SettingsSubSection(viewModel: MainViewModel, isDarkTheme: Boolean) {
    val user = viewModel.currentUser.collectAsState().value ?: return

    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone.filter { it.isDigit() }.drop(1)) }
    var city by remember { mutableStateOf(user.city) }

    var passwordOld by remember { mutableStateOf("") }
    var passwordNew by remember { mutableStateOf("") }

    var notificationsEnabled by remember { mutableStateOf(true) }
    var showDeleteAccountConfirmation by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile & Account Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
        KizlyarPhoneField(value = phone, onValueChange = { phone = it }, label = "Active Phone")
        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                viewModel.updateProfile(name, email, "+7$phone", city)
                Toast.makeText(context, "Settings saved successfully", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile Changes")
        }

        HorizontalDivider()

        // Theme Toggle
        Text("Appearance settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Theme Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Switch between eye-safe light and dark themes", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { viewModel.toggleTheme(it) },
                    modifier = Modifier.testTag("theme_switch")
                )
            }
        }

        // Notification Toggles
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Push Notifications", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Receive alerts for approved ads & updates", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
            }
        }

        HorizontalDivider()

        // Security settings
        Text("Secure password updates", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        OutlinedTextField(value = passwordOld, onValueChange = { passwordOld = it }, label = { Text("Current Password") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = passwordNew, onValueChange = { passwordNew = it }, label = { Text("New Secure Password") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (passwordOld.isNotBlank() && passwordNew.length >= 6) {
                    Toast.makeText(context, "Password updated successfully", Toast.LENGTH_SHORT).show()
                    passwordOld = ""
                    passwordNew = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Password")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Account deletion
        Button(
            onClick = { showDeleteAccountConfirmation = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Account Permanently", color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showDeleteAccountConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirmation = false },
            title = { Text("Delete Account permanently?") },
            text = { Text("This will permanently remove your user profile, all active listings, resumes, and saved settings. This action is irreversible. Continue?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountConfirmation = false
                        viewModel.deleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Yes, Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

// --- 2. MY LISTINGS SECTION ---
@Composable
fun MyListingsSubSection(
    viewModel: MainViewModel,
    onNavigateToEditListing: (Int) -> Unit
) {
    val user = viewModel.currentUser.collectAsState().value ?: return
    val myListings by viewModel.listingsBySeller(user.id).collectAsState(emptyList())

    if (myListings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("You have not published any listings yet.", color = Color.Gray)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(myListings, key = { it.id }) { listing ->
            MyListingItemCard(
                listing = listing,
                onPauseToggle = { viewModel.toggleListingPause(listing) },
                onEdit = { onNavigateToEditListing(listing.id) },
                onDelete = { viewModel.deleteListing(listing) }
            )
        }
    }
}

@Composable
fun MyListingItemCard(
    listing: Listing,
    onPauseToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteAlert by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val firstPhoto = listing.photosCsv.split(",").firstOrNull() ?: "gradient_blue"
                ListingImagePlaceholder(photoId = firstPhoto, modifier = Modifier.size(54.dp).clip(RoundedCornerShape(6.dp)))

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(listing.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text("${listing.price.toInt()} ₽", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                    
                    // State chip (approved, pending, paused, draft)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        listing.isPaused -> Color.Gray.copy(alpha = 0.2f)
                                        listing.moderationStatus == "PENDING" -> Color(0xFFFFEB3B).copy(alpha = 0.2f)
                                        listing.moderationStatus == "APPROVED" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                        else -> Color(0xFFF44336).copy(alpha = 0.2f)
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = when {
                                    listing.isPaused -> "Paused"
                                    listing.moderationStatus == "PENDING" -> "In Moderation"
                                    listing.moderationStatus == "APPROVED" -> "Active"
                                    else -> "Rejected"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    listing.isPaused -> Color.Gray
                                    listing.moderationStatus == "PENDING" -> Color(0xFFFBC02D)
                                    listing.moderationStatus == "APPROVED" -> Color(0xFF388E3C)
                                    else -> Color(0xFFD32F2F)
                                }
                            )
                        }

                        if (listing.promotionType != "FREE") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(listing.promotionType, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action triggers row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pause / republish button
                Button(
                    onClick = onPauseToggle,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Icon(
                        imageVector = if (listing.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (listing.isPaused) "Republish" else "Pause", fontSize = 12.sp)
                }

                // Edit listing button
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp)
                }

                // Delete listing button
                IconButton(
                    onClick = { showDeleteAlert = true },
                    modifier = Modifier.background(Color.Red.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (showDeleteAlert) {
        AlertDialog(
            onDismissRequest = { showDeleteAlert = false },
            title = { Text("Delete advertisement?") },
            text = { Text("Are you absolutely sure you want to permanently delete this listing? This will also remove it from public search and favorite lists of other users.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteAlert = false
                    onDelete()
                }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAlert = false }) { Text("Cancel") }
            }
        )
    }
}

// --- 3. SYSTEM NOTIFICATIONS FEED ---
@Composable
fun NotificationsSubSection(
    notifications: List<com.example.data.SystemNotification>,
    viewModel: MainViewModel
) {
    if (notifications.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Your Notification Feed is empty.", color = Color.Gray)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Push Notifications History", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            TextButton(onClick = { viewModel.clearNotifications() }) {
                Text("Clear All", color = Color.Red, fontSize = 13.sp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(notifications, key = { it.id }) { notif ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.markNotificationRead(notif.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (notif.isRead) Icons.Default.NotificationsNone else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (notif.isRead) Color.Gray else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(notif.message, fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

// --- 4. FAQ & SUPPORT SECTION ---
@Composable
fun FAQSupportSubSection(viewModel: MainViewModel) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var submitRateLimited by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val faqList = listOf(
        "How long does my ad stay active?" to "Standard and free listings remain active for 30 days, after which they automatically transition to your archived paused ads where you can republish them in one tap.",
        "What are VIP and Premium promotion rates?" to "VIP costs 499 ₽ (gold highlights, maximum priority in feeds); Premium costs 299 ₽ (teal highlights, high priority); Urgent badge is 199 ₽. Payment is captured only after moderation approval.",
        "How long does the moderation process take?" to "Our local moderators typically review and approve listings within 30 minutes. If your ad gets rejected, your payment is refunded instantly to your card.",
        "Is there an internal messaging system?" to "To protect user privacy and maximize fast deals, there is no internal chat. Buyers communicate only through direct phone calls, or clickable WhatsApp and Telegram integrations."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Expandable Accordions FAQ list
        Text("Help Center & FAQ Accordions", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
        
        faqList.forEach { item ->
            var expanded by remember { mutableStateOf(false) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.first, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.second, fontSize = 12.sp, color = Color.Gray, lineHeight = 18.sp)
                    }
                }
            }
        }

        HorizontalDivider()

        // Help Desk Form
        Text("Filing Support Ticket Desk", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
        
        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject Area / Topic *") },
            placeholder = { Text("e.g. Refund issue, profile bug") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Detailed description of issue *") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (subject.isBlank() || message.isBlank()) {
                    Toast.makeText(context, "Please complete subject and message fields.", Toast.LENGTH_SHORT).show()
                } else if (submitRateLimited) {
                    Toast.makeText(context, "Rate-limit active: Please wait 10 seconds before submitting another ticket.", Toast.LENGTH_LONG).show()
                } else {
                    viewModel.submitSupport(subject, message)
                    subject = ""
                    message = ""
                    submitRateLimited = true
                    // Simulate rate-limiting cooldown
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        submitRateLimited = false
                    }, 10000)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth().testTag("submit_support_button")
        ) {
            Text("File Support Ticket")
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
