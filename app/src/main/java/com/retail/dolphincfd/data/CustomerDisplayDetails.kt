package com.retail.dolphincfd.data

import com.google.gson.annotations.SerializedName

data class CustomerDisplayDetails(
    @SerializedName("cartItems")
    val cartItems: List<CartItem> = emptyList(),
    
    @SerializedName("subtotal")
    val subtotal: Double = 0.0,
    
    @SerializedName("tax")
    val tax: Double = 0.0,
    
    @SerializedName("discount")
    val discount: Double = 0.0, // Total discount (for backward compatibility)
    
    @SerializedName("orderDiscount")
    val orderDiscount: Double = 0.0, // Order-level discount
    
    @SerializedName("cashDiscount")
    val cashDiscount: Double = 0.0, // Cash discount
    
    @SerializedName("total")
    val total: Double = 0.0,
    
    @SerializedName("amountTendered")
    val amountTendered: Double = 0.0,
    
    @SerializedName("changeDue")
    val changeDue: Double = 0.0,
    
    @SerializedName("customerInfo")
    val customerInfo: CustomerInfo? = null,
    
    @SerializedName("storeLogoUrl")
    val storeLogoUrl: String? = null,
    
    @SerializedName("promotionImageUrl")
    val promotionImageUrl: String? = null,
    
    @SerializedName("status")
    val status: String = DisplayStatus.WELCOME_SCREEN.name,
    
    @SerializedName("paymentMethod")
    val paymentMethod: String? = null,
    
    @SerializedName("loyaltyPointsEarned")
    val loyaltyPointsEarned: Int = 0
)

data class CustomerInfo(
    @SerializedName("name")
    val name: String? = null,
    
    @SerializedName("email")
    val email: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null
)

