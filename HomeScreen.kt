package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Order
import com.example.model.Product
import com.example.viewmodel.KarteefyViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import android.net.Uri
import android.content.Intent
import android.speech.RecognizerIntent
import android.app.Activity
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.lazy.items

@Composable
fun HomeScreen(
    viewModel: KarteefyViewModel,
    onNavigateToCart: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToTracking: (String) -> Unit,
    onNavigateToReferral: () -> Unit,
    onNavigateToAccount: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val productsList by viewModel.products.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLanguage == "Hindi"

    val isVoiceSearching by viewModel.isVoiceSearching.collectAsState()
    val isCameraSearching by viewModel.isCameraSearching.collectAsState()

    val cameraSearchActive by viewModel.cameraSearchActive.collectAsState()
    val cameraSearchImageUri by viewModel.cameraSearchImageUri.collectAsState()
    val cameraSearchBitmap by viewModel.cameraSearchBitmap.collectAsState()
    val cameraSearchLoading by viewModel.cameraSearchLoading.collectAsState()
    val cameraSearchStatusText by viewModel.cameraSearchStatusText.collectAsState()
    val cameraSearchProducts by viewModel.cameraSearchProducts.collectAsState()

    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            viewModel.onBitmapCaptured(bitmap)
        }
    }

    val focusManager = LocalFocusManager.current

    var showVoiceSearchDialog by remember { mutableStateOf(false) }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: ""
            if (spokenText.isNotEmpty()) {
                val lowercaseSpoken = spokenText.lowercase().trim()
                
                // Check if spoken text contains our popular categories
                when {
                    lowercaseSpoken.contains("saree") || lowercaseSpoken.contains("sari") || lowercaseSpoken.contains("sare") || lowercaseSpoken.contains("साड़ी") || lowercaseSpoken.contains("साडी") -> {
                        viewModel.updateSearchQuery("Saree")
                        viewModel.selectCategory("Saree")
                    }
                    lowercaseSpoken.contains("kurti") || lowercaseSpoken.contains("kurtis") || lowercaseSpoken.contains("कुर्ती") || lowercaseSpoken.contains("कुर्तियां") -> {
                        viewModel.updateSearchQuery("Kurtis")
                        viewModel.selectCategory("Kurtis")
                    }
                    lowercaseSpoken.contains("kid") || lowercaseSpoken.contains("kids") || lowercaseSpoken.contains("बच्चे") || lowercaseSpoken.contains("बच्चों") -> {
                        viewModel.updateSearchQuery("Kids")
                        viewModel.selectCategory("Kids")
                    }
                    lowercaseSpoken.contains("beauty") || lowercaseSpoken.contains("cosmetic") || lowercaseSpoken.contains("ब्यूटी") || lowercaseSpoken.contains("मेकअप") || lowercaseSpoken.contains("makeup") -> {
                        viewModel.updateSearchQuery("Beauty")
                        viewModel.selectCategory("Beauty")
                    }
                    lowercaseSpoken.contains("footwear") || lowercaseSpoken.contains("shoes") || lowercaseSpoken.contains("जूते") || lowercaseSpoken.contains("चप्पल") -> {
                        viewModel.updateSearchQuery("Footwear")
                        viewModel.selectCategory("Footwear")
                    }
                    lowercaseSpoken.contains("home") || lowercaseSpoken.contains("decor") || lowercaseSpoken.contains("रसोई") || lowercaseSpoken.contains("किचन") || lowercaseSpoken.contains("kitchen") -> {
                        viewModel.updateSearchQuery("Home")
                        viewModel.selectCategory("Home")
                    }
                    else -> {
                        viewModel.updateSearchQuery(spokenText)
                        val catList = listOf("All", "Kurtis", "Kids", "Home", "Beauty", "Footwear", "Kitchen", "Saree", "Western Wear", "Jewellery", "Men Fashion", "Women Fashion")
                        val matched = catList.find { it.equals(spokenText, ignoreCase = true) }
                        if (matched != null) {
                            viewModel.selectCategory(matched)
                        } else {
                            viewModel.selectCategory("All")
                        }
                    }
                }
                
                Toast.makeText(
                    context, 
                    if (isHindi) "वॉयस सर्च परिणाम: \"$spokenText\"" else "Voice Search Result: \"$spokenText\"", 
                    Toast.LENGTH_LONG
                ).show()
                showVoiceSearchDialog = false
            }
        }
    }

    val launchSpeechToText = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isHindi) "hi-IN" else "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (isHindi) "साड़ी, कुर्ती या कुछ भी बोलें..." else "Say 'Saree', 'Kurti' or anything...")
        }
        try {
            voiceSearchLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                context, 
                if (isHindi) "आपके डिवाइस पर स्पीच रिकग्निशन उपलब्ध नहीं है" else "Speech recognition not supported on this device", 
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Horizontal category list
    val categories = listOf(
        "All", "Kurtis", "Kids", "Home", "Beauty", "Footwear",
        "Kitchen", "Saree", "Western Wear", "Jewellery", "Men Fashion", "Women Fashion"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Profile & Welcome with brand logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigateToAccount() }
            ) {
                if (userProfile?.profilePhotoUrl?.isNotEmpty() == true) {
                    AsyncImage(
                        model = userProfile!!.profilePhotoUrl,
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                            .background(Color.White),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Placeholder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Hello, ${userProfile?.name?.substringBefore(" ") ?: "Shopper"}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Karteefy Premium",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB8860B)
                    )
                }
            }

            // Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Refer & Earn Pill
                Surface(
                    onClick = onNavigateToReferral,
                    color = Color(0xFFE8F5E9), // Soft green background
                    contentColor = Color(0xFF2E7D32), // Beautiful dark green content
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("top_refer_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Earn ₹250", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Wishlist Icon
                IconButton(onClick = onNavigateToWishlist) {
                    Box {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "Wishlist")
                        if (wishlistIds.isNotEmpty()) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd),
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Text(wishlistIds.size.toString(), color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }

                // Cart Icon
                IconButton(onClick = onNavigateToCart) {
                    Box {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        if (cartItems.isNotEmpty()) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd),
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Text(cartItems.sumOf { it.quantity }.toString(), color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Search Bar Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search Kurtis, Saree, Kids, Beauty...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, "Search") },
                trailingIcon = {
                    Row(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { showVoiceSearchDialog = true }) {
                            Icon(
                                if (showVoiceSearchDialog) Icons.Default.VolumeUp else Icons.Outlined.Mic,
                                contentDescription = "Voice Search",
                                tint = if (showVoiceSearchDialog) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.triggerCameraSearch() }) {
                            Icon(
                                Icons.Outlined.PhotoCamera,
                                contentDescription = "Camera Search",
                                tint = if (isCameraSearching) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("product_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )
        }

        // Simulation Info Overlay
        if (isVoiceSearching || isCameraSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        text = if (isVoiceSearching) "Simulating voice analysis: 'designer pink kurti'..." else "Simulating camera category recognition...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Categories Horizontal Bar
        val categoryEmojis = mapOf(
            "All" to "✨",
            "Kurtis" to "👗",
            "Kids" to "👶",
            "Home" to "🏠",
            "Beauty" to "💄",
            "Footwear" to "👞",
            "Kitchen" to "🍳",
            "Saree" to "👘",
            "Western Wear" to "👚",
            "Jewellery" to "💍",
            "Men Fashion" to "👕",
            "Women Fashion" to "👜"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(8.dp))
            categories.forEach { category ->
                val isSelected = selectedCategory == category
                val emoji = categoryEmojis[category] ?: "🛍️"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { viewModel.selectCategory(category) }
                        .testTag("category_chip_$category")
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color(0xFFFCE7F3) else Color(0xFFF1F5F9)
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                } else Modifier
                            )
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = category,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF64748B)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        // Main Content Area with LazyVerticalGrid and Header
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Recent Orders banner (If user has orders, show track order shortcut!)
            if (orders.isNotEmpty()) {
                val latestOrder = orders.first()
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    RecentOrderCard(order = latestOrder, onTrackClick = { onNavigateToTracking(latestOrder.id) })
                }
            }

            // Promotional Banner / Coupon Offer
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                OfferBanner()
            }

            // Filter status bar
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                FilterBar(selectedCategory)
            }

            // Product Items
            val filteredProducts = productsList.filter {
                val matchesCat = selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
                val matchesQuery = searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true)
                matchesCat && matchesQuery
            }

            if (filteredProducts.isEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No Products Found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("Try searching for something else", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                        }
                    }
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    val isWish = wishlistIds.contains(product.id)
                    ProductItemCard(
                        product = product,
                        isWishlisted = isWish,
                        isHindi = isHindi,
                        onWishlistToggle = { viewModel.toggleWishlist(product.id) },
                        onAddToCart = { viewModel.addToCart(product) },
                        onBuyNow = {
                            viewModel.addToCart(product)
                            onNavigateToCart()
                        }
                    )
                }
            }
        }
    }

        // Beautiful Camera/Gallery Search Dialog/Sheet overlay
        if (cameraSearchActive) {
            CameraSearchOverlay(
                cameraSearchImageUri = cameraSearchImageUri,
                cameraSearchBitmap = cameraSearchBitmap,
                cameraSearchLoading = cameraSearchLoading,
                cameraSearchStatusText = cameraSearchStatusText,
                cameraSearchProducts = cameraSearchProducts,
                isHindi = isHindi,
                onClose = { viewModel.closeCameraSearch() },
                onLaunchCamera = { cameraLauncher.launch() },
                onLaunchGallery = { galleryLauncher.launch("image/*") },
                onAddToCart = { prod -> viewModel.addToCart(prod) },
                onBuyNow = { prod ->
                    viewModel.addToCart(prod)
                    viewModel.closeCameraSearch()
                    onNavigateToCart()
                },
                wishlistIds = wishlistIds,
                onWishlistToggle = { id -> viewModel.toggleWishlist(id) }
            )
        }

        if (showVoiceSearchDialog) {
            val infiniteTransition = rememberInfiniteTransition(label = "wave_transition")
            val waveScale1 by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 2.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "waveScale1"
            )
            val waveAlpha1 by infiniteTransition.animateFloat(
                initialValue = 0.6f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "waveAlpha1"
            )
            val waveScale2 by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.7f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, delayMillis = 400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "waveScale2"
            )
            val waveAlpha2 by infiniteTransition.animateFloat(
                initialValue = 0.8f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, delayMillis = 400, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "waveAlpha2"
            )

            LaunchedEffect(Unit) {
                launchSpeechToText()
            }

            Dialog(onDismissRequest = { showVoiceSearchDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Title and Close Button Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "वॉयस सर्च सहायक" else "Voice Search Assistant",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9E1B68)
                                )
                            )
                            IconButton(
                                onClick = { showVoiceSearchDialog = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.Gray
                                )
                            }
                        }

                        // Pulsating Mic Button Section
                        Box(
                            modifier = Modifier
                                .size(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Ripple 1
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .scale(waveScale1)
                                    .alpha(waveAlpha1)
                                    .background(Color(0xFF9E1B68).copy(alpha = 0.4f), CircleShape)
                            )
                            // Ripple 2
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .scale(waveScale2)
                                    .alpha(waveAlpha2)
                                    .background(Color(0xFF9E1B68).copy(alpha = 0.3f), CircleShape)
                            )

                            // Center Mic Button
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF9E1B68))
                                    .clickable { launchSpeechToText() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Mic",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        // Status and prompt text
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isHindi) "सुन रहा हूँ... बोलिए" else "Listening... Speak now",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Black
                                )
                            )
                            Text(
                                text = if (isHindi) "साड़ी, कुर्ती, सूट आदि बोलें" else "Try saying 'Saree', 'Kurti', 'Suits'",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            )
                        }

                        // Divider
                        Divider(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        // Popular Suggestions Title
                        Text(
                            text = if (isHindi) "त्वरित सुझाव (Quick suggestions):" else "Or click to search instantly:",
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            ),
                            modifier = Modifier.align(Alignment.Start)
                        )

                        // Suggestions grid
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val row1 = listOf(
                                "Saree" to "💃 Saree",
                                "Kurtis" to "👗 Kurti",
                                "Kids" to "👶 Kids Wear"
                            )
                            val row2 = listOf(
                                "Beauty" to "💄 Beauty",
                                "Footwear" to "👟 Footwear",
                                "Kitchen" to "🍳 Kitchen"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row1.forEach { (catKey, label) ->
                                    Button(
                                        onClick = {
                                            viewModel.updateSearchQuery(catKey)
                                            viewModel.selectCategory(catKey)
                                            Toast.makeText(context, "Search: $catKey", Toast.LENGTH_SHORT).show()
                                            showVoiceSearchDialog = false
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFF4F8),
                                            contentColor = Color(0xFF9E1B68)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.5.dp, Color(0xFFF2D1E1))
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row2.forEach { (catKey, label) ->
                                    Button(
                                        onClick = {
                                            viewModel.updateSearchQuery(catKey)
                                            viewModel.selectCategory(catKey)
                                            Toast.makeText(context, "Search: $catKey", Toast.LENGTH_SHORT).show()
                                            showVoiceSearchDialog = false
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFFF4F8),
                                            contentColor = Color(0xFF9E1B68)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.5.dp, Color(0xFFF2D1E1))
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

@Composable
fun RecentOrderCard(order: Order, onTrackClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4CAF50))
                    )
                    Text("Recent Order #${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text(
                    text = order.status.name,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.Center))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Estimated: ${order.deliveryDate}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text("Secure Payment verified", fontSize = 10.sp, color = Color.Gray)
                }
                Button(
                    onClick = onTrackClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp).testTag("track_recent_order_button")
                ) {
                    Text("Track Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OfferBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth(0.65f)) {
                Text(
                    text = "UP TO 70% OFF",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Text(
                    text = "Get ₹100 flat off on first order of ₹300 or more.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "CODE: WELCOME100",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Icon(
                Icons.Default.Stars,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 10.dp, y = 10.dp)
            )
        }
    }
}

