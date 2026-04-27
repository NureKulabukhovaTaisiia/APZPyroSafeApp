package ua.raccreed.apzpyrosafeapp.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val username: String?,
    val email: String?,
    val phone: String?,
    @ColumnInfo(name = "user_role") val userRole: Boolean?
)
