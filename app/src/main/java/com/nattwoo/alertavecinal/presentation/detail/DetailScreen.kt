package com.nattwoo.alertavecinal.presentation.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.presentation.components.RetroBadge
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroIconButton
import com.nattwoo.alertavecinal.presentation.components.RetroInfoRow
import com.nattwoo.alertavecinal.presentation.components.RetroWindow
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.components.retroBox
import com.nattwoo.alertavecinal.presentation.theme.PixelFont
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.badgeColor
import com.nattwoo.alertavecinal.presentation.util.label
import com.nattwoo.alertavecinal.presentation.util.timeAgo

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DetailUiEvent.ShowMessage -> snackbar.showSnackbar(event.text)
                DetailUiEvent.Deleted -> {
                    Toast.makeText(context, "Reporte eliminado", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().dottedBackground()) {
        when (val s = state) {
            DetailUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Retro.colors.ink)
            }
            DetailUiState.NotFound -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("No encontramos este reporte", style = MaterialTheme.typography.titleMedium, color = Retro.colors.ink)
                RetroButton("Volver al mapa", onBack, Modifier.fillMaxWidth())
            }
            is DetailUiState.Ready -> DetailContent(
                state = s,
                onBack = onBack,
                onConfirm = viewModel::confirm,
                onAdvanceStatus = viewModel::advanceStatus,
                onEdit = { onEdit(s.incident.id) },
                onDelete = { showDeleteDialog = true },
            )
        }
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("¿Eliminar este reporte?", style = MaterialTheme.typography.titleSmall) },
                text = {
                    Text(
                        "Se borrará para todos los vecinos, junto con su foto y sus confirmaciones. No se puede deshacer.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    }) { Text("Eliminar", color = Retro.colors.danger) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar", color = Retro.colors.ink) }
                },
                containerColor = Retro.colors.surface,
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }
}

@Composable
private fun DetailContent(
    state: DetailUiState.Ready,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = Retro.colors
    val incident = state.incident
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RetroWindow(
                title = "reporte_${incident.id.take(4)}.jpg",
                leading = { RetroIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Volver al mapa", onBack, background = colors.lilac) },
            ) {
                AsyncImage(
                    model = incident.photoUrl,
                    contentDescription = "Foto del reporte",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(200.dp).background(colors.lilacSoft),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroBadge(incident.status.label, incident.status.badgeColor)
                RetroBadge(incident.category.label, colors.surface)
            }
            Text(incident.title, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(
                "Reportado por ${incident.authorName} · ${timeAgo(incident.createdAtMillis)}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkMuted,
            )
            Text(incident.description, style = MaterialTheme.typography.bodyLarge, color = colors.ink)

            if (incident.pendingSync) {
                RetroInfoRow(
                    icon = Icons.Filled.CloudUpload,
                    title = "En cola",
                    subtitle = "Se publicará cuando vuelva la conexión",
                    background = colors.peach,
                )
            }

            StatusCard(incident.status, incident.confirmations)
        }

        Column(
            Modifier.navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.isAuthor) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.canEdit) {
                        RetroButton(
                            text = "Editar",
                            onClick = onEdit,
                            background = colors.surface,
                            icon = Icons.Filled.Edit,
                            enabled = !state.isWorking,
                            shadow = false,
                            modifier = Modifier.weight(1f).height(46.dp),
                        )
                    }
                    RetroButton(
                        text = "Eliminar",
                        onClick = onDelete,
                        background = colors.surface,
                        contentColor = colors.danger,
                        icon = Icons.Filled.Delete,
                        enabled = !state.isWorking,
                        shadow = false,
                        modifier = Modifier.weight(1f).height(46.dp),
                    )
                }
            }
            when {
                state.isAuthor -> state.nextStatus?.let { next ->
                    RetroButton(
                        text = if (next == IncidentStatus.RESOLVED) "Marcar como resuelto" else "Pasar a ${next.label}",
                        onClick = onAdvanceStatus,
                        background = colors.lilac,
                        icon = Icons.Filled.CheckCircle,
                        loading = state.isWorking,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } ?: Text("Tu reporte ya está resuelto. ¡Gracias!", style = MaterialTheme.typography.bodyMedium, color = colors.inkMuted)
                state.alreadyConfirmed -> RetroButton(
                    text = "Ya confirmaste este reporte",
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                else -> RetroButton(
                    text = "Yo también lo vi · Confirmar",
                    onClick = onConfirm,
                    enabled = state.canConfirm,
                    loading = state.isWorking,
                    icon = Icons.Filled.ThumbUp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * Estado del reporte en tres pasos (Pendiente → En revisión → Resuelto) y una sola frase
 * que dice en qué va y qué falta.
 */
@Composable
private fun StatusCard(current: IncidentStatus, confirmations: Int) {
    val colors = Retro.colors
    val explanation = when (current) {
        IncidentStatus.PENDING ->
            "Esperando confirmaciones de vecinos: ${confirmations.coerceAtMost(IncidentRules.REVIEW_THRESHOLD)} de ${IncidentRules.REVIEW_THRESHOLD}."
        IncidentStatus.IN_REVIEW ->
            "La comunidad confirmó el problema ($confirmations confirmaciones). Falta que se atienda."
        IncidentStatus.RESOLVED -> "¡Problema solucionado!"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .retroBox(radius = 18.dp, shadow = 3.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("estado", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PixelFont), color = colors.ink)
        Row(verticalAlignment = Alignment.Top) {
            IncidentStatus.entries.forEachIndexed { index, status ->
                if (index > 0) {
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(top = 12.dp)
                            .height(3.dp)
                            .background(if (status.ordinal <= current.ordinal) colors.ink else colors.lilac),
                    )
                }
                StatusStep(status, current)
            }
        }
        Text(explanation, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
    }
}

@Composable
private fun StatusStep(status: IncidentStatus, current: IncidentStatus) {
    val colors = Retro.colors
    val reached = status.ordinal <= current.ordinal
    val isCurrent = status == current
    Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCurrent -> status.badgeColor
                        reached -> colors.ink
                        else -> colors.surface
                    },
                )
                .border(2.dp, if (reached) colors.ink else colors.lilac, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (reached && !isCurrent) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.surface, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            status.label,
            style = if (isCurrent) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
            color = if (reached) colors.ink else colors.inkMuted,
        )
    }
}
