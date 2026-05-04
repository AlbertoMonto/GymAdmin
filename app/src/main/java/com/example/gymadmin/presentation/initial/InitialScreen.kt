package com.example.gymadmin.presentation.initial

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.example.gymadmin.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.Gray
import com.example.gymadmin.ui.theme.logo
import androidx.compose.ui.graphics.colorspace.WhitePoint
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview
@Composable
fun InitialScreen(navigateToLogin: () -> Unit = {}, navigateToSignUp: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Gray, Black))),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Image(painter = painterResource(id = R.drawable.icono2), contentDescription = "")
        Spacer(modifier = Modifier.weight(0.5f))
        Text(
            "Tu app para el gimnasio",
            color = White,
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center

        )
        Spacer(modifier = Modifier.weight(2f))
        Button(
            onClick = {navigateToSignUp()}, modifier = Modifier
                .fillMaxWidth()
                .padding(25.dp), colors = ButtonDefaults.buttonColors(containerColor = logo)
        ) {
            Text(text = "Registrate gratis", color = Black)
        }

        Button(
            onClick = {navigateToLogin()}, modifier = Modifier
                .fillMaxWidth()
                .padding(25.dp), colors = ButtonDefaults.buttonColors(containerColor = White)
        ) {
            Text(text = "Login", color = Black)
        }
        Spacer(modifier = Modifier.weight(2f))
    }
}

@Composable
fun CustomButton() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp), contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "pepepe",
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center

        )

    }

}
