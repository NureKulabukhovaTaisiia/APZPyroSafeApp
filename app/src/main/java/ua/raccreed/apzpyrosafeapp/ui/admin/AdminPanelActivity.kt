package ua.raccreed.apzpyrosafeapp.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAdminPanelBinding
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity
import ua.raccreed.apzpyrosafeapp.ui.user.WeeklyReportActivity
import ua.raccreed.apzpyrosafeapp.utils.SessionManager
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminPanelActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminPanelBinding
    private val session by lazy { SessionManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminPanelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }

        binding.tvAdminUsername.text = session.getUsername()
        binding.tvAdminEmail.text = session.getEmail()

        binding.btnAdminHome.setOnClickWithFeedback {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        val span = if (resources.configuration.screenWidthDp >= 600) 2 else 1
        binding.rvDashboard.layoutManager = GridLayoutManager(this, span)
        binding.rvDashboard.setHasFixedSize(true)

        val modules = listOf(
            AdminDashboardItem(
                "Зони",
                "Створення, редагування, видалення зон",
                "ЗН",
                AdminZonesActivity::class.java
            ),
            AdminDashboardItem(
                "Сенсори",
                "Управління сенсорами та прив’язка до зон",
                "СН",
                AdminSensorsActivity::class.java
            ),
            AdminDashboardItem(
                "Сценарії",
                "Правила реагування системи",
                "СЦ",
                AdminScenariosActivity::class.java
            ),
            AdminDashboardItem(
                "Івенти",
                "Події, статуси, вирішення",
                "ІВ",
                AdminEventsActivity::class.java
            ),
            AdminDashboardItem(
                "Користувачі",
                "Облікові записи та ролі",
                "КЛ",
                AdminUsersActivity::class.java
            ),
            AdminDashboardItem(
                "Звіт за тиждень",
                "Генерація текстового звіту",
                "ЗВ",
                WeeklyReportActivity::class.java
            )
        )
        binding.rvDashboard.adapter = AdminDashboardAdapter(modules)
    }
}
