package com.example.ejercicio5

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class AddFutbolistaActivity : ComponentActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AddFutbolistaScreen(db)
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFutbolistaScreen(db: FirebaseFirestore) {
    var nombre by remember { mutableStateOf("") }
    var nacionalidad by remember { mutableStateOf("") }
    var equipo by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun guardarFutbolista() {
        if (nombre.isNotEmpty() && nacionalidad.isNotEmpty() && equipo.isNotEmpty()) {
            val futbolista = hashMapOf(
                "nombre" to nombre,
                "nacionalidad" to nacionalidad,
                "equipo" to equipo
            )
            db.collection("futbolistas")
                .add(futbolista)
                .addOnSuccessListener {
                    scope.launch {
                        snackbarHostState.showSnackbar("Futbolista registrado con éxito")
                    }
                }
                .addOnFailureListener {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error al registrar")
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Registrar Futbolista") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
                OutlinedTextField(
                    value = equipo,
                    onValueChange = { equipo = it },
                    label = { Text("Equipo Actual") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
                OutlinedTextField(
                    value = nacionalidad,
                    onValueChange = { nacionalidad = it },
                    label = { Text("Nacionalidad") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                Button(onClick = { guardarFutbolista() }) {
                    Text("Registrar")
                }
            }
        }
    )
}
