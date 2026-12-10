package com.nattwoo.alertavecinal.domain.model

sealed class AuthError(message: String) : Exception(message) {
    data object InvalidEmail : AuthError("Correo electrónico no válido")
    data object WeakPassword : AuthError("La contraseña debe tener al menos ${IncidentRules.PASSWORD_MIN} caracteres")
    data object NotAuthenticated : AuthError("Inicia sesión para continuar")
}

sealed class ReportError(message: String) : Exception(message) {
    data object InvalidTitle : ReportError(
        "El título debe tener entre ${IncidentRules.TITLE_MIN} y ${IncidentRules.TITLE_MAX} caracteres",
    )
    data object InvalidDescription : ReportError(
        "La descripción debe tener entre ${IncidentRules.DESCRIPTION_MIN} y ${IncidentRules.DESCRIPTION_MAX} caracteres",
    )
    data object MissingCategory : ReportError("Elige una categoría")
    data object MissingLocation : ReportError("No se pudo obtener tu ubicación")
    data object MissingPhoto : ReportError("Agrega una foto como evidencia")
}

sealed class ConfirmError(message: String) : Exception(message) {
    data object OwnReport : ConfirmError("No puedes confirmar tu propio reporte")
    data object AlreadyConfirmed : ConfirmError("Ya confirmaste este reporte")
    data object AlreadyResolved : ConfirmError("Este reporte ya está resuelto")
}

sealed class EditError(message: String) : Exception(message) {
    data object NotAuthor : EditError("Solo quien creó el reporte puede modificarlo o eliminarlo")
    data object NotEditable : EditError("Solo se puede editar mientras el reporte está Pendiente")
}

sealed class StatusError(message: String) : Exception(message) {
    data object NotAuthor : StatusError("Solo quien creó el reporte puede cambiar su estado")
    data object InvalidTransition : StatusError("El estado solo puede avanzar")
}
