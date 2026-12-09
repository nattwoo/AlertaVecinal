package com.nattwoo.alertavecinal.presentation.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.presentation.components.RetroBadge
import com.nattwoo.alertavecinal.presentation.components.RetroChip
import com.nattwoo.alertavecinal.presentation.components.RetroIconButton
import com.nattwoo.alertavecinal.presentation.components.RetroWindow
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.components.retroBox
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.MarkerIcons
import com.nattwoo.alertavecinal.presentation.util.badgeColor
import com.nattwoo.alertavecinal.presentation.util.formatDistance
import com.nattwoo.alertavecinal.presentation.util.label
import com.nattwoo.alertavecinal.presentation.util.shortLabel
import com.nattwoo.alertavecinal.presentation.util.timeAgo
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.log2
import kotlin.math.sin

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

@Composable
fun MapScreen(
    onOpenDetail: (String) -> Unit,
    onNewReport: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: MapViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    // Vista elegida: mapa o lista. rememberSaveable la conserva al girar la pantalla o volver del detalle.
    var showList by rememberSaveable { mutableStateOf(false) }

    var hasPermission by remember {
        mutableStateOf(LOCATION_PERMISSIONS.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED })
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasPermission = result.values.any { it }
        viewModel.onLocationPermissionResult(hasPermission)
    }

    LaunchedEffect(Unit) {
        if (hasPermission) viewModel.onLocationPermissionResult(true) else permissionLauncher.launch(LOCATION_PERMISSIONS)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is MapUiEvent.ShowMessage -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Box(Modifier.fillMaxSize().dottedBackground()) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header(onOpenSettings)
            when (val s = state) {
                MapUiState.Loading -> LoadingWindow(Modifier.weight(1f))
                is MapUiState.Ready -> {
                    SearchField(s.query, viewModel::onQueryChange)
                    CategoryFilters(s.selectedCategory, s.visibleCategories, viewModel::onCategorySelected)
                    ViewModeToggle(showList = showList, onChange = { showList = it })
                    if (showList) {
                        ReportListWindow(s, onOpenDetail, Modifier.weight(1f))
                    } else {
                        MapWindow(
                            state = s,
                            hasPermission = hasPermission,
                            onMarkerClick = onOpenDetail,
                            onRecenter = {
                                if (hasPermission) viewModel.onLocationPermissionResult(true) else permissionLauncher.launch(LOCATION_PERMISSIONS)
                            },
                            modifier = Modifier.weight(1f),
                        )
                        ReportCarousel(s, onOpenDetail)
                    }
                }
            }
            Dock(onNewReport = onNewReport, onOpenSettings = onOpenSettings)
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 110.dp))
    }
}

@Composable
private fun Header(onProfile: () -> Unit) {
    val colors = Retro.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("AlertaVecinal", style = MaterialTheme.typography.headlineSmall, color = colors.ink, modifier = Modifier.weight(1f))
        RetroIconButton(Icons.Filled.Tune, "Ajustes y perfil", onProfile, shadow = true)
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val colors = Retro.colors
    Row(
        Modifier.fillMaxWidth().height(46.dp).retroBox(radius = 14.dp, shadow = 3.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = colors.ink, modifier = Modifier.size(20.dp))
        Box(Modifier.weight(1f).padding(start = 10.dp)) {
            if (query.isEmpty()) Text("Buscar en tu zona", style = MaterialTheme.typography.bodyLarge, color = colors.inkMuted)
            BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.ink),
                cursorBrush = SolidColor(colors.ink),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CategoryFilters(
    selected: IncidentCategory?,
    visible: Set<IncidentCategory>,
    onSelect: (IncidentCategory?) -> Unit,
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RetroChip("Todas", selected == null, onClick = { onSelect(null) })
        IncidentCategory.entries.filter { it in visible }.forEach { category ->
            RetroChip(category.shortLabel, selected == category, onClick = { onSelect(category) })
        }
    }
}

@Composable
private fun LoadingWindow(modifier: Modifier) {
    RetroWindow(title = "buscando tu ubicación…", modifier = modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Retro.colors.ink)
        }
    }
}

