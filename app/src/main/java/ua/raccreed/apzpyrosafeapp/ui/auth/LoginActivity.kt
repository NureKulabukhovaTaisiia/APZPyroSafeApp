package ua.raccreed.apzpyrosafeapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import ua.raccreed.apzpyrosafeapp.databinding.ActivityLoginBinding
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity
import ua.raccreed.apzpyrosafeapp.utils.SessionManager
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Якщо вже залогінений — йдемо на головну
        if (sessionManager.isLoggedIn()) {
            goToHome()
            return
        }

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickWithFeedback {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showError("Введіть email та пароль")
                return@setOnClickWithFeedback
            }

            viewModel.login(email, password)
        }

        binding.btnGoRegister.setOnClickWithFeedback {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupObservers() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.tvError.visibility = View.GONE
                }
                is AuthState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true

                    val user = state.data.user
                    if (user != null) {
                        sessionManager.saveUser(
                            user.id,
                            user.username,
                            user.email,
                            user.userRole
                        )
                        goToHome()
                    }
                }
                is AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    showError(state.message)
                }
            }
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    private fun goToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}