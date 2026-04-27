package ua.raccreed.apzpyrosafeapp.ui.auth


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ua.raccreed.apzpyrosafeapp.data.model.LoginResponse
import ua.raccreed.apzpyrosafeapp.data.model.RegisterResponse
import ua.raccreed.apzpyrosafeapp.data.network.ApiService
import ua.raccreed.apzpyrosafeapp.data.network.RetrofitClient
import ua.raccreed.apzpyrosafeapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

sealed class AuthState<out T> {
    object Loading : AuthState<Nothing>()
    data class Success<T>(val data: T) : AuthState<T>()
    data class Error(val message: String) : AuthState<Nothing>()
}

class AuthViewModel : ViewModel() {

    private val api = RetrofitClient.instance.create(ApiService::class.java)
    private val repository = AuthRepository(api)

    private val _loginState = MutableLiveData<AuthState<LoginResponse>>()
    val loginState: LiveData<AuthState<LoginResponse>> = _loginState

    private val _registerState = MutableLiveData<AuthState<RegisterResponse>>()
    val registerState: LiveData<AuthState<RegisterResponse>> = _registerState

    fun login(email: String, password: String) {
        _loginState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = repository.login(email, password)
                if (response.isSuccessful && response.body() != null) {
                    _loginState.value = AuthState.Success(response.body()!!)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Невірний email або пароль"
                    _loginState.value = AuthState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _loginState.value = AuthState.Error("Немає з'єднання з сервером")
            }
        }
    }

    fun register(username: String, email: String, phone: String, password: String) {
        _registerState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = repository.register(username, email, phone, password)
                if (response.isSuccessful) {
                    _registerState.value = AuthState.Success(response.body()!!)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Помилка реєстрації"
                    _registerState.value = AuthState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _registerState.value = AuthState.Error("Немає з'єднання з сервером")
            }
        }
    }
}