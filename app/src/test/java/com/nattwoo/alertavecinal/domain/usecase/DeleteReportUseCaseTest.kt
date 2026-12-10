package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.EditError
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.fakes.FakeAuthRepository
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import com.nattwoo.alertavecinal.fakes.TEST_USER
import com.nattwoo.alertavecinal.fakes.incident
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteReportUseCaseTest {

    private val incidents = FakeIncidentRepository()
    private val useCase = DeleteReportUseCase(incidents, FakeAuthRepository())

    @Test
    fun `el autor puede eliminar su reporte aunque ya este resuelto`() = runTest {
        val result = useCase(incident("r1", authorId = TEST_USER.uid, status = IncidentStatus.RESOLVED))

        assertTrue(result.isSuccess)
        assertEquals(listOf("r1"), incidents.deletedIds)
    }

    @Test
    fun `nadie puede eliminar el reporte de otro`() = runTest {
        val result = useCase(incident("r2", authorId = "otro-usuario"))

        assertEquals(EditError.NotAuthor, result.exceptionOrNull())
        assertTrue(incidents.deletedIds.isEmpty())
    }
}
