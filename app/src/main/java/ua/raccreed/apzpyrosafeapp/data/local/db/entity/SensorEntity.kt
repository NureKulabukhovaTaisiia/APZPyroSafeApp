package ua.raccreed.apzpyrosafeapp.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sensors",
    indices = [Index(value = ["zone_id"])]
)
data class SensorEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "sensor_name") val sensorName: String?,
    @ColumnInfo(name = "sensor_value") val sensorValue: String?,
    @ColumnInfo(name = "sensor_type") val sensorType: String?,
    val status: String?,
    /** Відповідає zoneID у API; логічний зв’язок із `zones.id` (без жорсткого FK для офлайн-синку). */
    @ColumnInfo(name = "zone_id") val zoneId: Int?
)
