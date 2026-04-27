package ua.raccreed.apzpyrosafeapp.ui.auth
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import ua.raccreed.apzpyrosafeapp.databinding.ActivityRegisterBinding
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickWithFeedback {
            val username = binding.etUsername.text.toString().trim()
            val email    = binding.etEmail.text.toString().trim()
            val phone    = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("Заповніть обов'язкові поля")
                return@setOnClickWithFeedback
            }

            viewModel.register(username, email, phone, password)
        }

        binding.btnGoLogin.setOnClickWithFeedback {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegister.isEnabled = false
                    binding.tvError.visibility = View.GONE
                }
                is AuthState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    binding.tvError.text = "Реєстрація успішна! Тепер увійдіть."
                    binding.tvError.setTextColor(0xFF00FFCC.toInt())
                    binding.tvError.visibility = View.VISIBLE
                    // Через 1.5 секунди — на Login
                    binding.root.postDelayed({
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }, 1500)
                }
                is AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    showError(state.message)
                }
            }
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.setTextColor(0xFFFF5555.toInt())
        binding.tvError.visibility = View.VISIBLE
    }
}