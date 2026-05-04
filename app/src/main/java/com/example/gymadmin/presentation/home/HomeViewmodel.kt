package com.example.gymadmin.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.model.Ejercicio
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HomeViewmodel: ViewModel() {
    private var db: FirebaseFirestore = Firebase.firestore
    private val _ejercicios = MutableStateFlow<List<Ejercicio>>(emptyList())
    val ejercicios: StateFlow<List<Ejercicio>> = _ejercicios


    init {

        getEjercicios()
    }

    private fun getEjercicios() {
        viewModelScope.launch {
            val result: List<Ejercicio> = withContext(Dispatchers.IO){
                getAllEjercicios()
            }
            _ejercicios.value = result

        }
    }

    private suspend fun getAllEjercicios():List<Ejercicio>{
        return try {
            db.collection("Ejercicios")
                .get()
                .await()
                .documents
                .mapNotNull { snapshot ->
                    snapshot.toObject(Ejercicio::class.java)
                }
        }catch (e: Exception) {
            Log.i("albertoo", e.toString())
            emptyList()
        }
    }
}