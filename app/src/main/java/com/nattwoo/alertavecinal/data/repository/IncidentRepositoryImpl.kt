package com.nattwoo.alertavecinal.data.repository

import com.nattwoo.alertavecinal.data.image.ImageCompressor
import com.nattwoo.alertavecinal.data.local.dao.IncidentDao
import com.nattwoo.alertavecinal.data.local.entity.IncidentEntity
import com.nattwoo.alertavecinal.data.mapper.toDomain
import com.nattwoo.alertavecinal.data.mapper.toDto
import com.nattwoo.alertavecinal.data.mapper.toEntity
import com.nattwoo.alertavecinal.data.mapper.toPendingEntity
import com.nattwoo.alertavecinal.data.remote.FirestoreIncidentDataSource
import com.nattwoo.alertavecinal.data.remote.FirebaseStorageDataSource
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.domain.model.User
import com.nattwoo.alertavecinal.domain.network.NetworkMonitor
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.cos

class NoConnectionException : Exception("Necesitas conexión a internet para hacer esto")

/**
 * Persistencia híbrida: Firestore (datos), Cloud Storage (fotos) y Room (caché y cola).
 * Room es la única fuente de verdad para la UI:
 * lo que llega de Firestore se guarda primero en Room y de ahí se muestra.
 * Así el mapa funciona igual con o sin conexión.
 */
@Singleton
class IncidentRepositoryImpl @Inject constructor(
    private val dao: IncidentDao,
    private val remote: FirestoreIncidentDataSource,
    private val photoStorage: FirebaseStorageDataSource,
    private val imageCompressor: ImageCompressor,
    private val networkMonitor: NetworkMonitor,
) : IncidentRepository {

    private val syncMutex = Mutex()

    override fun observeNearby(center: GeoLocation, radiusKm: Double): Flow<List<IncidentReport>> = channelFlow {
        // 1. En segundo plano: escuchar Firestore y actualizar la caché.
        launch {
            remote.observeNearby(center, radiusKm)
                .catch { /* Sin conexión o sin permiso: seguimos con la caché local. */ }
                .collect { snapshot ->
                    dao.upsertAll(snapshot.incidents.map { it.toEntity() })
                    if (snapshot.removedIds.isNotEmpty()) dao.deleteSyncedByIds(snapshot.removedIds.toList())
                }
        }
        // 2. La UI siempre lee de Room.
        val box = boundingBox(center, radiusKm)
        dao.observeInBounds(box.minLat, box.maxLat, box.minLng, box.maxLng)
            .map { entities -> entities.map { it.toDomain() } }
            .collect { send(it) }
    }

    override fun observeIncident(id: String): Flow<IncidentReport?> = channelFlow {
        launch {
            remote.observeIncident(id)
                .catch { }
                .collect { snapshot ->
                    val local = dao.getById(id)
                    // No pisar ni borrar un reporte que sigue en cola local.
                    if (local?.pendingSync == true) return@collect
                    val dto = snapshot.incident
                    when {
                        dto != null -> dao.upsert(dto.toEntity())
                        // El servidor confirma que ya no existe: alguien lo eliminó.
                        snapshot.confirmedByServer && local != null -> dao.deleteById(id)
                    }
                }
        }
        dao.observeById(id).map { it?.toDomain() }.collect { send(it) }
    }

    override suspend fun createReport(draft: NewReportDraft, author: User): SubmissionResult {
        val id = UUID.randomUUID().toString()
        val photo = imageCompressor.compress(requireNotNull(draft.photoReference), id)
        val entity = draft.toPendingEntity(id, author, photo.absolutePath, System.currentTimeMillis())

        // Primero se guarda en la cola local: si algo falla, el reporte no se pierde.
        dao.upsert(entity)

        if (!networkMonitor.isOnline.first()) return SubmissionResult.QUEUED
        return if (runCatching { upload(entity) }.isSuccess) SubmissionResult.SYNCED else SubmissionResult.QUEUED
    }

    override suspend fun confirmIncident(incidentId: String, userId: String, reviewThreshold: Int) {
        ensureOnline()
        withTimeout(NETWORK_TIMEOUT_MS) { remote.confirmIncident(incidentId, userId, reviewThreshold) }
    }

    override suspend fun updateStatus(incidentId: String, status: IncidentStatus) {
        ensureOnline()
        withTimeout(NETWORK_TIMEOUT_MS) { remote.updateStatus(incidentId, status) }
    }

    override suspend fun updateReport(
        incidentId: String,
        title: String,
        description: String,
        category: IncidentCategory,
    ) {
        val local = dao.getById(incidentId)
        // Un reporte en cola solo existe en el teléfono: se corrige ahí y se sube ya corregido.
        if (local?.pendingSync != true) {
            ensureOnline()
            withTimeout(NETWORK_TIMEOUT_MS) { remote.updateReport(incidentId, title, description, category.name) }
        }
        dao.updateTexts(incidentId, title, description, category.name)
    }

    override suspend fun deleteReport(incident: IncidentReport) {
        val local = dao.getById(incident.id)
        if (local?.pendingSync != true) {
            ensureOnline()
            withTimeout(NETWORK_TIMEOUT_MS) { remote.deleteIncident(incident.id) }
            photoStorage.deletePhoto(incident.authorId, incident.id)
        }
        dao.deleteById(incident.id)
        local?.localPhotoPath?.let { File(it).delete() }
    }

    override suspend fun syncPendingReports(): Int = syncMutex.withLock {
        if (!networkMonitor.isOnline.first()) return 0
        dao.getPending().count { runCatching { upload(it) }.isSuccess }
    }

    override fun observePendingCount(): Flow<Int> = dao.observePendingCount()

    private suspend fun upload(entity: IncidentEntity) = withTimeout(UPLOAD_TIMEOUT_MS) {
        val file = File(requireNotNull(entity.localPhotoPath))
        val url = photoStorage.uploadPhoto(entity.authorId, entity.id, file)
        remote.createIncident(entity.toDto(url))
        dao.markSynced(entity.id, url)
    }

    private suspend fun ensureOnline() {
        if (!networkMonitor.isOnline.first()) throw NoConnectionException()
    }

    private data class Box(val minLat: Double, val maxLat: Double, val minLng: Double, val maxLng: Double)

    /** Recuadro aproximado que contiene el círculo del radio (1° de latitud ≈ 111 km). */
    private fun boundingBox(center: GeoLocation, radiusKm: Double): Box {
        val dLat = radiusKm / KM_PER_DEGREE
        val dLng = radiusKm / (KM_PER_DEGREE * cos(Math.toRadians(center.latitude)).coerceAtLeast(0.01))
        return Box(center.latitude - dLat, center.latitude + dLat, center.longitude - dLng, center.longitude + dLng)
    }

    private companion object {
        const val KM_PER_DEGREE = 111.32
        const val NETWORK_TIMEOUT_MS = 15_000L
        const val UPLOAD_TIMEOUT_MS = 45_000L
    }
}
