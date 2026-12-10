package com.nattwoo.alertavecinal.di

import com.nattwoo.alertavecinal.domain.location.LocationTracker
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import com.nattwoo.alertavecinal.domain.usecase.ConfirmIncidentUseCase
import com.nattwoo.alertavecinal.domain.usecase.CreateReportUseCase
import com.nattwoo.alertavecinal.domain.usecase.DeleteReportUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetCurrentLocationUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetIncidentDetailUseCase
import com.nattwoo.alertavecinal.domain.usecase.GetNearbyIncidentsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObservePendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObservePreferencesUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObserveSessionUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignInUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignOutUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignUpUseCase
import com.nattwoo.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ToggleCategoryVisibilityUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateIncidentStatusUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateReportUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateSearchRadiusUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateShowResolvedUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateThemeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

/**
 * Los casos de uso son Kotlin puro (sin @Inject), así que se crean aquí.
 * Viven mientras viva el ViewModel que los pide.
 */
@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {
    @Provides fun signIn(auth: AuthRepository) = SignInUseCase(auth)
    @Provides fun signUp(auth: AuthRepository) = SignUpUseCase(auth)
    @Provides fun signOut(auth: AuthRepository) = SignOutUseCase(auth)
    @Provides fun observeSession(auth: AuthRepository) = ObserveSessionUseCase(auth)

    @Provides
    fun getNearbyIncidents(incidents: IncidentRepository, prefs: PreferencesRepository) =
        GetNearbyIncidentsUseCase(incidents, prefs)

    @Provides fun getIncidentDetail(incidents: IncidentRepository) = GetIncidentDetailUseCase(incidents)

    @Provides
    fun createReport(incidents: IncidentRepository, auth: AuthRepository) = CreateReportUseCase(incidents, auth)

    @Provides
    fun confirmIncident(incidents: IncidentRepository, auth: AuthRepository) = ConfirmIncidentUseCase(incidents, auth)

    @Provides
    fun updateStatus(incidents: IncidentRepository, auth: AuthRepository) = UpdateIncidentStatusUseCase(incidents, auth)

    @Provides
    fun updateReport(incidents: IncidentRepository, auth: AuthRepository) = UpdateReportUseCase(incidents, auth)

    @Provides
    fun deleteReport(incidents: IncidentRepository, auth: AuthRepository) = DeleteReportUseCase(incidents, auth)

    @Provides fun observePreferences(prefs: PreferencesRepository) = ObservePreferencesUseCase(prefs)
    @Provides fun updateRadius(prefs: PreferencesRepository) = UpdateSearchRadiusUseCase(prefs)
    @Provides fun toggleCategory(prefs: PreferencesRepository) = ToggleCategoryVisibilityUseCase(prefs)
    @Provides fun updateTheme(prefs: PreferencesRepository) = UpdateThemeUseCase(prefs)
    @Provides fun updateShowResolved(prefs: PreferencesRepository) = UpdateShowResolvedUseCase(prefs)

    @Provides fun getCurrentLocation(tracker: LocationTracker) = GetCurrentLocationUseCase(tracker)
    @Provides fun syncPending(incidents: IncidentRepository) = SyncPendingReportsUseCase(incidents)
    @Provides fun observePending(incidents: IncidentRepository) = ObservePendingReportsUseCase(incidents)
}
