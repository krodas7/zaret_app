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
    
    // Cantidad de antenas y ODUs (compartida para ambos sitios)
    var cantidadAntenas by remember { mutableStateOf(1) }
    var cantidadOdus by remember { mutableStateOf(1) }
    
    // Estados para los desplegables
    var expandedAntenas by remember { mutableStateOf(false) }
    var expandedOdus by remember { mutableStateOf(false) }
    
    // Opciones para los desplegables
    val opcionesAntenas = listOf(1, 2, 3, 4)  // Máximo 4 antenas
    val opcionesOdus = listOf(1, 2, 3, 4, 5, 6, 7, 8)  // Máximo 8 ODUs

    // Generar campos dinámicos para SiteATorre
    fun generarCamposSiteATorre(): List<String> {
        val campos = mutableListOf("lineaVista", "etiquetadoAntena")
        
        // Usar la cantidad seleccionada (compartida para ambos sitios)
        val antenasAUsar = if (cantidadAntenas == 0 && documentId != null) 1 else cantidadAntenas
        val odusAUsar = if (cantidadOdus == 0 && documentId != null) 1 else cantidadOdus
        
        // Agregar campos de antenas (máximo 4)
        for (i in 1..antenasAUsar) {
            campos.add("fijacionAntena$i")
            campos.add("SerieAntena$i")
        }
        
        // Agregar campos de ODUs (máximo 8)
        for (i in 1..odusAUsar) {
            campos.add("ConexionOdu$i")
            campos.add("etiquetaRadio$i")
            campos.add("serieOdu$i")
            campos.add("aterrizajeOdu$i")
        }
        
        // Campos comunes restantes
        campos.addAll(listOf("etiquetaCableCoax", "groundingKit", "barraTierraGroundingKit", "verticeAntenaTorre", "sitioGeneral"))
        
        return campos
    }

    // Generar campos dinámicos para SiteBTorre
    fun generarCamposSiteBTorre(): List<String> {
        val campos = mutableListOf("lineaVista", "etiquetadoAntena")
        
        // Usar la cantidad seleccionada (compartida para ambos sitios)
        val antenasBUsar = if (cantidadAntenas == 0 && documentId != null) 1 else cantidadAntenas
        val odusBUsar = if (cantidadOdus == 0 && documentId != null) 1 else cantidadOdus
        
        // Agregar campos de antenas (máximo 4)
        for (i in 1..antenasBUsar) {
            campos.add("fijacionAntena$i")
            campos.add("SerieAntena$i")
        }
        
        // Agregar campos de ODUs (máximo 8)
        for (i in 1..odusBUsar) {
            campos.add("ConexionOdu$i")
            campos.add("etiquetaRadio$i")
            campos.add("serieOdu$i")
            campos.add("aterrizajeOdu$i")
        }
        
        // Campos comunes restantes
        campos.addAll(listOf("etiquetaCableCoax", "groundingKit", "barraTierraGroundingKit", "verticeAntenaTorre", "sitioGeneral"))
        
        return campos
    }

    // Generar secciones dinámicamente
    val secciones = remember(cantidadAntenas, cantidadOdus) {
        mapOf(
            "Generales" to listOf("Caratula", "PathCalculator", "Profile"),
            "SiteACapturas" to listOf("configFrec1", "configFrec2", "configFrec3", "configFrec4", "mediciones", "discriminacion1", "discriminacion2", "inventario", "performance", "licencia"),
            "SiteBCapturas" to listOf("configFrec1", "configFrec2", "configFrec3", "configFrec4", "mediciones", "discriminacion1", "discriminacion2", "inventario", "performance", "licencia", "berTest", "pruebaRFC"),
            "SiteATorre" to generarCamposSiteATorre(),
            "SiteBTorre" to generarCamposSiteBTorre(),
            "SiteAPiso" to listOf("pasamuros", "idu", "etiquetaIdu", "serieMagazine", "etiquetaCableAlimentacion", "panelBreakers", "fibra1", "fibra2", "aterrizajeIdu", "arrestores", "gabineteAbierto", "shelter"),
            "SiteBPiso" to listOf("pasamuros", "idu", "etiquetaIdu", "serieMagazine", "etiquetaCableAlimentacion", "panelBreakers", "fibra1", "fibra2", "aterrizajeIdu", "arrestores", "gabineteAbierto", "shelter")
        )
    }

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
                    
                    // Intentar obtener cantidades guardadas del reporte
                    doc.get("cantidadAntenas")?.let {
                        cantidadAntenas = (it as? Number)?.toInt() ?: 1
                    }
                    doc.get("cantidadOdus")?.let {
                        cantidadOdus = (it as? Number)?.toInt() ?: 1
                    }
                    
                    // Cargar imágenes existentes (manejar tanto campos antiguos como nuevos)
                    secciones.forEach { (seccion, _) ->
                        val seccionMap = doc.get(seccion) as? Map<*, *>
                        seccionMap?.forEach { (campo, url) ->
                            val key = "${seccion}_$campo"
                            if (url is String && url.isNotEmpty()) imageUrls[key] = url
                        }
                    }
                    
                    // Manejar campos antiguos para compatibilidad
                    val siteATorreMap = doc.get("SiteATorre") as? Map<*, *>
                    siteATorreMap?.let {
                        // Mapear campos antiguos a nuevos si existen
                        it["fijacionAntena"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_fijacionAntena1"] = url
                        }
                        it["SerieAntena"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_SerieAntena1"] = url
                        }
                        it["conexionOdu"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_ConexionOdu1"] = url
                        }
                        it["etiquetaRadio"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_etiquetaRadio1"] = url
                        }
                        it["serieOdu1"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_serieOdu1"] = url
                        }
                        it["aterrizajeOdu"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteATorre_aterrizajeOdu1"] = url
                        }
                    }
                    
                    val siteBTorreMap = doc.get("SiteBTorre") as? Map<*, *>
                    siteBTorreMap?.let {
                        it["fijacionAntena"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_fijacionAntena1"] = url
                        }
                        it["SerieAntena"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_SerieAntena1"] = url
                        }
                        it["conexionOdu"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_ConexionOdu1"] = url
                        }
                        it["etiquetaRadio"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_etiquetaRadio1"] = url
                        }
                        it["serieOdu1"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_serieOdu1"] = url
                        }
                        it["aterrizajeOdu"]?.let { url -> 
                            if (url is String && url.isNotEmpty()) imageUrls["SiteBTorre_aterrizajeOdu1"] = url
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
            OutlinedTextField(
                value = sitioA, 
                onValueChange = { sitioA = it }, 
                label = { Text("Sitio A") }, 
                modifier = Modifier.fillMaxWidth(),
                enabled = documentId == null // Solo editable en nuevos reportes
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = sitioB, 
                onValueChange = { sitioB = it }, 
                label = { Text("Sitio B") }, 
                modifier = Modifier.fillMaxWidth(),
                enabled = documentId == null // Solo editable en nuevos reportes
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            // Desplegable para seleccionar cantidad de antenas
            Text("Cantidad de Antenas (aplica para ambos sitios)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = expandedAntenas,
                onExpandedChange = { expandedAntenas = !expandedAntenas }
            ) {
                OutlinedTextField(
                    value = cantidadAntenas.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Antenas") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAntenas) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedAntenas,
                    onDismissRequest = { expandedAntenas = false }
                ) {
                    opcionesAntenas.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text("$opcion") },
                            onClick = {
                                cantidadAntenas = opcion
                                expandedAntenas = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Desplegable para seleccionar cantidad de ODUs
            Text("Cantidad de ODUs (aplica para ambos sitios)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = expandedOdus,
                onExpandedChange = { expandedOdus = !expandedOdus }
            ) {
                OutlinedTextField(
                    value = cantidadOdus.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("ODUs") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOdus) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedOdus,
                    onDismissRequest = { expandedOdus = false }
                ) {
                    opcionesOdus.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text("$opcion") },
                            onClick = {
                                cantidadOdus = opcion
                                expandedOdus = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            secciones.forEach { (seccion, campos) ->
                Text(seccion, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                // Agrupar campos por tipo para mostrar en segmentos
                when (seccion) {
                    "SiteATorre", "SiteBTorre" -> {
                        // Mostrar campos comunes primero
                        campos.filter { it !in listOf("fijacionAntena", "SerieAntena", "ConexionOdu", "etiquetaRadio", "serieOdu", "aterrizajeOdu") && 
                                       !it.startsWith("fijacionAntena") && !it.startsWith("SerieAntena") && 
                                       !it.startsWith("ConexionOdu") && !it.startsWith("etiquetaRadio") && 
                                       !it.startsWith("serieOdu") && !it.startsWith("aterrizajeOdu") }
                            .forEach { campo ->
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
                        
                        // Mostrar antenas en segmentos separados
                        val cantidadAntenasMostrar = if (cantidadAntenas == 0 && documentId != null) 1 else cantidadAntenas
                        for (i in 1..cantidadAntenasMostrar) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Antena $i", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keyFijacion = "${seccion}_fijacionAntena$i"
                                    Text("Fijación Antena $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keyFijacion]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keyFijacion]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyFijacion, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keyFijacion]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyFijacion, modifier = Modifier.size(80.dp)) }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keySerie = "${seccion}_SerieAntena$i"
                                    Text("Serie Antena $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keySerie]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keySerie]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keySerie, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keySerie]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keySerie, modifier = Modifier.size(80.dp)) }
                                    }
                                }
                            }
                        }
                        
                        // Mostrar ODUs en segmentos separados
                        val cantidadOdusMostrar = if (cantidadOdus == 0 && documentId != null) 1 else cantidadOdus
                        for (i in 1..cantidadOdusMostrar) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("ODU $i", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keyConexion = "${seccion}_ConexionOdu$i"
                                    Text("Conexión ODU $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keyConexion]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keyConexion]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyConexion, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keyConexion]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyConexion, modifier = Modifier.size(80.dp)) }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keyEtiqueta = "${seccion}_etiquetaRadio$i"
                                    Text("Etiqueta Radio $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keyEtiqueta]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keyEtiqueta]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyEtiqueta, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keyEtiqueta]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyEtiqueta, modifier = Modifier.size(80.dp)) }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keySerieOdu = "${seccion}_serieOdu$i"
                                    Text("Serie ODU $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keySerieOdu]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keySerieOdu]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keySerieOdu, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keySerieOdu]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keySerieOdu, modifier = Modifier.size(80.dp)) }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val keyAterrizaje = "${seccion}_aterrizajeOdu$i"
                                    Text("Aterrizaje ODU $i")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Button(onClick = { imageLaunchers[keyAterrizaje]?.launch("image/*") }) { Text("Seleccionar imagen") }
                                        Spacer(Modifier.width(8.dp))
                                        imageUris[keyAterrizaje]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyAterrizaje, modifier = Modifier.size(80.dp)) }
                                            ?: imageUrls[keyAterrizaje]?.let { Image(painter = rememberAsyncImagePainter(it), contentDescription = keyAterrizaje, modifier = Modifier.size(80.dp)) }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Para otras secciones, mostrar campos normalmente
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
                                // Manejar claves con múltiples guiones bajos (ej: "SiteATorre_fijacionAntena1")
                                val parts = key.split("_", limit = 2)
                                if (parts.size == 2) {
                                    val seccion = parts[0]
                                    val campo = parts[1]
                                    val subMap = mapaFinal.getOrPut(seccion) { mutableMapOf() }
                                    if (url.isNotEmpty()) {
                                        subMap[campo] = url
                                        // Log para validar que los campos dinámicos se están guardando
                                        Log.d("Firebase", "Guardando campo: $seccion -> $campo")
                                    }
                                }
                            }
                            
                            // Validar que los campos de antenas y ODUs se están guardando
                            val camposAntenas = mapaFinal.values.flatMap { it.keys }.filter { 
                                it.startsWith("fijacionAntena") || it.startsWith("SerieAntena") 
                            }
                            val camposOdus = mapaFinal.values.flatMap { it.keys }.filter { 
                                it.startsWith("ConexionOdu") || it.startsWith("etiquetaRadio") || 
                                it.startsWith("serieOdu") || it.startsWith("aterrizajeOdu") 
                            }
                            
                            Log.d("Firebase", "Cantidad de antenas seleccionada: $cantidadAntenas")
                            Log.d("Firebase", "Cantidad de ODUs seleccionada: $cantidadOdus")
                            Log.d("Firebase", "Campos de antenas encontrados: ${camposAntenas.size} - $camposAntenas")
                            Log.d("Firebase", "Campos de ODUs encontrados: ${camposOdus.size} - $camposOdus")
                            
                            val dataFinal = hashMapOf(
                                "DatosGenerales" to mapOf("SitioA" to sitioA, "SitioB" to sitioB),
                                "cantidadAntenas" to cantidadAntenas,
                                "cantidadOdus" to cantidadOdus
                            )
                            dataFinal.putAll(mapaFinal)
                            
                            // Log final de la estructura que se va a guardar
                            Log.d("Firebase", "Estructura completa a guardar:")
                            dataFinal.forEach { (seccion, datos) ->
                                if (datos is Map<*, *>) {
                                    Log.d("Firebase", "  $seccion: ${datos.keys}")
                                } else {
                                    Log.d("Firebase", "  $seccion: $datos")
                                }
                            }
                            
                            ref.set(dataFinal).await()
                            Log.d("Firebase", "✅ Reporte guardado exitosamente en Firestore")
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



