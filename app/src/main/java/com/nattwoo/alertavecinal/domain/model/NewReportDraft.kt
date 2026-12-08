package com.nattwoo.alertavecinal.domain.model

/** Datos que captura el formulario antes de validarse y publicarse. */
data class NewReportDraft(
    val title: String,
    val description: String,
    val category: IncidentCategory?,
    val location: GeoLocation?,
    /** Referencia a la foto elegida (cámara o galería). La capa data sabe cómo leerla. */
    val photoReference: String?,
)
