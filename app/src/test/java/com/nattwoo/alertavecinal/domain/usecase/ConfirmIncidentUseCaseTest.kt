package com.nattwoo.alertavecinal.domain.usecase

import com.nattwoo.alertavecinal.domain.model.ConfirmError
import com.nattwoo.alertavecinal.domain.model.IncidentRules
import com.nattwoo.alertavecinal.domain.model.IncidentStatus
import com.nattwoo.alertavecinal.fakes.FakeAuthRepository
import com.nattwoo.alertavecinal.fakes.FakeIncidentRepository
import com.nattwoo.alertavecinal.fakes.TEST_USER
import com.nattwoo.alertavecinal.fakes.incident
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfirmIncidentUseCaseTest {

    private val incidents = FakeIncidentRepository()
    private val useCase = ConfirmIncidentUseCase(incidents, FakeAuthRepository())

    @Test
    fun `un vecino puede confirmar un reporte ajeno`() = runTest {
        val result = useCase(incident("r1"))

        assertTrue(result.isSuccess)
        assertEquals(Triple("r1", TEST_USER.uid, IncidentRules.REVIEW_THRESHOLD), incidents.confirmations.single())
    }

    @Test
    fun `no se puede confirmar el propio reporte`() = runTest {
        val result = useCase(incident("r1", authorId = TEST_USER.uid))

        assertEquals(ConfirmError.OwnReport, result.exceptionOrNull())
        assertTrue(incidents.confirmations.isEmpty())
    }

    @Test
    fun `solo se permite un voto por usuario`() = runTest {
        val result = useCase(incident("r1", confirmedBy = setOf(TEST_USER.uid)))

        assertEquals(ConfirmError.AlreadyConfirmed, result.exceptionOrNull())
    }

    @Test
    fun `un reporte resuelto ya no recibe confirmaciones`() = runTest {
        val result = useCase(incident("r1", status = IncidentStatus.RESOLVED))

        assertEquals(ConfirmError.AlreadyResolved, result.exceptionOrNull())
    }
}
