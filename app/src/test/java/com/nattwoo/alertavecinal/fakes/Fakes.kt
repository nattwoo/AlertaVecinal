package com.nattwoo.alertavecinal.fakes

import com.nattwoo.alertavecinal.domain.model.AppTheme
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentReport
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.domain.model.User
import com.nattwoo.alertavecinal.domain.model.UserPreferences
import com.nattwoo.alertavecinal.domain.repository.AuthRepository
import com.nattwoo.alertavecinal.domain.repository.IncidentRepository
import com.nattwoo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Dobles de prueba en memoria: permiten probar el dominio sin Firebase ni Room. */

val TEST_USER = User(uid = "user-1", email = "natt@correo.com", displayName = "natt")

fun incident(
    id: String,
    category: IncidentCategory = IncidentCategory.POTHOLE,
    status: IncidentStatus = IncidentStatus.PENDING,
    location: GeoLocation = GeoLocation(17.0606, -96.7253),
    authorId: String = "otro-usuario",
    confirmedBy: Set<String> = emptySet(),
) = IncidentReport(
    id = id,
    title = "Reporte $id",
    description = "Descripción del reporte $id",
    category = category,
    status = status,
    location = location,
    photoUrl = null,
    authorId = authorId,
    authorName = "vecino",
    createdAtMillis = 0L,
    confirmedBy = confirmedBy,
)

class FakeAuthRepository(user: User? = TEST_USER) : AuthRepository {
    private val session = MutableStateFlow(user)
    var signOutCalls = 0

    override val currentUser: Flow<User?> = session
    override fun currentUserOrNull(): User? = session.value
    override suspend fun signIn(email: String, password: String): User =
        TEST_USER.copy(email = email).also { session.value = it }
    override suspend fun signUp(email: String, password: String): User = signIn(email, password)
    override suspend fun signOut() {
        signOutCalls++
        session.value = null
    }
}

class FakeIncidentRepository(initial: List<IncidentReport> = emptyList()) : IncidentRepository {
    val incidents = MutableStateFlow(initial)
    val createdDrafts = mutableListOf<NewReportDraft>()
    val confirmations = mutableListOf<Triple<String, String, Int>>()
    var submissionResult = SubmissionResult.SYNCED
    var pending = MutableStateFlow(0)
    var syncResult = 0

    override fun observeNearby(center: GeoLocation, radiusKm: Double): Flow<List<IncidentReport>> = incidents
    override fun observeIncident(id: String): Flow<IncidentReport?> = incidents.map { list -> list.find { it.id == id } }

    override suspend fun createReport(draft: NewReportDraft, author: User): SubmissionResult {
        createdDrafts += draft
        return submissionResult
    }

    override suspend fun confirmIncident(incidentId: String, userId: String, reviewThreshold: Int) {
        confirmations += Triple(incidentId, userId, reviewThreshold)
    }

    override suspend fun updateStatus(incidentId: String, status: IncidentStatus) {
        incidents.value = incidents.value.map { if (it.id == incidentId) it.copy(status = status) else it }
    }

    val deletedIds = mutableListOf<String>()

    override suspend fun updateReport(incidentId: String, title: String, description: String, category: IncidentCategory) {
        incidents.value = incidents.value.map {
            if (it.id == incidentId) it.copy(title = title, description = description, category = category) else it
        }
    }

    override suspend fun deleteReport(incident: IncidentReport) {
        deletedIds += incident.id
        incidents.value = incidents.value.filterNot { it.id == incident.id }
    }

    override suspend fun syncPendingReports(): Int = syncResult
    override fun observePendingCount(): Flow<Int> = pending
}

class FakePreferencesRepository(initial: UserPreferences = UserPreferences.DEFAULT) : PreferencesRepository {
    private val state = MutableStateFlow(initial)
    override val preferences: Flow<UserPreferences> = state
    val current: UserPreferences get() = state.value

    override suspend fun setRadiusKm(radiusKm: Int) {
        state.value = state.value.copy(radiusKm = radiusKm)
    }

    override suspend fun setVisibleCategories(categories: Set<IncidentCategory>) {
        state.value = state.value.copy(visibleCategories = categories)
    }

    override suspend fun setTheme(theme: AppTheme) {
        state.value = state.value.copy(theme = theme)
    }

    override suspend fun setShowResolved(show: Boolean) {
        state.value = state.value.copy(showResolved = show)
    }
}
