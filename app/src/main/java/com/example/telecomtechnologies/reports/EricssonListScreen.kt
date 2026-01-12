package com.example.telecomtechnologies.reports

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun EricssonListScreen(navController: NavController) {
    val firestore = Firebase.firestore
    var reportes by remember { mutableStateOf<List<Pair<String, Map<String, Any>>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(true) {
        firestore.collection("reportesEnlacesEricssonTigo").get()
            .addOnSuccessListener { snapshot ->
                reportes = snapshot.documents.map { it.id to it.data.orEmpty() }
                isLoading = false
            }
            .addOnFailureListener {
                Log.e("Firestore", "Error cargando reportes: ${it.message}")
                isLoading = false
            }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("reports_ericsson_form") }) {
                Text("+")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            ) {
                items(reportes) { (id, data) ->
                    val datosGenerales = data["DatosGenerales"] as? Map<*, *> ?: emptyMap<String, Any>()
                    val sitioA = datosGenerales["SitioA"]?.toString() ?: "Desconocido"
                    val sitioB = datosGenerales["SitioB"]?.toString() ?: "Desconocido"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { navController.navigate("reports_ericsson_form/$id") }
                    ) {
                        androidx.compose.foundation.layout.Column(modifier = Modifier.padding(16.dp)) {
                            Text("Enlace: $sitioA - $sitioB", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}



