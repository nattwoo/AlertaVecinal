package com.nattwoo.alertavecinal.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nattwoo.alertavecinal.presentation.components.RetroButton
import com.nattwoo.alertavecinal.presentation.components.RetroTextField
import com.nattwoo.alertavecinal.presentation.components.RetroWindow
import com.nattwoo.alertavecinal.presentation.components.dottedBackground
import com.nattwoo.alertavecinal.presentation.components.retroBox
import com.nattwoo.alertavecinal.presentation.theme.Retro

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LoginUiEvent.LoggedIn -> onLoggedIn()
            }
        }
    }

    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onModeChange = viewModel::onModeChange,
        onSubmit = viewModel::submit,
    )
}

@Composable
private fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onModeChange: (LoginMode) -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = Retro.colors
    Column(
        Modifier
            .fillMaxSize()
            .dottedBackground()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(84.dp).retroBox(background = colors.peach, radius = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = colors.ink, modifier = Modifier.size(44.dp))
            }
            Text("AlertaVecinal", style = MaterialTheme.typography.displaySmall, color = colors.ink)
            Text(
                "Reporta lo que pasa en tu colonia y da seguimiento hasta que se resuelva.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkMuted,
                textAlign = TextAlign.Center,
            )
        }

        RetroWindow(title = if (state.mode == LoginMode.SIGN_IN) "entrar" else "crear cuenta") {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ModeTabs(selected = state.mode, onSelect = onModeChange)
                RetroTextField(
                    label = "Correo electrónico",
                    value = state.email,
                    onValueChange = onEmailChange,
                    placeholder = "tu@correo.com",
                    keyboardType = KeyboardType.Email,
                )
                RetroTextField(
                    label = "Contraseña",
                    value = state.password,
                    onValueChange = onPasswordChange,
                    placeholder = "Mínimo 6 caracteres",
                    isPassword = true,
                )
                state.errorMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.danger)
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        RetroButton(
            text = if (state.mode == LoginMode.SIGN_IN) "Entrar" else "Crear cuenta",
            onClick = onSubmit,
            loading = state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Autenticación con Firebase Auth. Tu sesión se mantiene aunque cierres la app.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ModeTabs(selected: LoginMode, onSelect: (LoginMode) -> Unit) {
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
        LoginMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(shape)
                    .then(if (isSelected) Modifier.background(colors.surface, shape).border(2.dp, colors.ink, shape) else Modifier)
                    .clickable(role = Role.Tab) { onSelect(mode) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (mode == LoginMode.SIGN_IN) "Iniciar sesión" else "Crear cuenta",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) colors.ink else colors.inkMuted,
                )
            }
        }
    }
}

