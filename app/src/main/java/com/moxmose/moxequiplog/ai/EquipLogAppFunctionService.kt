package com.moxmose.moxequiplog.ai

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.moxmose.moxequiplog.data.local.MaintenanceLog
import com.moxmose.moxequiplog.data.local.MaintenanceLogDao
import com.moxmose.moxequiplog.data.local.EquipmentDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Parameters for creating a maintenance log.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class CreateMaintenanceLogParams(
    /** The ID of the equipment being maintained. */
    val equipmentId: Int,
    /** The ID of the operation type performed. */
    val operationTypeId: Int,
    /** The numerical value or reading at the time of maintenance. */
    val value: Double?,
    /** The monetary cost incurred. */
    val cost: Double?,
    /** Additional notes or comments. */
    val notes: String?
)

/**
 * Result of creating a maintenance log.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class MaintenanceLogResult(
    /** The ID of the created log. */
    val logId: Long,
    /** Confirmation message. */
    val message: String
)

@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "EquipLogAppFunctionService",
    appFunctionXmlFileName = "equip_log_app_function_service",
)
abstract class BaseEquipLogAppFunctionService : AppFunctionService(), KoinComponent {
    private val maintenanceLogDao: MaintenanceLogDao by inject()
    private val equipmentDao: EquipmentDao by inject()

    /**
     * Creates a maintenance log using [params].
     *
     * @param params The parameters describing the maintenance log to create.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun createMaintenanceLog(
        params: CreateMaintenanceLogParams
    ): MaintenanceLogResult = withContext(Dispatchers.IO) {
        val equipment = equipmentDao.getEquipmentByIdOneShot(params.equipmentId)
            ?: throw AppFunctionElementNotFoundException("Equipment not found for ID = ${params.equipmentId}")

        if (params.value != null && params.value < 0.0) {
            throw AppFunctionInvalidArgumentException("Maintenance value cannot be negative.")
        }

        val log = MaintenanceLog(
            equipmentId = params.equipmentId,
            operationTypeId = params.operationTypeId,
            date = System.currentTimeMillis(),
            value = params.value,
            cost = params.cost,
            notes = params.notes
        )

        val logId = maintenanceLogDao.insertLog(log)

        MaintenanceLogResult(
            logId = logId,
            message = "Successfully created maintenance log for equipment ${equipment.description}"
        )
    }
}
