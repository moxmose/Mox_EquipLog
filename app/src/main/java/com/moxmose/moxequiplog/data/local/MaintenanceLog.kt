package com.moxmose.moxequiplog.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable


@Entity(
    tableName = "maintenance_logs",
    foreignKeys = [
        ForeignKey(
            entity = Equipment::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = OperationType::class,
            parentColumns = ["id"],
            childColumns = ["operationTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        androidx.room.Index(value = ["equipmentId"]),
        androidx.room.Index(value = ["operationTypeId"]),
        androidx.room.Index(value = ["equipmentId", "date"]),
        androidx.room.Index(value = ["operationTypeId", "date"])
    ]
)
@Serializable
data class MaintenanceLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "equipmentId")
    val equipmentId: Int,
    @ColumnInfo(name = "operationTypeId")
    val operationTypeId: Int,
    val notes: String? = null,
    val value: Double? = null,
    val date: Long,
    @ColumnInfo(defaultValue = "false")
    val dismissed: Boolean = false,
    val color: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    
    // Nuovi campi per gestione costi e manutenzione non pianificata
    val cost: Double? = null,
    @ColumnInfo(defaultValue = "false")
    val isUnplanned: Boolean = false,

    // Nuovi campi per gestione UoM accumulata
    @ColumnInfo(defaultValue = "0.0")
    val accumulatedValue: Double = 0.0,
    @ColumnInfo(defaultValue = "false")
    val resetAfter: Boolean = false
)

data class MaintenanceLogWithUnit(
    @Embedded val log: MaintenanceLog,
    val operationTypeUnitId: Int
)
