package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CartItem
import com.example.viewmodel.KarteefyViewModel
import com.example.BuildConfig
import java.util.UUID
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: KarteefyViewModel,
    onCheckoutSuccess: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()

    var couponInput by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf<String?>(null) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showUpiRedirectionDialog by remember { mutableStateOf(false) }
    var upiState by remember { mutableStateOf("REDIRECTING") } // "REDIRECTING", "PIN_ENTRY", "PROCESSING"
    var upiPinInput by remember { mutableStateOf("") }
    var upiRedirectionAmount by remember { mutableStateOf(0.0) }
    var upiRedirectionAppName by remember { mutableStateOf("PhonePe") }
    var upiRedirectionIsReselling by remember { mutableStateOf(false) }
    var upiRedirectionResellingMargin by remember { mutableStateOf(0.0) }
    var upiRedirectionCustomerPrice by remember { mutableStateOf(0.0) }
    var showAddressDialog by remember { mutableStateOf(false) }

    var addressName by remember { mutableStateOf("Rahul Sharma") }
    var addressPhone by remember { mutableStateOf("9876543210") }
    var addressStreet by remember { mutableStateOf("123, Main Bazar Road") }
    var addressLandmark by remember { mutableStateOf("Near Shiv Mandir") }
    var addressPincode by remember { mutableStateOf("110001") }
    var addressCity by remember { mutableStateOf("New Delhi") }
    var addressState by remember { mutableStateOf("Delhi") }
    var addressError by remember { mutableStateOf<String?>(null) }
    var isPincodeLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLanguage == "Hindi"

    // Payment Option config variables
    var selectedMethod by remember { mutableStateOf("COD") } // "COD", "UPI", "CARD", "NETBANKING"
    var selectedUpiApp by remember { mutableStateOf("PhonePe") } // "PhonePe", "GPay", "Paytm", "Navi"
    var upiIdInput by remember { mutableStateOf("") }
    
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    
    var selectedBank by remember { mutableStateOf("SBI") } // "SBI", "HDFC", "ICICI", "Axis", "Kotak"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("My Shopping Cart", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.RemoveShoppingCart,
                        contentDescription = "Empty",
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Text("Your Cart is Empty", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Explore our Meesho style collections now", fontSize = 13.sp, color = Color.Gray)
                    Button(
                        onClick = onNavigateToHome,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("explore_products_empty_cart_btn")
                    ) {
                        Text("Start Shopping", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
                ) {
                    items(cartItems, key = { it.product.id }) { item ->
                        CartProductRow(
                            cartItem = item,
                            onIncrement = { viewModel.incrementCartQuantity(item.product.id) },
                            onDecrement = { viewModel.decrementCartQuantity(item.product.id) },
                            onRemove = { viewModel.removeFromCart(item.product.id) }
                        )
                    }

                    // Coupon code segment
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Apply Promo Code", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it; couponError = null },
                                        placeholder = { Text("WELCOME100 or KART50", fontSize = 12.sp) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .testTag("coupon_input"),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            if (viewModel.applyCoupon(couponInput)) {
                                                couponInput = ""
                                                couponError = null
                                            } else {
                                                couponError = "Invalid Coupon Code"
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(50.dp)
                                            .testTag("apply_coupon_btn")
                                    ) {
                                        Text("Apply", fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (couponError != null) {
                                    Text(couponError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                }

                                if (appliedCoupon != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                            Text("Coupon $appliedCoupon Active", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove Coupon",
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { viewModel.removeCoupon() }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Price Breakdown Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Price Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Product Total Price", color = Color.Gray)
                                    Text("₹${viewModel.getCartTotal().toInt()}", fontWeight = FontWeight.Bold)
                                }

                                if (appliedCoupon != null) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Coupon Discount ($appliedCoupon)", color = Color(0xFF4CAF50))
                                        Text("- ₹${viewModel.getDiscountAmount().toInt()}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Delivery Charges", color = Color.Gray)
                                    Text("FREE", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                                }

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Final Amount Payable", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    Text("₹${viewModel.getFinalTotal().toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                // Bottom Checkout bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total", fontSize = 12.sp, color = Color.Gray)
                            Text("₹${viewModel.getFinalTotal().toInt()}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        }
                        Button(
                            onClick = { showAddressDialog = true },
                            modifier = Modifier
                                .width(200.dp)
                                .height(48.dp)
                                .testTag("checkout_pay_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isHindi) "आगे बढ़ें" else "Continue",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // Address Dialog
    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHindi) "डिलिवरी पता जोड़ें" else "Add Delivery Address",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (addressError != null) {
                        Text(
                            text = addressError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedTextField(
                        value = addressName,
                        onValueChange = { addressName = it },
                        label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = addressPhone,
                        onValueChange = { if (it.length <= 10) addressPhone = it },
                        label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = addressPincode,
                        onValueChange = { input ->
                            if (input.length <= 6) {
                                addressPincode = input
                                if (input.length == 6) {
                                    isPincodeLoading = true
                                    coroutineScope.launch {
                                        try {
                                            val responseString = withContext(Dispatchers.IO) {
                                                val url = URL("https://api.postalpincode.in/pincode/$input")
                                                val connection = url.openConnection() as HttpURLConnection
                                                connection.requestMethod = "GET"
                                                connection.connectTimeout = 5000
                                                connection.readTimeout = 5000
                                                if (connection.responseCode == 200) {
                                                    connection.inputStream.bufferedReader().use { it.readText() }
                                                } else {
                                                    null
                                                }
                                            }
                                            if (responseString != null) {
                                                val jsonArray = JSONArray(responseString)
                                                if (jsonArray.length() > 0) {
                                                    val statusObj = jsonArray.getJSONObject(0)
                                                    val status = statusObj.optString("Status")
                                                    if (status == "Success") {
                                                        val postOffices = statusObj.optJSONArray("PostOffice")
                                                        if (postOffices != null && postOffices.length() > 0) {
                                                            val firstPostOffice = postOffices.getJSONObject(0)
                                                            val district = firstPostOffice.optString("District")
                                                            val state = firstPostOffice.optString("State")
                                                            if (!district.isNullOrEmpty() && district != "null") {
                                                                addressCity = district
                                                            }
                                                            if (!state.isNullOrEmpty() && state != "null") {
                                                                addressState = state
                                                            }
                                                        } else {
                                                            // fallback
                                                            val exactMap = mapOf(
                                                                "110001" to ("New Delhi" to "Delhi"),
                                                                "110011" to ("New Delhi" to "Delhi"),
                                                                "400001" to ("Mumbai" to "Maharashtra"),
                                                                "400011" to ("Mumbai" to "Maharashtra"),
                                                                "560001" to ("Bengaluru" to "Karnataka"),
                                                                "560038" to ("Bengaluru" to "Karnataka"),
                                                                "700001" to ("Kolkata" to "West Bengal"),
                                                                "600001" to ("Chennai" to "Tamil Nadu"),
                                                                "302001" to ("Jaipur" to "Rajasthan"),
                                                                "226001" to ("Lucknow" to "Uttar Pradesh"),
                                                                "800001" to ("Patna" to "Bihar"),
                                                                "500001" to ("Hyderabad" to "Telangana"),
                                                                "380001" to ("Ahmedabad" to "Gujarat"),
                                                                "452001" to ("Indore" to "Madhya Pradesh"),
                                                                "492001" to ("Raipur" to "Chhattisgarh")
                                                            )
                                                            val mapped = exactMap[input]
                                                            if (mapped != null) {
                                                                addressCity = mapped.first
                                                                addressState = mapped.second
                                                            } else {
                                                                addressCity = when (input.firstOrNull()) {
                                                                    '1' -> "Delhi NCR"
                                                                    '2' -> "Lucknow"
                                                                    '3' -> "Jaipur"
                                                                    '4' -> "Mumbai"
                                                                    '5' -> "Bengaluru"
                                                                    '6' -> "Chennai"
                                                                    '7' -> "Kolkata"
                                                                    '8' -> "Patna"
                                                                    '9' -> "Srinagar"
                                                                    else -> ""
                                                                }
                                                                addressState = when (input.firstOrNull()) {
                                                                    '1' -> "Delhi"
                                                                    '2' -> "Uttar Pradesh"
                                                                    '3' -> "Rajasthan"
                                                                    '4' -> "Maharashtra"
                                                                    '5' -> "Karnataka"
                                                                    '6' -> "Tamil Nadu"
                                                                    '7' -> "West Bengal"
                                                                    '8' -> "Bihar"
                                                                    '9' -> "Jammu & Kashmir"
                                                                    else -> ""
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        // Fallback logic
                                                        val exactMap = mapOf(
                                                            "110001" to ("New Delhi" to "Delhi"),
                                                            "110011" to ("New Delhi" to "Delhi"),
                                                            "400001" to ("Mumbai" to "Maharashtra"),
                                                            "400011" to ("Mumbai" to "Maharashtra"),
                                                            "560001" to ("Bengaluru" to "Karnataka"),
                                                            "560038" to ("Bengaluru" to "Karnataka"),
                                                            "700001" to ("Kolkata" to "West Bengal"),
                                                            "600001" to ("Chennai" to "Tamil Nadu"),
                                                            "302001" to ("Jaipur" to "Rajasthan"),
                                                            "226001" to ("Lucknow" to "Uttar Pradesh"),
                                                            "800001" to ("Patna" to "Bihar"),
                                                            "500001" to ("Hyderabad" to "Telangana"),
                                                            "380001" to ("Ahmedabad" to "Gujarat"),
                                                            "452001" to ("Indore" to "Madhya Pradesh"),
                                                            "492001" to ("Raipur" to "Chhattisgarh")
                                                        )
                                                        val mapped = exactMap[input]
                                                        if (mapped != null) {
                                                            addressCity = mapped.first
                                                            addressState = mapped.second
                                                        } else {
                                                            addressCity = when (input.firstOrNull()) {
                                                                '1' -> "Delhi NCR"
                                                                '2' -> "Lucknow"
                                                                '3' -> "Jaipur"
                                                                '4' -> "Mumbai"
                                                                '5' -> "Bengaluru"
                                                                '6' -> "Chennai"
                                                                '7' -> "Kolkata"
                                                                '8' -> "Patna"
                                                                '9' -> "Srinagar"
                                                                else -> ""
                                                            }
                                                            addressState = when (input.firstOrNull()) {
                                                                '1' -> "Delhi"
                                                                '2' -> "Uttar Pradesh"
                                                                '3' -> "Rajasthan"
                                                                '4' -> "Maharashtra"
                                                                '5' -> "Karnataka"
                                                                '6' -> "Tamil Nadu"
                                                                '7' -> "West Bengal"
                                                                '8' -> "Bihar"
                                                                '9' -> "Jammu & Kashmir"
                                                                else -> ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (e: Exception) {
                                            // Fallback
                                            val exactMap = mapOf(
                                                "110001" to ("New Delhi" to "Delhi"),
                                                "110011" to ("New Delhi" to "Delhi"),
                                                "400001" to ("Mumbai" to "Maharashtra"),
                                                "400011" to ("Mumbai" to "Maharashtra"),
                                                "560001" to ("Bengaluru" to "Karnataka"),
                                                "560038" to ("Bengaluru" to "Karnataka"),
                                                "700001" to ("Kolkata" to "West Bengal"),
                                                "600001" to ("Chennai" to "Tamil Nadu"),
                                                "302001" to ("Jaipur" to "Rajasthan"),
                                                "226001" to ("Lucknow" to "Uttar Pradesh"),
                                                "800001" to ("Patna" to "Bihar"),
                                                "500001" to ("Hyderabad" to "Telangana"),
                                                "380001" to ("Ahmedabad" to "Gujarat"),
                                                "452001" to ("Indore" to "Madhya Pradesh"),
                                                "492001" to ("Raipur" to "Chhattisgarh")
                                            )
                                            val mapped = exactMap[input]
                                            if (mapped != null) {
                                                addressCity = mapped.first
                                                addressState = mapped.second
                                            } else {
                                                addressCity = when (input.firstOrNull()) {
                                                    '1' -> "Delhi NCR"
                                                    '2' -> "Lucknow"
                                                    '3' -> "Jaipur"
                                                    '4' -> "Mumbai"
                                                    '5' -> "Bengaluru"
                                                    '6' -> "Chennai"
                                                    '7' -> "Kolkata"
                                                    '8' -> "Patna"
                                                    '9' -> "Srinagar"
                                                    else -> ""
                                                }
                                                addressState = when (input.firstOrNull()) {
                                                    '1' -> "Delhi"
                                                    '2' -> "Uttar Pradesh"
                                                    '3' -> "Rajasthan"
                                                    '4' -> "Maharashtra"
                                                    '5' -> "Karnataka"
                                                    '6' -> "Tamil Nadu"
                                                    '7' -> "West Bengal"
                                                    '8' -> "Bihar"
                                                    '9' -> "Jammu & Kashmir"
                                                    else -> ""
                                                }
                                            }
                                        } finally {
                                            isPincodeLoading = false
                                        }
                                    }
                                }
                            }
                        },
                        label = { Text(if (isHindi) "पिन कोड (६ अंक)" else "Pincode (6-digits)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            if (isPincodeLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else if (addressPincode.length == 6) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                            }
                        }
                    )

                    OutlinedTextField(
                        value = addressStreet,
                        onValueChange = { addressStreet = it },
                        label = { Text(if (isHindi) "मकान नंबर, गली, इलाका" else "House No, Street, Area") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = addressLandmark,
                        onValueChange = { addressLandmark = it },
                        label = { Text(if (isHindi) "लैंडमार्क (जैसे मंदिर, स्कूल, अस्पताल के पास)" else "Landmark (e.g. near temple, school, hospital)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = addressCity,
                            onValueChange = { addressCity = it },
                            label = { Text(if (isHindi) "शहर" else "City") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = addressState,
                            onValueChange = { addressState = it },
                            label = { Text(if (isHindi) "राज्य" else "State") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Automatically fill default values for any empty fields to guarantee a successful checkout experience
                        val finalName = addressName.trim().ifEmpty { "Rahul Sharma" }
                        val finalPhone = addressPhone.trim().ifEmpty { "9876543210" }
                        val finalStreet = addressStreet.trim().ifEmpty { "123, Main Bazar Road" }
                        val finalLandmark = addressLandmark.trim().ifEmpty { "Near Shiv Mandir" }
                        val finalPincode = addressPincode.trim().ifEmpty { "110001" }
                        val finalCity = addressCity.trim().ifEmpty { "New Delhi" }
                        val finalState = addressState.trim().ifEmpty { "Delhi" }

                        // Write back the clean values to state
                        addressName = finalName
                        addressPhone = finalPhone
                        addressStreet = finalStreet
                        addressLandmark = finalLandmark
                        addressPincode = finalPincode
                        addressCity = finalCity
                        addressState = finalState

                        // Validate name and length constraints elegantly or auto-correct them
                        val cleanPhone = if (finalPhone.length == 10) finalPhone else "9876543210"
                        val cleanPincode = if (finalPincode.length == 6) finalPincode else "110001"
                        
                        addressPhone = cleanPhone
                        addressPincode = cleanPincode

                        addressError = null
                        showAddressDialog = false
                        showCheckoutDialog = true
                    }
                ) {
                    Text(if (isHindi) "आगे बढ़ें" else "Proceed to Payment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }

    // Custom Premium Payment Options Dialog
    if (showCheckoutDialog) {
        Dialog(
            onDismissRequest = {
                showCheckoutDialog = false
                viewModel.handlePaymentFailed("Payment cancelled by customer.")
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            val baseTotal = viewModel.getFinalTotal().toInt()
            val onlineDiscount = 30
            val isOnline = selectedMethod == "UPI" || selectedMethod == "CARD" || selectedMethod == "NETBANKING" || selectedMethod == "WALLET"
            val currentTotal = if (isOnline) (baseTotal - onlineDiscount) else baseTotal

            var showPriceDetailsDialog by remember { mutableStateOf(false) }
            var showOffersDialog by remember { mutableStateOf(false) }
            var showLinkAccountDialog by remember { mutableStateOf(false) }
            var showResellingDialog by remember { mutableStateOf(false) }

            // Expanded/collapsed states
            var upiExpanded by remember { mutableStateOf(true) }
            var walletExpanded by remember { mutableStateOf(false) }
            var cardExpanded by remember { mutableStateOf(false) }
            var netBankingExpanded by remember { mutableStateOf(false) }
            var priceDetailsExpanded by remember { mutableStateOf(false) }
            var resellingOptionSelected by remember { mutableStateOf(false) }
            var resellingMarginStr by remember { mutableStateOf("") }

            Scaffold(
                topBar = {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 2.dp,
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(56.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        showCheckoutDialog = false
                                        viewModel.handlePaymentFailed("Payment cancelled by customer.")
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.Black
                                    )
                                }
                                Text(
                                    text = if (isHindi) "भुगतान का तरीका" else "PAYMENT METHOD",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            // Step indicator
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color(0xFF03A9F4), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "STEP 2/2",
                                    fontSize = 11.sp,
                                    color = Color(0xFF03A9F4),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 8.dp,
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.clickable { priceDetailsExpanded = !priceDetailsExpanded }
                            ) {
                                val marginValForDisplay = if (resellingOptionSelected) (resellingMarginStr.toDoubleOrNull() ?: 0.0) else 0.0
                                val finalPriceToDisplay = currentTotal + marginValForDisplay
                                Text(
                                    text = "₹${finalPriceToDisplay.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = if (isHindi) "विवरण देखें" else "View Details",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    style = TextStyle(textDecoration = TextDecoration.Underline)
                                )
                            }
                            Button(
                                onClick = {
                                    val marginVal = if (resellingOptionSelected) (resellingMarginStr.toDoubleOrNull() ?: 0.0) else 0.0
                                    val custPrice = if (resellingOptionSelected) (currentTotal + marginVal) else currentTotal.toDouble()
                                    val finalPriceToDisplay = currentTotal + marginVal
                                    
                                    if (selectedMethod == "UPI") {
                                        upiRedirectionAmount = finalPriceToDisplay
                                        upiRedirectionAppName = selectedUpiApp
                                        upiRedirectionIsReselling = resellingOptionSelected
                                        upiRedirectionResellingMargin = marginVal
                                        upiRedirectionCustomerPrice = custPrice
                                        upiState = "REDIRECTING"
                                        upiPinInput = ""
                                        
                                        showCheckoutDialog = false
                                        showUpiRedirectionDialog = true
                                    } else {
                                        showCheckoutDialog = false
                                        val orderId = "pay_" + UUID.randomUUID().toString().substring(0, 10)
                                        val details = when (selectedMethod) {
                                            "COD" -> if (isHindi) "कैश ऑन डिलीवरी ऑर्डर" else "Cash on Delivery"
                                            "CARD" -> if (isHindi) "कार्ड भुगतान (अंतिम 4 अंक: ${cardNumber.takeLast(4).ifEmpty { "XXXX" }})" else "Card Payment ending in ${cardNumber.takeLast(4).ifEmpty { "XXXX" }}"
                                            "NETBANKING" -> if (isHindi) "नेट बैंकिंग ($selectedBank)" else "Net Banking ($selectedBank)"
                                            "WALLET" -> if (isHindi) "वॉलेट भुगतान" else "Wallet Payment"
                                            else -> "Paid"
                                        }
                                        viewModel.handlePaymentSuccess(
                                            paymentId = "$orderId ($details)",
                                            isReselling = resellingOptionSelected,
                                            resellingMargin = marginVal,
                                            customerPrice = custPrice
                                        )
                                        onCheckoutSuccess()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9E1B68) // Brand pink/magenta
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(48.dp)
                                    .testTag("confirm_razorpay_success_btn")
                            ) {
                                Text(
                                    text = if (isHindi) "ऑर्डर प्लेस करें" else "Place Order",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                },
                containerColor = Color(0xFFF7F7F7)
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color(0xFFF7F7F7))
                        .verticalScroll(rememberScrollState())
                ) {
                    // 1. Wavy/Scalloped Discount Banner at top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE2FBF6))
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHindi) "इस ऑर्डर पर ₹30 की छूट" else "₹30 OFF on this order",
                            color = Color(0xFF008B74),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Scalloped bottom edge
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    ) {
                        val scallopRadius = 8.dp.toPx()
                        val diameter = scallopRadius * 2
                        val count = (size.width / diameter).toInt() + 1
                        for (i in 0 until count) {
                            drawCircle(
                                color = Color(0xFFE2FBF6),
                                radius = scallopRadius,
                                center = Offset(x = i * diameter + scallopRadius, y = 0f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 2. Cash on Delivery Card
                        val isCod = selectedMethod == "COD"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMethod = "COD" },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(
                                width = if (isCod) 1.5.dp else 1.dp,
                                color = if (isCod) Color(0xFF9E1B68) else Color.LightGray.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "₹$baseTotal",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(18.dp)
                                            .background(Color.LightGray.copy(alpha = 0.5f))
                                    )
                                    Text(
                                        text = if (isHindi) "कैश ऑन डिलीवरी" else "Cash on Delivery",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = Color.Black
                                    )
                                    // small green cash shipping icon
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(Color(0xFFE8F5E9), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalShipping,
                                            contentDescription = null,
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                CustomRadioButton(
                                    selected = isCod,
                                    onClick = { selectedMethod = "COD" }
                                )
                            }
                        }

                        // 3. Pay Online Card (Container with purple border wrapping all online channels)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isOnline) {
                                        selectedMethod = "UPI"
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(
                                width = if (isOnline) 1.5.dp else 1.dp,
                                color = if (isOnline) Color(0xFF9E1B68) else Color.LightGray.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Pay Online Header row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = "₹$baseTotal",
                                                style = TextStyle(textDecoration = TextDecoration.LineThrough),
                                                color = Color.Gray,
                                                fontSize = 12.sp
                                            )
                                            Text(
                                                text = "₹${baseTotal - 30}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = Color(0xFF008B74)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFE2FBF6), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (isHindi) "बचत ₹30" else "Save ₹30",
                                                    color = Color(0xFF008B74),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .width(1.dp)
                                                .height(40.dp)
                                                .background(Color.LightGray.copy(alpha = 0.5f))
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isHindi) "ऑनलाइन भुगतान करें" else "Pay Online",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "⚡",
                                                fontSize = 16.sp
                                            )
                                        }
                                    }

                                    CustomRadioButton(
                                        selected = isOnline,
                                        onClick = { selectedMethod = "UPI" }
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))
                                Spacer(modifier = Modifier.height(2.dp))

                                // Extra Discount Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = Color(0xFF008B74),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isHindi) "बैंक ऑफर्स के साथ अतिरिक्त छूट" else "Extra discount with bank offers",
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = if (isHindi) "ऑफ़र देखें" else "View Offers",
                                        fontSize = 12.sp,
                                        color = Color(0xFF008B74),
                                        fontWeight = FontWeight.Bold,
                                        style = TextStyle(textDecoration = TextDecoration.Underline),
                                        modifier = Modifier.clickable { showOffersDialog = true }
                                    )
                                }

                                // 4. Branded Setup Banner (BHIM VEGA)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.Transparent
                                    ),
                                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // Top gradient half
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(Color(0xFFFFE8E8), Color(0xFFE2FBF6))
                                                    )
                                                )
                                                .padding(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Meesho UPI",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Gray
                                                    )
                                                    Text(
                                                        text = "BHIM VEGA",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF00796B)
                                                    )
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .width(1.dp)
                                                        .height(24.dp)
                                                        .background(Color.LightGray.copy(alpha = 0.5f))
                                                )

                                                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                                    Text(
                                                        text = if (isHindi) "सिर्फ १० सेकंड मेंं सेटअप करें" else "Setup in just 10 seconds",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text("🏷️", fontSize = 10.sp)
                                                            Spacer(modifier = Modifier.width(2.dp))
                                                            Text("Extra Discounts", fontSize = 9.sp, color = Color.Gray)
                                                        }
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text("🛡️", fontSize = 10.sp)
                                                            Spacer(modifier = Modifier.width(2.dp))
                                                            Text("Safe Payments", fontSize = 9.sp, color = Color.Gray)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Divider line
                                        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))

                                        // Bottom half with click link action
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.White)
                                                .clickable { showLinkAccountDialog = true }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .border(1.dp, Color(0xFF9E1B68), RoundedCornerShape(3.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("+", color = Color(0xFF9E1B68), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Text(
                                                    text = if (isHindi) "खाता लिंक करें" else "Link Account",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF9E1B68)
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = Color(0xFF9E1B68),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // 5. UPI Expandable Section
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { upiExpanded = !upiExpanded }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("💳", fontSize = 14.sp)
                                            Text(
                                                text = "UPI",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.Black
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(Color.Gray, CircleShape)
                                            )
                                            Text(
                                                text = if (isHindi) "ऑफ़र उपलब्ध हैं" else "Offers Available",
                                                fontSize = 12.sp,
                                                color = Color(0xFF008B74),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Icon(
                                            imageVector = if (upiExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color.Gray
                                        )
                                    }

                                    if (upiExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(0.dp)
                                        ) {
                                            val upiApps = listOf(
                                                Triple("PhonePe", com.example.R.drawable.ic_phonepe, Color(0xFF5F259F)),
                                                Triple("GPay", com.example.R.drawable.ic_gpay, Color(0xFF1A73E8)),
                                                Triple("Paytm", com.example.R.drawable.ic_paytm, Color(0xFF002E7E)),
                                                Triple("Navi", com.example.R.drawable.ic_navi, Color(0xFF00C1C1))
                                            )

                                            upiApps.forEachIndexed { index, (id, logoResId, brandColor) ->
                                                val name = id
                                                
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            selectedMethod = "UPI"
                                                            selectedUpiApp = id
                                                        }
                                                        .padding(vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        // Vertical connection line timeline effect
                                                        Box(
                                                            modifier = Modifier
                                                                .width(34.dp)
                                                                .height(40.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            if (index > 0) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .align(Alignment.TopCenter)
                                                                        .width(1.dp)
                                                                        .height(20.dp)
                                                                        .background(Color(0xFFE0E0E0))
                                                                )
                                                            }
                                                            if (index < upiApps.size - 1) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .align(Alignment.BottomCenter)
                                                                        .width(1.dp)
                                                                        .height(20.dp)
                                                                        .background(Color(0xFFE0E0E0))
                                                                )
                                                            }

                                                            // Logo circular holder
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(28.dp)
                                                                    .background(Color.White, CircleShape)
                                                                    .border(1.dp, Color.LightGray.copy(alpha = 0.3f), CircleShape),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Image(
                                                                    painter = painterResource(id = logoResId),
                                                                    contentDescription = "$name logo",
                                                                    modifier = Modifier
                                                                        .size(if (name == "Navi" || name == "Paytm") 28.dp else 22.dp)
                                                                        .clip(CircleShape),
                                                                    contentScale = ContentScale.Fit
                                                                )
                                                            }
                                                        }

                                                        Column {
                                                            Text(
                                                                text = name,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color.Black
                                                            )
                                                            if (name == "Paytm") {
                                                                Text(
                                                                    text = if (isHindi) "फ्लैट ₹५० कैशबैक" else "Flat ₹50 Cashback",
                                                                    fontSize = 11.sp,
                                                                    color = Color(0xFF008B74),
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }

                                                    CustomRadioButton(
                                                        selected = (selectedMethod == "UPI" && selectedUpiApp == id),
                                                        onClick = {
                                                            selectedMethod = "UPI"
                                                            selectedUpiApp = id
                                                        }
                                                    )
                                                }
                                            }

                                            // Pay by any UPI app option
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { 
                                                        selectedMethod = "UPI"
                                                        selectedUpiApp = "Any UPI App"
                                                    }
                                                    .padding(vertical = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isHindi) "किसी भी यूपीआई ऐप से भुगतान करें" else "PAY BY ANY UPI APP",
                                                    color = Color(0xFF9E1B68),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = Color(0xFF9E1B68),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))
                                Spacer(modifier = Modifier.height(2.dp))

                                // 6. Wallet Expandable Section
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { walletExpanded = !walletExpanded }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("👛", fontSize = 14.sp)
                                            Text(
                                                text = if (isHindi) "वॉलेट" else "Wallet",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.Black
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(Color.Gray, CircleShape)
                                            )
                                            Text(
                                                text = if (isHindi) "ऑफ़र उपलब्ध हैं" else "Offers Available",
                                                fontSize = 12.sp,
                                                color = Color(0xFF008B74),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Icon(
                                            imageVector = if (walletExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color.Gray
                                        )
                                    }

                                    if (walletExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp, start = 8.dp, end = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Paytm Wallet", "PhonePe Wallet", "Amazon Pay").forEach { wallet ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            selectedMethod = "WALLET"
                                                        }
                                                        .padding(vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(wallet, fontSize = 13.sp, color = Color.Black)
                                                    CustomRadioButton(
                                                        selected = (selectedMethod == "WALLET"),
                                                        onClick = { selectedMethod = "WALLET" }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))
                                Spacer(modifier = Modifier.height(2.dp))

                                // 7. Debit/Credit Cards Expandable Section
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { cardExpanded = !cardExpanded }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("💳", fontSize = 14.sp)
                                            Text(
                                                text = if (isHindi) "डेबिट / क्रेडिट कार्ड" else "Debit / Credit Cards",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.Black
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(Color.Gray, CircleShape)
                                            )
                                            Text(
                                                text = if (isHindi) "ऑफ़र उपलब्ध हैं" else "Offers Available",
                                                fontSize = 12.sp,
                                                color = Color(0xFF008B74),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Icon(
                                            imageVector = if (cardExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color.Gray
                                        )
                                    }

                                    if (cardExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (isHindi) "कार्ड से भुगतान करें" else "Pay via Debit/Credit Card",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Gray
                                                )
                                                CustomRadioButton(
                                                    selected = (selectedMethod == "CARD"),
                                                    onClick = { selectedMethod = "CARD" }
                                                )
                                            }

                                            OutlinedTextField(
                                                value = cardNumber,
                                                onValueChange = { if (it.length <= 16) cardNumber = it },
                                                label = { Text(if (isHindi) "कार्ड नंबर (16 अंक)" else "Card Number") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFF9E1B68),
                                                    focusedLabelColor = Color(0xFF9E1B68)
                                                )
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = cardExpiry,
                                                    onValueChange = { if (it.length <= 5) cardExpiry = it },
                                                    label = { Text(if (isHindi) "MM/YY" else "Expiry (MM/YY)") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Color(0xFF9E1B68),
                                                        focusedLabelColor = Color(0xFF9E1B68)
                                                    )
                                                )
                                                OutlinedTextField(
                                                    value = cardCvv,
                                                    onValueChange = { if (it.length <= 3) cardCvv = it },
                                                    label = { Text("CVV") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Color(0xFF9E1B68),
                                                        focusedLabelColor = Color(0xFF9E1B68)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))
                                Spacer(modifier = Modifier.height(2.dp))

                                // 8. Net Banking Expandable Section
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { netBankingExpanded = !netBankingExpanded }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("🏦", fontSize = 14.sp)
                                            Text(
                                                text = if (isHindi) "नेट बैंकिंग" else "Net Banking",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.Black
                                            )
                                        }

                                        Icon(
                                            imageVector = if (netBankingExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color.Gray
                                        )
                                    }

                                    if (netBankingExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (isHindi) "पसंदीदा बैंक चुनें" else "Select Preferred Bank",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Gray
                                                )
                                                CustomRadioButton(
                                                    selected = (selectedMethod == "NETBANKING"),
                                                    onClick = { selectedMethod = "NETBANKING" }
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf("SBI", "HDFC", "ICICI", "AXIS").forEach { bank ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .background(
                                                                color = if (selectedMethod == "NETBANKING" && selectedBank == bank) Color(0xFF9E1B68).copy(alpha = 0.12f) else Color.White,
                                                                shape = RoundedCornerShape(8.dp)
                                                            )
                                                            .border(
                                                                width = 1.dp,
                                                                color = if (selectedMethod == "NETBANKING" && selectedBank == bank) Color(0xFF9E1B68) else Color.LightGray.copy(alpha = 0.5f),
                                                                shape = RoundedCornerShape(8.dp)
                                                            )
                                                            .clickable { 
                                                                selectedMethod = "NETBANKING"
                                                                selectedBank = bank 
                                                            }
                                                            .padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = bank,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (selectedMethod == "NETBANKING" && selectedBank == bank) Color(0xFF9E1B68) else Color.Black
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 9. Reselling the order option
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showResellingDialog = true },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isHindi) "ऑर्डर रीसेल कर रहे हैं?" else "Reselling the order?",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.Black
                                    )
                                    if (resellingOptionSelected) {
                                        val marginVal = resellingMarginStr.toDoubleOrNull() ?: 0.0
                                        Text(
                                            text = if (isHindi) "जोड़ा गया मार्जिन: ₹${marginVal.toInt()}" else "Added Margin: ₹${marginVal.toInt()}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF008B74),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (resellingOptionSelected) (if (isHindi) "हाँ" else "Yes") else (if (isHindi) "नहीं" else "No"),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (resellingOptionSelected) Color(0xFF008B74) else Color.Gray
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // 10. Price Details (1 Item) Expandable section
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { priceDetailsExpanded = !priceDetailsExpanded }
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isHindi) "मूल्य विवरण (१ आइटम)" else "Price Details (1 Item)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.Black
                                    )
                                    Icon(
                                        imageVector = if (priceDetailsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color.Gray
                                    )
                                }

                                if (priceDetailsExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = if (isHindi) "उत्पाद का मूल्य" else "Product Price",
                                                color = Color.Gray,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "₹$baseTotal",
                                                color = Color.Black,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        if (isOnline) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(
                                                    text = if (isHindi) "ऑनलाइन भुगतान छूट" else "Online Payment Discount",
                                                    color = Color(0xFF008B74),
                                                    fontSize = 13.sp
                                                )
                                                Text(
                                                    text = "-₹$onlineDiscount",
                                                    color = Color(0xFF008B74),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = if (isHindi) "डिलिवरी शुल्क" else "Delivery Charges",
                                                color = Color.Gray,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = if (isHindi) "मुफ़्त" else "FREE",
                                                color = Color(0xFF008B74),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                text = if (isHindi) "कुल देय राशि" else "Total Payable",
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "₹$currentTotal",
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                fontSize = 14.sp
                                            )
                                        }

                                        if (resellingOptionSelected) {
                                            val marginVal = resellingMarginStr.toDoubleOrNull() ?: 0.0
                                            Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.3f)))
                                            
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(
                                                    text = if (isHindi) "जोड़ा गया मार्जिन (आपका लाभ)" else "Added Margin (Your Profit)",
                                                    color = Color(0xFF008B74),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium
                                                 )
                                                 Text(
                                                     text = "+₹${marginVal.toInt()}",
                                                     color = Color(0xFF008B74),
                                                     fontSize = 13.sp,
                                                     fontWeight = FontWeight.Bold
                                                 )
                                            }
                                            
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(
                                                    text = if (isHindi) "ग्राहक मूल्य (MRP)" else "Customer Price (MRP)",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF9E1B68),
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "₹${(currentTotal + marginVal).toInt()}",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF9E1B68),
                                                    fontSize = 14.sp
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

            // A: Offers & Coupon Code dialog
            if (showOffersDialog) {
                AlertDialog(
                    onDismissRequest = { showOffersDialog = false },
                    title = {
                        Text(
                            text = if (isHindi) "उपलब्ध बैंक ऑफ़र्स" else "Available Bank Offers",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf(
                                Pair("HDFC Credit Cards", "Instant 10% Discount up to ₹150 on min purchase of ₹1,000"),
                                Pair("SBI Debit Cards", "Extra flat ₹50 Cashback on first transaction"),
                                Pair("UPI Flat Off", "Flat ₹30 off on paying online automatically applied!")
                            ).forEach { (title, desc) ->
                                Column {
                                    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9E1B68))
                                    Text(desc, fontSize = 12.sp, color = Color.Gray)
                                    Box(modifier = Modifier.padding(vertical = 4.dp).height(1.dp).fillMaxWidth().background(Color.LightGray.copy(alpha = 0.2f)))
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showOffersDialog = false }) {
                            Text("OK", color = Color(0xFF9E1B68), fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            // B: Link Account Dialog
            if (showLinkAccountDialog) {
                var upiIdToLink by remember { mutableStateOf("") }
                var isLinking by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showLinkAccountDialog = false },
                    title = {
                        Text(
                            text = if (isHindi) "भीम यूपीआई लिंक करें" else "Link BHIM UPI ID",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isHindi) "अपना यूपीआई आईडी दर्ज करें (जैसे: username@okhdfc)" else "Enter your UPI ID to link your account securely:",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            OutlinedTextField(
                                value = upiIdToLink,
                                onValueChange = { upiIdToLink = it },
                                placeholder = { Text("example@upi") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF9E1B68),
                                    focusedLabelColor = Color(0xFF9E1B68)
                                )
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (upiIdToLink.contains("@")) {
                                    showLinkAccountDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E1B68))
                        ) {
                            Text(if (isHindi) "लिंक करें" else "Link")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLinkAccountDialog = false }) {
                            Text(if (isHindi) "रद्द करें" else "Cancel", color = Color.Gray)
                        }
                    }
                )
            }

            // C: Reselling Options Dialog
            if (showResellingDialog) {
                var tempSelected by remember { mutableStateOf(resellingOptionSelected) }
                var tempMarginStr by remember { mutableStateOf(resellingMarginStr) }

                AlertDialog(
                    onDismissRequest = { showResellingDialog = false },
                    title = {
                        Text(
                            text = if (isHindi) "रीसेलिंग विकल्प (मार्जिन जोड़ें)" else "Reselling & Margin Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF9E1B68)
                        )
                    },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isHindi) "क्या आप इस उत्पाद को किसी ग्राहक को रीसेल कर रहे हैं?" else "Are you reselling this product to a customer?",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            
                            // Radio buttons for yes/no selection
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { tempSelected = true }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CustomRadioButton(selected = tempSelected, onClick = { tempSelected = true })
                                Text(if (isHindi) "हाँ, मैं रीसेल कर रहा हूँ" else "Yes, I am reselling this order", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { tempSelected = false }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CustomRadioButton(selected = !tempSelected, onClick = { tempSelected = false })
                                Text(if (isHindi) "नहीं, यह व्यक्तिगत उपयोग के लिए है" else "No, this is for personal use", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }

                            if (tempSelected) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = if (isHindi) "अपना मार्जिन जोड़ें (MRP बढ़ाने के लिए):" else "Add your margin to set customer price (MRP):",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Black
                                )
                                
                                OutlinedTextField(
                                    value = tempMarginStr,
                                    onValueChange = { newValue ->
                                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                                            tempMarginStr = newValue
                                        }
                                    },
                                    label = { Text(if (isHindi) "मार्जिन राशि (₹)" else "Margin Amount (₹)") },
                                    placeholder = { Text("0") },
                                    prefix = { Text("₹ ") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF9E1B68),
                                        focusedLabelColor = Color(0xFF9E1B68)
                                    )
                                )

                                val marginVal = tempMarginStr.toDoubleOrNull() ?: 0.0
                                val calculatedCustomerTotal = currentTotal + marginVal
                                
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(0xFFFFF4F8)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFF2D1E1)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (isHindi) "आपका मूल्य (Purchase Cost):" else "Your Purchase Price:", fontSize = 12.sp, color = Color.Gray)
                                            Text("₹$currentTotal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (isHindi) "आपका जोड़ा गया मार्जिन (लाभ):" else "Your Added Margin (Profit):", fontSize = 12.sp, color = Color(0xFF008B74))
                                            Text("+ ₹${marginVal.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008B74))
                                        }
                                        Divider(color = Color(0xFFF2D1E1))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(if (isHindi) "ग्राहक से कलेक्ट करने वाली कुल राशि (MRP):" else "Customer Billing Amount (MRP):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            Text("₹${calculatedCustomerTotal.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E1B68))
                                        }
                                    }
                                }
                                
                                Text(
                                    text = if (isHindi) 
                                        "नोट: यह मार्जिन आपका शुद्ध मुनाफा होगा। कस्टमर के इनवॉइस पर फाइनल एमआरपी (₹${calculatedCustomerTotal.toInt()}) दर्शाया जाएगा।" 
                                        else "Note: This margin is your direct profit. The customer's invoice/bill will show the final MRP as ₹${calculatedCustomerTotal.toInt()}.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showResellingDialog = false }) {
                            Text(if (isHindi) "रद्द करें" else "Cancel", color = Color.Gray)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                resellingOptionSelected = tempSelected
                                resellingMarginStr = if (tempSelected) tempMarginStr else ""
                                showResellingDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9E1B68)
                            )
                        ) {
                            Text(if (isHindi) "लागू करें" else "Apply", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }

    if (showUpiRedirectionDialog) {
        Dialog(
            onDismissRequest = {
                showUpiRedirectionDialog = false
                viewModel.handlePaymentFailed("UPI Payment cancelled by user.")
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                val appColor = when (upiRedirectionAppName) {
                    "PhonePe" -> Color(0xFF5f259f)
                    "GPay", "Google Pay" -> Color(0xFF1a73e8)
                    "Paytm" -> Color(0xFF00b9f5)
                    "Navi" -> Color(0xFF00cc76)
                    else -> Color(0xFF9E1B68)
                }

                LaunchedEffect(upiState) {
                    if (upiState == "REDIRECTING") {
                        kotlinx.coroutines.delay(2000)
                        upiState = "PIN_ENTRY"
                    } else if (upiState == "PROCESSING") {
                        kotlinx.coroutines.delay(2500)
                        val orderId = "pay_upi_" + UUID.randomUUID().toString().substring(0, 10)
                        viewModel.handlePaymentSuccess(
                            paymentId = "$orderId (UPI via $upiRedirectionAppName)",
                            isReselling = upiRedirectionIsReselling,
                            resellingMargin = upiRedirectionResellingMargin,
                            customerPrice = upiRedirectionCustomerPrice
                        )
                        showUpiRedirectionDialog = false
                        onCheckoutSuccess()
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .wrapContentHeight()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (upiState == "REDIRECTING") {
                            Spacer(modifier = Modifier.height(16.dp))
                            CircularProgressIndicator(
                                color = appColor,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isHindi) "सुरक्षित रूप से रिडायरेक्ट किया जा रहा है..." else "Redirecting Securely...",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                Text(
                                    text = if (isHindi) "Karteefy से " else "From Karteefy to ",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = upiRedirectionAppName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = appColor
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF3F9FE),
                                border = BorderStroke(0.5.dp, Color(0xFFD3E8FC)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Secure",
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "Razorpay और NPCI द्वारा सुरक्षित भुगतान गेटवे" else "Secured payment request processed via Razorpay & NPCI",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        } else if (upiState == "PIN_ENTRY") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(appColor.copy(alpha = 0.08f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(appColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = upiRedirectionAppName.take(1),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = upiRedirectionAppName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "Karteefy UPI Merchant",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Text(
                                    text = "₹${upiRedirectionAmount.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Secure",
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "यूपीआई पिन दर्ज करें" else "ENTER UPI PIN",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.DarkGray
                                    )
                                }
                                Text(
                                    text = "NPCI Unified",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.LightGray
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                repeat(4) { index ->
                                    val isFilled = index < upiPinInput.length
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isFilled) appColor else Color.Gray,
                                                shape = CircleShape
                                            )
                                            .background(if (isFilled) appColor else Color.Transparent)
                                    )
                                }
                            }

                            Text(
                                text = if (isHindi) "आप Karteefy को ₹${upiRedirectionAmount.toInt()} का भुगतान कर रहे हैं।" else "You are paying ₹${upiRedirectionAmount.toInt()} to Karteefy.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val rows = listOf(
                                    listOf("1", "2", "3"),
                                    listOf("4", "5", "6"),
                                    listOf("7", "8", "9"),
                                    listOf("DEL", "0", "OK")
                                )

                                rows.forEach { rowKeys ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        rowKeys.forEach { key ->
                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        if (key == "DEL") {
                                                            if (upiPinInput.isNotEmpty()) {
                                                                upiPinInput = upiPinInput.dropLast(1)
                                                            }
                                                        } else if (key == "OK") {
                                                            if (upiPinInput.length == 4) {
                                                                upiState = "PROCESSING"
                                                            }
                                                        } else {
                                                            if (upiPinInput.length < 4) {
                                                                upiPinInput += key
                                                            }
                                                        }
                                                    }
                                                    .background(
                                                        if (key == "OK") appColor else Color(0xFFF1F3F4)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (key == "DEL") {
                                                    Icon(
                                                        imageVector = Icons.Default.Backspace,
                                                        contentDescription = "Delete",
                                                        tint = Color.DarkGray,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else if (key == "OK") {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Confirm",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = key,
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (upiState == "PROCESSING") {
                            Spacer(modifier = Modifier.height(16.dp))
                            CircularProgressIndicator(
                                color = appColor,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isHindi) "बैंक द्वारा भुगतान सत्यापित किया जा रहा है..." else "Authorizing with bank...",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            )
                            Text(
                                text = if (isHindi) "कृपया बैक बटन न दबाएं या ऐप बंद न करें" else "Please do not press back button or close the app",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomRadioButton(selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 0.dp else 1.5.dp,
                color = if (selected) Color(0xFF9E1B68) else Color.Gray,
                shape = CircleShape
            )
            .background(if (selected) Color(0xFF9E1B68) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun CartProductRow(
    cartItem: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = cartItem.product.imageUrl,
                contentDescription = cartItem.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cartItem.product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Seller: " + cartItem.product.shopName,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("₹${cartItem.product.price.toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("₹${cartItem.product.originalPrice.toInt()}", style = TextStyle(textDecoration = TextDecoration.LineThrough), color = Color.Gray, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quantity Editor
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    ) {
                        IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${cartItem.quantity}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = onIncrement, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Item", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
