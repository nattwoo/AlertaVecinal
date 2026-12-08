package com.nattwoo.alertavecinal.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.presentation.components.RetroBadge
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroIconButton
import com.nattwoo.alertavecinal.presentation.components.RetroInfoRow
import com.nattwoo.alertavecinal.presentation.components.RetroWindow
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.theme.PixelFont
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.badgeColor
import com.nattwoo.alertavecinal.presentation.util.label
import com.nattwoo.alertavecinal.presentation.util.timeAgo

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is DetailUiEvent.ShowMessage -> snackbar.showSnackbar(event.text)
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
            is DetailUiState.Ready -> DetailContent(s, onBack, viewModel::confirm, viewModel::advanceStatus)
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

            Text("seguimiento", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PixelFont), color = colors.ink)
            StatusTimeline(incident.status)

            Text(
                "${incident.confirmations} vecinos confirmaron este reporte",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
            )
        }

        Column(
            Modifier.navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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

/** El avance del reporte se muestra como mensajes de chat. */
@Composable
private fun StatusTimeline(current: IncidentStatus) {
    val colors = Retro.colors
    val bubble = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IncidentStatus.entries.forEach { status ->
            val reached = status.ordinal <= current.ordinal
            val text = when (status) {
                IncidentStatus.PENDING -> "Reporte recibido · Pendiente"
                IncidentStatus.IN_REVIEW -> "La comunidad lo confirmó · En revisión"
                IncidentStatus.RESOLVED -> "¡Problema solucionado! · Resuelto"
            }
            val base = Modifier.widthIn(max = 300.dp).clip(bubble)
            val styled = if (reached) {
                base.background(if (status == current) status.badgeColor else colors.surface).border(2.dp, colors.ink, bubble)
            } else {
                base.drawBehind {
                    drawRoundRect(
                        color = colors.inkMuted,
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                    )
                }
            }
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (reached) colors.ink else colors.inkMuted,
                modifier = styled.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}