@Composable
private fun MapWindow(
    state: MapUiState.Ready,
    hasPermission: Boolean,
    onMarkerClick: (String) -> Unit,
    onRecenter: () -> Unit,
    modifier: Modifier,
) {
    val colors = Retro.colors
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val centerLatLng = LatLng(state.center.latitude, state.center.longitude)
    val zoom = (15f - log2(state.radiusKm.toFloat())).coerceIn(10f, 16f)
    val cameraState = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(centerLatLng, zoom) }

    LaunchedEffect(centerLatLng, zoom) {
        cameraState.animate(CameraUpdateFactory.newLatLngZoom(centerLatLng, zoom))
    }

    RetroWindow(title = "mapa · ${state.incidents.size} reportes · ${state.radiusKm} km", modifier = modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                properties = MapProperties(isMyLocationEnabled = hasPermission && !state.usingFallbackLocation),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false, mapToolbarEnabled = false),
            ) {
                Circle(
                    center = centerLatLng,
                    radius = state.radiusKm * 1000.0,
                    fillColor = colors.mapTint.copy(alpha = 0.14f),
                    strokeColor = colors.mapTint,
                    strokeWidth = 4f,
                )
                val positions = remember(state.incidents) { spreadOverlapping(state.incidents) }
                state.incidents.forEach { incident ->
                    key(incident.id) {
                        val position = positions.getValue(incident.id)
                        val markerState = remember(position) { MarkerState(position = position) }
                        Marker(
                            state = markerState,
                            title = incident.title,
                            snippet = "${incident.category.label} · ${incident.status.label}",
                            icon = MarkerIcons.get(incident.status, incident.category, density),
                            onClick = {
                                onMarkerClick(incident.id)
                                true
                            },
                        )
                    }
                }
            }

            if (!state.isOnline) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(10.dp)
                        .fillMaxWidth()
                        .retroBox(radius = 12.dp, shadow = 0.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.WifiOff, contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
                    Text("Sin conexión · mostrando reportes guardados", style = MaterialTheme.typography.labelMedium, color = colors.ink)
                }
            }

            RetroIconButton(
                icon = Icons.Filled.MyLocation,
                contentDescription = "Centrar en mi ubicación",
                onClick = {
                    onRecenter()
                    scope.launch { cameraState.animate(CameraUpdateFactory.newLatLngZoom(centerLatLng, zoom)) }
                },
                shadow = true,
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
            )
        }
    }
}

/**
 * Todos los reportes del filtro actual, del más cercano al más lejano, en una fila que se desliza.
 * Así se ven todos aunque en el mapa queden encimados.
 */
@Composable
private fun ReportCarousel(state: MapUiState.Ready, onOpenDetail: (String) -> Unit) {
    if (state.incidents.isEmpty()) {
        EmptyBubble()
        return
    }
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 4.dp),
    ) {
        items(state.incidents, key = { it.id }) { incident ->
            ReportBubble(
                incident = incident,
                state = state,
                onClick = { onOpenDetail(incident.id) },
                modifier = if (state.incidents.size == 1) Modifier.fillParentMaxWidth() else Modifier.fillParentMaxWidth(0.86f),
            )
        }
    }
}

@Composable
private fun ReportBubble(
    incident: IncidentReport,
    state: MapUiState.Ready,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Retro.colors
    val distance = state.center.distanceKmTo(incident.location)
    Row(
        modifier.clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AsyncImage(
            model = incident.photoUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.peach)
                .border(2.dp, colors.ink, CircleShape),
        )
        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                .background(colors.surface)
                .border(2.dp, colors.ink, RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(incident.title, style = MaterialTheme.typography.titleSmall, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${formatDistance(distance)} · ${timeAgo(incident.createdAtMillis)} · ${incident.confirmations} confirmaciones",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted,
            )
            RetroBadge(incident.status.label, incident.status.badgeColor)
        }
    }
}

@Composable
private fun EmptyBubble() {
    Text(
        "No hay reportes en tu radio. ¡Todo tranquilo por aquí!",
        style = MaterialTheme.typography.bodyMedium,
        color = Retro.colors.inkMuted,
        modifier = Modifier.fillMaxWidth().retroBox(shadow = 0.dp, radius = 18.dp).padding(14.dp),
    )
}

