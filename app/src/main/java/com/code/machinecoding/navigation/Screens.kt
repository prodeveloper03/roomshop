package com.code.machinecoding.navigation

sealed class Screen(val route: String) {
    object Shopping : Screen("shopping")
    object ProductDetail : Screen("productDetail/{productId}") {
        fun createRoute(id: Int) = "productDetail/$id"
    }
    object Cart : Screen("cart")
}
