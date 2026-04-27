package ua.raccreed.apzpyrosafeapp.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.EventEntity

@Dao
interface EventDao {

    @Query("SELECT * FROM events ORDER BY id DESC")
    suspend fun getAll(): List<EventEntity>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): EventEntity?

    @Query("SELECT * FROM events WHERE sensor_id = :sensorId ORDER BY id DESC")
    suspend fun getBySensorId(sensorId: Int): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EventEntity>)

    @Delete
    suspend fun delete(item: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM events")
    suspend fun deleteAll()
}