@Composable
private fun Dock(onNewReport: () -> Unit, onOpenSettings: () -> Unit) {
    val colors = Retro.colors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DockButton("Mapa", Icons.Filled.Map, colors.lilac, onClick = {}, modifier = Modifier.weight(1f))
        DockButton("Reportar", Icons.Filled.Add, colors.peach, onClick = onNewReport, modifier = Modifier.weight(1f))
        DockButton("Ajustes", Icons.Filled.Tune, colors.surface, onClick = onOpenSettings, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun DockButton(
    label: String,
    icon: ImageVector,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .height(72.dp)
            .retroBox(background = background, radius = 18.dp, shadow = 3.dp)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Retro.colors.ink, modifier = Modifier.size(24.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Retro.colors.ink)
    }
}

/**
 * Si varios reportes caen en el mismo punto (por ejemplo, todos creados desde tu casa),
 * se acomodan en un pequeño círculo de ~15 m para que cada marcador se pueda tocar al acercar el mapa.
 * Solo cambia dónde se dibujan; las coordenadas reales del reporte no se modifican.
 */
private fun spreadOverlapping(incidents: List<IncidentReport>): Map<String, LatLng> {
    val result = mutableMapOf<String, LatLng>()
    incidents
        .groupBy { String.format(Locale.US, "%.4f,%.4f", it.location.latitude, it.location.longitude) }
        .values
        .forEach { group ->
            if (group.size == 1) {
                val only = group.first()
                result[only.id] = LatLng(only.location.latitude, only.location.longitude)
            } else {
                group.forEachIndexed { index, incident ->
                    val angle = 2 * PI * index / group.size
                    val lat = incident.location.latitude + SPREAD_DEGREES * cos(angle)
                    val lng = incident.location.longitude +
                        SPREAD_DEGREES * sin(angle) / cos(Math.toRadians(incident.location.latitude))
                    result[incident.id] = LatLng(lat, lng)
                }
            }
        }
    return result
}

/** ~15 metros expresados en grados de latitud. */
private const val SPREAD_DEGREES = 0.00014

/** Selector Mapa / Lista con el mismo estilo que las pestañas del inicio de sesión. */
@Composable
private fun ViewModeToggle(showList: Boolean, onChange: (Boolean) -> Unit) {
    val colors = Retro.colors
    val outer = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(outer)
            .background(colors.lilacSoft, outer)
            .border(2.dp, colors.ink, outer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        listOf(false to "Mapa", true to "Lista").forEach { (isList, label) ->
            val selected = isList == showList
            val shape = RoundedCornerShape(10.dp)
            Row(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(shape)
                    .then(if (selected) Modifier.background(colors.surface, shape).border(2.dp, colors.ink, shape) else Modifier)
                    .clickable(role = Role.Tab) { onChange(isList) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (isList) Icons.AutoMirrored.Filled.List else Icons.Filled.Map,
                    contentDescription = null,
                    tint = if (selected) colors.ink else colors.inkMuted,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.ink else colors.inkMuted,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
    }
}

/**
 * Lista desplazable de reportes con LazyColumn: solo compone las tarjetas visibles en pantalla,
 * así funciona igual con 5 o con 500 reportes. Usa los mismos filtros y el mismo orden que el mapa.
 */
@Composable
private fun ReportListWindow(state: MapUiState.Ready, onOpenDetail: (String) -> Unit, modifier: Modifier) {
    val colors = Retro.colors
    RetroWindow(title = "lista · ${state.incidents.size} reportes · ${state.radiusKm} km", modifier = modifier.fillMaxWidth()) {
        if (!state.isOnline) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(colors.peach)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.WifiOff, contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
                Text("Sin conexión · mostrando reportes guardados", style = MaterialTheme.typography.labelMedium, color = colors.ink)
            }
        }
        if (state.incidents.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No hay reportes con estos filtros.\nPrueba con otra categoría o amplía el radio en Ajustes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.incidents, key = { it.id }) { incident ->
                    ReportListItem(incident, state, onClick = { onOpenDetail(incident.id) })
                }
            }
        }
    }
}

/** Tarjeta de un reporte en la lista: foto, título, categoría, distancia, estado y confirmaciones. */
@Composable
private fun ReportListItem(incident: IncidentReport, state: MapUiState.Ready, onClick: () -> Unit) {
    val colors = Retro.colors
    val distance = state.center.distanceKmTo(incident.location)
    val photoShape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .retroBox(radius = 16.dp, shadow = 3.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = incident.photoUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(photoShape)
                .background(colors.lilacSoft)
                .border(2.dp, colors.ink, photoShape),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(incident.title, style = MaterialTheme.typography.titleSmall, color = colors.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "${incident.category.label} · ${formatDistance(distance)} · ${timeAgo(incident.createdAtMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RetroBadge(if (incident.pendingSync) "En cola" else incident.status.label, if (incident.pendingSync) colors.lilacSoft else incident.status.badgeColor)
                Text("${incident.confirmations} confirm.", style = MaterialTheme.typography.bodySmall, color = colors.inkMuted)
            }
        }
    }
}
