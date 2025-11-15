package com.retail.dolphincfd.data

data class CartItem(
    val name: String,
    val quantity: Int,
    val price: Double,
    val total: Double,
    val imageUrl: String? = null
)

