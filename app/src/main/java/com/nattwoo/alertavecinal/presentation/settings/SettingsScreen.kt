package com.nattwoo.alertavecinal.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroInfoRow
import com.nattwoo.alertavecinal.presentation.components.RetroSection
import com.nattwoo.alertavecinal.presentation.components.RetroTopBar
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.theme.PixelFont
import com.nattwoo.alertavecinal.presentation.theme.Retro
import com.nattwoo.alertavecinal.presentation.util.label

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SettingsUiEvent.SignedOut -> onSignedOut()
                is SettingsUiEvent.ShowMessage -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Box(Modifier.fillMaxSize().dottedBackground()) {
        SettingsContent(
            state = state,
            onBack = onBack,
            onRadiusChange = viewModel::onRadiusChange,
            onToggleCategory = viewModel::onToggleCategory,
            onThemeChange = viewModel::onThemeChange,
            onShowResolvedChange = viewModel::onShowResolvedChange,
            onSyncNow = viewModel::onSyncNow,
            onSignOut = viewModel::onSignOut,
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onRadiusChange: (Int) -> Unit,
    onToggleCategory: (IncidentCategory) -> Unit,
    onThemeChange: (AppTheme) -> Unit,
    onShowResolvedChange: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = Retro.colors
    val prefs = state.preferences
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        RetroTopBar("ajustes", onBack, Icons.AutoMirrored.Filled.ArrowBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Radio de búsqueda: el slider se mueve suave y se guarda en DataStore al soltarlo.
            RetroSection {
                var sliderValue by remember(prefs.radiusKm) { mutableFloatStateOf(prefs.radiusKm.toFloat()) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Radio de búsqueda", style = MaterialTheme.typography.titleSmall, color = colors.ink, modifier = Modifier.weight(1f))
                    Text("${sliderValue.toInt()} km", style = MaterialTheme.typography.titleLarge.copy(fontFamily = PixelFont), color = colors.ink)
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { onRadiusChange(sliderValue.toInt()) },
                    valueRange = IncidentRules.MIN_RADIUS_KM.toFloat()..IncidentRules.MAX_RADIUS_KM.toFloat(),
                    steps = IncidentRules.MAX_RADIUS_KM - IncidentRules.MIN_RADIUS_KM - 1,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.ink,
                        activeTrackColor = colors.mapTint,
                        inactiveTrackColor = colors.lilac,
                        activeTickColor = colors.ink,
                        inactiveTickColor = colors.ink,
                    ),
                )
                Row {
                    Text("${IncidentRules.MIN_RADIUS_KM} km", style = MaterialTheme.typography.bodySmall, color = colors.inkMuted, modifier = Modifier.weight(1f))
                    Text("${IncidentRules.MAX_RADIUS_KM} km", style = MaterialTheme.typography.bodySmall, color = colors.inkMuted)
                }
            }

            RetroSection {
                Text("Categorías visibles", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                IncidentCategory.entries.forEach { category ->
                    val checked = category in prefs.visibleCategories
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(role = Role.Checkbox) { onToggleCategory(category) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(category.label, style = MaterialTheme.typography.bodyLarge, color = colors.ink, modifier = Modifier.weight(1f))
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleCategory(category) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.ink,
                                uncheckedColor = colors.ink,
                                checkmarkColor = colors.surface,
                            ),
                        )
                    }
                }
            }

            RetroSection {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clickable(role = Role.Switch) { onShowResolvedChange(!prefs.showResolved) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Mostrar reportes resueltos", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                        Text(
                            "Apagado, el mapa solo muestra lo que falta por atender",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkMuted,
                        )
                    }
                    Switch(
                        checked = prefs.showResolved,
                        onCheckedChange = onShowResolvedChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.surface,
                            checkedTrackColor = colors.ink,
                            uncheckedThumbColor = colors.ink,
                            uncheckedTrackColor = colors.lilacSoft,
                            uncheckedBorderColor = colors.ink,
                        ),
                    )
                }
            }

            RetroSection {
                Text("Tema", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                ThemeSelector(prefs.theme, onThemeChange)
            }

            val sendButton: (@Composable RowScope.() -> Unit)? = if (state.pendingReports > 0) {
                { TextButton(onClick = onSyncNow, enabled = !state.isSyncing) { Text("Enviar", color = colors.ink) } }
            } else {
                null
            }
            RetroInfoRow(
                icon = Icons.Filled.Sync,
                title = "Sincronización",
                subtitle = if (state.pendingReports == 0) {
                    "Todo enviado"
                } else {
                    "${state.pendingReports} reportes en cola · se envían al volver la conexión"
                },
                trailing = sendButton,
            )

            if (state.userEmail.isNotBlank()) {
                Text("Sesión iniciada como ${state.userEmail}", style = MaterialTheme.typography.bodySmall, color = colors.inkMuted)
            }
        }
        RetroButton(
            text = "Cerrar sesión",
            onClick = onSignOut,
            background = colors.surface,
            contentColor = colors.danger,
            icon = Icons.AutoMirrored.Filled.Logout,
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(50.dp),
        )
    }
}

@Composable
private fun ThemeSelector(selected: AppTheme, onSelect: (AppTheme) -> Unit) {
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
        AppTheme.entries.forEach { theme ->
            val isSelected = theme == selected
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(shape)
                    .then(if (isSelected) Modifier.background(colors.surface, shape).border(2.dp, colors.ink, shape) else Modifier)
                    .clickable(role = Role.RadioButton) { onSelect(theme) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when (theme) {
                        AppTheme.SYSTEM -> "Sistema"
                        AppTheme.LIGHT -> "Claro"
                        AppTheme.DARK -> "Oscuro"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) colors.ink else colors.inkMuted,
                )
            }
        }
    }
}
