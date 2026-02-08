package com.code.machinecoding.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.livekit.android.token.TokenRequestOptions
import io.livekit.android.token.TokenSource
import io.livekit.android.token.cached
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class JoinRoomViewModel @Inject constructor() : ViewModel() {

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName

    private val _connecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _connecting

    private val _roomToken = MutableStateFlow<String?>(null)
    val roomToken: StateFlow<String?> = _roomToken

    fun onUserNameChange(name: String) {
        _userName.value = name
    }

    fun joinRoom(context: Context, roomName: String) {
        viewModelScope.launch {
            _connecting.value = true
            try {
                val tokenSource = TokenSource.fromSandboxTokenServer("shopcom-1fklca")
                Log.d("JoinRoom", "Fetching token for room: $roomName, user: ${_userName.value}")
                val result = tokenSource.fetch(
                    TokenRequestOptions(
                        roomName = roomName,
                        participantIdentity = _userName.value
                    )
                )
                if (result.isSuccess) {
                    val response = result.getOrThrow()
                    _roomToken.value = response.participantToken
                } else {
                    Toast.makeText(context, "Failed to join room", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } finally {
                _connecting.value = false
            }
        }
    }

    fun leaveRoom() {
        _roomToken.value = null
    }
}
