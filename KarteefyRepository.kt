package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class KarteefyRepository private constructor(context: Context) {

    private val ioScope = CoroutineScope(Dispatchers.IO)

    // Firebase instances with safety checks
    private val auth: FirebaseAuth? by lazy {
        try { FirebaseAuth.getInstance() } catch (e: Exception) {
            Log.w("KarteefyRepo", "Firebase Auth not initialized: ${e.message}")
            null
        }
    }

    private val firestore: FirebaseFirestore? by lazy {
        try { FirebaseFirestore.getInstance() } catch (e: Exception) {
            Log.w("KarteefyRepo", "Firebase Firestore not initialized: ${e.message}")
            null
        }
    }

    // App Language ("English" / "Hindi")
    private val _currentLanguage = MutableStateFlow("English")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Auth State
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Bank Details
    private val _bankDetails = MutableStateFlow(BankDetails())
    val bankDetails: StateFlow<BankDetails> = _bankDetails.asStateFlow()

    // Referral
    private val _referralData = MutableStateFlow(ReferralData())
    val referralData: StateFlow<ReferralData> = _referralData.asStateFlow()

    // Catalog Products
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    // Wishlist Product IDs
    private val _wishlistIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

    // Cart Items
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    // Applied Coupon
    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    // Active Orders
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    // Admin role flag
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    // Live partner location simulation for tracking screen
    private val _partnerLocation = MutableStateFlow(Pair(28.6139, 77.2090)) // Delhi coords
    val partnerLocation: StateFlow<Pair<Double, Double>> = _partnerLocation.asStateFlow()

    init {
        loadCatalog()
        checkAutoLogin()
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    private fun checkAutoLogin() {
        val currentUser = auth?.currentUser
        if (currentUser != null) {
            _userProfile.value = UserProfile(
                uid = currentUser.uid,
                name = currentUser.displayName ?: "Karteefy Shopper",
                mobileNumber = currentUser.phoneNumber ?: "+91 99009 99009",
                email = currentUser.email ?: ""
            )
            _isLoggedIn.value = true
            fetchUserDataFromFirestore(currentUser.uid)
        } else {
            // Local Guest Auto-Login for seamless instant demo
            _userProfile.value = UserProfile(
                uid = "guest_user_101",
                name = "Kunal Verma",
                mobileNumber = "+91 91922 90094",
                email = "kunal@karteefy.com"
            )
            _isLoggedIn.value = true
            _bankDetails.value = BankDetails(
                accountHolderName = "Kunal Verma",
                bankName = "State Bank of India",
                accountNumber = "************5432",
                ifscCode = "SBIN0001234",
                upiId = "kunalverma@sbi"
            )
        }
    }

    private fun fetchUserDataFromFirestore(uid: String) {
        firestore?.collection("users")?.document(uid)?.get()
            ?.addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val name = doc.getString("name") ?: "Karteefy Shopper"
                    val email = doc.getString("email") ?: ""
                    val mobile = doc.getString("mobileNumber") ?: ""
                    val photo = doc.getString("profilePhotoUrl") ?: ""
                    _userProfile.value = UserProfile(uid, name, mobile, email, photo)

                    // Role Check
                    val role = doc.getString("role") ?: "user"
                    _isAdmin.value = (role == "admin")
                }
            }

        // Fetch bank details
        firestore?.collection("bank_details")?.document(uid)?.get()
            ?.addOnSuccessListener { doc ->
                if (doc.exists()) {
                    _bankDetails.value = BankDetails(
                        accountHolderName = doc.getString("accountHolderName") ?: "",
                        bankName = doc.getString("bankName") ?: "",
                        accountNumber = doc.getString("accountNumber") ?: "",
                        ifscCode = doc.getString("ifscCode") ?: "",
                        upiId = doc.getString("upiId") ?: ""
                    )
                }
            }

        // Fetch orders
        firestore?.collection("orders")?.whereEqualTo("userId", uid)?.get()
            ?.addOnSuccessListener { result ->
                val fetchedOrders = mutableListOf<Order>()
                for (doc in result) {
                    try {
                        val id = doc.id
                        val total = doc.getDouble("totalAmount") ?: 0.0
                        val statusStr = doc.getString("status") ?: "PENDING"
                        val status = try { OrderStatus.valueOf(statusStr) } catch (e: Exception) { OrderStatus.PENDING }
                        val delDate = doc.getString("deliveryDate") ?: "Expected soon"
                        val payId = doc.getString("paymentId")
                        fetchedOrders.add(Order(id = id, items = emptyList(), totalAmount = total, status = status, deliveryDate = delDate, paymentId = payId))
                    } catch (e: Exception) {
                        Log.e("KarteefyRepo", "Error parsing order: ${e.message}")
                    }
                }
                if (fetchedOrders.isNotEmpty()) {
                    _orders.value = fetchedOrders
                }
            }
    }

    // OTP Verification Mock & Implementation
    fun loginWithPhone(phone: String, onCodeSent: () -> Unit) {
        Log.d("KarteefyRepo", "Sending OTP to $phone")
        // In real SDK we do: PhoneAuthProvider.verifyPhoneNumber(...)
        onCodeSent()
    }

    fun verifyOtpAndLogin(phone: String, code: String, name: String, email: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        if (code == "123456" || code.length == 6) {
            val uid = "real_mock_uid_" + phone.hashCode()
            _userProfile.value = UserProfile(
                uid = uid,
                name = name.ifEmpty { "Karteefy Shopper" },
                mobileNumber = phone,
                email = email
            )
            _isLoggedIn.value = true
            saveUserProfileToFirestore(uid, name, phone, email)
            onSuccess()
        } else {
            onFailure("Invalid OTP entered. Please try 123456 as standard testing code.")
        }
    }

    fun logout() {
        auth?.signOut()
        _isLoggedIn.value = false
        _userProfile.value = null
        _isAdmin.value = false
    }

    fun saveUserProfileToFirestore(uid: String, name: String, phone: String, email: String) {
        val userMap = hashMapOf(
            "name" to name,
            "mobileNumber" to phone,
            "email" to email,
            "updatedAt" to System.currentTimeMillis(),
            "role" to "user"
        )
        _userProfile.value = UserProfile(uid, name, phone, email)
        firestore?.collection("users")?.document(uid)?.set(userMap)
            ?.addOnSuccessListener { Log.d("KarteefyRepo", "User profile saved successfully") }
    }

    fun uploadProfilePhoto(photoUrl: String) {
        val current = _userProfile.value ?: return
        val updated = current.copy(profilePhotoUrl = photoUrl)
        _userProfile.value = updated
        firestore?.collection("users")?.document(current.uid)?.update("profilePhotoUrl", photoUrl)
    }

    fun updateBankDetails(details: BankDetails) {
        _bankDetails.value = details
        val currentUid = _userProfile.value?.uid ?: "guest_user_101"
        val data = hashMapOf(
            "accountHolderName" to details.accountHolderName,
            "bankName" to details.bankName,
            "accountNumber" to details.accountNumber,
            "ifscCode" to details.ifscCode,
            "upiId" to details.upiId,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore?.collection("bank_details")?.document(currentUid)?.set(data)
    }

    // Catalog loading with high quality pictures
    private fun loadCatalog() {
        _products.value = listOf(
            Product(
                id = "p1",
                name = "Designer Embroidered Rayon Kurti",
                price = 349.0,
                originalPrice = 899.0,
                discount = "61% OFF",
                rating = 4.3,
                category = "Kurtis",
                imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=500&auto=format&fit=crop&q=60",
                description = "Celebrate elegancy with this designer rayon embroidered pink kurti. Suitable for parties, wedding rituals and daily casual outings. Hand woven details with premium neck design."
            ),
            Product(
                id = "p2",
                name = "Kids Cute Cotton Frock Suit",
                price = 299.0,
                originalPrice = 599.0,
                discount = "50% OFF",
                rating = 4.1,
                category = "Kids",
                imageUrl = "https://images.unsplash.com/photo-1518831959646-742c3a14ebf7?w=500&auto=format&fit=crop&q=60",
                description = "Extremely soft 100% organic combed cotton frock for your baby girls. Breathable fabric that ensures comfortable all-day wearing without skin rash or irritation."
            ),
            Product(
                id = "p3",
                name = "Premium Cotton Printed Saree with Blouse",
                price = 450.0,
                originalPrice = 1299.0,
                discount = "65% OFF",
                rating = 4.5,
                category = "Saree",
                imageUrl = "https://images.unsplash.com/photo-1610030470298-40b3b1149635?w=500&auto=format&fit=crop&q=60",
                description = "Classic handloom printed cotton saree in deep traditional border patterns. Perfect drape and light weight for long durations. Comes with 80cm matching blouse piece."
            ),
            Product(
                id = "p4",
                name = "Solid Korean Western Top",
                price = 249.0,
                originalPrice = 499.0,
                discount = "50% OFF",
                rating = 3.9,
                category = "Western Wear",
                imageUrl = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=500&auto=format&fit=crop&q=60",
                description = "Stay in style with this elegant solid Korean chic western regular-fit top. Made of premium crepe blended polyester with stretchable fitting."
            ),
            Product(
                id = "p5",
                name = "Luxurious Gold Plated Kundan Necklace Set",
                price = 599.0,
                originalPrice = 1999.0,
                discount = "70% OFF",
                rating = 4.7,
                category = "Jewellery",
                imageUrl = "https://images.unsplash.com/photo-1535632066927-ab7c9ab60908?w=500&auto=format&fit=crop&q=60",
                description = "Finely carved traditional Kundan jewelry set with dangling pearls. Comes with matching earrings and adjustible back chain cord. Ideal bridal gift."
            ),
            Product(
                id = "p6",
                name = "Men's Structured Casual Slim Fit Shirt",
                price = 399.0,
                originalPrice = 999.0,
                discount = "60% OFF",
                rating = 4.2,
                category = "Men Fashion",
                imageUrl = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500&auto=format&fit=crop&q=60",
                description = "Smart structured casual cotton blend shirt. Long sleeves, classic spread collar and single patch pocket on front. Machine washable and wrinkle resistant."
            ),
            Product(
                id = "p7",
                name = "Deep Hydra Gel Moisturizing Cream",
                price = 199.0,
                originalPrice = 399.0,
                discount = "50% OFF",
                rating = 4.4,
                category = "Beauty",
                imageUrl = "https://images.unsplash.com/photo-1608248597481-496100c80836?w=500&auto=format&fit=crop&q=60",
                description = "Intensely hydrating water gel cream with Hyaluronic Acid and natural antioxidants. Repairs skin barrier and keeps face glowing and supple."
            ),
            Product(
                id = "p8",
                name = "Comfort Sole Ortho Walking Slippers",
                price = 280.0,
                originalPrice = 690.0,
                discount = "59% OFF",
                rating = 4.0,
                category = "Footwear",
                imageUrl = "https://images.unsplash.com/photo-1603808033192-082d6919d3e1?w=500&auto=format&fit=crop&q=60",
                description = "Ergonomically designed slippers with soft cushion orthotic arch-support. Extremely relaxing, water resistant, durable anti-skid rubber sole."
            )
        )
    }

    // Wishlist Methods
    fun toggleWishlist(productId: String) {
        val current = _wishlistIds.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _wishlistIds.value = current
    }

    // Cart Methods
    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(CartItem(product, 1))
        }
        _cartItems.value = current
    }

    fun removeFromCart(productId: String) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun incrementQuantity(productId: String) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index != -1) {
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
            _cartItems.value = current
        }
    }

    fun decrementQuantity(productId: String) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index != -1) {
            if (current[index].quantity > 1) {
                current[index] = current[index].copy(quantity = current[index].quantity - 1)
                _cartItems.value = current
            } else {
                removeFromCart(productId)
            }
        }
    }

    fun applyCoupon(code: String): Boolean {
        return if (code.uppercase() == "KART50" || code.uppercase() == "WELCOME100") {
            _appliedCoupon.value = code.uppercase()
            true
        } else {
            false
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    fun getCartTotal(): Double {
        return _cartItems.value.sumOf { it.product.price * it.quantity }
    }

    fun getDiscountAmount(): Double {
        val total = getCartTotal()
        return when (_appliedCoupon.value) {
            "KART50" -> total * 0.15 // 15% off up to ₹150
            "WELCOME100" -> if (total > 300) 100.0 else 0.0
            else -> 0.0
        }
    }

    fun getFinalTotal(): Double {
        return (getCartTotal() - getDiscountAmount()).coerceAtLeast(0.0)
    }

    // Order Creation & Simulated Razorpay Log
    fun createOrder(
        paymentId: String,
        isReselling: Boolean = false,
        resellingMargin: Double = 0.0,
        customerPrice: Double = 0.0
    ): Order {
        val finalAmount = getFinalTotal()
        val itemsList = _cartItems.value

        val newOrder = Order(
            items = itemsList,
            totalAmount = finalAmount,
            status = OrderStatus.PENDING,
            paymentId = paymentId,
            isReselling = isReselling,
            resellingMargin = resellingMargin,
            customerPrice = customerPrice
        )

        // Add locally
        val currentOrders = _orders.value.toMutableList()
        currentOrders.add(0, newOrder)
        _orders.value = currentOrders

        // Clear cart
        _cartItems.value = emptyList()
        _appliedCoupon.value = null

        // Save to Firestore
        val uid = _userProfile.value?.uid ?: "guest_user_101"
        val orderMap = hashMapOf(
            "userId" to uid,
            "totalAmount" to finalAmount,
            "paymentId" to paymentId,
            "status" to "PENDING",
            "timestamp" to System.currentTimeMillis(),
            "itemsCount" to itemsList.size,
            "deliveryDate" to newOrder.deliveryDate,
            "isReselling" to isReselling,
            "resellingMargin" to resellingMargin,
            "customerPrice" to customerPrice
        )

        firestore?.collection("orders")?.document(newOrder.id)?.set(orderMap)
            ?.addOnSuccessListener {
                Log.d("KarteefyRepo", "Order logged to Firestore successfully")
            }

        // Add Refer earnings as bonus
        _referralData.value = _referralData.value.copy(
            totalEarnings = _referralData.value.totalEarnings + 10.0
        )

        // Start tracking location simulation
        simulateDeliveryPartnerMovement()

        return newOrder
    }

    // Live map tracking simulation
    private fun simulateDeliveryPartnerMovement() {
        ioScope.launch {
            // Gradually shift from Connaught Place to Noida
            var lat = 28.6139
            var lng = 77.2090
            for (i in 1..20) {
                lat += 0.0012
                lng += 0.0018
                _partnerLocation.value = Pair(lat, lng)
                kotlinx.coroutines.delay(10000) // simulation coordinates shift every 10 sec
            }
        }
    }

    // Admin Controls
    fun addProduct(product: Product) {
        val currentList = _products.value.toMutableList()
        currentList.add(0, product)
        _products.value = currentList

        // Push to Firestore
        val prodMap = hashMapOf(
            "name" to product.name,
            "price" to product.price,
            "originalPrice" to product.originalPrice,
            "discount" to product.discount,
            "rating" to product.rating,
            "category" to product.category,
            "imageUrl" to product.imageUrl,
            "description" to product.description
        )
        firestore?.collection("products")?.document(product.id)?.set(prodMap)
    }

    fun editProduct(product: Product) {
        val currentList = _products.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == product.id }
        if (index != -1) {
            currentList[index] = product
            _products.value = currentList

            // Edit in Firestore
            firestore?.collection("products")?.document(product.id)?.set(product)
        }
    }

    fun deleteProduct(productId: String) {
        _products.value = _products.value.filter { it.id != productId }
        firestore?.collection("products")?.document(productId)?.delete()
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        val currentList = _orders.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == orderId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(status = newStatus)
            _orders.value = currentList

            firestore?.collection("orders")?.document(orderId)?.update("status", newStatus.name)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: KarteefyRepository? = null

        fun getInstance(context: Context): KarteefyRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = KarteefyRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
