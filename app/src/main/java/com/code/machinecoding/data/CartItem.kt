package com.code.machinecoding.data

data class CartItem(
    val id: Int,
    val name: String,
    val price: Double,
    val imageUrl: String,
    val quantity: Int = 1,
    val variant: String? = null
)
