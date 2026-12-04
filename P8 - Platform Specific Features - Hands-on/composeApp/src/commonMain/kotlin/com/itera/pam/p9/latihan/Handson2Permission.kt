package com.itera.pam.p9.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.hasCameraPermission

// Hands-on 2: Permission Check (Platform-Aware)

@Composable
fun Handson2Screen() {
    var hasPermission by remember { mutableStateOf(hasCameraPermission()) }
    var infoSimulasi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 2: Permission Check", style = MaterialTheme.typography.titleMedium)
        Text(
            text = if (hasPermission) {
                "Status izin kamera: DIBERIKAN"
            } else {
                "Status izin kamera: BELUM DIBERIKAN"
            }
        )
        Text(
            text = if (hasPermission) {
                "Kamera siap digunakan pada platform ini."
            } else {
                "Izin kamera belum aktif. Silakan aktifkan izin kamera melalui pengaturan perangkat."
            }
        )
        Button(onClick = {
            hasPermission = hasCameraPermission()
            infoSimulasi = if (hasPermission) {
                "Pengecekan ulang: izin kamera sudah diberikan."
            } else {
                "Simulasi permintaan izin kamera (pada aplikasi produksi gunakan ActivityResultContracts)."
            }
        }) {
            Text("Simulasikan Minta Izin")
        }
        if (infoSimulasi.isNotEmpty()) {
            Text(infoSimulasi)
        }
    }
}
