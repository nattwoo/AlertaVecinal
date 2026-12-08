package com.nattwoo.alertavecinal

import android.app.Application
import com.nattwoo.alertavecinal.data.sync.ReportSyncManager
import com.nattwoo.alertavecinal.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

@HiltAndroidApp
class AlertaVecinalApp : Application() {

    @Inject lateinit var syncManager: ReportSyncManager

    @Inject @field:ApplicationScope lateinit var appScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        syncManager.start(appScope)
    }
}
