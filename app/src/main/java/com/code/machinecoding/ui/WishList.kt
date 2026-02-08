package com.code.machinecoding.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun WishlistHeart(
    isWishlisted: Boolean,
    onClick: () -> Unit
) {
    var animate by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (animate) 1.3f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    LaunchedEffect(Unit) {
        delay(150)
        animate = false
    }

    IconButton(onClick = {
        animate = true
        onClick()

    }) {
        Icon(
            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Wishlist",
            tint = if (isWishlisted) Color.Red else Color.Gray,
            modifier = Modifier.scale(scale)
        )
    }
}


@Composable
fun CartButton(cartCount: Int, onClick: () -> Unit) {
    var animatePulse by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (animatePulse) 1.3f else 1f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
    )

    LaunchedEffect(cartCount) {
        if (cartCount > 0) {
            animatePulse = true
            delay(300)
            animatePulse = false
        }
    }

    Box(modifier = Modifier.padding(16.dp)) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.scale(scale)
        ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
        }

        if (cartCount > 0) {
            Badge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
            ) {
                Text(cartCount.toString())
            }
        }
    }
}


