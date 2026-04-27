package ua.raccreed.apzpyrosafeapp.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scenarios")
data class ScenarioEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "scenario_type") val scenarioType: String?,
    val description: String?,
    val priority: String?,
    @ColumnInfo(name = "is_active") val isActive: Boolean?
)
