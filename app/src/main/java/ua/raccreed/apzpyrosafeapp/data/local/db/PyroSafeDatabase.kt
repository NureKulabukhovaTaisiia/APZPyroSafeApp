package ua.raccreed.apzpyrosafeapp.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ua.raccreed.apzpyrosafeapp.data.local.db.dao.EventDao
import ua.raccreed.apzpyrosafeapp.data.local.db.dao.ScenarioDao
import ua.raccreed.apzpyrosafeapp.data.local.db.dao.SensorDao
import ua.raccreed.apzpyrosafeapp.data.local.db.dao.UserDao
import ua.raccreed.apzpyrosafeapp.data.local.db.dao.ZoneDao
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.EventEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ScenarioEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.SensorEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.UserEntity
import ua.raccreed.apzpyrosafeapp.data.local.db.entity.ZoneEntity

@Database(
    entities = [
        ZoneEntity::class,
        SensorEntity::class,
        ScenarioEntity::class,
        EventEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PyroSafeDatabase : RoomDatabase() {

    abstract fun zoneDao(): ZoneDao
    abstract fun sensorDao(): SensorDao
    abstract fun scenarioDao(): ScenarioDao
    abstract fun eventDao(): EventDao
    abstract fun userDao(): UserDao
}
