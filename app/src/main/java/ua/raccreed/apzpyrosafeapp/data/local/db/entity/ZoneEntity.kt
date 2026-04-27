package ua.raccreed.apzpyrosafeapp.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zones")
data class ZoneEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "zone_name") val zoneName: String?,
    val floor: Int?,
    val area: Double?
)
