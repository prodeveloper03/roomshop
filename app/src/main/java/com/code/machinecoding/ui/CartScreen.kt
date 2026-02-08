package com.code.machinecoding.ui

import androidx.compose.material3.ExperimentalMaterial3Api


import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.code.machinecoding.data.CartItem
import io.livekit.android.room.Room
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    liveKitRoom: Room,
    onBack: () -> Unit,
    onQuantityChange: (CartItem, Int) -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onContinueShopping: () -> Unit,
    onCheckoutComplete: () -> Unit
) {
    val totalAmount = cartItems.sumOf { it.price * it.quantity }


    var isCheckingOut by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var checkoutTriggered by remember { mutableStateOf(false) }


    LaunchedEffect(checkoutTriggered) {
        if (checkoutTriggered) {
            isCheckingOut = true
            delay(2000)

            isCheckingOut = false
            isSuccess = true

            liveKitRoom.disconnect()

            delay(1500)
            onCheckoutComplete()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Cart") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty() && !isCheckingOut && !isSuccess) {
                PriceSummaryCard(
                    totalAmount = totalAmount,
                    onCheckout = {
                        checkoutTriggered = true
                    },
                    onContinueShopping = onContinueShopping
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (cartItems.isEmpty()) {
                EmptyCartScreen(onContinueShopping)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    items(
                        items = cartItems,
                        key = { it.id }
                    ) { item ->
                        CartItemRow(
                            item = item,
                            onQuantityChange = { newQty -> onQuantityChange(item, newQty) },
                            onRemove = { onRemoveItem(item) }
                        )
                        Divider()
                    }
                }
            }

            // ===== Loader =====
            if (isCheckingOut) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x88000000))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.Url("https://assets7.lottiefiles.com/packages/lf20_j1adxtyb.json")
                    )
                    LottieAnimation(
                        composition,
                        iterations = LottieConstants.IterateForever,
                        modifier = Modifier.size(150.dp)
                    )
                }
            }

            // ===== Success =====
            if (isSuccess) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x88000000))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.Url("https://assets7.lottiefiles.com/packages/lf20_jtbfg2nb.json")
                    )
                    LottieAnimation(
                        composition,
                        iterations = 1,
                        modifier = Modifier.size(200.dp)
                    )
                }
            }
        }
    }
}





@Composable
fun CartItemRow(
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    var quantity by remember { mutableStateOf(item.quantity) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Product Thumbnail
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.name,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            item.variant?.let {
                Text("Variant: $it", style = MaterialTheme.typography.bodySmall)
            }
            Text("₹${item.price}", style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF4CAF50)))

            Spacer(modifier = Modifier.height(8.dp))

            // Quantity Selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (quantity > 1) {
                            quantity--
                            onQuantityChange(quantity)
                        }
                    }
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }

                Text(
                    text = quantity.toString(),
                    modifier = Modifier
                        .width(32.dp)
                        .scale(1.2f),
                    textAlign = TextAlign.Center
                )

                IconButton(
                    onClick = {
                        quantity++
                        onQuantityChange(quantity)
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }

        // Remove Button
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Delete, contentDescription = "Remove")
        }
    }
}

@Composable
fun PriceSummaryCard(
    totalAmount: Double,
    onCheckout: () -> Unit,
    onContinueShopping: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Item Total: ₹$totalAmount", style = MaterialTheme.typography.bodyLarge)
            Text("Discount: ₹0", style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray))
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                "Total Amount: ₹$totalAmount",
                style = MaterialTheme.typography.headlineSmall.copy(color = Color(0xFF4CAF50))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Proceed to Checkout")
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onContinueShopping,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue Shopping")
            }
        }
    }
}


@Composable
fun EmptyCartScreen(onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.ShoppingCart,
            contentDescription = "Empty Cart",
            modifier = Modifier.size(120.dp),
            tint = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Your cart is empty", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onContinueShopping) {
            Text("Continue Shopping")
        }
    }
}


