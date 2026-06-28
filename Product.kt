package com.example.model

import java.util.UUID

data class Product(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val price: Double,
    val originalPrice: Double,
    val discount: String,
    val rating: Double,
    val category: String,
    val imageUrl: String,
    val description: String,
    val isWishlisted: Boolean = false,
    val deliveryDate: String = "Delivery within 3 days",
    val shopName: String = "Karteefy Fashion Hub"
)

enum class OrderStatus {
    PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED, REFUND_REQUESTED, REPLACEMENT_REQUESTED
}

data class TrackingStep(
    val title: String,
    val description: String,
    val time: String,
    val isCompleted: Boolean
)

data class Order(
    val id: String = UUID.randomUUID().toString().substring(0, 8).uppercase(),
    val items: List<CartItem>,
    val totalAmount: Double,
    val status: OrderStatus = OrderStatus.PENDING,
    val deliveryDate: String = "Expected by Fri, June 30",
    val paymentId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val trackingHistory: List<TrackingStep> = listOf(
        TrackingStep("Order Placed", "We have received your order.", "Today, 10:30 AM", true),
        TrackingStep("Order Confirmed", "Seller has accepted your order.", "Today, 11:15 AM", true),
        TrackingStep("Shipped", "Your item has been dispatched.", "Expected Tomorrow", false),
        TrackingStep("Out for Delivery", "Item is with the delivery agent.", "Expected June 29", false),
        TrackingStep("Delivered", "Item successfully hand-delivered.", "Expected June 30", false)
    ),
    val isReselling: Boolean = false,
    val resellingMargin: Double = 0.0,
    val customerPrice: Double = 0.0
)

data class CartItem(
    val product: Product,
    val quantity: Int = 1
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val profilePhotoUrl: String = ""
)

data class BankDetails(
    val accountHolderName: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val ifscCode: String = "",
    val upiId: String = ""
)

data class ReferralData(
    val code: String = "KART" + (100000..999999).random().toString(),
    val totalEarnings: Double = 250.00,
    val history: List<ReferralHistoryItem> = listOf(
        ReferralHistoryItem("Aarav Sharma", "+91 98765 43210", 150.00, "Successfully Credited"),
        ReferralHistoryItem("Priya Patel", "+91 87654 32109", 100.00, "Successfully Credited")
    )
)

data class ReferralHistoryItem(
    val name: String,
    val phone: String,
    val bonus: Double,
    val status: String
)
