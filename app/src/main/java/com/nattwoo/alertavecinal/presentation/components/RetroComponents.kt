package com.nattwoo.alertavecinal.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.nattwoo.alertavecinal.presentation.theme.PixelFont
import com.nattwoo.alertavecinal.presentation.theme.Retro

/** Ventana con barra de título y tres botoncitos, como en el diseño. */
@Composable
fun RetroWindow(
    title: String,
    modifier: Modifier = Modifier,
    barColor: Color = Retro.colors.lilac,
    leading: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = Retro.colors
    Column(modifier.retroBox(radius = 20.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(if (leading != null) 44.dp else 34.dp)
                .background(barColor)
                .padding(horizontal = if (leading != null) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leading != null) {
                leading()
            } else {
                WindowDot(colors.peach)
                WindowDot(colors.surface)
                WindowDot(colors.lilac)
                Spacer(Modifier.width(2.dp))
            }
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PixelFont), color = colors.ink)
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(colors.ink))
        content()
    }
}

@Composable
private fun WindowDot(color: Color) {
    Box(
        Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Retro.colors.ink, CircleShape),
    )
}

/** Botón principal (durazno) o secundario (blanco / lila). */
@Composable
fun RetroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Retro.colors.peach,
    contentColor: Color = Retro.colors.ink,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    shadow: Boolean = true,
) {
    val colors = Retro.colors
    Row(
        modifier
            .height(54.dp)
            .retroBox(
                background = if (enabled) background else colors.lilacSoft,
                radius = 16.dp,
                shadow = if (shadow && enabled) 4.dp else 0.dp,
            )
            .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = colors.ink, strokeWidth = 2.5.dp)
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) contentColor else colors.inkMuted)
        }
    }
}

/** Píldora para filtros y categorías. */
@Composable
fun RetroChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Retro.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) colors.ink else colors.surface, shape)
            .border(2.dp, colors.ink, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.surface else colors.ink,
        )
    }
}

/** Etiqueta pequeña con borde (estado, categoría). */
@Composable
fun RetroBadge(text: String, background: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = Retro.colors.ink,
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .border(2.dp, Retro.colors.ink, shape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/** Campo de texto con borde grueso y etiqueta arriba. */
@Composable
fun RetroTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    error: String? = null,
) {
    val colors = Retro.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.ink)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = colors.inkMuted) },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.ink),
            singleLine = singleLine,
            minLines = minLines,
            isError = error != null,
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.ink,
                unfocusedBorderColor = colors.ink,
                errorBorderColor = colors.danger,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                errorContainerColor = colors.surface,
                cursorColor = colors.ink,
            ),
        )
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = colors.danger)
        }
    }
}

/** Botón cuadrado solo con ícono (volver, centrar mapa, etc.). */
@Composable
fun RetroIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Retro.colors.surface,
    shadow: Boolean = false,
) {
    Box(
        modifier
            .size(44.dp)
            .retroBox(background = background, radius = 12.dp, shadow = if (shadow) 3.dp else 0.dp)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Retro.colors.ink, modifier = Modifier.size(22.dp))
    }
}

/** Encabezado de pantalla secundaria: botón volver + título pixelado. */
@Composable
fun RetroTopBar(title: String, onBack: () -> Unit, backIcon: ImageVector) {
    val colors = Retro.colors
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(colors.lilac)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RetroIconButton(backIcon, "Volver", onBack)
            Text(title, style = MaterialTheme.typography.titleLarge, color = colors.ink)
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(colors.ink))
    }
}

/** Tarjeta informativa con ícono (ubicación GPS, sincronización). */
@Composable
fun RetroInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    background: Color = Retro.colors.lilac,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .retroBox(background = background, radius = 14.dp, shadow = 0.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Retro.colors.ink, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = Retro.colors.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Retro.colors.inkMuted)
        }
        trailing?.invoke(this)
    }
}

/** Contenedor de sección para la pantalla de ajustes. */
@Composable
fun RetroSection(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .retroBox(radius = 18.dp, shadow = 3.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

