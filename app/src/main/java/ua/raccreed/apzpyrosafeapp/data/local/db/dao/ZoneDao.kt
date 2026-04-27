package ua.raccreed.apzpyrosafeapp.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ZoneEntity

@Dao
interface ZoneDao {

    @Query("SELECT * FROM zones ORDER BY id ASC")
    suspend fun getAll(): List<ZoneEntity>

    @Query("SELECT * FROM zones WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ZoneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ZoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ZoneEntity>)

    @Delete
    suspend fun delete(item: ZoneEntity)

    @Query("DELETE FROM zones WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM zones")
    suspend fun deleteAll()
}
