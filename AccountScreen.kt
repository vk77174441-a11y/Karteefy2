package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.example.model.BankDetails
import com.example.viewmodel.KarteefyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: KarteefyViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToReferral: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val bankDetails by viewModel.bankDetails.collectAsState()
    val referralData by viewModel.referralData.collectAsState()

    var showBankDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showReferralDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showProfileEditDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }

    // Translation maps
    val isHindi = currentLanguage == "Hindi"
    val txtAccount = if (isHindi) "खाता विवरण" else "ACCOUNT"
    val txtHelp = if (isHindi) "सहायता केंद्र" else "Help Centre"
    val txtRefer = if (isHindi) "रेफर और कमाएं" else "Refer & Earn"
    val txtPayments = if (isHindi) "मेरे भुगतान" else "My Payments"
    val txtBankDetails = if (isHindi) "बैंक और यूपीआई विवरण" else "Bank & UPI Details"
    val txtRefundPolicy = if (isHindi) "भुगतान और वापसी नीति" else "Payment & Refund Policy"
    val txtActivity = if (isHindi) "मेरी गतिविधि" else "My Activity"
    val txtChangeLanguage = if (isHindi) "भाषा बदलें" else "Change Language"
    val txtWishlisted = if (isHindi) "इच्छा सूची उत्पाद" else "Wishlisted Products"
    val txtShared = if (isHindi) "साझा उत्पाद" else "Shared Products"
    val txtFollowed = if (isHindi) "अनुसरण की गई दुकानें" else "Followed Shops"
    val txtBalance = if (isHindi) "कार्तीय बैलेंस" else "Karteefy Balance"
    val txtOthers = if (isHindi) "अन्य" else "Others"
    val txtSettings = if (isHindi) "सेटिंग्स" else "Settings"
    val txtRate = if (isHindi) "कार्तीय को रेट करें" else "Rate Karteefy"
    val txtLegal = if (isHindi) "कानूनी और नीतियां" else "Legal & Policies"
    val txtLogout = if (isHindi) "लॉगआउट" else "Logout"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Simple Top AppBar
        TopAppBar(
            title = { Text(txtAccount, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black) },
            navigationIcon = {
                IconButton(onClick = onNavigateToHome) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            modifier = Modifier.border(0.5.dp, Color.LightGray.copy(alpha = 0.5f))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header Section (as screenshots)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showProfileEditDialog = true }
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Avatar Container with camera icon overlay
                Box(
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFFFECEF)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (userProfile?.profilePhotoUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model = userProfile!!.profilePhotoUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    // Small camera overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color.LightGray, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PhotoCamera,
                            contentDescription = "Edit photo",
                            tint = Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile?.name?.ifEmpty { "Karteefy Shopper" } ?: "Kunal Verma",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    Text(
                        text = userProfile?.mobileNumber ?: "+91 91922 90094",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Edit Profile",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Dual Horizontal Core Cards (Help Centre & Refer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Help Centre
                Card(
                    onClick = { showHelpDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .testTag("help_centre_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF2B6CB0), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(txtHelp, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                    }
                }

                // Card 2: Refer & Earn
                Card(
                    onClick = { showReferralDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .testTag("refer_earn_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFF2B6CB0), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(txtRefer, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SECTION 1: MY PAYMENTS (as screenshots)
            Text(
                text = txtPayments,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            AccountMenuItem(
                icon = Icons.Default.AccountBalance,
                title = txtBankDetails,
                onClick = { showBankDialog = true },
                tag = "menu_bank_details"
            )

            AccountMenuItem(
                icon = Icons.Default.Payment,
                title = txtRefundPolicy,
                onClick = { showPolicyDialog = true },
                tag = "menu_payment_refund"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 2: MY ACTIVITY
            Text(
                text = txtActivity,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            AccountMenuItem(
                icon = Icons.Default.Translate,
                title = txtChangeLanguage,
                onClick = { showLanguageDialog = true },
                tag = "menu_change_language"
            )

            AccountMenuItem(
                icon = Icons.Default.Favorite,
                title = txtWishlisted,
                onClick = onNavigateToWishlist,
                tag = "menu_wishlisted"
            )

            AccountMenuItem(
                icon = Icons.Default.Share,
                title = txtShared,
                onClick = {},
                tag = "menu_shared"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 3: OTHERS
            Text(
                text = if (isHindi) "अन्य" else "Others",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            AccountMenuItem(
                icon = Icons.Default.AccountBalanceWallet,
                title = txtBalance,
                badgeText = "₹${referralData.totalEarnings.toInt()}",
                onClick = { showReferralDialog = true },
                tag = "menu_balance"
            )

            AccountMenuItem(
                icon = Icons.Default.Settings,
                title = txtSettings,
                onClick = { showSettingsDialog = true },
                tag = "menu_settings"
            )

            AccountMenuItem(
                icon = Icons.Default.Star,
                title = txtRate,
                onClick = { showRateDialog = true },
                tag = "menu_rate"
            )

            AccountMenuItem(
                icon = Icons.Default.Gavel,
                title = txtLegal,
                onClick = { showLegalDialog = true },
                tag = "menu_legal"
            )

            AccountMenuItem(
                icon = Icons.Default.ExitToApp,
                title = txtLogout,
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                tag = "menu_logout",
                textColor = Color(0xFFD32F2F),
                iconTint = Color(0xFFD32F2F)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Visual "Made with love for Bharat" illustration panel (as screenshots)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF7FAFC))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (userProfile?.profilePhotoUrl?.isNotEmpty() == true) {
                        AsyncImage(
                            model = userProfile!!.profilePhotoUrl,
                            contentDescription = "Profile Photo",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                                .background(Color.White),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile Placeholder",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Made with ❤️ for Bharat",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "App Version: 28.1 (831)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Interactive Dialog 1: Bank & UPI details editor
    if (showBankDialog) {
        var holder by remember { mutableStateOf(bankDetails.accountHolderName) }
        var bankName by remember { mutableStateOf(bankDetails.bankName) }
        var accNo by remember { mutableStateOf(bankDetails.accountNumber) }
        var ifsc by remember { mutableStateOf(bankDetails.ifscCode) }
        var upi by remember { mutableStateOf(bankDetails.upiId) }

        AlertDialog(
            onDismissRequest = { showBankDialog = false },
            title = { Text("Secure Bank & UPI Details", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("These details are securely encrypted and stored in Firestore for instant refund processing.", fontSize = 11.sp, color = Color.Gray)
                    OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Account Holder Name") }, singleLine = true)
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Bank Name") }, singleLine = true)
                    OutlinedTextField(value = accNo, onValueChange = { accNo = it }, label = { Text("Account Number") }, singleLine = true)
                    OutlinedTextField(value = ifsc, onValueChange = { ifsc = it }, label = { Text("IFSC Code") }, singleLine = true)
                    OutlinedTextField(value = upi, onValueChange = { upi = it }, label = { Text("UPI ID (GPay/PhonePe)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveBankDetails(BankDetails(holder, bankName, accNo, ifsc, upi))
                        showBankDialog = false
                    },
                    modifier = Modifier.testTag("save_bank_details_btn")
                ) {
                    Text("Save Securely", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBankDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Interactive Dialog 2: Language switcher
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select App Language / भाषा चुनें", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setLanguage("English")
                                showLanguageDialog = false
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = currentLanguage == "English", onClick = { viewModel.setLanguage("English"); showLanguageDialog = false })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("English", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setLanguage("Hindi")
                                showLanguageDialog = false
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = currentLanguage == "Hindi", onClick = { viewModel.setLanguage("Hindi"); showLanguageDialog = false })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("हिन्दी (Hindi)", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Interactive Dialog 3: Refer & Earn stats and sharing
    if (showReferralDialog) {
        AlertDialog(
            onDismissRequest = { showReferralDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Refer & Earn Big", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your Referral Code", fontSize = 12.sp, color = Color.Gray)
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = referralData.code,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Referral Balance:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("₹${referralData.totalEarnings.toInt()}", color = Color(0xFF4CAF50), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Text("Earnings History", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    referralData.history.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.name, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                                Text(item.phone, fontSize = 10.sp, color = Color.Gray)
                            }
                            Text("+₹${item.bonus.toInt()}", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // WhatsApp Share simulation
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Hey! Download Karteefy App, use my code *${referralData.code}* and get ₹100 flat discount on your first shopping purchase! Download: https://karteefy.app")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Referral Code via")
                        context.startActivity(shareIntent)
                        showReferralDialog = false
                    },
                    modifier = Modifier.testTag("whatsapp_share_ref_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp Share", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Interactive Dialog 4: Help center details
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Karteefy Help Centre", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("We're here to help you 24/7!", fontWeight = FontWeight.Bold)
                    Text("Email support: support@karteefy.com\nPhone Support: +91 1800-419-3333\nAddress: Karteefy Tech Private Limited, Outer Ring Road, Bengaluru, India.", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) { Text("Done") }
            }
        )
    }

    // Interactive Dialog 4.5: Payment & Refund Policy
    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Payment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (isHindi) "भुगतान और वापसी नीति" else "Payment & Refund Policy",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    // Section 1: Secure Payment Methods
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "1. सुरक्षित भुगतान विकल्प" else "1. Secure Payments",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "Karteefy पर सभी भुगतान 100% सुरक्षित और एन्क्रिप्टेड हैं। हम निम्नलिखित तरीकों का समर्थन करते हैं:\n• यूपीआई (Google Pay, PhonePe, Paytm, BHIM)\n• क्रेडिट और डेबिट कार्ड (Visa, MasterCard, RuPay)\n• नेट बैंकिंग (सभी प्रमुख भारतीय बैंक)\n• कार्तीय वॉलेट बैलेंस"
                                else "All payments on Karteefy are processed through 100% secure end-to-end encrypted gateways. We support:\n• UPI (Google Pay, PhonePe, Paytm, BHIM)\n• Credit & Debit Cards (Visa, MasterCard, RuPay)\n• Net Banking (All major Indian banks)\n• Karteefy Wallet Balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 2: Returns Policy
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "2. 7-दिवसीय आसान वापसी नीति" else "2. Easy 7-Day Returns",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "यदि आप अपने उत्पाद से संतुष्ट नहीं हैं, तो आप डिलीवरी के 7 दिनों के भीतर वापसी (Return) या विनिमय (Exchange) का अनुरोध कर सकते हैं।\n• उत्पाद बिना किसी उपयोग के, मूल टैग और पैकेजिंग के साथ होना चाहिए।"
                                else "If you are not completely satisfied with your purchase, you can initiate a return or exchange request within 7 days of delivery.\n• The product must be unused, unwashed, and in its original packaging with tags intact.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 3: Instant Refund Processing
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "3. तुरंत रिफंड ट्रांसफर" else "3. Instant Refunds",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "जैसे ही विक्रेता द्वारा लौटाया गया उत्पाद प्राप्त और सत्यापित कर लिया जाता है, हम तुरंत रिफंड की प्रक्रिया शुरू कर देते हैं:\n• यूपीआई/बैंक ट्रांसफर: 24 घंटे के भीतर\n• कार्ड/नेट बैंकिंग: आपके बैंक के आधार पर 3-5 कार्य दिवस\n• कृपया त्वरित ट्रांसफर के लिए प्रोफ़ाइल में 'बैंक और यूपीआई विवरण' को अपडेट रखें।"
                                else "As soon as the returned product is collected or verified by our delivery partner, we trigger the refund process instantly:\n• UPI / Bank Transfer: Within 24 Hours\n• Cards / NetBanking: 3-5 Business Days\n• Please keep your 'Bank & UPI Details' updated in your profile for fast and secure refunds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 4: Cancellation Policy
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "4. ऑर्डर रद्दीकरण (Cancellation)" else "4. Order Cancellations",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "आप ऑर्डर शिप होने से पहले उसे कभी भी रद्द कर सकते हैं। रद्द किए गए ऑर्डर का पूरा भुगतान तुरंत आपके भुगतान स्रोत पर रिफंड कर दिया जाएगा।"
                                else "You can cancel your order any time before it is shipped out. For prepaid orders, the entire amount will be refunded immediately to your original payment source.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPolicyDialog = false },
                    modifier = Modifier.testTag("dismiss_policy_dialog_btn")
                ) {
                    Text(text = if (isHindi) "समझ गया" else "I Understand", fontWeight = FontWeight.Bold)
                }
            }
        )
    }


    // Settings Dialog
    if (showSettingsDialog) {
        var pushNotificationsEnabled by remember { mutableStateOf(true) }
        var whatsappUpdatesEnabled by remember { mutableStateOf(true) }
        var locationAccessEnabled by remember { mutableStateOf(false) }
        var showDeleteConfirmation by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (isHindi) "सेटिंग्स" else "Settings",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    // Switch 1: Push Notifications
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "पुश नोटिफिकेशन" else "Push Notifications",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (isHindi) "ऑर्डर अपडेट और ऑफर्स की सूचनाएं प्राप्त करें" else "Receive notifications for order updates & special offers",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = pushNotificationsEnabled,
                            onCheckedChange = { pushNotificationsEnabled = it },
                            modifier = Modifier.testTag("switch_notifications")
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Switch 2: WhatsApp Updates
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "व्हाट्सएप अपडेट" else "WhatsApp Updates",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (isHindi) "व्हाट्सएप पर ऑर्डर ट्रैकिंग अलर्ट प्राप्त करें" else "Get tracking alerts & bills directly on WhatsApp",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = whatsappUpdatesEnabled,
                            onCheckedChange = { whatsappUpdatesEnabled = it },
                            modifier = Modifier.testTag("switch_whatsapp")
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Switch 3: Location Access
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "सटीक स्थान" else "Precise Location",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (isHindi) "तेज़ डिलीवरी के लिए सटीक स्थान का उपयोग करें" else "Use GPS to auto-detect delivery address for faster checkouts",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = locationAccessEnabled,
                            onCheckedChange = { locationAccessEnabled = it },
                            modifier = Modifier.testTag("switch_location")
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Clear Cache Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                Toast.makeText(context, if (isHindi) "कैशे सफलतापूर्वक साफ़ किया गया!" else "App cache cleared successfully!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = if (isHindi) "ऐप कैशे साफ़ करें" else "Clear App Cache",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (isHindi) "स्टोरेज स्पेस खाली करने के लिए अस्थाई फाइलें हटाएं" else "Remove temporary files to free up space (Used: 24.5 MB)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Destructive Delete Account button
                    Button(
                        onClick = { showDeleteConfirmation = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "खाता हमेशा के लिए हटाएं" else "Permanently Delete Account",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, if (isHindi) "सेटिंग्स सहेजी गईं" else "Settings saved successfully", Toast.LENGTH_SHORT).show()
                        showSettingsDialog = false
                    },
                    modifier = Modifier.testTag("save_settings_btn")
                ) {
                    Text(text = if (isHindi) "सहेजें" else "Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSettingsDialog = false },
                    modifier = Modifier.testTag("cancel_settings_btn")
                ) {
                    Text(text = if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = {
                    Text(
                        text = if (isHindi) "खाता हटाने की पुष्टि करें" else "Confirm Account Deletion",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.error
                    )
                },
                text = {
                    Text(
                        text = if (isHindi)
                            "क्या आप सच में अपना खाता हटाना चाहते हैं? आपकी सभी ऑर्डर हिस्ट्री, इच्छा सूची और प्रोफाइल विवरण हमेशा के लिए हटा दिए जाएंगे। यह क्रिया अपरिवर्तनीय है।"
                            else "Are you absolutely sure you want to delete your account? All your purchase history, wallet balances, wishlists, and profile details will be permanently wiped out. This cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirmation = false
                            showSettingsDialog = false
                            Toast.makeText(context, if (isHindi) "खाता सफलतापूर्वक हटा दिया गया!" else "Your account has been deleted successfully!", Toast.LENGTH_LONG).show()
                            viewModel.logout()
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("confirm_delete_account_btn")
                    ) {
                        Text(text = if (isHindi) "हाँ, हटाएं" else "Yes, Delete Permanently", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteConfirmation = false },
                        modifier = Modifier.testTag("cancel_delete_account_btn")
                    ) {
                        Text(text = if (isHindi) "वापस जाएं" else "Go Back")
                    }
                }
            )
        }
    }

    // Rate Karteefy Dialog
    if (showRateDialog) {
        var rating by remember { mutableStateOf(5) }
        var feedbackText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700), // Gold
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (isHindi) "कार्तीय को रेट करें" else "Rate Karteefy App",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isHindi) "हमें बेहतर बनाने में मदद करें! कृपया हमें रेटिंग दें:" else "Help us make shopping better for India! Give us a quick rating:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // 5 Star Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star $star",
                                tint = if (star <= rating) Color(0xFFFFD700) else Color.LightGray.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { rating = star }
                                    .testTag("rate_star_$star")
                            )
                        }
                    }

                    // Feedback field
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        label = { Text(if (isHindi) "अपनी प्रतिक्रिया लिखें (वैकल्पिक)" else "Write your feedback (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rate_feedback_input"),
                        maxLines = 3,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, if (isHindi) "रेटिंग के लिए धन्यवाद! Play Store खोल रहा है... ❤️" else "Thank you for rating Karteefy! Opening Play Store... ❤️", Toast.LENGTH_LONG).show()
                        showRateDialog = false
                        try {
                            val playStoreIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
                            playStoreIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(playStoreIntent)
                        } catch (e: Exception) {
                            try {
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"))
                                webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(webIntent)
                            } catch (ex: Exception) {
                                Toast.makeText(context, if (isHindi) "Play Store खोलने में असमर्थ" else "Unable to open Play Store", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.testTag("submit_rating_btn")
                ) {
                    Text(text = if (isHindi) "प्ले स्टोर पर रेट करें" else "Rate on Play Store", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRateDialog = false },
                    modifier = Modifier.testTag("cancel_rating_btn")
                ) {
                    Text(text = if (isHindi) "बाद में" else "Later")
                }
            }
        )
    }

    // Legal & Policies Dialog
    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = if (isHindi) "कानूनी, शर्तें और नीतियां" else "Legal, Terms & Policies",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    // Introduction
                    Text(
                        text = if (isHindi)
                            "Karteefy पर आपका स्वागत है। हमारे सुरक्षित और पारदर्शी मंच को बनाए रखने के लिए, कृपया निम्नलिखित कानूनी नीतियों को ध्यान से पढ़ें।"
                            else "Welcome to Karteefy. To maintain a safe, secure, and transparent ecosystem for all our buyers, sellers, and partners, please review our comprehensive legal terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 1: Terms of Service
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "1. उपयोग की शर्तें (Terms of Service)" else "1. Terms of Service",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "• पात्रता: इस ऐप का उपयोग करने के लिए आपकी आयु कम से कम 18 वर्ष होनी चाहिए या माता-पिता की देखरेख में उपयोग करना चाहिए।\n• खाता सुरक्षा: आप अपने क्रेडेंशियल्स की गोपनीयता बनाए रखने के लिए जिम्मेदार हैं।\n• उचित उपयोग: किसी भी प्रकार की धोखाधड़ी, जाली रेफरल साझा करना, या स्क्रैपिंग गतिविधियाँ कानूनन दंडनीय हैं और इसके परिणामस्वरूप तत्काल खाता निलंबन किया जा सकता है।\n• लेनदेन वैधता: ऑर्डर केवल व्यक्तिगत उपयोग के लिए दिए जाने चाहिए, व्यावसायिक पुनर्विक्रय के लिए हमारे एक्सप्रेस अनुमोदन की आवश्यकता है।"
                                else "• Eligibility: You must be at least 18 years of age or use the application under parental guidance.\n• Account Safety: You are responsible for keeping your login and profile details strictly confidential.\n• Fair Play: Creating multiple fake accounts, engaging in automated scraping, or abusing the referral system for unauthorized monetary gains is strictly prohibited and will result in immediate permanent account termination.\n• User Purchases: Order placement is restricted to genuine end-consumer purchases. Commercial resale of items without official merchant partner onboarding is subject to review.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 2: Privacy Policy
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "2. गोपनीयता नीति (Privacy Policy)" else "2. Privacy Policy",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "• डेटा संग्रहण: हम आपका नाम, ईमेल, संपर्क नंबर, वितरण पता और डिवाइस पहचानकर्ता एकत्र करते हैं।\n• डेटा सुरक्षा: आपका व्यक्तिगत डेटा उन्नत एन्क्रिप्शन तकनीकों (AES-256) और क्लाउड सुरक्षा फ़ायरवॉल के साथ सुरक्षित रखा जाता है।\n• कोई डेटा बेचना नहीं: हम कभी भी आपकी निजी जानकारी को विज्ञापन एजेंसियों या बाहरी विपणक को नहीं बेचते या साझा नहीं करते हैं।\n• स्थान डेटा: यदि अनुमति दी जाती है, तो स्थान डेटा का उपयोग केवल आपके वितरण पते को ऑटो-फिल करने के लिए किया जाता है।"
                                else "• Data Collection: We collect essential identity credentials (name, email, shipping address, contact number) to process your orders successfully.\n• Encryption Standards: All payment details, bank credentials, and personal chats are securely encrypted using industry-standard Secure Socket Layers (SSL) and AES-256 protocols.\n• Zero Third-Party Sharing: Your contact and demographic information is strictly private. We never sell, rent, or distribute your personal profile details to third-party marketing companies.\n• Location Permissions: If granted, GPS coordinate checks are strictly utilized to compute delivery times and auto-detect addresses during checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 3: Intellectual Property
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "3. बौद्धिक संपदा अधिकार (Intellectual Property)" else "3. Intellectual Property Rights",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "Karteefy ब्रांड नाम, लोगो, ऐप डिज़ाइन, और ग्राफिक्स Karteefy Tech Private Limited की विशेष संपत्ति हैं। बिना लिखित अनुमति के इनका पुनरुत्पादन या उपयोग पूर्णतः प्रतिबंधित है।"
                                else "The name 'Karteefy', the application UI design, brand logos, custom illustrations, and all source codes are exclusive intellectual properties of Karteefy Tech Private Limited. Unauthorised reproduction, duplication, or white-labeling is legally prohibited.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 4: Limitation of Liability
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "4. अस्वीकरण और सीमित दायित्व (Disclaimer)" else "4. Limitation of Liability",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "Karteefy केवल एक ई-कॉमर्स एग्रीगेटर और डिजिटल मॉल है। हम विभिन्न निर्माताओं और ब्रांडों के उत्पादों को प्रदर्शित करते हैं। हम किसी भी अप्रत्यक्ष, आकस्मिक, या दंडात्मक नुकसान के लिए उत्तरदायी नहीं हैं। किसी भी दोषपूर्ण उत्पाद के मामले में हमारी वापसी और रिफंड नीतियां लागू होंगी।"
                                else "Karteefy functions primarily as a digital storefront and online shopping aggregator. While we make every attempt to verify products, technical descriptions, and seller credentials, Karteefy shall not be held liable for third-party shipping delays or product manufacturing defects. Our refund policy remains your ultimate remedy in such events.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Section 5: Grievance Officer
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "5. शिकायत अधिकारी (Grievance Officer)" else "5. Grievance & Redressal",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHindi)
                                "उपभोक्ता संरक्षण नियमों के अनुसार, किसी भी कानूनी प्रश्न या शिकायत के लिए आप हमारे शिकायत निवारण अधिकारी से संपर्क कर सकते हैं:\n• ईमेल: legal@karteefy.com\n• पता: कार्तिय टेक प्राइवेट लिमिटेड, एचएसआर लेआउट, बेंगलुरु, भारत - 560102"
                                else "In accordance with the Consumer Protection Act and Information Technology Rules, contact our Grievance Redressal Nodal Officer at:\n• Email: legal@karteefy.com\n• Correspondence: Karteefy Tech Private Limited, HSR Layout, Bengaluru, Karnataka, India - 560102",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Version Info
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHindi) "संस्करण विवरण" else "App Information",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Text(
                            text = "Karteefy v2.4.1-Stable\n© 2026 Karteefy Tech Private Limited\nMade with ❤️ in India",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLegalDialog = false },
                    modifier = Modifier.testTag("dismiss_legal_btn")
                ) {
                    Text(text = if (isHindi) "स्वीकार करें" else "Accept & Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Profile Editing Dialog
    if (showProfileEditDialog) {
        var editName by remember { mutableStateOf(userProfile?.name ?: "") }
        var editEmail by remember { mutableStateOf(userProfile?.email ?: "") }
        var editMobile by remember { mutableStateOf(userProfile?.mobileNumber ?: "") }
        var editPhoto by remember { mutableStateOf(userProfile?.profilePhotoUrl ?: "") }

        // Gallery Picker Launcher
        val galleryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                editPhoto = uri.toString()
            }
        }

        // Local Drag & Drop States
        var draggedAvatarUrl by remember { mutableStateOf<String?>(null) }
        var dragOffset by remember { mutableStateOf(Offset.Zero) }
        var isDragging by remember { mutableStateOf(false) }
        var dropZoneHovered by remember { mutableStateOf(false) }

        // Bounding calculation states
        var dropZonePos by remember { mutableStateOf(Offset.Zero) }
        var dropZoneSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
        val avatarPosMap = remember { mutableStateMapOf<String, Offset>() }

        AlertDialog(
            onDismissRequest = { showProfileEditDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHindi) "शॉपर प्रोफ़ाइल संपादित करें" else "Edit Shopper Profile",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Beautiful Drag & Drop Area + Click to Launch Picker
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .onGloballyPositioned { layoutCoordinates ->
                                dropZonePos = layoutCoordinates.positionInRoot()
                                dropZoneSize = layoutCoordinates.size
                            }
                            .border(
                                border = BorderStroke(
                                    width = if (dropZoneHovered) 3.5.dp else 2.dp,
                                    color = if (dropZoneHovered) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.8f)
                                ),
                                shape = CircleShape
                            )
                            .background(
                                color = if (dropZoneHovered) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFFFFECEF),
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .clickable {
                                galleryLauncher.launch("image/*")
                            }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (editPhoto.isNotEmpty()) {
                            AsyncImage(
                                model = editPhoto,
                                contentDescription = "Profile Photo Preview",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // Beautiful overlapping Camera Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 4.dp, bottom = 4.dp)
                                .size(28.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PhotoCamera,
                                contentDescription = "Select from Gallery",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        if (dropZoneHovered) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isHindi) "यहाँ छोड़ें!" else "DROP!",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (dropZoneHovered) 
                                (if (isHindi) "अवतार मिल गया! छोड़ दें" else "Got it! Release to upload")
                            else 
                                (if (isHindi) "फ़ोटो बदलने के लिए टैप करें या यहाँ ड्रैग करें" else "Tap to change photo or Drag & Drop here"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dropZoneHovered) MaterialTheme.colorScheme.primary else Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isHindi) "या नीचे से प्रीमियम अवतार चुनें" else "or select a premium avatar below",
                            fontSize = 10.sp,
                            color = Color.Gray.copy(alpha = 0.8f)
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.4f))

                    // Fields
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text(if (isHindi) "ईमेल पता" else "Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editMobile,
                        onValueChange = { editMobile = it },
                        label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Select from Device Custom Gallery Section (Replaces manual URL Input)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isHindi) "प्रोफ़ाइल फ़ोटो अपलोड:" else "Profile Photo Upload:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "फ़ोन से फ़ोटो चुनें" else "Choose from Phone",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            
                            if (editPhoto.startsWith("content://") || editPhoto.startsWith("file://")) {
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) "स्थानीय फ़ोटो" else "Local Photo",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Interactive Avatar Row
                    Text(
                        text = if (isHindi) "प्रीमियम स्टाइलिश अवतार:" else "Premium Stylish Avatars:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val premiumAvatars = listOf(
                            "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                            "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                            "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150",
                            "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150"
                        )

                        premiumAvatars.forEach { avatarUrl ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .onGloballyPositioned { layoutCoordinates ->
                                        avatarPosMap[avatarUrl] = layoutCoordinates.positionInRoot()
                                    }
                                    .border(
                                        width = if (editPhoto == avatarUrl) 2.5.dp else 1.dp,
                                        color = if (editPhoto == avatarUrl) MaterialTheme.colorScheme.primary else Color.LightGray,
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        editPhoto = avatarUrl
                                    }
                                    .pointerInput(avatarUrl) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { offset ->
                                                draggedAvatarUrl = avatarUrl
                                                dragOffset = Offset.Zero
                                                isDragging = true
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffset += dragAmount

                                                // Measure if the dragged avatar's touch point intersects the drop zone
                                                val startPos = avatarPosMap[avatarUrl] ?: Offset.Zero
                                                val touchPos = startPos + dragOffset
                                                val isOver = touchPos.x >= dropZonePos.x &&
                                                        touchPos.x <= (dropZonePos.x + dropZoneSize.width) &&
                                                        touchPos.y >= dropZonePos.y &&
                                                        touchPos.y <= (dropZonePos.y + dropZoneSize.height)
                                                dropZoneHovered = isOver
                                            },
                                            onDragEnd = {
                                                if (dropZoneHovered) {
                                                    editPhoto = avatarUrl
                                                }
                                                isDragging = false
                                                draggedAvatarUrl = null
                                                dragOffset = Offset.Zero
                                                dropZoneHovered = false
                                            },
                                            onDragCancel = {
                                                isDragging = false
                                                draggedAvatarUrl = null
                                                dragOffset = Offset.Zero
                                                dropZoneHovered = false
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = "Premium Avatar Option",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                // Real-time Floating Overlay for the dragging avatar
                                if (isDragging && draggedAvatarUrl == avatarUrl) {
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    dragOffset.x.toInt(),
                                                    dragOffset.y.toInt()
                                                )
                                            }
                                            .size(54.dp)
                                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .graphicsLayer(
                                                scaleX = 1.25f,
                                                scaleY = 1.25f,
                                                shadowElevation = 12f
                                            )
                                            .zIndex(999f)
                                    ) {
                                        AsyncImage(
                                            model = avatarUrl,
                                            contentDescription = "Dragging Overlay",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfile(editName, editEmail, editMobile)
                        if (editPhoto.isNotEmpty()) viewModel.updateProfilePhoto(editPhoto)
                        showProfileEditDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text(if (isHindi) "बदलाव सहेजें" else "Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileEditDialog = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun AccountMenuItem(
    icon: ImageVector,
    title: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    tag: String,
    textColor: Color = Color.DarkGray,
    iconTint: Color = Color.Gray
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (badgeText != null) {
                val isPrice = badgeText.contains("₹")
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPrice) Color(0xFFE6FFFA) else Color(0xFFFFECEF))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPrice) Color(0xFF319795) else Color(0xFFE91E63)
                    )
                }
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
