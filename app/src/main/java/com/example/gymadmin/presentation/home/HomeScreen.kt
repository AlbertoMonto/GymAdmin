package com.example.gymadmin.presentation.home

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gymadmin.model.Ejercicio
import com.example.gymadmin.ui.theme.Black
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun HomeScreen(viewmodel: HomeViewmodel = HomeViewmodel()) {

    val ejercicios by viewmodel.ejercicios.collectAsState()


    Column(
        Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Text(
            "Popular Rutina",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            modifier = Modifier.padding(16.dp)
        )


        //

        LazyRow {
            items(ejercicios) { ejercicio ->
                EjercicioItem(ejercicio)
            }
        }
    }


}

@Composable
fun EjercicioItem(ejercicio: Ejercicio){
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            modifier = Modifier.size(60.dp),
            model = "https://s3assets.skimble.com/assets/1874168/image_full.jpg",
            contentDescription = null,

        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = ejercicio.nombre, color = Color.White)

    }
}


/*
    Button(onClick = {
        crearActividad(db)
    }) {
        Text("Añadir actividad")
    }

}

data class Actividad(
    val nombre: String,
    val descripcion: String

)

fun crearActividad(db: FirebaseFirestore) {
    val random = (1..10000).random()
    val actividad = Actividad(nombre = "Random $random", descripcion = "R $random")
    db.collection("actividades")
        .add(actividad)
        .addOnSuccessListener {
            Log.i("Alberto", "SUCCESS")
        }
        .addOnFailureListener {
            Log.i("Alberto", "ERROR")
        }
        .addOnCompleteListener {
            Log.i("Alberto", "COMPLETE")
        }
}*/