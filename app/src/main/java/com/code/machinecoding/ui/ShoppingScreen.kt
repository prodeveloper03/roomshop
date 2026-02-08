package com.code.machinecoding.ui

import android.app.Activity
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.code.machinecoding.data.Product
import io.livekit.android.room.Room
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalAnimationApi::class
)
@Composable
fun ShoppingScreen(
    liveKitRoom: Room,
    onLeaveRoom: () -> Unit = {},
    onProductClick: (Product) -> Unit = {},
    onCartClick: () -> Unit = {}
) {

    val context = LocalContext.current

    val recommended = remember {
        List(8) { Product(it, "Product $it", "$${it * 10 + 9}", "https://picsum.photos/200?random=$it") }
    }
    val explore = remember {
        List(10) { Product(it + 10, "Product ${it + 10}", "$${it * 12 + 5}", "https://picsum.photos/200?random=${it + 10}") }
    }

    val scope = rememberCoroutineScope()

    val wishlisted = remember { mutableStateListOf<Product>() }
    val recentlyViewed = remember { mutableStateListOf<Product>() }

    val tabs = listOf("Recommended", "Explore", "Wishlisted", "Recently Viewed")
    var selectedTab by remember { mutableStateOf(0) }

    var cartCount by remember { mutableStateOf(0) }
    var isVideoEnabled by remember { mutableStateOf(false) }
    var isMicEnabled by remember { mutableStateOf(false) }
    var isFrontCamera by remember { mutableStateOf(true) }

    val products = when (selectedTab) {
        0 -> recommended
        1 -> explore
        2 -> wishlisted
        3 -> recentlyViewed
        else -> emptyList()
    }

    val visibleItems = remember { mutableStateListOf<Int>() }

    LaunchedEffect(selectedTab, products) {
        visibleItems.clear()
        products.forEachIndexed { index, _ ->
            delay(index * 30L)
            visibleItems.add(index)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping Room") },
                actions = {
                    IconButton(onClick = { isVideoEnabled = !isVideoEnabled }) {
                        Icon(
                            imageVector = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Video Toggle"
                        )
                    }
                    if (isVideoEnabled) {
                        IconButton(onClick = { isFrontCamera = !isFrontCamera }) {
                            Icon(Icons.Default.Cached, contentDescription = "Flip Camera")
                        }
                    }
                    IconButton(onClick = { isMicEnabled = !isMicEnabled }) {
                        Icon(
                            imageVector = if (isMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = "Mic Toggle"
                        )
                    }
                    IconButton(onClick = {
                        scope.launch {
                            try {
                                // Disconnect LiveKit safely
                                liveKitRoom.disconnect()
                            } catch (e: Exception) {
                                Log.e("ShoppingScreen", "Disconnect failed", e)
                            }

                            if (context is Activity) {
                                context.finish()
                            } else {
                                onLeaveRoom()
                            }
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Leave Room", tint = Color.Red)
                    }
                }
            )
        },
        floatingActionButton = {
            CartButton(cartCount = cartCount, onClick = onCartClick)
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // ===== Tabs =====
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(products, key = { _, item -> item.id }) { index, product ->
                        AnimatedVisibility(
                            visible = visibleItems.contains(index),
                            enter = fadeIn(tween(200)) + slideInVertically(
                                initialOffsetY = { it / 3 },
                                animationSpec = tween(200)
                            )
                        ) {
                            ProductCard(
                                product = product,
                                isWishlisted = wishlisted.contains(product),
                                onAddToWishlist = { if (!wishlisted.contains(product)) wishlisted.add(product) },
                                onClick = {
                                    recentlyViewed.add(product)
                                    cartCount++
                                    onProductClick(product)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItemPlacement() // smooth reordering
                            )
                        }
                    }
                }
            }

            // ===== Draggable Local Video Preview =====
            if (isVideoEnabled) {
                var offsetX by remember { mutableStateOf(0f) }
                var offsetY by remember { mutableStateOf(0f) }

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .background(Color.Black, shape = RoundedCornerShape(8.dp))
                        .shadow(8.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Videocam,
                        contentDescription = "Local Video",
                        tint = Color.White
                    )
                }
            }
        }
    )
}






@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onAddToWishlist: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier
) {
    var localWishlisted by remember { mutableStateOf(isWishlisted) }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() }
            .animateContentSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .height(120.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.Crop
            )

            Text(product.name, modifier = Modifier.padding(8.dp))
            Text(product.price, modifier = Modifier.padding(horizontal = 8.dp))

            WishlistHeart(
                isWishlisted = localWishlisted,
                onClick = {
                    localWishlisted = !localWishlisted
                    onAddToWishlist()
                }
            )
        }
    }
}


