package ua.raccreed.apzpyrosafeapp.data.local.db

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    private const val DB_NAME = "pyrosafe.db"

    @Volatile
    private var instance: PyroSafeDatabase? = null

    fun get(context: Context): PyroSafeDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                PyroSafeDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}
