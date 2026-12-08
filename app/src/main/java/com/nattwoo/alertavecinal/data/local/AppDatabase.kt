package com.nattwoo.alertavecinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nattwoo.alertavecinal.data.local.dao.IncidentDao
import com.nattwoo.alertavecinal.data.local.entity.IncidentEntity

@Database(entities = [IncidentEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidentDao(): IncidentDao

    companion object {
        const val NAME = "alerta_vecinal.db"
    }
}
