package com.nattwoo.alertavecinal.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nattwoo.alertavecinal.presentation.theme.Retro

/** Sombra plana desplazada, característica del estilo retro. */
fun Modifier.flatShadow(color: Color, shape: Shape, offset: Dp = 4.dp): Modifier = drawBehind {
    val px = offset.toPx()
    translate(px, px) {
        drawOutline(shape.createOutline(size, layoutDirection, this), color)
    }
}

/** Caja retro completa: sombra, fondo, recorte y borde grueso. */
@Composable
fun Modifier.retroBox(
    background: Color = Retro.colors.surface,
    radius: Dp = 18.dp,
    shadow: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
): Modifier {
    val shape = RoundedCornerShape(radius)
    val ink = Retro.colors.ink
    return this
        .then(if (shadow > 0.dp) Modifier.flatShadow(ink, shape, shadow) else Modifier)
        .clip(shape)
        .background(background, shape)
        .border(borderWidth, ink, shape)
}

/** Fondo lila con patrón de puntitos. */
@Composable
fun Modifier.dottedBackground(): Modifier {
    val colors = Retro.colors
    return this.drawBehind {
        drawRect(colors.background)
        val step = 18.dp.toPx()
        val radius = 1.5.dp.toPx()
        var y = step / 2
        while (y < size.height) {
            var x = step / 2
            while (x < size.width) {
                drawCircle(colors.dots, radius, Offset(x, y))
                x += step
            }
            y += step
        }
    }
}
