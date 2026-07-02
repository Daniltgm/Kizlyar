package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

// Define a safe, lightweight navigation state structure
sealed interface AppScreen {
    object Auth : AppScreen
    object MainApp : AppScreen
    data class Detail(val listingId: Int) : AppScreen
    object CreateListing : AppScreen
    data class EditListing(val listingId: Int) : AppScreen
}

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create the master view model
        viewModel = MainViewModel(application)

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState()

            MyApplicationTheme(darkTheme = isDarkTheme) {
                var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Auth) }

                // Auto-redirect if currentUser gets logged out
                LaunchedEffect(currentUser) {
                    if (currentUser == null) {
                        currentScreen = AppScreen.Auth
                    } else if (currentScreen == AppScreen.Auth) {
                        currentScreen = AppScreen.MainApp
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                        when (screen) {
                            is AppScreen.Auth -> {
                                AuthScreen(
                                    viewModel = viewModel,
                                    onAuthSuccess = {
                                        currentScreen = AppScreen.MainApp
                                    }
                                )
                            }
                            is AppScreen.MainApp -> {
                                MainAppShell(
                                    viewModel = viewModel,
                                    onNavigateToDetail = { id ->
                                        currentScreen = AppScreen.Detail(id)
                                    },
                                    onNavigateToCreate = {
                                        currentScreen = AppScreen.CreateListing
                                    },
                                    onNavigateToEditListing = { id ->
                                        currentScreen = AppScreen.EditListing(id)
                                    }
                                )
                            }
                            is AppScreen.Detail -> {
                                BackHandler {
                                    currentScreen = AppScreen.MainApp
                                }
                                ListingDetailView(
                                    listingId = screen.listingId,
                                    viewModel = viewModel,
                                    onBack = { currentScreen = AppScreen.MainApp },
                                    onEdit = { currentScreen = AppScreen.EditListing(screen.listingId) }
                                )
                            }
                            is AppScreen.CreateListing -> {
                                BackHandler {
                                    currentScreen = AppScreen.MainApp
                                }
                                CreateEditListingScreen(
                                    viewModel = viewModel,
                                    listingId = null,
                                    onSuccess = { currentScreen = AppScreen.MainApp },
                                    onCancel = { currentScreen = AppScreen.MainApp }
                                )
                            }
                            is AppScreen.EditListing -> {
                                BackHandler {
                                    currentScreen = AppScreen.MainApp
                                }
                                CreateEditListingScreen(
                                    viewModel = viewModel,
                                    listingId = screen.listingId,
                                    onSuccess = { currentScreen = AppScreen.MainApp },
                                    onCancel = { currentScreen = AppScreen.MainApp }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    viewModel: MainViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToEditListing: (Int) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Marketplace, 1: Jobs, 2: City, 3: Admin, 4: Profile

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (selectedTab) {
                                0 -> "KIZLYAR MARKET"
                                1 -> "KIZLYAR JOBS"
                                2 -> "CITY GUIDE"
                                3 -> "ADMIN PANEL"
                                else -> "MY PROFILE"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        // Active user quick tag
                        val user = viewModel.currentUser.collectAsState().value
                        if (user != null) {
                            Text(
                                text = user.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("app_top_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                // Navigation items
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Default.Storefront else Icons.Outlined.Storefront, contentDescription = "Market") },
                    label = { Text("Market", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_tab_marketplace")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Default.Work else Icons.Outlined.WorkOutline, contentDescription = "Jobs") },
                    label = { Text("Jobs", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_tab_jobs")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Default.Map else Icons.Outlined.Map, contentDescription = "City") },
                    label = { Text("City Guide", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_tab_guide")
                )

                // Only render Admin Tab icon if user is Admin, or always show with auth-check inside page (better visual affordance for testing)
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Default.AdminPanelSettings else Icons.Outlined.AdminPanelSettings, contentDescription = "Admin") },
                    label = { Text("Admin", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_tab_admin")
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(if (selectedTab == 4) Icons.Default.Person else Icons.Outlined.PersonOutline, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_tab_profile")
                )
            }
        },
        floatingActionButton = {
            // Only show FAB on Marketplace tab
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onNavigateToCreate,
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("create_listing_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Add", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> MarketplaceScreen(
                    viewModel = viewModel,
                    onNavigateToDetail = onNavigateToDetail,
                    onNavigateToCreate = onNavigateToCreate
                )
                1 -> JobsScreen(viewModel = viewModel)
                2 -> CityGuideScreen(viewModel = viewModel)
                3 -> AdminScreen(
                    viewModel = viewModel,
                    onNavigateToDetail = onNavigateToDetail
                )
                else -> ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToEditListing = onNavigateToEditListing
                )
            }
        }
    }
}
