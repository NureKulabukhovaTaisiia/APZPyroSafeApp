package ua.raccreed.apzpyrosafeapp.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: UserInfo?
)

data class UserInfo(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    /** Сервер: userRole (camelCase) або UserRole (PascalCase). */
    @SerializedName(value = "userRole", alternate = ["UserRole"]) val userRole: Boolean
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val phone: String,
    val password: String,
    val userRole: Boolean = false
)

// Загальна відповідь для реєстрації
data class RegisterResponse(
    val id: Int?,
    val username: String?
)