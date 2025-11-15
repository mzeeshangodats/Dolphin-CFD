package com.retail.dolphincfd.ui.screens

import com.google.gson.annotations.SerializedName

/**
 * Cart Item Model - Simplified version for Customer Display
 */
data class CartItem(
    @SerializedName("productId")
    val productId: Int?,
    
    @SerializedName("productVariantId")
    val productVariantId: Int? = null,
    
    @SerializedName("productVariantName")
    val productVariantName: String? = null,
    
    @SerializedName("name")
    val name: String?,
    
    @SerializedName("cardPrice")
    val cardPrice: Double = 0.0,
    
    @SerializedName("cashPrice")
    val cashPrice: Double = 0.0,
    
    @SerializedName("selectedPrice")
    val selectedPrice: Double = 0.0,
    
    @SerializedName("price")
    val price: Double = 0.0,
    
    @SerializedName("quantity")
    val quantity: Int,
    
    @SerializedName("imageUrl")
    val imageUrl: String?,
    
    @SerializedName("barCode")
    val barCode: String? = null,
    
    @SerializedName("sku")
    val sku: String? = "",
    
    @SerializedName("chargeTaxOnThisProduct")
    val chargeTaxOnThisProduct: Boolean? = true,
    
    @SerializedName("discountType")
    val discountType: String? = null, // "PERCENTAGE" or "AMOUNT"
    
    @SerializedName("discountValue")
    val discountValue: Double? = 0.0
)

/**
 * Cart Display Data - Received from POS via WebSocket
 */
data class CartDisplayData(
    @SerializedName("cartItems")
    val cartItems: List<CartItem>,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("tax")
    val tax: Double,
    
    @SerializedName("total")
    val total: Double,
    
    @SerializedName("orderDiscountTotal")
    val orderDiscountTotal: Double = 0.0,
    
    @SerializedName("cashDiscountTotal")
    val cashDiscountTotal: Double = 0.0,
    
    @SerializedName("isCashSelected")
    val isCashSelected: Boolean,
    
    @SerializedName("timestamp")
    val timestamp: Long
)

