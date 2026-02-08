package com.code.machinecoding.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.code.machinecoding.data.CartItem
import com.code.machinecoding.data.Product
import com.code.machinecoding.ui.CartScreen
import com.code.machinecoding.ui.ProductDetailScreen
import com.code.machinecoding.ui.ShoppingScreen
import io.livekit.android.room.Room

@Composable
fun ShoppingNavHost(
    products: List<Product>,
    cartItems: List<CartItem>,
    onAddToCart: (Product) -> Unit,
    onQuantityChange: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    liveKitRoom: Room,
    onCheckoutComplete: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Shopping.route) {
        composable(Screen.Shopping.route) {
            ShoppingScreen(
                liveKitRoom = liveKitRoom,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetail.createRoute(product.id))
                },
                onCartClick = {
                    navController.navigate(Screen.Cart.route)
                },
                onLeaveRoom = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: return@composable
            val product = products.firstOrNull { it.id == productId } ?: return@composable

            ProductDetailScreen(
                product = product,
                onBack = { navController.popBackStack() },
                onAddToCart = {
                    onAddToCart(product)
                    navController.navigate(Screen.Cart.route)
                }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                cartItems = cartItems,
                liveKitRoom = liveKitRoom,
                onBack = { navController.popBackStack() },
                onQuantityChange = onQuantityChange,
                onRemoveItem = onRemoveItem,
                onContinueShopping = { navController.navigate(Screen.Shopping.route) },
                onCheckoutComplete = onCheckoutComplete
            )
        }
    }
}




