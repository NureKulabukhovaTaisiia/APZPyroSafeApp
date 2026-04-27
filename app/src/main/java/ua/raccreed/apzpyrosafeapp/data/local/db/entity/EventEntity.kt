package ua.raccreed.apzpyrosafeapp.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    indices = [
        Index(value = ["sensor_id"]),
        Index(value = ["scenario_id"])
    ]
)
data class EventEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "sensor_id") val sensorId: Int?,
    @ColumnInfo(name = "scenario_id") val scenarioId: Int?,
    @ColumnInfo(name = "sensor_name") val sensorName: String?,
    @ColumnInfo(name = "scenario_name") val scenarioName: String?,
    val description: String?,
    val severity: String?,
    val status: String?,
    @ColumnInfo(name = "created_at") val createdAt: String?,
    @ColumnInfo(name = "resolved_at") val resolvedAt: String?,
    @ColumnInfo(name = "resolved_by_name") val resolvedByName: String?
)