@Composable
fun FilterBar(category: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$category Products for You",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Tune, contentDescription = "Filters", modifier = Modifier.size(18.dp))
            Text("Sort & Filter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    isWishlisted: Boolean,
    isHindi: Boolean,
    onWishlistToggle: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onBuyNow() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )

            // Wishlist Toggle
            IconButton(
                onClick = onWishlistToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(Color.White.copy(alpha = 0.8f), CircleShape)
                    .size(32.dp)
                    .testTag("wishlist_heart_${product.id}")
            ) {
                Icon(
                    imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle Wishlist",
                    tint = if (isWishlisted) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Rating Tag
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("${product.rating}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(10.dp))
            }
        }

        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.shopName,
                fontSize = 10.sp,
                color = Color.Gray,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "₹${product.price.toInt()}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "₹${product.originalPrice.toInt()}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    style = TextStyle(
                        textDecoration = TextDecoration.LineThrough
                    )
                )
                Text(
                    text = product.discount,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Add to Cart (Left Button)
                OutlinedButton(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("add_to_cart_btn_${product.id}"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = if (isHindi) "कार्ट" else "Add to Cart",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Buy Now (Right Button)
                Button(
                    onClick = onBuyNow,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .testTag("buy_now_btn_${product.id}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = if (isHindi) "खरीदें" else "Buy Now",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CameraSearchOverlay(
    cameraSearchImageUri: Uri?,
    cameraSearchBitmap: Bitmap?,
    cameraSearchLoading: Boolean,
    cameraSearchStatusText: String,
    cameraSearchProducts: List<Product>,
    isHindi: Boolean,
    onClose: () -> Unit,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit,
    wishlistIds: Set<String>,
    onWishlistToggle: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clickable(enabled = false) {},
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle bar
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .clip(CircleShape)
                        .background(Color.Gray.copy(alpha = 0.5f))
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Title row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "विजुअल सर्च (कैमरा)" else "Karteefy Visual Search",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.1f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (cameraSearchImageUri == null && cameraSearchBitmap == null) {
                    // Initial State - Capture / Select buttons
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = if (isHindi) "फोटो से उत्पाद ढूंढें" else "Find Products from a Photo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) 
                                "गैलरी से फोटो अपलोड करें या कैमरे से फोटो लें। हमारा AI तुरंत सही उत्पाद खोजेगा।" 
                                else "Snap a picture of any outfit, shoe or product, or upload from your gallery to match with our catalog.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(40.dp))

                        // Large Action Buttons
                        Button(
                            onClick = onLaunchCamera,
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(56.dp)
                                .testTag("visual_search_camera_btn"),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isHindi) "कैमरा खोलें" else "Take a Photo",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = onLaunchGallery,
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(56.dp)
                                .testTag("visual_search_gallery_btn"),
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isHindi) "गैलरी से अपलोड करें" else "Choose from Gallery",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    // Image selected or captured state
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Image Container with Laser Scan Animation
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cameraSearchBitmap != null) {
                                Image(
                                    bitmap = cameraSearchBitmap.asImageBitmap(),
                                    contentDescription = "Captured Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else if (cameraSearchImageUri != null) {
                                AsyncImage(
                                    model = cameraSearchImageUri,
                                    contentDescription = "Selected Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            // Glowing scan laser animation line
                            if (cameraSearchLoading) {
                                val infiniteTransition = rememberInfiniteTransition(label = "scanner")
                                val scanY by infiniteTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1500, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "scan_line"
                                )

                                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                    val lineY = maxHeight * scanY
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .offset(y = lineY)
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.primary,
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Progress and status
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            if (cameraSearchLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                            } else {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = cameraSearchStatusText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (cameraSearchLoading) MaterialTheme.colorScheme.primary else Color.Black,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Results area
                        if (!cameraSearchLoading) {
                            Text(
                                text = if (isHindi) "मिलान वाले उत्पाद:" else "Recommended Matches",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.align(Alignment.Start).padding(start = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (cameraSearchProducts.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No matching products found. Try scanning another item type!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray
                                    )
                                }
                            } else {
                                // Horizontal list of matching products
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    items(cameraSearchProducts) { product ->
                                        val isWish = wishlistIds.contains(product.id)
                                        VisualSearchResultCard(
                                            product = product,
                                            isWishlisted = isWish,
                                            isHindi = isHindi,
                                            onWishlistToggle = { onWishlistToggle(product.id) },
                                            onAddToCart = { onAddToCart(product) },
                                            onBuyNow = { onBuyNow(product) }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Rescan Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onLaunchCamera,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Camera", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = onLaunchGallery,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // Loading placeholder
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Analyzing visual features...",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisualSearchResultCard(
    product: Product,
    isWishlisted: Boolean,
    isHindi: Boolean,
    onWishlistToggle: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .fillMaxHeight()
            .clickable { onBuyNow() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(0.5.dp, Color.Gray.copy(alpha = 0.2f))
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Wishlist Toggle
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                        .size(26.dp)
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Toggle Wishlist",
                        tint = if (isWishlisted) MaterialTheme.colorScheme.primary else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(6.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "₹${product.price.toInt()}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Add Button
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Add", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Buy Button
                    Button(
                        onClick = onBuyNow,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Buy", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
