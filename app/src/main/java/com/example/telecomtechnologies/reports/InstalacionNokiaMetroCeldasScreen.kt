package com.example.telecomtechnologies.reports

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun InstalacionNokiaMetroCeldasScreen(navController: NavController, documentId: String? = null) {
    val context = LocalContext.current
    val storage = Firebase.storage
    val firestore = Firebase.firestore
    
    // Función local para redimensionar imágenes
    fun resizeBitmap(bitmap: Bitmap, maxWidth: Int): Bitmap {
        val aspectRatio: Float = bitmap.height.toFloat() / bitmap.width.toFloat()
        val height = (maxWidth * aspectRatio).toInt()
        return Bitmap.createScaledBitmap(bitmap, maxWidth, height, true)
    }

    var nombre by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var tipoSitio by remember { mutableStateOf("") }
    var tipoTorre by remember { mutableStateOf("") }
    var equipmentType by remember { mutableStateOf("") }
    var siteModel by remember { mutableStateOf("") }
    var vendor by remember { mutableStateOf("NOKIA") }
    var fecha by remember { mutableStateOf("") }
    var alturaAntena by remember { mutableStateOf("") }
    var comentarioEnergia by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    val camposTecnicos = remember {
        mutableStateMapOf(
            "Antena" to Triple("", "", ""),
            "Radio5g" to Triple("", "", ""),
            "Radio4g" to Triple("", "", ""),
            "FPFH" to Triple("", "", ""),
            "COM" to Triple("", "", ""),
            "BATERIA" to Triple("", "", "")
        )
    }

    val imageUris = remember { mutableStateMapOf<String, Uri?>() }
    val imageUrls = remember { mutableStateMapOf<String, String>() }
    val imageLaunchers = remember { mutableStateMapOf<String, ManagedActivityResultLauncher<String, Uri?>>() }

    val fotoKeys = listOf(
        "PosteCompleto", "Mapa", "GabineteAbierto", "GabineteCerrado", "SitioGeneral",
        "OrganizadoCablesInterno", "RecorridoCables", "AntenaPoste", "AntenaZoom",
        "JumpersConexion1", "JumpersConexion2", "ConexionAC", "GeneralAC", "Bateria",
        "Radio5G", "RadioLTE", "COM", "DistribuidorDC", "EtiquetaEnergia", "Braker",
        "EtiquetaBreaker", "EtiquetaFODF", "EtiquetaFO2", "TierraFisica", "SitioLimpio"
    )

    fotoKeys.forEach { key ->
        imageLaunchers[key] = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { if (it != null) imageUris[key] = it }
    }

    LaunchedEffect(documentId) {
        if (documentId != null) {
            isLoading = true
            val docRef = firestore.collection("InstalacionesNokiaMetroCeldas").document(documentId)
            docRef.get().addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    nombre = document.getString("nombre") ?: ""
                    region = document.getString("region") ?: ""
                    latitud = document.getString("latitud") ?: ""
                    longitud = document.getString("longitud") ?: ""
                    tipoSitio = document.getString("tipoSitio") ?: ""
                    tipoTorre = document.getString("tipoTorre") ?: ""
                    equipmentType = document.getString("equipmentType") ?: ""
                    siteModel = document.getString("siteModel") ?: ""
                    vendor = document.getString("vendor") ?: "NOKIA"
                    fecha = document.getString("fecha") ?: ""
                    alturaAntena = document.getString("alturaAntena") ?: ""
                    comentarioEnergia = document.getString("comentarioEnergia") ?: ""

                    camposTecnicos.forEach { (key, _) ->
                        val campoMap = document.get(key)
                        if (campoMap is Map<*, *>) {
                            camposTecnicos[key] = Triple(
                                campoMap["descripcion"] as? String ?: "",
                                campoMap["modelo"] as? String ?: "",
                                campoMap["serial"] as? String ?: ""
                            )
                        }
                    }

                    val fotosMap = document.get("fotos")
                    if (fotosMap is Map<*, *>) {
                        fotosMap.forEach { (key, value) ->
                            if (key is String && value is String) imageUrls[key] = value
                        }
                    }
                }
                isLoading = false
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        Scaffold(topBar = { TopAppBar(title = { Text("Instalación Nokia Metro Celdas") }) }) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(region, { region = it }, label = { Text("Región") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(latitud, { latitud = it }, label = { Text("Latitud") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(longitud, { longitud = it }, label = { Text("Longitud") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(tipoSitio, { tipoSitio = it }, label = { Text("Tipo de Sitio") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(tipoTorre, { tipoTorre = it }, label = { Text("Tipo de Torre") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(equipmentType, { equipmentType = it }, label = { Text("Tipo de Equipo") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(siteModel, { siteModel = it }, label = { Text("Modelo Sitio") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = vendor, 
                        onValueChange = { vendor = "NOKIA" }, 
                        label = { Text("Vendor") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(fecha, { fecha = it }, label = { Text("Fecha") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(alturaAntena, { alturaAntena = it }, label = { Text("Altura Antena") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(comentarioEnergia, { comentarioEnergia = it }, label = { Text("Comentario Energía") }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Equipos Técnicos", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                    camposTecnicos.forEach { (key, value) ->
                        Text(key.replaceFirstChar { it.uppercaseChar() }, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
                        OutlinedTextField(
                            value.first, 
                            { camposTecnicos[key] = Triple(it, value.second, value.third) }, 
                            label = { Text("Descripción") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value.second, 
                            { camposTecnicos[key] = Triple(value.first, it, value.third) }, 
                            label = { Text("Modelo") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value.third, 
                            { camposTecnicos[key] = Triple(value.first, value.second, it) }, 
                            label = { Text("Serial") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Fotos", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    fotoKeys.forEach { key ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(key.replaceFirstChar { it.uppercaseChar() }, fontWeight = FontWeight.Medium)
                        Button(onClick = { imageLaunchers[key]?.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { 
                            Text("Seleccionar Foto: $key") 
                        }
                        imageUris[key]?.let { 
                            Image(
                                painter = rememberAsyncImagePainter(it), 
                                contentDescription = key, 
                                modifier = Modifier.size(100.dp)
                            ) 
                        } ?: imageUrls[key]?.let { url -> 
                            Image(
                                painter = rememberAsyncImagePainter(url), 
                                contentDescription = key, 
                                modifier = Modifier.size(100.dp)
                            ) 
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            isLoading = true
                            val ref = if (documentId != null) 
                                firestore.collection("InstalacionesNokiaMetroCeldas").document(documentId) 
                            else 
                                firestore.collection("InstalacionesNokiaMetroCeldas").document()
                            val storageRef = storage.reference

                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val uploadedUrls = mutableMapOf<String, String>()
                                    
                                    // Subir imágenes nuevas con compresión
                                    imageUris.forEach { (key, uri) ->
                                        if (uri != null) {
                                            try {
                                                val inputStream = context.contentResolver.openInputStream(uri)
                                                val originalBitmap = BitmapFactory.decodeStream(inputStream)
                                                
                                                // Redimensionar a máximo 1024px de ancho (menor que antes)
                                                val resizedBitmap = resizeBitmap(originalBitmap, 1024)
                                                
                                                // Comprimir a calidad 50% (menor que antes)
                                                val byteArrayOutputStream = ByteArrayOutputStream()
                                                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream)
                                                val compressedBytes = byteArrayOutputStream.toByteArray()
                                                
                                                // Subir a Storage
                                                val path = "instalacionesMetroCeldas/${UUID.randomUUID()}_$key.jpg"
                                                val imgRef = storageRef.child(path)
                                                imgRef.putBytes(compressedBytes).await()
                                                val url = imgRef.downloadUrl.await().toString()
                                                uploadedUrls[key] = url
                                                
                                                Log.d("Firebase", "Imagen $key subida: ${compressedBytes.size / 1024} KB")
                                            } catch (e: Exception) {
                                                Log.e("Firebase", "Error al subir imagen $key: ${e.message}")
                                            }
                                        }
                                    }
                                    
                                    // Mantener URLs existentes
                                    imageUrls.forEach { (key, url) ->
                                        if (!uploadedUrls.containsKey(key) && url.isNotEmpty()) {
                                            uploadedUrls[key] = url
                                        }
                                    }
                                    
                                    withContext(Dispatchers.Main) {
                                        val fotosCompletas = uploadedUrls
                                        val data = hashMapOf(
                                            "nombre" to nombre,
                                            "region" to region,
                                            "latitud" to latitud,
                                            "longitud" to longitud,
                                            "tipoSitio" to tipoSitio,
                                            "tipoTorre" to tipoTorre,
                                            "equipmentType" to equipmentType,
                                            "siteModel" to siteModel,
                                            "vendor" to vendor,
                                            "fecha" to fecha,
                                            "alturaAntena" to alturaAntena,
                                            "comentarioEnergia" to comentarioEnergia,
                                            "fotos" to fotosCompletas,
                                        )
                                        camposTecnicos.forEach { (k, v) -> data[k] = v.toMap() }
                                        
                                        ref.set(data)
                                            .addOnSuccessListener { 
                                                isLoading = false
                                                navController.popBackStack() 
                                            }
                                            .addOnFailureListener { 
                                                isLoading = false
                                                Log.e("Firestore", "Error al guardar: ${it.message}") 
                                            }
                                    }
                                } catch (e: Exception) {
                                    Log.e("Firebase", "Error al procesar imágenes: ${e.message}")
                                    withContext(Dispatchers.Main) {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

private fun Triple<String, String, String>.toMap(): Map<String, String> = mapOf("descripcion" to first, "modelo" to second, "serial" to third)

