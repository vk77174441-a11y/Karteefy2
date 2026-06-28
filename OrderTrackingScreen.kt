package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.BorderStroke
import coil.compose.AsyncImage
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.viewmodel.KarteefyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    viewModel: KarteefyViewModel,
    orderId: String,
    onBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val partnerLocation by viewModel.partnerLocation.collectAsState()

    val currentOrder = orders.find { it.id == orderId } ?: orders.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("Track Order #${orderId}", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("back_button_tracking")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (currentOrder == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No order details found.", fontWeight = FontWeight.Medium)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tracking Map Placeholder with Interactive Canvas simulation
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE2E8F0))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Custom Live Map Route Drawing
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw simulated roadmap route
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.5f),
                                start = Offset(w * 0.15f, h * 0.8f),
                                end = Offset(w * 0.45f, h * 0.35f),
                                strokeWidth = 14f
                            )
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.5f),
                                start = Offset(w * 0.45f, h * 0.35f),
                                end = Offset(w * 0.85f, h * 0.2f),
                                strokeWidth = 14f
                            )

                            // Highlight completed polyline route based on delivery partner coordinate shifts
                            val progressMultiplier = ((partnerLocation.first - 28.6139) / 0.024).coerceIn(0.0, 1.0)
                            val midX = w * 0.45f
                            val midY = h * 0.35f

                            if (progressMultiplier < 0.5) {
                                val localMult = progressMultiplier / 0.5
                                drawLine(
                                    color = Color(0xFFE91E63),
                                    start = Offset(w * 0.15f, h * 0.8f),
                                    end = Offset(
                                        w * 0.15f + (midX - w * 0.15f) * localMult.toFloat(),
                                        h * 0.8f + (midY - h * 0.8f) * localMult.toFloat()
                                    ),
                                    strokeWidth = 14f
                                )
                            } else {
                                drawLine(
                                    color = Color(0xFFE91E63),
                                    start = Offset(w * 0.15f, h * 0.8f),
                                    end = Offset(midX, midY),
                                    strokeWidth = 14f
                                )
                                val localMult = (progressMultiplier - 0.5) / 0.5
                                drawLine(
                                    color = Color(0xFFE91E63),
                                    start = Offset(midX, midY),
                                    end = Offset(
                                        midX + (w * 0.85f - midX) * localMult.toFloat(),
                                        midY + (h * 0.2f - midY) * localMult.toFloat()
                                    ),
                                    strokeWidth = 14f
                                )
                            }

                            // Draw customer house icon node
                            drawCircle(
                                color = Color(0xFF4CAF50),
                                radius = 24f,
                                center = Offset(w * 0.85f, h * 0.2f)
                            )

                            // Draw warehouse pickup node
                            drawCircle(
                                color = Color(0xFF1A202C),
                                radius = 18f,
                                center = Offset(w * 0.15f, h * 0.8f)
                            )
                        }

                        // Warehouse Picker label
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, bottom = 12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.8f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Hub", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Delivery Customer house badge label
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp, end = 16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF4CAF50))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Your Home", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Delivery Partner moving vehicle dot
                        val progressMultiplier = ((partnerLocation.first - 28.6139) / 0.024).coerceIn(0.0, 1.0)
                        val xOffset = if (progressMultiplier < 0.5) {
                            val localMult = progressMultiplier / 0.5
                            0.15f + (0.45f - 0.15f) * localMult.toFloat()
                        } else {
                            val localMult = (progressMultiplier - 0.5) / 0.5
                            0.45f + (0.85f - 0.45f) * localMult.toFloat()
                        }
                        val yOffset = if (progressMultiplier < 0.5) {
                            val localMult = progressMultiplier / 0.5
                            0.8f + (0.35f - 0.8f) * localMult.toFloat()
                        } else {
                            val localMult = (progressMultiplier - 0.5) / 0.5
                            0.35f + (0.2f - 0.35f) * localMult.toFloat()
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = (xOffset * 280).dp, y = (yOffset * 150).dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsBike, contentDescription = "Rider", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Delivery Partner Status Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Column {
                                Text("Ramesh Kumar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Delivery Partner • OTP: 8532", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        IconButton(
                            onClick = {},
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call partner", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Reselling Margin Card
                if (currentOrder.isReselling) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF4F8)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFF2D1E1))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE2FBF6))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "RESELL ORDER",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color(0xFF008B74)
                                    )
                                }
                                Text(
                                    text = "Earnings Breakdown",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.Black
                                )
                            }
                            
                            Divider(color = Color(0xFFF2D1E1))
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Your Purchase Price:", fontSize = 13.sp, color = Color.Gray)
                                Text("₹${currentOrder.totalAmount.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            }
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Your Added Margin (Direct Profit):", fontSize = 13.sp, color = Color(0xFF008B74), fontWeight = FontWeight.Medium)
                                Text("+ ₹${currentOrder.resellingMargin.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008B74))
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color(0xFFF2D1E1))
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Customer Bill Amount (MRP):", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("₹${currentOrder.customerPrice.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF9E1B68))
                            }
                        }
                    }
                }

                // Live Tracking Timeline Views
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Delivery Progress",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        currentOrder.trackingHistory.forEachIndexed { index, step ->
                            val isStepFinished = step.isCompleted || (currentOrder.status == OrderStatus.DELIVERED) ||
                                    (currentOrder.status == OrderStatus.SHIPPED && index <= 2) ||
                                    (currentOrder.status == OrderStatus.PROCESSING && index <= 1)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isStepFinished) Color(0xFF4CAF50) else Color.LightGray),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isStepFinished) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    if (index < currentOrder.trackingHistory.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(40.dp)
                                                .background(if (isStepFinished) Color(0xFF4CAF50) else Color.LightGray)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = step.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isStepFinished) MaterialTheme.colorScheme.onSurface else Color.Gray
                                    )
                                    Text(
                                        text = step.description,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = step.time,
                                        fontSize = 10.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }

                // --- Cancel, Refund, and Replacement Feature ---
                val currentLanguage by viewModel.currentLanguage.collectAsState()
                val isHindi = currentLanguage == "hi"
                val context = LocalContext.current

                // State variables for dialogs and selections
                var showCancelDialog by remember { mutableStateOf(false) }
                var showRefundDialog by remember { mutableStateOf(false) }
                var showReplacementDialog by remember { mutableStateOf(false) }

                var cancelReason by remember { mutableStateOf("") }
                var refundReason by remember { mutableStateOf("") }
                var replacementReason by remember { mutableStateOf("") }

                // State variables for Refund photo
                var refundPhotoUri by remember { mutableStateOf<Uri?>(null) }
                var refundPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }

                // State variables for Replacement photo
                var replacementPhotoUri by remember { mutableStateOf<Uri?>(null) }
                var replacementPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }

                // Launchers for Refund
                val refundGalleryLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri: Uri? ->
                    if (uri != null) {
                        refundPhotoUri = uri
                        refundPhotoBitmap = null
                    }
                }

                val refundCameraLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.TakePicturePreview()
                ) { bitmap: Bitmap? ->
                    if (bitmap != null) {
                        refundPhotoBitmap = bitmap
                        refundPhotoUri = null
                    }
                }

                // Launchers for Replacement
                val replacementGalleryLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri: Uri? ->
                    if (uri != null) {
                        replacementPhotoUri = uri
                        replacementPhotoBitmap = null
                    }
                }

                val replacementCameraLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.TakePicturePreview()
                ) { bitmap: Bitmap? ->
                    if (bitmap != null) {
                        replacementPhotoBitmap = bitmap
                        replacementPhotoUri = null
                    }
                }

                val cancelReasons = if (isHindi) {
                    listOf("गलती से ऑर्डर हो गया", "गलत शिपिंग पता", "डिलीवरी में देरी", "अन्य जगह बेहतर कीमत", "अन्य")
                } else {
                    listOf("Ordered by mistake", "Incorrect shipping address", "Delivery delay", "Found better price elsewhere", "Other")
                }

                val returnReasons = if (isHindi) {
                    listOf("दोषपूर्ण/टूटा हुआ उत्पाद", "गलत आकार/रंग मिला", "उत्पाद विवरण के अनुसार नहीं है", "परिवहन के दौरान क्षतिग्रस्त", "अन्य")
                } else {
                    listOf("Defective/damaged item", "Wrong size/color received", "Product not as described", "Item damaged during transit", "Other")
                }

                // --- Cancel Order Dialog ---
                if (showCancelDialog) {
                    AlertDialog(
                        onDismissRequest = { showCancelDialog = false },
                        title = {
                            Text(
                                text = if (isHindi) "ऑर्डर रद्द करने की पुष्टि करें" else "Confirm Cancel Order",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isHindi) "कृपया रद्द करने का कारण चुनें:" else "Please select a reason for cancellation:",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                cancelReasons.forEach { reason ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { cancelReason = reason }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = (cancelReason == reason),
                                            onClick = { cancelReason = reason }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (cancelReason.isEmpty()) {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "कृपया एक कारण चुनें" else "Please select a reason",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        viewModel.updateOrderStatus(currentOrder.id, OrderStatus.CANCELLED)
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "ऑर्डर सफलतापूर्वक रद्द कर दिया गया है!" else "Order cancelled successfully!",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showCancelDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                            ) {
                                Text(text = if (isHindi) "ऑर्डर रद्द करें" else "Cancel Order", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCancelDialog = false }) {
                                Text(text = if (isHindi) "वापस जाएं" else "Go Back", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                // --- Refund Dialog ---
                if (showRefundDialog) {
                    AlertDialog(
                        onDismissRequest = { showRefundDialog = false },
                        title = {
                            Text(
                                text = if (isHindi) "रिफंड का अनुरोध करें" else "Request Refund",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isHindi) "कृपया रिफंड का कारण चुनें:" else "Please select a reason for refund:",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                returnReasons.forEach { reason ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { refundReason = reason }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = (refundReason == reason),
                                            onClick = { refundReason = reason }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isHindi) "डिलिवरी उत्पाद की फोटो अपलोड करें:" else "Upload delivered product photo:",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { refundGalleryLauncher.launch("image/*") },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "गैलरी" else "Gallery", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { refundCameraLauncher.launch(null) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "कैमरा" else "Camera", fontSize = 11.sp)
                                    }
                                }

                                if (refundPhotoBitmap != null || refundPhotoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.LightGray.copy(alpha = 0.3f))
                                            .align(Alignment.CenterHorizontally),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (refundPhotoBitmap != null) {
                                            Image(
                                                bitmap = refundPhotoBitmap!!.asImageBitmap(),
                                                contentDescription = "Captured Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else if (refundPhotoUri != null) {
                                            AsyncImage(
                                                model = refundPhotoUri,
                                                contentDescription = "Selected Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                refundPhotoBitmap = null
                                                refundPhotoUri = null
                                            },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(24.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Gray.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isHindi) "कोई फोटो नहीं चुनी गई" else "No photo selected",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (refundReason.isEmpty()) {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "कृपया एक कारण चुनें" else "Please select a reason",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (refundPhotoBitmap == null && refundPhotoUri == null) {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "कृपया सत्यापन के लिए उत्पाद की फोटो अपलोड करें" else "Please upload a product photo for verification",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        viewModel.updateOrderStatus(currentOrder.id, OrderStatus.REFUND_REQUESTED)
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "रिफंड अनुरोध सफलतापूर्वक जमा किया गया!" else "Refund request submitted successfully!",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showRefundDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                            ) {
                                Text(text = if (isHindi) "अनुरोध सबमिट करें" else "Submit Request", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showRefundDialog = false }) {
                                Text(text = if (isHindi) "रद्द करें" else "Cancel", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                // --- Replacement Dialog ---
                if (showReplacementDialog) {
                    AlertDialog(
                        onDismissRequest = { showReplacementDialog = false },
                        title = {
                            Text(
                                text = if (isHindi) "रिप्लेसमेंट का अनुरोध करें" else "Request Replacement",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isHindi) "कृपया रिप्लेसमेंट का कारण चुनें:" else "Please select a reason for replacement:",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                returnReasons.forEach { reason ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { replacementReason = reason }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = (replacementReason == reason),
                                            onClick = { replacementReason = reason }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isHindi) "डिलिवरी उत्पाद की फोटो अपलोड करें:" else "Upload delivered product photo:",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { replacementGalleryLauncher.launch("image/*") },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "गैलरी" else "Gallery", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { replacementCameraLauncher.launch(null) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isHindi) "कैमरा" else "Camera", fontSize = 11.sp)
                                    }
                                }

                                if (replacementPhotoBitmap != null || replacementPhotoUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.LightGray.copy(alpha = 0.3f))
                                            .align(Alignment.CenterHorizontally),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (replacementPhotoBitmap != null) {
                                            Image(
                                                bitmap = replacementPhotoBitmap!!.asImageBitmap(),
                                                contentDescription = "Captured Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else if (replacementPhotoUri != null) {
                                            AsyncImage(
                                                model = replacementPhotoUri,
                                                contentDescription = "Selected Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                replacementPhotoBitmap = null
                                                replacementPhotoUri = null
                                            },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(24.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Gray.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isHindi) "कोई फोटो नहीं चुनी गई" else "No photo selected",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (replacementReason.isEmpty()) {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "कृपया एक कारण चुनें" else "Please select a reason",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (replacementPhotoBitmap == null && replacementPhotoUri == null) {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "कृपया सत्यापन के लिए उत्पाद की फोटो अपलोड करें" else "Please upload a product photo for verification",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        viewModel.updateOrderStatus(currentOrder.id, OrderStatus.REPLACEMENT_REQUESTED)
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isHindi) "रिप्लेसमेंट अनुरोध सफलतापूर्वक जमा किया गया!" else "Replacement request submitted successfully!",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                        showReplacementDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                            ) {
                                Text(text = if (isHindi) "अनुरोध सबमिट करें" else "Submit Request", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showReplacementDialog = false }) {
                                Text(text = if (isHindi) "रद्द करें" else "Cancel", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                // --- Cancel/Refund/Replacement UI Actions ---
                when (currentOrder.status) {
                    OrderStatus.PENDING, OrderStatus.PROCESSING -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "क्या आप इस ऑर्डर को रद्द करना चाहते हैं?" else "Do you want to cancel this order?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = if (isHindi) "शिप होने से पहले आप कभी भी रद्द कर सकते हैं।" else "You can cancel anytime before it is shipped.",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Button(
                                    onClick = {
                                        cancelReason = ""
                                        showCancelDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                    modifier = Modifier.fillMaxWidth().testTag("cancel_order_btn")
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = if (isHindi) "ऑर्डर रद्द करें" else "Cancel Order", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    OrderStatus.DELIVERED -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "रिटर्न और रिप्लेसमेंट पॉलिसी" else "Return & Replacement Policy",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isHindi) "यदि उत्पाद क्षतिग्रस्त या गलत है, तो आप डिलीवरी के 7 दिनों के भीतर रिफंड या रिप्लेसमेंट का अनुरोध कर सकते हैं।" else "If the item is damaged or incorrect, you can request a Refund or Replacement within 7 days of delivery.",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            refundReason = ""
                                            showRefundDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                        modifier = Modifier.weight(1f).testTag("request_refund_btn")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = if (isHindi) "रिफंड लें" else "Refund", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            replacementReason = ""
                                            showReplacementDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                                        modifier = Modifier.weight(1f).testTag("request_replacement_btn")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = if (isHindi) "बदलें" else "Replace", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    OrderStatus.CANCELLED -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(28.dp))
                                Column {
                                    Text(
                                        text = if (isHindi) "ऑर्डर रद्द कर दिया गया है" else "Order Cancelled",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFC62828)
                                    )
                                    Text(
                                        text = if (isHindi) "इस ऑर्डर के लिए रिफंड (यदि कोई हो) 3-5 कार्य दिवसों में जमा किया जाएगा।" else "Refund (if paid online) will be credited within 3-5 working days.",
                                        fontSize = 11.sp,
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                            }
                        }
                    }
                    OrderStatus.REFUND_REQUESTED -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                                Column {
                                    Text(
                                        text = if (isHindi) "रिफंड अनुरोध जमा हो गया" else "Refund Requested",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF2E7D32)
                                    )
                                    Text(
                                        text = if (isHindi) "हमारा गुणवत्ता जांचकर्ता 24-48 घंटों में आपके पास आएगा।" else "Our Quality Check agent will verify and process your refund within 24-48 hours.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF388E3C)
                                    )
                                }
                            }
                        }
                    }
                    OrderStatus.REPLACEMENT_REQUESTED -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(28.dp))
                                Column {
                                    Text(
                                        text = if (isHindi) "रिप्लेसमेंट अनुरोध जमा हो गया" else "Replacement Requested",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1565C0)
                                    )
                                    Text(
                                        text = if (isHindi) "नया उत्पाद जल्द ही भेज दिया जाएगा। हमारा एजेंट पुराना उत्पाद पिकअप कर लेगा।" else "A fresh package will be shipped shortly. Our agent will pick up the current item.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF1976D2)
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
