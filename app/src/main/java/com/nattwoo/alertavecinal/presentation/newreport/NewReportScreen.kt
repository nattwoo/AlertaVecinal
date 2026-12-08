package com.nattwoo.alertavecinal.presentation.newreport

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroChip
import com.nattwoo.alertavecinal.presentation.components.RetroInfoRow
import com.nattwoo.alertavecinal.presentation.components.RetroTextField
import com.nattwoo.alertavecinal.presentation.components.RetroTopBar
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.formatCoordinates
import com.nattwoo.alertavecinal.presentation.util.label
import java.io.File

@Composable
fun NewReportScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    viewModel: NewReportViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    // --- Ubicación ---
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        viewModel.onLocationPermissionResult(result.values.any { it })
    }
    LaunchedEffect(Unit) {
        val granted = context.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ||
            context.isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (granted) {
            viewModel.onLocationPermissionResult(true)
        } else {
            locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    // --- Cámara y galería ---
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        pendingCameraUri?.takeIf { saved }?.let(viewModel::onPhotoSelected)
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = context.newCameraUri()
            pendingCameraUri = uri.toString()
            takePicture.launch(uri)
        } else {
            Toast.makeText(context, "Necesitas dar permiso de cámara para tomar la foto", Toast.LENGTH_LONG).show()
        }
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onPhotoSelected(it.toString()) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is NewReportUiEvent.Submitted -> {
                    val message = when (event.result) {
                        SubmissionResult.SYNCED -> "¡Reporte publicado!"
                        SubmissionResult.QUEUED -> "Sin conexión: tu reporte se enviará al volver el internet"
                    }
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    onSubmitted()
                }
            }
        }
    }

    NewReportContent(
        state = state,
        onBack = onBack,
        onCamera = {
            if (context.isGranted(Manifest.permission.CAMERA)) {
                val uri = context.newCameraUri()
                pendingCameraUri = uri.toString()
                takePicture.launch(uri)
            } else {
                cameraPermission.launch(Manifest.permission.CAMERA)
            }
        },
        onGallery = { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onRetryLocation = {
            locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        },
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategorySelected = viewModel::onCategorySelected,
        onSubmit = viewModel::submit,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewReportContent(
    state: NewReportUiState,
    onBack: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onRetryLocation: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelected: (IncidentCategory) -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = Retro.colors
    Column(Modifier.fillMaxSize().dottedBackground().statusBarsPadding()) {
        RetroTopBar("nuevo reporte", onBack, Icons.AutoMirrored.Filled.ArrowBack)
        Column(
            Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PhotoSlot(state.photoUri)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RetroButton("Cámara", onCamera, Modifier.weight(1f).height(44.dp), background = colors.lilac, icon = Icons.Filled.PhotoCamera)
                RetroButton("Galería", onGallery, Modifier.weight(1f).height(44.dp), background = colors.surface, icon = Icons.Filled.PhotoLibrary)
            }
            RetroTextField("Título", state.title, onTitleChange, placeholder = "Ej. Bache en Av. Juárez")

            Text("Categoría", style = MaterialTheme.typography.labelMedium, color = colors.ink)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IncidentCategory.entries.forEach { category ->
                    RetroChip(category.label, state.category == category, onClick = { onCategorySelected(category) })
                }
            }

            RetroTextField(
                "Descripción",
                state.description,
                onDescriptionChange,
                placeholder = "Describe qué pasa y desde cuándo",
                singleLine = false,
                minLines = 3,
            )

            val (locTitle, locSubtitle) = when (state.locationStatus) {
                LocationStatus.SEARCHING -> "Buscando tu ubicación…" to "Esto tarda unos segundos"
                LocationStatus.FOUND -> "Ubicación detectada por GPS" to
                    (state.location?.let { formatCoordinates(it.latitude, it.longitude) } ?: "")
                LocationStatus.UNAVAILABLE -> "No se pudo obtener la ubicación" to "Activa el GPS y da permiso de ubicación"
            }
            val retry: (@Composable RowScope.() -> Unit)? =
                if (state.locationStatus == LocationStatus.UNAVAILABLE) {
                    { TextButton(onClick = onRetryLocation) { Text("Reintentar", color = colors.ink) } }
                } else {
                    null
                }
            RetroInfoRow(icon = Icons.Filled.MyLocation, title = locTitle, subtitle = locSubtitle, trailing = retry)

            state.errorMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.danger) }
        }
        RetroButton(
            text = "Publicar reporte",
            onClick = onSubmit,
            loading = state.isSubmitting,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
        )
    }
}

@Composable
private fun PhotoSlot(photoUri: String?) {
    val colors = Retro.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(shape)
            .background(colors.surface)
            .then(
                if (photoUri == null) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = colors.ink,
                            cornerRadius = CornerRadius(18.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
                        )
                    }
                } else {
                    Modifier.border(2.dp, colors.ink, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (photoUri == null) {
            Text("Evidencia fotográfica", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        } else {
            AsyncImage(model = photoUri, contentDescription = "Foto del reporte", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}

private fun Context.isGranted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

/** Archivo temporal donde la app de cámara guarda la foto (se comprime al publicar). */
private fun Context.newCameraUri(): Uri {
    val dir = File(cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}
