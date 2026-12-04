package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Hands-on 1: Ktor Client Dasar & GET Request
// Endpoint yang dipakai di seluruh hands-on Pertemuan 6:
// https://jsonplaceholder.typicode.com/users (fake REST API gratis untuk belajar,
// mengembalikan array JSON berisi data user).

@Serializable
data class RemoteUser(
    val id: Int,
    val name: String,
    val email: String
)

val client: HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

suspend fun fetchUsers(): List<RemoteUser> {
    return client.get("https://jsonplaceholder.typicode.com/users").body()
}

@Composable
fun Handson1Screen() {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Tekan tombol untuk mengambil data user dari REST API.") }
    var users by remember { mutableStateOf<List<RemoteUser>>(emptyList()) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 1: Ktor Client Dasar & GET Request", style = MaterialTheme.typography.titleMedium)
        Button(onClick = {
            scope.launch {
                status = "Memuat data..."
                try {
                    users = fetchUsers()
                    status = "Berhasil memuat ${users.size} user."
                } catch (e: Exception) {
                    status = "Gagal memuat: ${e.message ?: "Terjadi kesalahan"}"
                }
            }
        }) {
            Text("Fetch Users")
        }
        Text(status)
        Spacer(modifier = Modifier.height(4.dp))
        users.take(5).forEach { user ->
            Text("${user.id}. ${user.name} (${user.email})")
        }
    }
}
