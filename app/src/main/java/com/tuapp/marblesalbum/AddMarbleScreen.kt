package com.tuapp.marblesalbum

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun AddMarbleScreen(onSave: (Marble) -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    var apodo by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("TENGO") }
    var fotoUri by remember { mutableStateOf("") }
    var quienMeLaDio by remember { mutableStateOf("") }
    var infoExtra by remember { mutableStateOf("") }
    var esFavorita by remember { mutableStateOf(false) }
    
    // Variables para la cámara
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var showOptions by remember { mutableStateOf(false) }

    // Lanzador de Galería
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoUri = copyImageToInternal(context, uri)
        }
    }

    // Lanzador de Cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraUri != null) {
            fotoUri = copyImageToInternal(context, cameraUri!!)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Nueva canica",
            fontSize = 26.sp,
            fontFamily = FontFamily.Serif,
            color = InkColor
        )
        Spacer(Modifier.height(24.dp))

        // Círculo de la foto
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0D5C0))
                .border(4.dp, OliveColor, CircleShape)
                .clickable { showOptions = true }, // Abre el menú de opciones
            contentAlignment = Alignment.Center
        ) {
            if (fotoUri.isNotEmpty()) {
                AsyncImage(
                    model = File(fotoUri),
                    contentDescription = "Foto",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = InkColor)
                    Text(
                        "Toca para\nagregar foto",
                        fontSize = 12.sp,
                        color = InkColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = apodo,
            onValueChange = { apodo = it },
            label = { Text("Apodo de la canica") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EstadoChip("TENGO", "Tengo", estado, { estado = it }, OliveColor)
            EstadoChip("QUIERO", "Quiero", estado, { estado = it }, TerracottaColor)
            EstadoChip("NO_COMPRAR", "No", estado, { estado = it }, StoneColor)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = quienMeLaDio,
            onValueChange = { quienMeLaDio = it },
            label = { Text("¿Quién me la dio?") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = infoExtra,
            onValueChange = { infoExtra = it },
            label = { Text("Información extra") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = esFavorita, onCheckedChange = { esFavorita = it })
            Text("Favorita ♥", color = InkColor)
        }

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel) { Text("Cancelar") }
            Button(
                onClick = {
                    if (apodo.isNotEmpty()) {
                        onSave(
                            Marble(
                                apodo = apodo,
                                fotoUri = fotoUri,
                                estado = estado,
                                quienMeLaDio = quienMeLaDio,
                                infoExtra = infoExtra,
                                esFavorita = esFavorita
                            )
                        )
                    }
                }
            ) { Text("Guardar") }
        }
        Spacer(Modifier.height(16.dp))
    }

    // Cuadro de diálogo para elegir Cámara o Galería
    if (showOptions) {
        AlertDialog(
            onDismissRequest = { showOptions = false },
            title = { Text("Agregar foto") },
            text = { Text("¿De dónde quieres obtener la foto?") },
            confirmButton = {
                TextButton(onClick = {
                    showOptions = false
                    // Crear archivo temporal y lanzar cámara
                    val file = createImageFile(context)
                    cameraUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    cameraLauncher.launch(cameraUri)
                }) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cámara")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOptions = false
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Galería")
                }
            }
        )
    }
}

@Composable
fun EstadoChip(
    value: String,
    label: String,
    current: String,
    onSelect: (String) -> Unit,
    color: Color
) {
    FilterChip(
        selected = value == current,
        onClick = { onSelect(value) },
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.35f),
            selectedLabelColor = InkColor
        )
    )
}

// Función para crear el archivo temporal de la foto
fun createImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_${timeStamp}_"
    return File.createTempFile(imageFileName, ".jpg", context.cacheDir)
}

// Función para copiar la imagen a la memoria interna de la app (para que no se borre)
fun copyImageToInternal(context: Context, uri: Uri): String {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return ""
        val file = File(context.filesDir, "marble_${UUID.randomUUID()}.jpg")
        file.outputStream().use { output -> input.copyTo(output) }
        input.close()
        file.absolutePath
    } catch (e: Exception) {
        ""
    }
}
