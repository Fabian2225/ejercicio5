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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject

class MainActivity : ComponentActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FutbolistasAppNav(db)
        }
    }
}

@Composable
fun FutbolistasAppNav(db: FirebaseFirestore) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "list") {
        composable("list") {
            ListaFutbolistasScreen(db, navController)
        }
        composable("crear") { // antes "add"
            AddFutbolistaScreen(db)
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaFutbolistasScreen(db: FirebaseFirestore, navController: NavController) {
    var futbolistas by remember { mutableStateOf(listOf<Futbolista>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(true) {
        db.collection("futbolistas").get().addOnSuccessListener { result ->
            futbolistas = result.map { it.toObject<Futbolista>() }
            loading = false
        }.addOnFailureListener {
            error = "Error al cargar futbolistas"
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Futbolistas Registrados") })
        },
        content = {
            when {
                loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(error!!)
                    }
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = { navController.navigate("crear") }) {
                            Text("Nuevo Futbolista")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        FutbolistasList(futbolistas)
                    }
                }
            }
        }
    )
}

@Composable
fun FutbolistasList(futbolistas: List<Futbolista>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        futbolistas.forEach { futbolista ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Nombre: ${futbolista.nombre}")
                    Text(text = "Equipo: ${futbolista.equipo}")
                    Text(text = "Nacionalidad: ${futbolista.nacionalidad}")
                }
            }
        }
    }
}

data class Futbolista(
    val nombre: String = "",
    val nacionalidad: String = "",
    val equipo: String = ""
)

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    FutbolistasAppNav(FirebaseFirestore.getInstance())
}
