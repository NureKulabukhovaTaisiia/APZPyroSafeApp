package ua.raccreed.apzpyrosafeapp.data.repository

import ua.raccreed.apzpyrosafeapp.data.model.LoginRequest
import ua.raccreed.apzpyrosafeapp.data.model.RegisterRequest
import ua.raccreed.apzpyrosafeapp.data.network.ApiService
import retrofit2.Response

class AuthRepository(private val api: ApiService) {

    suspend fun login(email: String, password: String) =
        api.login(LoginRequest(email.trim(), password))

    suspend fun register(
        username: String,
        email: String,
        phone: String,
        password: String
    ) = api.register(RegisterRequest(username, email, phone, password))
}
