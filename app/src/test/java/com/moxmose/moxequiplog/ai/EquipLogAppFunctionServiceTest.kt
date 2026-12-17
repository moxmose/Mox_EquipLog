package com.moxmose.moxequiplog.ai

import android.os.CancellationSignal
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.ExecuteAppFunctionRequest
import androidx.appfunctions.ExecuteAppFunctionResponse
import androidx.appfunctions.metadata.AppFunctionMetadata
import com.moxmose.moxequiplog.data.local.Equipment
import com.moxmose.moxequiplog.data.local.EquipmentDao
import com.moxmose.moxequiplog.data.local.MaintenanceLogDao
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.function.Consumer
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class EquipLogAppFunctionServiceTest {

    private lateinit var maintenanceLogDao: MaintenanceLogDao
    private lateinit var equipmentDao: EquipmentDao
    private lateinit var service: BaseEquipLogAppFunctionService

    @Before
    fun setup() {
        try { stopKoin() } catch (_: Exception) {}
        maintenanceLogDao = mockk(relaxed = true)
        equipmentDao = mockk(relaxed = true)

        startKoin {
            modules(
                module {
                    single { maintenanceLogDao }
                    single { equipmentDao }
                }
            )
        }

        service = object : BaseEquipLogAppFunctionService() {
            override fun onExecuteFunction(
                request: ExecuteAppFunctionRequest,
                metadata: AppFunctionMetadata,
                cancellationSignal: CancellationSignal,
                callback: Consumer<ExecuteAppFunctionResponse>
            ) {
                // No-op for unit testing
            }
        }
    }

    @After
    fun tearDown() {
        try { stopKoin() } catch (_: Exception) {}
    }

    @Test
    fun createMaintenanceLog_withValidParams_succeeds() = runTest {
        val equipment = Equipment(id = 1, description = "Excavator", iconIdentifier = "build", sectionId = 1)
        coEvery { equipmentDao.getEquipmentByIdOneShot(1) } returns equipment
        coEvery { maintenanceLogDao.insertLog(any()) } returns 10L

        val params = CreateMaintenanceLogParams(
            equipmentId = 1,
            operationTypeId = 2,
            value = 150.0,
            cost = 45.0,
            notes = "Routine check"
        )

        val result = service.createMaintenanceLog(params)

        assertEquals(10L, result.logId)
        assertTrue(result.message.contains("Excavator"))
        coVerify { maintenanceLogDao.insertLog(any()) }
    }

    @Test
    fun createMaintenanceLog_whenEquipmentNotFound_throwsException() = runTest {
        coEvery { equipmentDao.getEquipmentByIdOneShot(99) } returns null

        val params = CreateMaintenanceLogParams(
            equipmentId = 99,
            operationTypeId = 2,
            value = 150.0,
            cost = 45.0,
            notes = null
        )

        assertFailsWith<AppFunctionElementNotFoundException> {
            service.createMaintenanceLog(params)
        }
    }

    @Test
    fun createMaintenanceLog_whenValueIsNegative_throwsException() = runTest {
        val equipment = Equipment(id = 1, description = "Excavator", iconIdentifier = "build", sectionId = 1)
        coEvery { equipmentDao.getEquipmentByIdOneShot(1) } returns equipment

        val params = CreateMaintenanceLogParams(
            equipmentId = 1,
            operationTypeId = 2,
            value = -10.0,
            cost = 45.0,
            notes = null
        )

        assertFailsWith<AppFunctionInvalidArgumentException> {
            service.createMaintenanceLog(params)
        }
    }
}
