package com.nattwoo.alertavecinal.data.remote

import com.firebase.geofire.GeoFireUtils
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.nattwoo.alertavecinal.data.remote.dto.IncidentDto
import com.nattwoo.alertavecinal.domain.model.ConfirmError
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import com.firebase.geofire.GeoLocation as GeoFireLocation

/** Acceso a Firestore. Solo habla en DTOs; el repositorio se encarga del dominio. */
@Singleton
class FirestoreIncidentDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    private val incidents get() = firestore.collection(COLLECTION)

    /**
     * Escucha en tiempo real los reportes dentro del radio. Firestore no tiene consultas por distancia,
     * así que se divide el área en rangos de geohash (GeoFire) y se une el resultado de cada uno.
     */
    fun observeNearby(center: GeoLocation, radiusKm: Double): Flow<List<IncidentDto>> = callbackFlow {
        val bounds = GeoFireUtils.getGeoHashQueryBounds(
            GeoFireLocation(center.latitude, center.longitude),
            radiusKm * 1000,
        )
        val resultsByBound = MutableList(bounds.size) { emptyList<IncidentDto>() }
        val registrations: List<ListenerRegistration> = bounds.mapIndexed { index, bound ->
            incidents.orderBy("geohash")
                .startAt(bound.startHash)
                .endAt(bound.endHash)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    resultsByBound[index] = snapshot?.toObjects(IncidentDto::class.java).orEmpty()
                    trySend(resultsByBound.flatten().distinctBy { it.id })
                }
        }
        awaitClose { registrations.forEach { it.remove() } }
    }

    fun observeIncident(id: String): Flow<IncidentDto?> = callbackFlow {
        val registration = incidents.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(IncidentDto::class.java))
        }
        awaitClose { registration.remove() }
    }


    suspend fun createIncident(dto: IncidentDto) {
        val withHash = dto.copy(
            geohash = GeoFireUtils.getGeoHashForLocation(GeoFireLocation(dto.latitude, dto.longitude)),
        )
        incidents.document(dto.id).set(withHash).await()
    }

    /** Transacción: agrega el voto y, si se alcanza el umbral, pasa el reporte a En revisión. */
    suspend fun confirmIncident(incidentId: String, userId: String, reviewThreshold: Int) {
        val docRef = incidents.document(incidentId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val current = snapshot.toObject(IncidentDto::class.java)
                ?: throw IllegalStateException("El reporte ya no existe")
            if (userId in current.confirmedBy) throw ConfirmError.AlreadyConfirmed

            val updates = mutableMapOf<String, Any>("confirmedBy" to FieldValue.arrayUnion(userId))
            val newCount = current.confirmedBy.size + 1
            if (current.status == IncidentStatus.PENDING.name && newCount >= reviewThreshold) {
                updates["status"] = IncidentStatus.IN_REVIEW.name
            }
            transaction.update(docRef, updates)
        }.await()
    }

    suspend fun updateStatus(incidentId: String, status: IncidentStatus) {
        incidents.document(incidentId).update("status", status.name).await()
    }

    private companion object {
        const val COLLECTION = "incidents"
    }
}
