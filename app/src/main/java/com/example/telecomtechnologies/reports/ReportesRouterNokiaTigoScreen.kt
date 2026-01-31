package com.example.telecomtechnologies.reports

// NOTE: This file is migrated from telecomtp-interno with package adjustments

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesRouterNokiaTigoScreen(
    navController: NavController,
    documentId: String?
) {
    val context = LocalContext.current
    val firestore = Firebase.firestore
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var showExitDialog by remember { mutableStateOf(false) }

    val PrimaryBlue = Color(0xFF1976D2)
    val DarkBlue = Color(0xFF0D47A1)
    val LightBlue = Color(0xFF42A5F5)
    val AccentBlue = Color(0xFF2196F3)
    val BackgroundGray = Color(0xFFF5F7FA)
    val CardWhite = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF000000)
    val TextSecondary = Color(0xFF000000)
    val SuccessGreen = Color(0xFF4CAF50)
    val DividerColor = Color(0xFFE0E0E0)

    val fechaActual = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    var autor by remember { mutableStateOf("Juan Carlos Figueroa") }
    var contratista by remember { mutableStateOf("OFG") }
    var nombreSitio by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var ubicacionEquipo by remember { mutableStateOf("Gabinete") }
    var ubicacionEquipoExpanded by remember { mutableStateOf(false) }
    var tipoEquipo by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaActual) }
    var reporte by remember { mutableStateOf("Final") }
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var mdiUtilizado by remember { mutableStateOf("MDI APROBADO POR EL CLIENTE PN-QMS-L3-08-ED") }
    var protocolo by remember { mutableStateOf("MDI") }
    var coordinador by remember { mutableStateOf("Jessica Bonilla") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    // Condiciones eléctricas
    var fuenteACapacidadBreaker by remember { mutableStateOf("") }
    var fuenteAIdentificacionEquipo by remember { mutableStateOf("") }
    var fuenteAIdentificacionRectificador by remember { mutableStateOf("") }
    var fuenteACalibreCable by remember { mutableStateOf("") }
    var fuenteBCapacidadBreaker by remember { mutableStateOf("") }
    var fuenteBIdentificacionEquipo by remember { mutableStateOf("") }
    var fuenteBIdentificacionRectificador by remember { mutableStateOf("") }
    var fuenteBCalibreCable by remember { mutableStateOf("") }

    // ID del borrador (para guardado automático)
    var draftId by remember { mutableStateOf<String?>(null) }

    val ubicacionOptions = listOf("Gabinete", "Rack", "Repisa", "Mesa")

    // Runtime permission for location
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    // Función para obtener ubicación automáticamente
    fun obtenerUbicacion() {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        location?.let {
                            latitud = it.latitude.toString()
                            longitud = it.longitude.toString()
                            Toast.makeText(context, "Ubicación actualizada", Toast.LENGTH_SHORT).show()
                        } ?: run {
                            Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Error al obtener ubicación: ${it.message}", Toast.LENGTH_SHORT).show()
                        Log.e("Location", "Error obteniendo ubicación", it)
                    }
            } else {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        } catch (e: Exception) {
            Log.e("Location", "Error obteniendo ubicación", e)
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Obtener ubicación automáticamente cuando los campos están vacíos (solo una vez al cargar)
    var ubicacionObtenida by remember { mutableStateOf(false) }
    LaunchedEffect(documentId) {
        if (!ubicacionObtenida && latitud.isEmpty() && longitud.isEmpty()) {
            kotlinx.coroutines.delay(500) // Pequeño delay para que la UI se cargue
            obtenerUbicacion()
            ubicacionObtenida = true
        }
    }

    val imageUris = remember { mutableStateMapOf<String, Uri?>() }
    val imageUrls = remember { mutableStateMapOf<String, String>() }
    val imageLaunchers = remember { mutableStateMapOf<String, ManagedActivityResultLauncher<String, Uri?>>() }

    val fotografiasCampos = listOf(
        "gabineteGeneral", "ubicacion", "serie", "etiquetaRouterNuevo",
        "etiquetaFibra1", "etiquetaFibra2", "etiquetaEnergia", "breaker",
        "etiquetaDCDU", "conexionTierraSwitch", "etiquetaTierra",
        "conexionTierraPlatina", "etiquetaODFSitioConectante", "etiquetaSwitchSitioConectante"
    )

    var inventarioItems by remember { mutableStateOf(mutableListOf<Map<String, String>>()) }
    var posicionFOItems by remember { mutableStateOf(mutableListOf<Map<String, String>>()) }

    fotografiasCampos.forEach { campo ->
        imageLaunchers[campo] = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imageUris[campo] = uri
                Toast.makeText(context, "Imagen seleccionada para $campo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    BackHandler { showExitDialog = true }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Salir del formulario", fontWeight = FontWeight.Bold, color = DarkBlue, fontSize = 20.sp) },
            text = { Text("¿Estás seguro de que deseas salir? Los cambios no guardados se perderán.", color = TextPrimary, fontSize = 16.sp) },
            confirmButton = { TextButton(onClick = { showExitDialog = false; navController.popBackStack() }) { Text("Sí, salir", fontWeight = FontWeight.Bold, color = Color.Red) } },
            dismissButton = { TextButton(onClick = { showExitDialog = false }) { Text("Cancelar", fontWeight = FontWeight.Medium, color = PrimaryBlue) } },
            containerColor = CardWhite,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Función para guardar borrador automáticamente
    fun guardarBorrador() {
        if (documentId != null) return // No guardar borrador si ya es un documento guardado
        
        val currentDraftId = draftId ?: "draft_${UUID.randomUUID()}"
        if (draftId == null) {
            draftId = currentDraftId
        }
        
        scope.launch(Dispatchers.IO) {
            try {
                val condicionesElectricas = hashMapOf<String, Any>(
                    "fuenteA" to hashMapOf(
                        "capacidadBreaker" to fuenteACapacidadBreaker,
                        "identificacionEquipo" to fuenteAIdentificacionEquipo,
                        "identificacionRectificador" to fuenteAIdentificacionRectificador,
                        "calibreCable" to (fuenteACalibreCable.toIntOrNull() ?: 0)
                    ),
                    "fuenteB" to hashMapOf(
                        "capacidadBreaker" to fuenteBCapacidadBreaker,
                        "identificacionEquipo" to fuenteBIdentificacionEquipo,
                        "identificacionRectificador" to fuenteBIdentificacionRectificador,
                        "calibreCable" to (fuenteBCalibreCable.toIntOrNull() ?: 0)
                    )
                )

                // Preparar posiciones FO: si "desde" está vacío, usar tipoEquipo
                val posicionFOData = posicionFOItems.map { item ->
                    item.toMutableMap().apply {
                        if ((get("desde") ?: "").isEmpty()) {
                            put("desde", tipoEquipo)
                        }
                    }
                }

                val draftData = hashMapOf<String, Any>(
                    "autor" to autor,
                    "contratista" to contratista,
                    "nombreSitio" to nombreSitio,
                    "ID" to id,
                    "ubicacionEquipo" to ubicacionEquipo,
                    "tipoEquipo" to tipoEquipo,
                    "fecha" to fecha,
                    "reporte" to reporte,
                    "latitud" to latitud,
                    "longitud" to longitud,
                    "MDIUtilizado" to mdiUtilizado,
                    "protocolo" to protocolo,
                    "Coordinador" to coordinador,
                    "inventario" to inventarioItems,
                    "posicionFO" to posicionFOData, // Usar la versión procesada
                    "fotografias" to imageUrls,
                    "condicionesElectricas" to condicionesElectricas,
                    "isDraft" to true,
                    "lastSaved" to System.currentTimeMillis()
                )

                firestore.collection("instalacionesRoutersTigo")
                    .document(currentDraftId)
                    .set(draftData, SetOptions.merge())
                    .await()
                
                Log.d("Draft", "Borrador guardado automáticamente: $currentDraftId")
            } catch (e: Exception) {
                Log.e("Draft", "Error al guardar borrador: ${e.message}")
            }
        }
    }

    // Guardar borrador con debounce cuando cambian los datos
    LaunchedEffect(
        autor, contratista, nombreSitio, id, ubicacionEquipo, tipoEquipo, fecha, reporte,
        latitud, longitud, mdiUtilizado, protocolo, coordinador,
        fuenteACapacidadBreaker, fuenteAIdentificacionEquipo, fuenteAIdentificacionRectificador, fuenteACalibreCable,
        fuenteBCapacidadBreaker, fuenteBIdentificacionEquipo, fuenteBIdentificacionRectificador, fuenteBCalibreCable,
        inventarioItems, posicionFOItems
    ) {
        if (!isLoading && documentId == null) {
            kotlinx.coroutines.delay(2000) // Esperar 2 segundos después del último cambio
            guardarBorrador()
        }
    }

    if (isLoading) {
        LaunchedEffect(documentId) {
            if (documentId != null) {
                // Cargar documento existente
                firestore.collection("instalacionesRoutersTigo").document(documentId).get()
                    .addOnSuccessListener { doc ->
                        autor = doc.getString("autor") ?: ""
                        contratista = doc.getString("contratista") ?: ""
                        nombreSitio = doc.getString("nombreSitio") ?: ""
                        id = doc.getString("ID") ?: ""
                        ubicacionEquipo = doc.getString("ubicacionEquipo") ?: ""
                        tipoEquipo = doc.getString("tipoEquipo") ?: ""
                        fecha = doc.getString("fecha") ?: ""
                        reporte = doc.getString("reporte") ?: ""
                        latitud = doc.getString("latitud") ?: ""
                        longitud = doc.getString("longitud") ?: ""
                        mdiUtilizado = doc.getString("MDIUtilizado") ?: ""
                        protocolo = doc.getString("protocolo") ?: ""
                        coordinador = doc.getString("Coordinador") ?: ""

                        val fotos = doc.get("fotografias") as? Map<*, *>
                        fotos?.forEach { (campo, url) -> if (campo is String && url is String) imageUrls[campo] = url }

                        val inventarioList = doc.get("inventario") as? List<Map<String, String>>
                        inventarioList?.let { inventarioItems = it.toMutableList() }

                        val posFOList = doc.get("posicionFO") as? List<Map<String, String>>
                        posFOList?.let { posicionFOItems = it.toMutableList() }

                        // Cargar condiciones eléctricas
                        val condiciones = doc.get("condicionesElectricas") as? Map<*, *>
                        condiciones?.let {
                            val fuenteA = it["fuenteA"] as? Map<*, *>
                            fuenteA?.let {
                                fuenteACapacidadBreaker = it["capacidadBreaker"]?.toString() ?: ""
                                fuenteAIdentificacionEquipo = it["identificacionEquipo"]?.toString() ?: ""
                                fuenteAIdentificacionRectificador = it["identificacionRectificador"]?.toString() ?: ""
                                fuenteACalibreCable = it["calibreCable"]?.toString() ?: ""
                            }
                            val fuenteB = it["fuenteB"] as? Map<*, *>
                            fuenteB?.let {
                                fuenteBCapacidadBreaker = it["capacidadBreaker"]?.toString() ?: ""
                                fuenteBIdentificacionEquipo = it["identificacionEquipo"]?.toString() ?: ""
                                fuenteBIdentificacionRectificador = it["identificacionRectificador"]?.toString() ?: ""
                                fuenteBCalibreCable = it["calibreCable"]?.toString() ?: ""
                            }
                        }

                        isLoading = false
                    }.addOnFailureListener { isLoading = false }
            } else {
                // Buscar el último borrador pendiente
                scope.launch(Dispatchers.IO) {
                    try {
                        // Buscar el último borrador ordenado por lastSaved
                        val draftQuery = firestore.collection("instalacionesRoutersTigo")
                            .whereEqualTo("isDraft", true)
                            .orderBy("lastSaved", com.google.firebase.firestore.Query.Direction.DESCENDING)
                            .limit(1)
                            .get()
                            .await()
                        
                        if (!draftQuery.isEmpty) {
                            val draftDoc = draftQuery.documents[0]
                            draftId = draftDoc.id
                            
                            withContext(Dispatchers.Main) {
                                autor = draftDoc.getString("autor") ?: autor
                                contratista = draftDoc.getString("contratista") ?: contratista
                                nombreSitio = draftDoc.getString("nombreSitio") ?: ""
                                id = draftDoc.getString("ID") ?: ""
                                ubicacionEquipo = draftDoc.getString("ubicacionEquipo") ?: ubicacionEquipo
                                tipoEquipo = draftDoc.getString("tipoEquipo") ?: ""
                                fecha = draftDoc.getString("fecha") ?: fecha
                                reporte = draftDoc.getString("reporte") ?: reporte
                                latitud = draftDoc.getString("latitud") ?: ""
                                longitud = draftDoc.getString("longitud") ?: ""
                                mdiUtilizado = draftDoc.getString("MDIUtilizado") ?: mdiUtilizado
                                protocolo = draftDoc.getString("protocolo") ?: protocolo
                                coordinador = draftDoc.getString("Coordinador") ?: coordinador

                                val fotos = draftDoc.get("fotografias") as? Map<*, *>
                                fotos?.forEach { (campo, url) -> 
                                    if (campo is String && url is String) imageUrls[campo] = url 
                                }

                                val inventarioList = draftDoc.get("inventario") as? List<Map<String, String>>
                                inventarioList?.let { inventarioItems = it.toMutableList() }

                                val posFOList = draftDoc.get("posicionFO") as? List<Map<String, String>>
                                posFOList?.let { posicionFOItems = it.toMutableList() }

                                val condiciones = draftDoc.get("condicionesElectricas") as? Map<*, *>
                                condiciones?.let {
                                    val fuenteA = it["fuenteA"] as? Map<*, *>
                                    fuenteA?.let {
                                        fuenteACapacidadBreaker = it["capacidadBreaker"]?.toString() ?: ""
                                        fuenteAIdentificacionEquipo = it["identificacionEquipo"]?.toString() ?: ""
                                        fuenteAIdentificacionRectificador = it["identificacionRectificador"]?.toString() ?: ""
                                        fuenteACalibreCable = it["calibreCable"]?.toString() ?: ""
                                    }
                                    val fuenteB = it["fuenteB"] as? Map<*, *>
                                    fuenteB?.let {
                                        fuenteBCapacidadBreaker = it["capacidadBreaker"]?.toString() ?: ""
                                        fuenteBIdentificacionEquipo = it["identificacionEquipo"]?.toString() ?: ""
                                        fuenteBIdentificacionRectificador = it["identificacionRectificador"]?.toString() ?: ""
                                        fuenteBCalibreCable = it["calibreCable"]?.toString() ?: ""
                                    }
                                }

                                Toast.makeText(context, "Borrador restaurado", Toast.LENGTH_SHORT).show()
                                isLoading = false
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                isLoading = false
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("Draft", "Error al cargar borrador: ${e.message}")
                        withContext(Dispatchers.Main) {
                            isLoading = false
                        }
                    }
                }
            }
        }

        Scaffold(topBar = { TopAppBar(title = { Text("Reporte Router Nokia", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = CardWhite) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue, titleContentColor = CardWhite)) }, containerColor = BackgroundGray) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp), color = PrimaryBlue, strokeWidth = 4.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Cargando datos...", fontSize = 16.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                }
            }
        }
        return
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Reporte Router Nokia", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = CardWhite) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue, titleContentColor = CardWhite)) }, containerColor = BackgroundGray) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding()
                .windowInsetsPadding(WindowInsets.ime)
        ) {
            // Información General
            Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(12.dp)), colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Información General", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = DividerColor, thickness = 1.dp)

                    OutlinedTextField(value = autor, onValueChange = { autor = it }, label = { Text("Autor", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = contratista, onValueChange = { contratista = it }, label = { Text("Contratista", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = nombreSitio, onValueChange = { nombreSitio = it }, label = { Text("Nombre Sitio", color = TextSecondary) }, placeholder = { Text("Gatuncillo") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("ID", color = TextSecondary) }, placeholder = { Text("403004") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    ExposedDropdownMenuBox(expanded = ubicacionEquipoExpanded, onExpandedChange = { ubicacionEquipoExpanded = !ubicacionEquipoExpanded }) {
                        OutlinedTextField(value = ubicacionEquipo, onValueChange = {}, readOnly = true, label = { Text("Ubicación Equipo", color = TextSecondary) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ubicacionEquipoExpanded) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().menuAnchor())
                        ExposedDropdownMenu(expanded = ubicacionEquipoExpanded, onDismissRequest = { ubicacionEquipoExpanded = false }) {
                            ubicacionOptions.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { ubicacionEquipo = option; ubicacionEquipoExpanded = false }) }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = tipoEquipo, onValueChange = { tipoEquipo = it }, label = { Text("Tipo Equipo", color = TextSecondary) }, placeholder = { Text("7250 IXR-R6") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = fecha, onValueChange = { fecha = it }, label = { Text("Fecha", color = TextSecondary) }, placeholder = { Text("YYYY-MM-DD") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = reporte, onValueChange = { reporte = it }, label = { Text("Reporte", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    // Ubicación GPS
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = latitud, 
                            onValueChange = { latitud = it }, 
                            label = { Text("Latitud", color = TextSecondary) }, 
                            placeholder = { Text("Obteniendo ubicación...") }, 
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), 
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), 
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), 
                            shape = RoundedCornerShape(8.dp), 
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { obtenerUbicacion() },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = CardWhite),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text("📍", fontSize = 18.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = longitud, 
                            onValueChange = { longitud = it }, 
                            label = { Text("Longitud", color = TextSecondary) }, 
                            placeholder = { Text("Obteniendo ubicación...") }, 
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), 
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), 
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), 
                            shape = RoundedCornerShape(8.dp), 
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { obtenerUbicacion() },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = CardWhite),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text("📍", fontSize = 18.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = mdiUtilizado, onValueChange = { mdiUtilizado = it }, label = { Text("MDI Utilizado", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = protocolo, onValueChange = { protocolo = it }, label = { Text("Protocolo", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(value = coordinador, onValueChange = { coordinador = it }, label = { Text("Coordinador", color = TextSecondary) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = PrimaryBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = PrimaryBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Fotografías
            Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(12.dp)), colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Fotografías", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = DividerColor, thickness = 1.dp)
                    fotografiasCampos.forEach { campo ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = BackgroundGray), shape = RoundedCornerShape(8.dp)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(campo, fontWeight = FontWeight.Medium, color = TextPrimary, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(onClick = { imageLaunchers[campo]?.launch("image/*") }, colors = ButtonDefaults.buttonColors(containerColor = LightBlue, contentColor = CardWhite), shape = RoundedCornerShape(8.dp)) { Text("Seleccionar", fontSize = 13.sp) }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val imageToShow = imageUris[campo] ?: imageUrls[campo]?.let { Uri.parse(it) }
                                    if (imageToShow != null) {
                                        Image(painter = rememberAsyncImagePainter(imageToShow), contentDescription = campo, modifier = Modifier.size(80.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Condiciones Eléctricas
            Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(12.dp)), colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Condiciones Eléctricas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = DividerColor, thickness = 1.dp)

                    Text("Fuente A", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = AccentBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteACapacidadBreaker, onValueChange = { fuenteACapacidadBreaker = it }, label = { Text("Capacidad Breaker", color = TextSecondary) }, placeholder = { Text("40A") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteAIdentificacionEquipo, onValueChange = { fuenteAIdentificacionEquipo = it }, label = { Text("Identificación Equipo", color = TextSecondary) }, placeholder = { Text("7250 IXR-R6 PWR PS1") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteAIdentificacionRectificador, onValueChange = { fuenteAIdentificacionRectificador = it }, label = { Text("Identificación Rectificador", color = TextSecondary) }, placeholder = { Text("DCDU E BRK-8") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteACalibreCable, onValueChange = { fuenteACalibreCable = it }, label = { Text("Calibre Cable", color = TextSecondary) }, placeholder = { Text("12") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Fuente B", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = AccentBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteBCapacidadBreaker, onValueChange = { fuenteBCapacidadBreaker = it }, label = { Text("Capacidad Breaker", color = TextSecondary) }, placeholder = { Text("40A") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteBIdentificacionEquipo, onValueChange = { fuenteBIdentificacionEquipo = it }, label = { Text("Identificación Equipo", color = TextSecondary) }, placeholder = { Text("7250 IXR-R6 PWR PS2") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteBIdentificacionRectificador, onValueChange = { fuenteBIdentificacionRectificador = it }, label = { Text("Identificación Rectificador", color = TextSecondary) }, placeholder = { Text("DCDU E BRK-13") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = fuenteBCalibreCable, onValueChange = { fuenteBCalibreCable = it }, label = { Text("Calibre Cable", color = TextSecondary) }, placeholder = { Text("12") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AccentBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = AccentBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = AccentBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Inventario
            Button(onClick = { inventarioItems = inventarioItems.toMutableList().apply { add(mutableMapOf("descripcion" to "", "noParte" to "", "noSerie" to "", "posicion" to "")) } }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = CardWhite), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) { Text("+ Agregar Inventario", fontWeight = FontWeight.Bold, fontSize = 15.sp) }

            inventarioItems.forEachIndexed { i, item ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(10.dp)), colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Equipo ${i + 1}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = item["descripcion"] ?: "", onValueChange = { inventarioItems = inventarioItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("descripcion", it) } } }, label = { Text("Descripción", color = TextSecondary) }, placeholder = { Text("7250 IXR-R6") }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["noParte"] ?: "", onValueChange = { inventarioItems = inventarioItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("noParte", it) } } }, label = { Text("No. Parte", color = TextSecondary) }, placeholder = { Text("NS243761975") }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["noSerie"] ?: "", onValueChange = { inventarioItems = inventarioItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("noSerie", it) } } }, label = { Text("No. Serie", color = TextSecondary) }, placeholder = { Text("NS243761975") }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["posicion"] ?: "", onValueChange = { inventarioItems = inventarioItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("posicion", it) } } }, label = { Text("Posición", color = TextSecondary) }, placeholder = { Text("chasis") }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Posición FO (reordenado)
            posicionFOItems.forEachIndexed { i, item ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(10.dp)), colors = CardDefaults.cardColors(containerColor = CardWhite), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Posición FO ${i + 1}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        val desdeValue = item["desde"] ?: ""
                        val desdeDisplayValue = if (desdeValue.isEmpty()) tipoEquipo else desdeValue
                        OutlinedTextField(
                            value = desdeDisplayValue, 
                            onValueChange = { nuevoValor ->
                                posicionFOItems = posicionFOItems.toMutableList().apply { 
                                    this[i] = this[i].toMutableMap().apply { 
                                        // Si el usuario escribe el mismo valor que tipoEquipo, guardar vacío
                                        // para que se actualice automáticamente cuando cambie tipoEquipo
                                        // Si escribe algo diferente, guardar ese valor
                                        put("desde", if (nuevoValor == tipoEquipo) "" else nuevoValor) 
                                    } 
                                } 
                            }, 
                            label = { Text("Desde", color = TextSecondary) }, 
                            placeholder = { Text(tipoEquipo.ifEmpty { "7250 IXR-R6" }) }, 
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), 
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), 
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), 
                            shape = RoundedCornerShape(8.dp), 
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["puertoDesde"] ?: "", onValueChange = { posicionFOItems = posicionFOItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("puertoDesde", it) } } }, label = { Text("Puerto Desde", color = TextSecondary) }, placeholder = { Text("1/2/1") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["hacia"] ?: "", onValueChange = { posicionFOItems = posicionFOItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("hacia", it) } } }, label = { Text("Hacia", color = TextSecondary) }, placeholder = { Text("ODF-1") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["puertoHacia"] ?: "", onValueChange = { posicionFOItems = posicionFOItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("puertoHacia", it) } } }, label = { Text("Puerto Hacia", color = TextSecondary) }, placeholder = { Text("ODF-1") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = item["servicio"] ?: "", onValueChange = { posicionFOItems = posicionFOItems.toMutableList().apply { this[i] = this[i].toMutableMap().apply { put("servicio", it) } } }, label = { Text("Servicio", color = TextSecondary) }, placeholder = { Text("Enlace las Perlas") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LightBlue, unfocusedBorderColor = DividerColor, focusedLabelColor = LightBlue, unfocusedLabelColor = Color.Black, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, cursorColor = LightBlue), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { 
                posicionFOItems = posicionFOItems.toMutableList().apply { 
                    // Inicializar "desde" vacío para que use el valor de tipoEquipo automáticamente
                    add(mutableMapOf("desde" to "", "puertoDesde" to "", "puertoHacia" to "", "hacia" to "", "servicio" to "")) 
                } 
            }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = CardWhite), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) { Text("+ Agregar Posición FO", fontWeight = FontWeight.Bold, fontSize = 15.sp) }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Subiendo imágenes...", Toast.LENGTH_SHORT).show()
                            }

                            val storage = Firebase.storage
                            val storageRef = storage.reference
                            val uploadedUrls = mutableMapOf<String, String>()

                            // Primero, subir todas las imágenes nuevas a Firebase Storage
                            imageUris.forEach { (campo, uri) ->
                                if (uri != null) {
                                    try {
                                        val inputStream = context.contentResolver.openInputStream(uri)
                                        val originalBitmap = BitmapFactory.decodeStream(inputStream)
                                        inputStream?.close()

                                        // Redimensionar manteniendo aspecto (máximo 1024px de ancho)
                                        val aspectRatio = originalBitmap.height.toFloat() / originalBitmap.width.toFloat()
                                        val maxWidth = 1024
                                        val maxHeight = (maxWidth * aspectRatio).toInt()
                                        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, maxWidth, maxHeight, true)

                                        // Comprimir a calidad 50%
                                        val byteArrayOutputStream = ByteArrayOutputStream()
                                        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream)
                                        val compressedBytes = byteArrayOutputStream.toByteArray()

                                        // Subir a Storage
                                        val path = "instalacionesRoutersTigo/${UUID.randomUUID()}_$campo.jpg"
                                        val imgRef = storageRef.child(path)
                                        imgRef.putBytes(compressedBytes).await()
                                        val url = imgRef.downloadUrl.await().toString()
                                        uploadedUrls[campo] = url

                                        Log.d("Firebase", "Imagen $campo subida: ${compressedBytes.size / 1024} KB")
                                    } catch (e: Exception) {
                                        Log.e("Firebase", "Error al subir imagen $campo: ${e.message}")
                                    }
                                }
                            }

                            // Mantener URLs existentes que no fueron reemplazadas
                            imageUrls.forEach { (campo, url) ->
                                if (!uploadedUrls.containsKey(campo) && url.isNotEmpty()) {
                                    uploadedUrls[campo] = url
                                }
                            }

                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Guardando reporte...", Toast.LENGTH_SHORT).show()
                            }

                            val condicionesElectricas = hashMapOf<String, Any>(
                                "fuenteA" to hashMapOf(
                                    "capacidadBreaker" to fuenteACapacidadBreaker,
                                    "identificacionEquipo" to fuenteAIdentificacionEquipo,
                                    "identificacionRectificador" to fuenteAIdentificacionRectificador,
                                    "calibreCable" to (fuenteACalibreCable.toIntOrNull() ?: 0)
                                ),
                                "fuenteB" to hashMapOf(
                                    "capacidadBreaker" to fuenteBCapacidadBreaker,
                                    "identificacionEquipo" to fuenteBIdentificacionEquipo,
                                    "identificacionRectificador" to fuenteBIdentificacionRectificador,
                                    "calibreCable" to (fuenteBCalibreCable.toIntOrNull() ?: 0)
                                )
                            )

                            Log.d("SaveReport", "Condiciones eléctricas a guardar: $condicionesElectricas")

                            // Preparar posiciones FO: si "desde" está vacío, usar tipoEquipo
                            val posicionFOData = posicionFOItems.map { item ->
                                item.toMutableMap().apply {
                                    if ((get("desde") ?: "").isEmpty()) {
                                        put("desde", tipoEquipo)
                                    }
                                }
                            }

                            val reporteData = hashMapOf<String, Any>(
                                "autor" to autor,
                                "contratista" to contratista,
                                "nombreSitio" to nombreSitio,
                                "ID" to id,
                                "ubicacionEquipo" to ubicacionEquipo,
                                "tipoEquipo" to tipoEquipo,
                                "fecha" to fecha,
                                "reporte" to reporte,
                                "latitud" to latitud,
                                "longitud" to longitud,
                                "MDIUtilizado" to mdiUtilizado,
                                "protocolo" to protocolo,
                                "Coordinador" to coordinador,
                                "inventario" to inventarioItems,
                                "posicionFO" to posicionFOData, // Usar la versión procesada
                                "fotografias" to uploadedUrls, // Usar las URLs subidas
                                "condicionesElectricas" to condicionesElectricas
                            )

                            Log.d("SaveReport", "Datos completos a guardar. Keys: ${reporteData.keys}")
                            Log.d("SaveReport", "Condiciones eléctricas en reporteData: ${reporteData["condicionesElectricas"]}")

                            val collectionRef = firestore.collection("instalacionesRoutersTigo")
                            if (documentId.isNullOrEmpty()) {
                                // Si hay un borrador, actualizarlo; si no, crear nuevo
                                val finalDraftId = draftId ?: "draft_${UUID.randomUUID()}"
                                val finalData = reporteData.toMutableMap()
                                finalData["isDraft"] = false // Marcar como guardado definitivo
                                finalData.remove("lastSaved")
                                
                                collectionRef.document(finalDraftId).set(finalData).await()
                                collectionRef.document(finalDraftId).update("_firestore_doc_id", finalDraftId).await()
                                
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Reporte creado con éxito", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                val finalData = reporteData.toMutableMap()
                                finalData["isDraft"] = false
                                finalData.remove("lastSaved")
                                
                                collectionRef.document(documentId).set(finalData).await()
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Reporte actualizado con éxito", Toast.LENGTH_SHORT).show()
                                }
                            }
                            withContext(Dispatchers.Main) {
                                navController.popBackStack()
                            }
                        } catch (e: Exception) {
                            Log.e("SaveReport", "Error al guardar reporte", e)
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        } finally {
                            withContext(Dispatchers.Main) {
                                isSaving = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp).shadow(8.dp, RoundedCornerShape(12.dp)),
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = CardWhite, disabledContainerColor = TextSecondary, disabledContentColor = CardWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSaving) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Guardando...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                } else {
                    Text("Guardar Reporte", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

suspend fun subirImagenRedimensionada(context: Context, uri: Uri, nombreArchivo: String): String? = withContext(Dispatchers.IO) {
    try {
        val storageRef = Firebase.storage.reference.child("instalacionesRoutersTigo/${nombreArchivo}.jpg")
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, 800, 800, true)
        val baos = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val data = baos.toByteArray()
        storageRef.putBytes(data).await()
        storageRef.downloadUrl.await().toString()
    } catch (e: Exception) {
        Log.e("ImageUpload", "Error al subir imagen", e)
        null
    }
}


