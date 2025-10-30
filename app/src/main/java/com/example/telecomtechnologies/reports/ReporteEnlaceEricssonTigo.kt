package com.example.telecomtechnologies.reports

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteEnlaceEricssonTigo(
    navController: NavController,
    documentId: String?
) {
    val context = LocalContext.current
    val storage = Firebase.storage
    val firestore = Firebase.firestore

    var sitioA by remember { mutableStateOf("") }
    var sitioB by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val secciones = mapOf(
        "Generales" to listOf("Caratula", "PathCalculator", "Profile"),
        "SiteACapturas" to listOf("configFrec1", "configFrec2", "configFrec3", "configFrec4", "mediciones", "discriminacion1", "discriminacion2", "inventario", "performance", "licencia"),
        "SiteBCapturas" to listOf("configFrec1", "configFrec2", "configFrec3", "configFrec4", "mediciones", "discriminacion1", "discriminacion2", "inventario", "performance", "licencia", "berTest", "pruebaRFC"),
        "SiteATorre" to listOf("lineaVista", "fijacionAntena", "SerieAntena", "etiquetadoAntena", "conexionOdu", "etiquetaRadio", "serieOdu1", "serieOdu2", "aterrizajeOduPlatina", "aterrizajeOdu", "etiquetaCableCoax", "groundingKit", "barraTierraGroundingKit", "verticeAntenaTorre", "sitioGeneral"),
        "SiteBTorre" to listOf("lineaVista", "fijacionAntena", "SerieAntena", "etiquetadoAntena", "conexionOdu", "etiquetaRadio", "serieOdu1", "serieOdu2", "aterrizajeOduPlatina", "aterrizajeOdu", "etiquetaCableCoax", "groundingKit", "barraTierraGroundingKit", "verticeAntenaTorre", "sitioGeneral"),
        "SiteAPiso" to listOf("pasamuros", "idu", "etiquetaIdu", "serieMagazine", "etiquetaCableAlimentacion", "panelBreakers", "fibra1", "fibra2", "aterrizajeIdu", "arrestores", "gabineteAbierto", "shelter"),
        "SiteBPiso" to listOf("pasamuros", "idu", "etiquetaIdu", "serieMagazine", "etiquetaCableAlimentacion", "panelBreakers", "fibra1", "fibra2", "aterrizajeIdu", "arrestores", "gabineteAbierto", "shelter")
    )

    val imageUris = remember { mutableStateMapOf<String, Uri?>() }
    val imageUrls = remember { mutableStateMapOf<String, String>() }
    val imageLaunchers = remember { mutableStateMapOf<String, ManagedActivityResultLauncher<String, Uri?>>() }

    secciones.forEach { (seccion, campos) ->
        campos.forEach { campo ->
            val key = "${seccion}_$campo"
            imageLaunchers[key] = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
                if (it != null) imageUris[key] = it
            }
        }
    }

    LaunchedEffect(documentId) {
        if (documentId != null) {
            firestore.collection("reportesEnlacesEricssonTigo").document(documentId).get()
                .addOnSuccessListener { doc ->
                    doc.get("DatosGenerales")?.let {
                        val datos = it as Map<*, *>
                        sitioA = datos["SitioA"]?.toString() ?: ""
                        sitioB = datos["SitioB"]?.toString() ?: ""
                    }
                    secciones.forEach { (seccion, _) ->
                        val seccionMap = doc.get(seccion) as? Map<*, *>
                        seccionMap?.forEach { (campo, url) ->
                            val key = "${seccion}_$campo"
                            if (url is String && url.isNotEmpty()) imageUrls[key] = url
                        }
                    }
                    isLoading = false
                }
                .addOnFailureListener { isLoading = false }
        } else {
            isLoading = false
        }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Nuevo Reporte Ericsson") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OutlinedTextField(sitioA, { sitioA = it }, label = { Text("Sitio A") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(sitioB, { sitioB = it }, label = { Text("Sitio B") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(16.dp))

            secciones.forEach { (seccion, campos) ->
                Text(seccion, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                campos.forEach { campo ->
                    val key = "${seccion}_$campo"
                    Text(campo)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { imageLaunchers[key]?.launch("image/*") }) { Text("Seleccionar imagen") }
                        Spacer(Modifier.width(8.dp))
                        imageUris[key]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = key, modifier = Modifier.size(80.dp)) }
                            ?: imageUrls[key]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = key, modifier = Modifier.size(80.dp)) }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Button(
                onClick = {
                    isLoading = true
                    val ref = if (documentId != null) firestore.collection("reportesEnlacesEricssonTigo").document(documentId) else firestore.collection("reportesEnlacesEricssonTigo").document()
                    val storageRef = storage.reference
                    val keys = imageLaunchers.keys.toList()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val uploadedUrls = mutableMapOf<String, String>()
                            keys.forEach { key ->
                                val uri = imageUris[key]
                                if (uri != null) {
                                    val inputStream = context.contentResolver.openInputStream(uri)
                                    val originalBitmap = BitmapFactory.decodeStream(inputStream)
                                    val resizedBitmap = resizeBitmapKeepingAspectRatio(originalBitmap, 1280)
                                    val byteArrayOutputStream = ByteArrayOutputStream()
                                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream)
                                    val compressedBytes = byteArrayOutputStream.toByteArray()
                                    val path = "reportesEricsson/${UUID.randomUUID()}_$key.jpg"
                                    val imgRef = storageRef.child(path)
                                    imgRef.putBytes(compressedBytes).await()
                                    val url = imgRef.downloadUrl.await().toString()
                                    uploadedUrls[key] = url
                                } else if (imageUrls.containsKey(key)) {
                                    uploadedUrls[key] = imageUrls[key] ?: ""
                                }
                            }
                            val mapaFinal = mutableMapOf<String, MutableMap<String, String>>()
                            uploadedUrls.forEach { (key, url) ->
                                val (seccion, campo) = key.split("_")
                                val subMap = mapaFinal.getOrPut(seccion) { mutableMapOf() }
                                if (url.isNotEmpty()) subMap[campo] = url
                            }
                            val dataFinal = hashMapOf(
                                "DatosGenerales" to mapOf("SitioA" to sitioA, "SitioB" to sitioB)
                            )
                            dataFinal.putAll(mapaFinal)
                            ref.set(dataFinal).await()
                            withContext(Dispatchers.Main) {
                                isLoading = false
                                navController.popBackStack()
                            }
                        } catch (e: Exception) {
                            Log.e("Firebase", "Error al guardar: ${e.message}")
                            withContext(Dispatchers.Main) { isLoading = false }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
            ) { Text("Guardar") }
        }
    }
}

fun resizeBitmapKeepingAspectRatio(bitmap: Bitmap, maxWidth: Int): Bitmap {
    val aspectRatio: Float = bitmap.height.toFloat() / bitmap.width.toFloat()
    val height = (maxWidth * aspectRatio).toInt()
    return Bitmap.createScaledBitmap(bitmap, maxWidth, height, true)
}


