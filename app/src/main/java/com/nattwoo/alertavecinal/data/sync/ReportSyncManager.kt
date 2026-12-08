package com.nattwoo.alertavecinal.data.sync

import com.nattwoo.alertavecinal.domain.network.NetworkMonitor
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** Cada vez que vuelve la conexión, envía los reportes que quedaron en cola. */
@Singleton
class ReportSyncManager @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    private val incidentRepository: IncidentRepository,
) {
    fun start(scope: CoroutineScope) {
        scope.launch {
            networkMonitor.isOnline
                .filter { online -> online }
                .collect { runCatching { incidentRepository.syncPendingReports() } }
        }
    }
}
