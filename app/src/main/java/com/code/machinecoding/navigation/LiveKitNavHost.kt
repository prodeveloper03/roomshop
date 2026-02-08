package com.code.machinecoding.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.code.machinecoding.ui.ConferenceScreen
import com.code.machinecoding.viewmodel.JoinRoomViewModel
import com.code.machinecoding.data.CartItem
import com.code.machinecoding.data.Product
import com.code.machinecoding.ui.ConnectingScreen
import com.code.machinecoding.ui.LandingScreen
import com.code.machinecoding.utils.Screen
import io.livekit.android.annotations.Beta
import io.livekit.android.compose.local.SessionScope
import io.livekit.android.compose.state.rememberSession
import io.livekit.android.room.Room
import io.livekit.android.token.TokenSource
import io.livekit.android.token.cached

@OptIn(Beta::class)
@Composable
fun LiveKitNavHost(viewModel: JoinRoomViewModel = hiltViewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.LANDING) }
    val roomToken by viewModel.roomToken.collectAsState()
    val context = LocalContext.current

    // ===== Shared Cart State =====
    val cartItems = remember { mutableStateListOf<CartItem>() }

    // ===== LiveKit Session =====
    var liveKitSession by remember { mutableStateOf<Room?>(null) } // will hold session.room

    Crossfade(targetState = currentScreen) { screen ->
        when (screen) {

            Screen.LANDING -> LandingScreen(viewModel) {
                viewModel.joinRoom(context, "shopcom")
                currentScreen = Screen.CONNECTING
            }

            Screen.CONNECTING -> {
                LaunchedEffect(roomToken) {
                    if (!roomToken.isNullOrEmpty()) {
                        currentScreen = Screen.CONFERENCE
                    }
                }
                ConnectingScreen()
            }

            Screen.CONFERENCE -> {
                roomToken?.let { token ->
                    val tokenSource = remember { TokenSource.fromSandboxTokenServer("shopcom-1fklca").cached() }
                    val session = rememberSession(tokenSource = tokenSource)
                    SessionScope(session = session) {
                        // Save the room reference for Shopping screen
                        liveKitSession = session.room

                        ConferenceScreen(
                            room = session.room,
                            onLeave = {
                                session.room.disconnect()
                                viewModel.leaveRoom()
                                currentScreen = Screen.LANDING
                            },
                            onContinueShopping = {
                                currentScreen = Screen.SHOPPING
                            }
                        )
                    }
                } ?: ConnectingScreen()
            }

            Screen.SHOPPING -> {
                val products = remember {
                    List(18) { i ->
                        Product(
                            id = i,
                            name = "Product $i",
                            price = "$${i * 10 + 9}",
                            imageUrl = "https://picsum.photos/200?random=$i"
                        )
                    }
                }

                // ===== ShoppingNavHost with liveKitRoom passed safely =====
                liveKitSession?.let { room ->
                    ShoppingNavHost(
                        products = products,
                        cartItems = cartItems,
                        onAddToCart = { product ->
                            val existing = cartItems.firstOrNull { it.id == product.id }
                            if (existing != null) {
                                val index = cartItems.indexOf(existing)
                                cartItems[index] = existing.copy(quantity = existing.quantity + 1)
                            } else {
                                cartItems.add(
                                    CartItem(
                                        id = product.id,
                                        name = product.name,
                                        price = product.price.replace("$", "").toDouble(),
                                        imageUrl = product.imageUrl
                                    )
                                )
                            }
                        },
                        onQuantityChange = { item, newQty ->
                            val index = cartItems.indexOfFirst { it.id == item.id }
                            if (index != -1) {
                                cartItems[index] = item.copy(quantity = newQty)
                            }
                        },
                        onRemoveItem = { item ->
                            cartItems.remove(item)
                        },
                        liveKitRoom = room, // pass the active room
                        onCheckoutComplete = {
                            // Navigate back to Landing
                            currentScreen = Screen.LANDING
                        }
                    )
                }
            }
        }
    }
}



