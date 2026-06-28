package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.viewmodel.KarteefyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: KarteefyViewModel,
    onBack: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.SupervisorAccount, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Karteefy Admin Panel", fontWeight = FontWeight.ExtraBold)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quick action panel
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("admin_add_product_action_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Product", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { showNotificationDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("admin_broadcast_notification_action_btn")
                    ) {
                        Icon(Icons.Default.NotificationAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send FCM", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // SECTION 1: MANAGE ORDERS LIST
            item {
                Text("Active Orders (${orders.size})", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            if (orders.isEmpty()) {
                item {
                    Text("No order records exist in Firestore.", fontSize = 12.sp, color = Color.Gray)
                }
            } else {
                items(orders) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Order ID: #${order.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("₹${order.totalAmount.toInt()}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Status: ${order.status.name}", fontSize = 12.sp, color = Color.Gray)

                                // Quick Status Changer buttons
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (order.status == OrderStatus.PENDING) {
                                        Button(
                                            onClick = { viewModel.adminUpdateOrderStatus(order.id, OrderStatus.SHIPPED) },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Ship", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (order.status == OrderStatus.SHIPPED) {
                                        Button(
                                            onClick = { viewModel.adminUpdateOrderStatus(order.id, OrderStatus.DELIVERED) },
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Deliver", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.adminUpdateOrderStatus(order.id, OrderStatus.CANCELLED) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Cancel, contentDescription = "Cancel", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: MANAGE CATALOG
            item {
                Text("Manage Catalogue Inventory", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            items(products, key = { it.id }) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Category: ${product.category} • Price: ₹${product.price.toInt()}", fontSize = 11.sp, color = Color.Gray)
                        }
                        IconButton(
                            onClick = { viewModel.adminDeleteProduct(product.id) },
                            modifier = Modifier.testTag("admin_delete_prod_${product.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }

    // Dialog 1: Add product form
    if (showAddDialog) {
        var pName by remember { mutableStateOf("") }
        var pPrice by remember { mutableStateOf("") }
        var pOrigPrice by remember { mutableStateOf("") }
        var pCat by remember { mutableStateOf("Kurtis") }
        var pImage by remember { mutableStateOf("https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=500&auto=format&fit=crop&q=60") }
        var pDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add New Catalogue Product", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Product Name") }, singleLine = true)
                    OutlinedTextField(value = pPrice, onValueChange = { pPrice = it }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = pOrigPrice, onValueChange = { pOrigPrice = it }, label = { Text("Original Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = pCat, onValueChange = { pCat = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = pImage, onValueChange = { pImage = it }, label = { Text("Image URL") }, singleLine = true)
                    OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pr = pPrice.toDoubleOrNull() ?: 199.0
                        val op = pOrigPrice.toDoubleOrNull() ?: 399.0
                        val discPercent = (((op - pr) / op) * 100).toInt()
                        viewModel.adminAddProduct(
                            Product(
                                name = pName,
                                price = pr,
                                originalPrice = op,
                                discount = "$discPercent% OFF",
                                rating = 4.2,
                                category = pCat,
                                imageUrl = pImage,
                                description = pDesc
                            )
                        )
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("admin_save_new_product_btn")
                ) {
                    Text("Add Item", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Dialog 2: Push notification broadcast
    if (showNotificationDialog) {
        var msgText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text("Send FCM Push Notification", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Broadcast a promo offer, order shipping alert, or referral code event to all shopper devices.", fontSize = 11.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = msgText,
                        onValueChange = { msgText = it },
                        placeholder = { Text("E.g. Offer: Flat 20% off on all Kurtis using KART20 coupon!") },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (msgText.trim().isNotEmpty()) {
                            viewModel.adminSendPushNotification(msgText)
                        }
                        showNotificationDialog = false
                    },
                    modifier = Modifier.testTag("admin_send_fcm_broadcast_btn")
                ) {
                    Text("Broadcast Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationDialog = false }) { Text("Cancel") }
            }
        )
    }
}
