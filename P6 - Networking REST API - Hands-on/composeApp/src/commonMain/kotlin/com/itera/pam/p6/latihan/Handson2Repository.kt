package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

// Hands-on 2: Repository Pattern & Loading State
// Bungkus fetchUsers() (dari Handson1KtorClient.kt) di balik sebuah Repository,
// lalu buat state holder sederhana yang merepresentasikan status pengambilan
// data: Loading / Success / Error.

class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<RemoteUser>) : UiState
    data class Error(val message: String) : UiState
}

fun pesanUntuk(e: Throwable): String = when (e) {
    is UnresolvedAddressException -> "Tidak ada koneksi internet atau alamat server tidak ditemukan."
    is HttpRequestTimeoutException -> "Koneksi timeout. Silakan coba lagi."
    is ClientRequestException -> "Permintaan gagal (${e.response.status.value})."
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value})."
    is SerializationException -> "Gagal memproses data JSON dari server."
    else -> e.message ?: "Terjadi kesalahan yang tidak diketahui."
}

class UserListStateHolder(
    private val repository: UserRepository = UserRepository()
) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        _state.value = UiState.Loading
        try {
            val users = repository.getUsers()
            _state.value = UiState.Success(users)
        } catch (e: Exception) {
            _state.value = UiState.Error(pesanUntuk(e))
        }
    }
}

@Composable
fun Handson2Screen() {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        holder.load()
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 2: Repository Pattern & Loading State", style = MaterialTheme.typography.titleMedium)
        when (val currentState = state) {
            is UiState.Loading -> Text("Status: Loading...")
            is UiState.Success -> {
                Text("Status: Success (${currentState.users.size} user)")
                currentState.users.take(5).forEach { user ->
                    Text("- ${user.name} (${user.email})")
                }
            }
            is UiState.Error -> {
                Text("Status: Error - ${currentState.message}")
                Button(onClick = { scope.launch { holder.load() } }) {
                    Text("Muat Ulang")
                }
            }
        }
    }
}
