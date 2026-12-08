package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.AuthError
import com.nattwoo.alertavecinal.domain.model.GeoLocation
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.NewReportDraft
import com.nattwoo.alertavecinal.domain.model.ReportError
import com.nattwoo.alertavecinal.domain.model.SubmissionResult
import com.nattwoo.alertavecinal.fakes.FakeAuthRepository
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CreateReportUseCaseTest {

    private lateinit var incidents: FakeIncidentRepository
    private lateinit var useCase: CreateReportUseCase

    private val validDraft = NewReportDraft(
        title = "  Bache en Av. Juárez  ",
        description = "Bache profundo frente a la papelería",
        category = IncidentCategory.POTHOLE,
        location = GeoLocation(17.06, -96.72),
        photoReference = "content://foto/1",
    )

    @Before
    fun setUp() {
        incidents = FakeIncidentRepository()
        useCase = CreateReportUseCase(incidents, FakeAuthRepository())
    }

    @Test
    fun `un borrador valido se publica con el texto limpio`() = runTest {
        val result = useCase(validDraft)

        assertEquals(SubmissionResult.SYNCED, result.getOrNull())
        assertEquals("Bache en Av. Juárez", incidents.createdDrafts.single().title)
    }

    @Test
    fun `sin conexion el reporte queda en cola`() = runTest {
        incidents.submissionResult = SubmissionResult.QUEUED

        assertEquals(SubmissionResult.QUEUED, useCase(validDraft).getOrNull())
    }

    @Test
    fun `un titulo muy corto se rechaza`() = runTest {
        val result = useCase(validDraft.copy(title = "Bach"))

        assertEquals(ReportError.InvalidTitle, result.exceptionOrNull())
        assertTrue(incidents.createdDrafts.isEmpty())
    }

    @Test
    fun `sin foto no se puede publicar`() = runTest {
        val result = useCase(validDraft.copy(photoReference = null))

        assertEquals(ReportError.MissingPhoto, result.exceptionOrNull())
    }

    @Test
    fun `sin ubicacion no se puede publicar`() = runTest {
        val result = useCase(validDraft.copy(location = null))

        assertEquals(ReportError.MissingLocation, result.exceptionOrNull())
    }

    @Test
    fun `sin sesion iniciada se pide iniciar sesion`() = runTest {
        val anonymous = CreateReportUseCase(incidents, FakeAuthRepository(user = null))

        assertEquals(AuthError.NotAuthenticated, anonymous(validDraft).exceptionOrNull())
    }
}
