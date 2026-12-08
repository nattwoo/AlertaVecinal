package com.nattwoo.alertavecinal.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.nattwoo.alertavecinal.domain.location.LocationTracker
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Implementación de LocationTracker con FusedLocationProviderClient. */
@Singleton
class FusedLocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: FusedLocationProviderClient,
) : LocationTracker {

    @SuppressLint("MissingPermission") // Se revisa el permiso justo antes.
    override suspend fun getCurrentLocation(): GeoLocation? {
        val fine = context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = context.hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (!fine && !coarse) return null

        val manager = context.getSystemService(LocationManager::class.java)
        val enabled = manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        if (!enabled) return null

        return try {
            val priority = if (fine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            val location = client.getCurrentLocation(priority, CancellationTokenSource().token).await()
                ?: client.lastLocation.await()
            location?.let { GeoLocation(it.latitude, it.longitude) }
        } catch (e: SecurityException) {
            null
        }
    }

    private fun Context.hasPermission(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}
