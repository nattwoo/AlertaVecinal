package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.EditError
import com.nattwoo.alertavecinal.domain.model.IncidentCategory
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.domain.model.ReportError
import com.nattwoo.alertavecinal.fakes.FakeAuthRepository
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import com.nattwoo.alertavecinal.fakes.TEST_USER
import com.nattwoo.alertavecinal.fakes.incident
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateReportUseCaseTest {

    private val mine = incident("r1", authorId = TEST_USER.uid)
    private val incidents = FakeIncidentRepository(listOf(mine))
    private val useCase = UpdateReportUseCase(incidents, FakeAuthRepository())

    @Test
    fun `el autor corrige su reporte pendiente con el texto limpio`() = runTest {
        val result = useCase(mine, "  Bache enorme en Juárez ", "Ya mide casi un metro de ancho", IncidentCategory.POTHOLE)

        assertTrue(result.isSuccess)
        val updated = incidents.incidents.value.single()
        assertEquals("Bache enorme en Juárez", updated.title)
        assertEquals("Ya mide casi un metro de ancho", updated.description)
    }

    @Test
    fun `nadie puede editar el reporte de otro`() = runTest {
        val ajeno = incident("r2", authorId = "otro-usuario")

        assertEquals(EditError.NotAuthor, useCase(ajeno, "Título válido", "Descripción válida", IncidentCategory.GARBAGE).exceptionOrNull())
    }

    @Test
    fun `ya en revision no se puede editar`() = runTest {
        val enRevision = mine.copy(status = IncidentStatus.IN_REVIEW)

        assertEquals(EditError.NotEditable, useCase(enRevision, "Título válido", "Descripción válida", IncidentCategory.POTHOLE).exceptionOrNull())
    }

    @Test
    fun `se validan las mismas reglas de texto que al crear`() = runTest {
        assertEquals(ReportError.InvalidTitle, useCase(mine, "Bach", "Descripción válida", IncidentCategory.POTHOLE).exceptionOrNull())
    }
}
