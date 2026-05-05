package com.example.gymadmin.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.ShapeButton
import com.example.gymadmin.ui.theme.logo

@Composable
fun CuentaScreen(
    onSignOut: () -> Unit,
    viewmodel: CuentaViewmodel = viewModel()
) {
    val isDarkMode by viewmodel.isDarkMode.collectAsState()
    var showResetResult by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mi Cuenta",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Modo oscuro", color = Color.White, fontSize = 16.sp)
            Switch(
                checked = isDarkMode,
                onCheckedChange = { viewmodel.toggleDarkMode(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = logo
                )
            )
        }

        HorizontalDivider(color = Color(0xFF2A2A2A))

        Button(
            onClick = { viewmodel.resetPassword { showResetResult = it } },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ShapeButton)
        ) {
            Text("Restablecer contraseña", color = Color.White)
        }

        Button(
            onClick = { viewmodel.signOut(onSignOut) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = logo)
        ) {
            Text("Cerrar sesión", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }

    showResetResult?.let { success ->
        AlertDialog(
            onDismissRequest = { showResetResult = null },
            title = { Text(if (success) "Correo enviado" else "Error") },
            text = {
                Text(
                    if (success)
                        "Hemos enviado un enlace a tu correo para restablecer la contraseña."
                    else
                        "No se pudo enviar el correo. Inténtalo de nuevo."
                )
            },
            confirmButton = {
                TextButton(onClick = { showResetResult = null }) { Text("OK") }
            }
        )
    }
}
