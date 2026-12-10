package com.nattwoo.alertavecinal.domain.repository

import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.domain.model.User
import kotlinx.coroutines.flow.Flow

interface IncidentRepository {
    /** Reportes dentro del radio. Emite lo guardado localmente y se actualiza en tiempo real. */
    fun observeNearby(center: GeoLocation, radiusKm: Double): Flow<List<IncidentReport>>

    fun observeIncident(id: String): Flow<IncidentReport?>

    /** Guarda el reporte en la cola local y trata de subirlo de inmediato. */
    suspend fun createReport(draft: NewReportDraft, author: User): SubmissionResult

    /** Registra el voto del usuario y, si se alcanza el umbral, pasa el reporte a En revisión. */
    suspend fun confirmIncident(incidentId: String, userId: String, reviewThreshold: Int)

    suspend fun updateStatus(incidentId: String, status: IncidentStatus)

    /** Cambia el texto y la categoría de un reporte (la foto y la ubicación no se editan). */
    suspend fun updateReport(incidentId: String, title: String, description: String, category: IncidentCategory)

    /** Borra el reporte de la nube, su foto y la copia local. */
    suspend fun deleteReport(incident: IncidentReport)

    /** Sube los reportes que quedaron en cola. Regresa cuántos se enviaron. */
    suspend fun syncPendingReports(): Int

    fun observePendingCount(): Flow<Int>
}
