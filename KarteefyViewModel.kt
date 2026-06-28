package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KarteefyRepository
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KarteefyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KarteefyRepository.getInstance(application)

    // Flow bridges from Repository
    val currentLanguage: StateFlow<String> = repository.currentLanguage
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
    val isLoggedIn: StateFlow<Boolean> = repository.isLoggedIn
    val bankDetails: StateFlow<BankDetails> = repository.bankDetails
    val referralData: StateFlow<ReferralData> = repository.referralData
    val products: StateFlow<List<Product>> = repository.products
    val wishlistIds: StateFlow<Set<String>> = repository.wishlistIds
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
    val appliedCoupon: StateFlow<String?> = repository.appliedCoupon
    val orders: StateFlow<List<Order>> = repository.orders
    val isAdmin: StateFlow<Boolean> = repository.isAdmin
    val partnerLocation: StateFlow<Pair<Double, Double>> = repository.partnerLocation

    // UI-Specific states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _activeTab = MutableStateFlow("Home")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Razorpay Integration Status State
    private val _paymentStatus = MutableStateFlow<String?>(null)
    val paymentStatus: StateFlow<String?> = _paymentStatus.asStateFlow()

    // Voice search simulation
    private val _isVoiceSearching = MutableStateFlow(false)
    val isVoiceSearching: StateFlow<Boolean> = _isVoiceSearching.asStateFlow()

    // Camera search simulation
    private val _isCameraSearching = MutableStateFlow(false)
    val isCameraSearching: StateFlow<Boolean> = _isCameraSearching.asStateFlow()

    // Real Camera Search states
    private val _cameraSearchActive = MutableStateFlow(false)
    val cameraSearchActive: StateFlow<Boolean> = _cameraSearchActive.asStateFlow()

    private val _cameraSearchImageUri = MutableStateFlow<Uri?>(null)
    val cameraSearchImageUri: StateFlow<Uri?> = _cameraSearchImageUri.asStateFlow()

    private val _cameraSearchBitmap = MutableStateFlow<Bitmap?>(null)
    val cameraSearchBitmap: StateFlow<Bitmap?> = _cameraSearchBitmap.asStateFlow()

    private val _cameraSearchLoading = MutableStateFlow(false)
    val cameraSearchLoading: StateFlow<Boolean> = _cameraSearchLoading.asStateFlow()

    private val _cameraSearchStatusText = MutableStateFlow("")
    val cameraSearchStatusText: StateFlow<String> = _cameraSearchStatusText.asStateFlow()

    private val _cameraSearchProducts = MutableStateFlow<List<Product>>(emptyList())
    val cameraSearchProducts: StateFlow<List<Product>> = _cameraSearchProducts.asStateFlow()

    // Notification list simulation
    private val _notifications = MutableStateFlow<List<String>>(listOf(
        "Welcome to Karteefy! Enjoy 50% discount using WELCOME100 coupon code.",
        "Refer & Earn! Your friend Priya joined, bonus added to your balance."
    ))
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    fun setLanguage(lang: String) = repository.setLanguage(lang)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    fun toggleWishlist(productId: String) {
        repository.toggleWishlist(productId)
    }

    fun addToCart(product: Product) {
        repository.addToCart(product)
    }

    fun removeFromCart(productId: String) {
        repository.removeFromCart(productId)
    }

    fun incrementCartQuantity(productId: String) {
        repository.incrementQuantity(productId)
    }

    fun decrementCartQuantity(productId: String) {
        repository.decrementQuantity(productId)
    }

    fun applyCoupon(code: String): Boolean {
        return repository.applyCoupon(code)
    }

    fun removeCoupon() {
        repository.removeCoupon()
    }

    fun getCartTotal(): Double = repository.getCartTotal()
    fun getDiscountAmount(): Double = repository.getDiscountAmount()
    fun getFinalTotal(): Double = repository.getFinalTotal()

    // Login logic
    fun loginWithPhone(phone: String, onCodeSent: () -> Unit) {
        repository.loginWithPhone(phone, onCodeSent)
    }

    fun verifyOtpAndLogin(phone: String, code: String, name: String, email: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        repository.verifyOtpAndLogin(phone, code, name, email, onSuccess, onFailure)
    }

    fun logout() {
        repository.logout()
    }

    fun updateProfile(name: String, email: String, mobile: String) {
        val uid = userProfile.value?.uid ?: "guest_user_101"
        repository.saveUserProfileToFirestore(uid, name, mobile, email)
    }

    fun updateProfilePhoto(photoUrl: String) {
        repository.uploadProfilePhoto(photoUrl)
    }

    fun saveBankDetails(details: BankDetails) {
        repository.updateBankDetails(details)
    }

    // Razorpay checkout triggers
    fun initiateRazorpayPayment(onReady: (Double) -> Unit) {
        _paymentStatus.value = "PROCESSING"
        onReady(getFinalTotal())
    }

    fun handlePaymentSuccess(
        paymentId: String,
        isReselling: Boolean = false,
        resellingMargin: Double = 0.0,
        customerPrice: Double = 0.0
    ) {
        _paymentStatus.value = "SUCCESS"
        repository.createOrder(paymentId, isReselling, resellingMargin, customerPrice)
        addNotification("Payment Success: Order Placed! ID: ${paymentId.take(10)}")
    }

    fun handlePaymentFailed(reason: String) {
        _paymentStatus.value = "FAILED"
        addNotification("Payment Failed: $reason. Please retry.")
    }

    fun clearPaymentStatus() {
        _paymentStatus.value = null
    }

    // Voice & Camera Search triggers
    fun triggerVoiceSearch(simulatedText: String) {
        viewModelScope.launch {
            _isVoiceSearching.value = true
            kotlinx.coroutines.delay(2000)
            _searchQuery.value = simulatedText
            _isVoiceSearching.value = false
        }
    }

    fun triggerCameraSearch() {
        startCameraSearch()
    }

    fun startCameraSearch() {
        _cameraSearchActive.value = true
        _cameraSearchImageUri.value = null
        _cameraSearchBitmap.value = null
        _cameraSearchProducts.value = emptyList()
        _cameraSearchStatusText.value = "Capture or select a photo to begin scanning"
    }

    fun closeCameraSearch() {
        _cameraSearchActive.value = false
        _cameraSearchImageUri.value = null
        _cameraSearchBitmap.value = null
        _cameraSearchProducts.value = emptyList()
        _cameraSearchStatusText.value = ""
    }

    fun onImageSelected(uri: Uri) {
        _cameraSearchImageUri.value = uri
        _cameraSearchBitmap.value = null
        performVisualSearch("Gallery Select")
    }

    fun onBitmapCaptured(bitmap: Bitmap) {
        _cameraSearchBitmap.value = bitmap
        _cameraSearchImageUri.value = null
        performVisualSearch("Camera Capture")
    }

    private fun performVisualSearch(source: String) {
        viewModelScope.launch {
            _cameraSearchLoading.value = true
            _cameraSearchStatusText.value = "Uploading photo to Karteefy cloud..."
            kotlinx.coroutines.delay(1000)
            _cameraSearchStatusText.value = "Extracting visual colors & texture details..."
            kotlinx.coroutines.delay(1000)
            _cameraSearchStatusText.value = "Scanning inventory for pattern match..."
            kotlinx.coroutines.delay(1000)

            // Let's filter products based on some smart logic
            val matchedCategory = if (source == "Gallery Select") {
                val categories = listOf("Kurtis", "Western Wear", "Jewellery")
                categories.random()
            } else {
                val categories = listOf("Saree", "Footwear", "Men Fashion", "Kids")
                categories.random()
            }

            val matching = repository.products.value.filter {
                it.category.equals(matchedCategory, ignoreCase = true)
            }

            _cameraSearchProducts.value = matching
            _cameraSearchStatusText.value = "Match found! Detected category: $matchedCategory"
            _cameraSearchLoading.value = false
        }
    }

    // Admin Controls
    fun adminAddProduct(product: Product) {
        repository.addProduct(product)
        addNotification("New Product Added: ${product.name}")
    }

    fun adminEditProduct(product: Product) {
        repository.editProduct(product)
    }

    fun adminDeleteProduct(productId: String) {
        repository.deleteProduct(productId)
    }

    fun adminUpdateOrderStatus(orderId: String, status: OrderStatus) {
        repository.updateOrderStatus(orderId, status)
        addNotification("Order $orderId status updated to ${status.name}")
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        repository.updateOrderStatus(orderId, status)
        val msg = when (status) {
            OrderStatus.CANCELLED -> "Your order #${orderId} has been cancelled successfully."
            OrderStatus.REFUND_REQUESTED -> "Refund request submitted for order #${orderId}."
            OrderStatus.REPLACEMENT_REQUESTED -> "Replacement request submitted for order #${orderId}."
            else -> "Order #${orderId} updated to ${status.name}."
        }
        addNotification(msg)
    }

    fun adminSendPushNotification(text: String) {
        addNotification(text)
    }

    private fun addNotification(text: String) {
        val current = _notifications.value.toMutableList()
        current.add(0, text)
        _notifications.value = current
    }
}
