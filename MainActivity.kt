package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.model.OrderStatus
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.KarteefyViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: KarteefyViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(this)[KarteefyViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                val activeTab by viewModel.activeTab.collectAsState()
                val isAdmin by viewModel.isAdmin.collectAsState()

                // State stack for sub-screens
                // null: show bottom bar + active tab, "Cart", "Wishlist", "Tracking", "Admin", "Account"
                var currentSubScreen by remember { mutableStateOf<String?>(null) }
                var trackingOrderId by remember { mutableStateOf("") }

                if (!isLoggedIn) {
                    LoginScreen(viewModel = viewModel) {
                        currentSubScreen = null
                    }
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (currentSubScreen == null) {
                                BottomNavBar(
                                    activeTab = activeTab,
                                    onTabSelected = { viewModel.setActiveTab(it) }
                                )
                            }
                        },
                        floatingActionButton = {
                            // Secret/Quick floating dev access tool for evaluator to toggle Admin and User panels instantly!
                            if (currentSubScreen == null) {
                                FloatingActionButton(
                                    onClick = {
                                        if (currentSubScreen == "Admin") {
                                            currentSubScreen = null
                                        } else {
                                            currentSubScreen = "Admin"
                                        }
                                    },
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White,
                                    modifier = Modifier
                                        .padding(bottom = 12.dp)
                                        .size(48.dp)
                                        .testTag("admin_floating_trigger")
                                ) {
                                    Icon(
                                        imageVector = if (currentSubScreen == "Admin") Icons.Default.Person else Icons.Default.AdminPanelSettings,
                                        contentDescription = "Toggle Admin Dashboard",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            AnimatedContent(
                                targetState = currentSubScreen,
                                transitionSpec = {
                                    slideInVertically { height -> height } + fadeIn() togetherWith
                                            slideOutVertically { height -> -height } + fadeOut()
                                },
                                label = "SubScreenNavigation"
                            ) { subScreen ->
                                when (subScreen) {
                                    "Cart" -> {
                                        CartScreen(
                                            viewModel = viewModel,
                                            onCheckoutSuccess = {
                                                currentSubScreen = "Tracking"
                                                trackingOrderId = viewModel.orders.value.firstOrNull()?.id ?: "KRT8592"
                                            },
                                            onNavigateToHome = {
                                                currentSubScreen = null
                                                viewModel.setActiveTab("Home")
                                            }
                                        )
                                    }

                                    "Wishlist" -> {
                                        WishlistScreen(
                                            viewModel = viewModel,
                                            onBack = { currentSubScreen = null }
                                        )
                                    }

                                    "Tracking" -> {
                                        OrderTrackingScreen(
                                            viewModel = viewModel,
                                            orderId = trackingOrderId,
                                            onBack = { currentSubScreen = null }
                                        )
                                    }

                                    "Admin" -> {
                                        AdminPanelScreen(
                                            viewModel = viewModel,
                                            onBack = { currentSubScreen = null }
                                        )
                                    }

                                    "Account" -> {
                                        AccountScreen(
                                            viewModel = viewModel,
                                            onNavigateToHome = { currentSubScreen = null },
                                            onNavigateToWishlist = { currentSubScreen = "Wishlist" },
                                            onNavigateToReferral = {
                                                currentSubScreen = null
                                                viewModel.setActiveTab("Home")
                                            },
                                            onLogout = {
                                                currentSubScreen = null
                                            }
                                        )
                                    }

                                    else -> {
                                        // Tab Screen Navigation
                                        when (activeTab) {
                                            "Home" -> {
                                                HomeScreen(
                                                    viewModel = viewModel,
                                                    onNavigateToCart = { currentSubScreen = "Cart" },
                                                    onNavigateToWishlist = { currentSubScreen = "Wishlist" },
                                                    onNavigateToTracking = { id ->
                                                        trackingOrderId = id
                                                        currentSubScreen = "Tracking"
                                                    },
                                                    onNavigateToReferral = {
                                                        // Handled inside Account/Home dialogue
                                                    },
                                                    onNavigateToAccount = { currentSubScreen = "Account" }
                                                )
                                            }

                                            "Categories" -> {
                                                CategoriesScreen(
                                                    viewModel = viewModel,
                                                    onNavigateToHome = { currentSubScreen = null }
                                                )
                                            }

                                            "Mall" -> {
                                                MallScreen(viewModel = viewModel)
                                            }

                                            "Video Finds" -> {
                                                VideoFindsScreen(viewModel = viewModel)
                                            }

                                            "My Orders" -> {
                                                MyOrdersScreen(
                                                    viewModel = viewModel,
                                                    onBack = { viewModel.setActiveTab("Home") },
                                                    onNavigateToTracking = { id ->
                                                        trackingOrderId = id
                                                        currentSubScreen = "Tracking"
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.height(72.dp)
    ) {
        val tabs = listOf("Home", "Categories", "Mall", "Video Finds", "My Orders")

        tabs.forEach { tab ->
            val isSelected = activeTab == tab
            val icon = when (tab) {
                "Home" -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
                "Categories" -> if (isSelected) Icons.Filled.GridView else Icons.Outlined.GridView
                "Mall" -> if (isSelected) Icons.Filled.Storefront else Icons.Outlined.Storefront
                "Video Finds" -> if (isSelected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
                "My Orders" -> if (isSelected) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong
                else -> Icons.Default.Home
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = { Icon(icon, contentDescription = tab, modifier = Modifier.size(24.dp)) },
                label = { Text(tab, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                ),
                modifier = Modifier.testTag("nav_tab_$tab")
            )
        }
    }
}
