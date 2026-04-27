package ua.raccreed.apzpyrosafeapp.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ua.raccreed.apzpyrosafeapp.ui.auth.LoginActivity
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity
import ua.raccreed.apzpyrosafeapp.utils.SessionManager

abstract class AdminBaseActivity : AppCompatActivity() {

    protected fun requireAdmin(): Boolean {
        val session = SessionManager(this)
        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return false
        }
        if (!session.isAdmin()) {
            Toast.makeText(
                this,
                "Адмін-панель доступна лише користувачам із правами адміністратора (userRole на сервері).",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return false
        }
        return true
    }
}
