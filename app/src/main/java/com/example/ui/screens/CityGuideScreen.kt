package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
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
import androidx.compose.ui.window.Dialog
import com.example.data.Business
import com.example.data.CityNews
import com.example.data.LostFound
import com.example.ui.components.KizlyarRatingBar
import com.example.ui.components.ListingImagePlaceholder
import com.example.viewmodel.MainViewModel

@Composable
fun CityGuideScreen(
    viewModel: MainViewModel
) {
    var activeSection by remember { mutableStateOf(0) } // 0 = Directory, 1 = News, 2 = Lost & Found, 3 = Emergencies
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Horizontal Scroll of sections
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val sections = listOf("Business Directory", "City News", "Lost & Found", "Emergency Contacts")
            sections.forEachIndexed { index, title ->
                val isSelected = activeSection == index
                FilterChip(
                    selected = isSelected,
                    onClick = { activeSection = index },
                    label = { Text(title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeSection) {
                0 -> DirectorySubSection(viewModel)
                1 -> NewsSubSection(viewModel)
                2 -> LostFoundSubSection(viewModel)
                3 -> EmergencySubSection()
            }
        }
    }
}

// --- 1. BUSINESS DIRECTORY ---
@Composable
fun DirectorySubSection(viewModel: MainViewModel) {
    val allBusinesses by viewModel.businesses.collectAsState(emptyList())
    var selectedCategory by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "RESTAURANT", "SHOP", "SERVICE", "BEAUTY", "PHARMACY")

    val filtered = remember(allBusinesses, selectedCategory) {
        if (selectedCategory == "ALL") allBusinesses
        else allBusinesses.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                InputChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No businesses listed in this category", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { bus ->
                    BusinessItemCard(business = bus)
                }
                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
fun BusinessItemCard(business: Business) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(24.dp))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            // Business category photo/gradient
            ListingImagePlaceholder(
                photoId = business.imageUrlCsv.ifEmpty { "gradient_blue" },
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (business.isFeatured) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Featured", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }
                }
                Text(business.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(business.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                
                Spacer(modifier = Modifier.height(4.dp))
                KizlyarRatingBar(rating = business.rating)

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(business.hours, fontSize = 11.sp, color = Color.Gray)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(business.address, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Quick Call Button
            IconButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${business.phone}")))
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(Icons.Default.Phone, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// --- 2. CITY NEWS ---
@Composable
fun NewsSubSection(viewModel: MainViewModel) {
    val newsList by viewModel.news.collectAsState(emptyList())
    var selectedNewsToRead by remember { mutableStateOf<CityNews?>(null) }

    if (newsList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No news updates listed", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(newsList, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, shape = RoundedCornerShape(24.dp))
                        .clickable { selectedNewsToRead = item }
                ) {
                    Column {
                        ListingImagePlaceholder(
                            photoId = item.imageUrl.ifEmpty { "gradient_blue" },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(item.category, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.content, fontSize = 13.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    if (selectedNewsToRead != null) {
        Dialog(onDismissRequest = { selectedNewsToRead = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(selectedNewsToRead!!.title, fontWeight = FontWeight.Black, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Category: ${selectedNewsToRead!!.category}", fontSize = 11.sp, color = Color.Gray)
                    HorizontalDivider()
                    Text(
                        selectedNewsToRead!!.content,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { selectedNewsToRead = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

// --- 3. LOST & FOUND BOARD ---
@Composable
fun LostFoundSubSection(viewModel: MainViewModel) {
    val itemsList by viewModel.lostFound.collectAsState(emptyList())
    var isLostSelected by remember { mutableStateOf(true) } // true = Lost, false = Found
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(itemsList, isLostSelected) {
        itemsList.filter { it.isLost == isLostSelected }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Dual tab selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { isLostSelected = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLostSelected) Color(0xFFFF5252) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text("Lost Items", color = if (isLostSelected) Color.White else Color.Gray)
                }

                Button(
                    onClick = { isLostSelected = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isLostSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text("Found Items", color = if (!isLostSelected) Color.White else Color.Gray)
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No reports listed", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        LostFoundItemCard(item = item)
                    }
                }
            }
        }

        // Floating Action Button to Add report
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = if (isLostSelected) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Post Report", tint = Color.White)
        }
    }

    if (showAddDialog) {
        AddLostFoundDialog(
            isLostInitial = isLostSelected,
            onSubmit = { title, desc, isLost, reward, phone ->
                viewModel.addLostFound(title, desc, isLost, reward, phone)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun LostFoundItemCard(item: LostFound) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(item.date, fontSize = 11.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(item.description, fontSize = 13.sp, color = Color.DarkGray)

            if (item.reward.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFEB3B).copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Reward: ${item.reward}", color = Color(0xFFD4AF37), fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.contactPhone}")))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (item.isLost) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Contact Informant", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AddLostFoundDialog(
    isLostInitial: Boolean,
    onSubmit: (title: String, desc: String, isLost: Boolean, reward: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var isLost by remember { mutableStateOf(isLostInitial) }
    var reward by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Create Announcement", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { isLost = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isLost) Color(0xFFFF5252) else Color.LightGray)
                    ) { Text("I Lost Something") }

                    Button(
                        onClick = { isLost = false },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (!isLost) MaterialTheme.colorScheme.primary else Color.LightGray)
                    ) { Text("I Found Something") }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Item Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Detailed Description *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                
                if (isLost) {
                    OutlinedTextField(value = reward, onValueChange = { reward = it }, label = { Text("Reward (Optional)") }, placeholder = { Text("e.g. 5,000 RUB") }, modifier = Modifier.fillMaxWidth())
                }

                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone *") }, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isBlank() || desc.isBlank() || phone.isBlank()) {
                                Toast.makeText(context, "Please complete all mandatory fields.", Toast.LENGTH_SHORT).show()
                            } else {
                                onSubmit(title, desc, isLost, reward, phone)
                            }
                        }
                    ) { Text("Post Report") }
                }
            }
        }
    }
}

// --- 4. EMERGENCY CONTACTS DIRECTORY ---
@Composable
fun EmergencySubSection() {
    val context = LocalContext.current
    val emergencyContacts = listOf(
        Triple("Ambulance", "103 / +7 (87239) 2-10-03", "103"),
        Triple("Police Desk", "102 / +7 (87239) 2-12-02", "102"),
        Triple("Fire & Rescue Squad", "101 / +7 (87239) 3-01-01", "101"),
        Triple("City Administration Support", "+7 (87239) 2-25-33", "88723922533"),
        Triple("Local Gas Utility Desk", "104", "104"),
        Triple("Water Utility Emergencies", "+7 (87239) 2-11-20", "88723921120"),
        Triple("Kizlyar Electric Grids Service", "+7 (87239) 3-10-44", "88723931044")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Emergency Hotlines", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFFFF5252))
        Text("Immediate tap-to-call directory of official public utilities and rescue departments in the city of Kizlyar, Dagestan.", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(8.dp))

        emergencyContacts.forEach { item ->
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.third}")))
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.first, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground)
                        Text(item.second, fontSize = 13.sp, color = Color.Gray)
                    }
                    Icon(Icons.Default.PhoneCallback, contentDescription = "Call", tint = Color(0xFFFF5252))
                }
            }
        }
    }
}
