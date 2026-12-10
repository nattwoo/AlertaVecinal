package com.nattwoo.alertavecinal.presentation.editreport

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroChip
import com.nattwoo.alertavecinal.presentation.components.RetroInfoRow
import com.nattwoo.alertavecinal.presentation.components.RetroTextField
import com.nattwoo.alertavecinal.presentation.components.RetroTopBar
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.label

@Composable
fun EditReportScreen(
    onBack: () -> Unit,
    viewModel: EditReportViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                EditReportUiEvent.Saved -> {
                    Toast.makeText(context, "Cambios guardados", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().dottedBackground().statusBarsPadding()) {
        RetroTopBar("editar reporte", onBack, Icons.AutoMirrored.Filled.ArrowBack)
        when (val s = state) {
            EditReportUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Retro.colors.ink)
            }
            EditReportUiState.NotFound -> Text(
                "No encontramos este reporte",
                style = MaterialTheme.typography.titleSmall,
                color = Retro.colors.ink,
                modifier = Modifier.padding(24.dp),
            )
            is EditReportUiState.Editing -> EditForm(
                state = s,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onCategorySelected = viewModel::onCategorySelected,
                onSave = viewModel::save,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditForm(
    state: EditReportUiState.Editing,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelected: (IncidentCategory) -> Unit,
    onSave: () -> Unit,
) {
    val colors = Retro.colors
    val photoShape = RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = state.photoUrl,
                contentDescription = "Foto del reporte",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(photoShape)
                    .background(colors.lilacSoft)
                    .border(2.dp, colors.ink, photoShape),
            )
            RetroInfoRow(
                icon = Icons.Filled.Lock,
                title = "La foto y la ubicación no se cambian",
                subtitle = "Son la evidencia del reporte",
                background = colors.lilacSoft,
            )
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

            state.errorMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.danger) }
        }
        RetroButton(
            text = "Guardar cambios",
            onClick = onSave,
            loading = state.isSaving,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
        )
    }
}
