package com.nattwoo.alertavecinal.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nattwoo.alertavecinal.data.local.entity.IncidentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {

    /** Reportes dentro de un recuadro de coordenadas. El filtro fino por distancia se hace en el dominio. */
    @Query(
        """
        SELECT * FROM incidents
        WHERE latitude BETWEEN :minLat AND :maxLat
          AND longitude BETWEEN :minLng AND :maxLng
        ORDER BY createdAt DESC
        """,
    )
    fun observeInBounds(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id")
    fun observeById(id: String): Flow<IncidentEntity?>

    @Query("SELECT * FROM incidents WHERE id = :id")
    suspend fun getById(id: String): IncidentEntity?

    @Upsert
    suspend fun upsert(entity: IncidentEntity)

    @Upsert
    suspend fun upsertAll(entities: List<IncidentEntity>)

    @Query("SELECT * FROM incidents WHERE pendingSync = 1 ORDER BY createdAt ASC")
    suspend fun getPending(): List<IncidentEntity>

    @Query("SELECT COUNT(*) FROM incidents WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE incidents SET pendingSync = 0, photoUrl = :photoUrl WHERE id = :id")
    suspend fun markSynced(id: String, photoUrl: String)

    @Query("UPDATE incidents SET title = :title, description = :description, category = :category WHERE id = :id")
    suspend fun updateTexts(id: String, title: String, description: String, category: String)

    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Quita de la caché los reportes que se borraron en la nube (nunca los que siguen en cola). */
    @Query("DELETE FROM incidents WHERE id IN (:ids) AND pendingSync = 0")
    suspend fun deleteSyncedByIds(ids: List<String>)
}
