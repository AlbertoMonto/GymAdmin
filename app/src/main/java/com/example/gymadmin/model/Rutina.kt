package com.example.gymadmin.model

data class Rutina (
    val nombre :String,
    val dias : Int,
    val img : String,
    val ejercicios:List<Ejercicio>

)