package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.UserPreferences
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import com.nattwoo.alertavecinal.fakes.FakePreferencesRepository
import com.nattwoo.alertavecinal.fakes.incident
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetNearbyIncidentsUseCaseTest {

    private val center = GeoLocation(17.0606, -96.7253)

    // 0.01° de latitud ≈ 1.1 km
    private val near = incident("cerca", location = GeoLocation(17.0616, -96.7253))
    private val middle = incident("medio", category = IncidentCategory.GARBAGE, location = GeoLocation(17.0700, -96.7253))
    private val far = incident("lejos", location = GeoLocation(17.1200, -96.7253))

    @Test
    fun `filtra por radio y ordena del mas cercano al mas lejano`() = runTest {
        val useCase = GetNearbyIncidentsUseCase(
            FakeIncidentRepository(listOf(far, middle, near)),
            FakePreferencesRepository(UserPreferences.DEFAULT.copy(radiusKm = 2)),
        )

        val result = useCase(center).first()

        assertEquals(listOf("cerca", "medio"), result.map { it.id })
    }

    @Test
    fun `respeta las categorias ocultas en ajustes`() = runTest {
        val prefs = UserPreferences.DEFAULT.copy(radiusKm = 10, visibleCategories = setOf(IncidentCategory.GARBAGE))
        val useCase = GetNearbyIncidentsUseCase(FakeIncidentRepository(listOf(near, middle, far)), FakePreferencesRepository(prefs))

        val result = useCase(center).first()

        assertEquals(listOf("medio"), result.map { it.id })
    }

    @Test
    fun `oculta los resueltos salvo que se activen en ajustes`() = runTest {
        val resolved = incident("resuelto", status = IncidentStatus.RESOLVED, location = GeoLocation(17.0610, -96.7253))
        val incidents = FakeIncidentRepository(listOf(near, resolved))
        val prefs = FakePreferencesRepository(UserPreferences.DEFAULT.copy(radiusKm = 10))
        val useCase = GetNearbyIncidentsUseCase(incidents, prefs)

        assertEquals(listOf("cerca"), useCase(center).first().map { it.id })

        prefs.setShowResolved(true)
        assertEquals(setOf("cerca", "resuelto"), useCase(center).first().map { it.id }.toSet())
    }

    @Test
    fun `aplica el filtro de categoria elegido en el mapa`() = runTest {
        val useCase = GetNearbyIncidentsUseCase(
            FakeIncidentRepository(listOf(near, middle)),
            FakePreferencesRepository(UserPreferences.DEFAULT.copy(radiusKm = 10)),
        )

        val result = useCase(center, categoryFilter = IncidentCategory.POTHOLE).first()

        assertEquals(listOf("cerca"), result.map { it.id })
    }
}
