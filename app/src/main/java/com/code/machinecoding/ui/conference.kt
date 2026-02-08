package com.code.machinecoding.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.livekit.android.compose.state.rememberParticipantTrackReferences
import io.livekit.android.compose.state.rememberParticipants
import io.livekit.android.room.Room
import io.livekit.android.compose.ui.VideoTrackView
import io.livekit.android.compose.ui.ScaleType
import io.livekit.android.room.track.Track

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConferenceScreen(
    room: Room,
    onLeave: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val participants by rememberParticipants(passedRoom = room)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Room: ${room.name}") },
                actions = {
                    IconButton(onClick = onLeave) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Leave", tint = Color.Red)
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = onContinueShopping,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Continue Shopping")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = padding,
            modifier = Modifier.fillMaxSize()
        ) {
            items(participants) { participant ->
                val trackRefs by rememberParticipantTrackReferences(
                    sources = listOf(Track.Source.CAMERA),
                    passedParticipant = participant
                )

                ParticipantCard(
                    name = participant.toString() ?: "Unknown",
                    trackRefs = trackRefs
                )
            }
        }
    }
}


@Composable
fun ParticipantCard(
    name: String,
    trackRefs: List<io.livekit.android.compose.types.TrackReference>
) {
    Card(
        modifier = Modifier
            .padding(4.dp)
            .height(200.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val videoTrack = trackRefs.firstOrNull()
            if (videoTrack != null) {
                VideoTrackView(
                    trackReference = videoTrack,
                    modifier = Modifier.fillMaxSize(),
                    scaleType = ScaleType.Fill
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No Video", color = Color.White)
                }
            }

            Text(
                text = name,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = Color.White,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

