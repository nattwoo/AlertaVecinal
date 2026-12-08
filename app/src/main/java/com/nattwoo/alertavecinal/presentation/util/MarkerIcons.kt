package com.nattwoo.alertavecinal.presentation.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentStatus

/**
 * Dibuja los pines del mapa: el color indica el estado y la letra la categoría.
 * Se guardan en caché porque crear bitmaps en cada recomposición es caro.
 */
object MarkerIcons {
    private val cache = mutableMapOf<String, BitmapDescriptor>()

    private const val INK = 0xFF1B1B3A.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()

    private fun fillFor(status: IncidentStatus): Int = when (status) {
        IncidentStatus.PENDING -> 0xFFFFC7A1.toInt()
        IncidentStatus.IN_REVIEW -> 0xFFB9A8F2.toInt()
        IncidentStatus.RESOLVED -> INK
    }

    /** Debe llamarse dentro del contenido de GoogleMap (cuando Maps ya está inicializado). */
    fun get(status: IncidentStatus, category: IncidentCategory, density: Float): BitmapDescriptor {
        val key = "${status.name}-${category.name}"
        return cache.getOrPut(key) { BitmapDescriptorFactory.fromBitmap(draw(status, category, density)) }
    }

    private fun draw(status: IncidentStatus, category: IncidentCategory, density: Float): Bitmap {
        // El pin del diseño mide 24 x 28 unidades; se escala a 36 x 42 dp.
        val scale = 1.5f * density
        val bitmap = Bitmap.createBitmap((24 * scale).toInt() + 4, (28 * scale).toInt() + 4, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(2f, 2f)
        canvas.scale(scale, scale)

        val pin = Path().apply {
            moveTo(12f, 1f)
            cubicTo(6.5f, 1f, 2.5f, 5f, 2.5f, 10.2f)
            cubicTo(2.5f, 17f, 12f, 27f, 12f, 27f)
            cubicTo(12f, 27f, 21.5f, 17f, 21.5f, 10.2f)
            cubicTo(21.5f, 5f, 17.5f, 1f, 12f, 1f)
            close()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillFor(status); style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (status == IncidentStatus.RESOLVED) WHITE else INK; style = Paint.Style.STROKE; strokeWidth = 1.8f }
        canvas.drawPath(pin, fill)
        canvas.drawPath(pin, stroke)

        val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = WHITE }
        canvas.drawCircle(12f, 10.2f, 5.2f, circle)

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 7f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val baseline = 10.2f - (text.descent() + text.ascent()) / 2
        canvas.drawText(category.symbol, 12f, baseline, text)
        return bitmap
    }
}
