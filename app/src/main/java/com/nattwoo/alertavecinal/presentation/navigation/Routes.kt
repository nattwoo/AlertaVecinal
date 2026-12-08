package com.nattwoo.alertavecinal.presentation.navigation

object Routes {
    const val LOGIN = "login"
    const val MAP = "map"
    const val NEW_REPORT = "new_report"
    const val SETTINGS = "settings"
    const val ARG_INCIDENT_ID = "incidentId"
    const val DETAIL = "detail/{$ARG_INCIDENT_ID}"

    fun detail(incidentId: String) = "detail/$incidentId"
}
