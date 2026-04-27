package ua.raccreed.apzpyrosafeapp.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ScenarioEntity

@Dao
interface ScenarioDao {

    @Query("SELECT * FROM scenarios ORDER BY id ASC")
    suspend fun getAll(): List<ScenarioEntity>

    @Query("SELECT * FROM scenarios WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ScenarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ScenarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ScenarioEntity>)

    @Delete
    suspend fun delete(item: ScenarioEntity)

    @Query("DELETE FROM scenarios WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM scenarios")
    suspend fun deleteAll()
}
