package com.nattwoo.alertavecinal.presentation

import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.usecase.ObservePendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObservePreferencesUseCase
import com.nattwoo.alertavecinal.domain.usecase.ObserveSessionUseCase
import com.nattwoo.alertavecinal.domain.usecase.SignOutUseCase
import com.nattwoo.alertavecinal.domain.usecase.SyncPendingReportsUseCase
import com.nattwoo.alertavecinal.domain.usecase.ToggleCategoryVisibilityUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateSearchRadiusUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateShowResolvedUseCase
import com.nattwoo.alertavecinal.domain.usecase.UpdateThemeUseCase
import com.nattwoo.alertavecinal.fakes.FakeAuthRepository
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import com.nattwoo.alertavecinal.fakes.FakePreferencesRepository
import com.nattwoo.alertavecinal.fakes.TEST_USER
import com.nattwoo.alertavecinal.presentation.settings.SettingsUiEvent
import com.nattwoo.alertavecinal.presentation.settings.SettingsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var prefs: FakePreferencesRepository
    private lateinit var incidents: FakeIncidentRepository
    private lateinit var auth: FakeAuthRepository
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        prefs = FakePreferencesRepository()
        incidents = FakeIncidentRepository()
        auth = FakeAuthRepository()
        viewModel = SettingsViewModel(
            observePreferences = ObservePreferencesUseCase(prefs),
            observePendingReports = ObservePendingReportsUseCase(incidents),
            observeSession = ObserveSessionUseCase(auth),
            updateSearchRadius = UpdateSearchRadiusUseCase(prefs),
            toggleCategoryVisibility = ToggleCategoryVisibilityUseCase(prefs),
            updateTheme = UpdateThemeUseCase(prefs),
            updateShowResolved = UpdateShowResolvedUseCase(prefs),
            syncPendingReports = SyncPendingReportsUseCase(incidents),
            signOut = SignOutUseCase(auth),
        )
    }

    @Test
    fun `el estado refleja preferencias, cola y usuario`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        incidents.pending.value = 2

        val state = viewModel.state.value
        assertEquals(IncidentRules.DEFAULT_RADIUS_KM, state.preferences.radiusKm)
        assertEquals(2, state.pendingReports)
        assertEquals(TEST_USER.email, state.userEmail)
    }

    @Test
    fun `el radio se guarda dentro de los limites permitidos`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        viewModel.onRadiusChange(50)

        assertEquals(IncidentRules.MAX_RADIUS_KM, prefs.current.radiusKm)
        assertEquals(IncidentRules.MAX_RADIUS_KM, viewModel.state.value.preferences.radiusKm)
    }

    @Test
    fun `ocultar una categoria y cambiar el tema se persisten`() = runTest {
        viewModel.onToggleCategory(IncidentCategory.SECURITY)
        viewModel.onThemeChange(AppTheme.DARK)

        assertFalse(IncidentCategory.SECURITY in prefs.current.visibleCategories)
        assertEquals(AppTheme.DARK, prefs.current.theme)
    }

    @Test
    fun `cerrar sesion avisa a la pantalla`() = runTest {
        viewModel.onSignOut()

        assertEquals(SettingsUiEvent.SignedOut, viewModel.events.first())
        assertEquals(1, auth.signOutCalls)
    }
}
