package ua.raccreed.apzpyrosafeapp.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.SensorEntity

@Dao
interface SensorDao {

    @Query("SELECT * FROM sensors ORDER BY id ASC")
    suspend fun getAll(): List<SensorEntity>

    @Query("SELECT * FROM sensors WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): SensorEntity?

    @Query("SELECT * FROM sensors WHERE zone_id = :zoneId ORDER BY id ASC")
    suspend fun getByZoneId(zoneId: Int): List<SensorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SensorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SensorEntity>)

    @Delete
    suspend fun delete(item: SensorEntity)

    @Query("DELETE FROM sensors WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM sensors")
    suspend fun deleteAll()
}
