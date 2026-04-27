package ua.raccreed.apzpyrosafeapp.ui.home

import android.content.Intent
import android.graphics.Color
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.databinding.ActivityHomeBinding
import ua.raccreed.apzpyrosafeapp.databinding.ItemSensorRowBinding
import ua.raccreed.apzpyrosafeapp.databinding.ItemZoneCardBinding
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.ui.admin.AdminPanelActivity
import ua.raccreed.apzpyrosafeapp.ui.auth.LoginActivity
import ua.raccreed.apzpyrosafeapp.ui.user.AddEventScenarioActivity
import ua.raccreed.apzpyrosafeapp.ui.user.AddZoneSensorActivity
import ua.raccreed.apzpyrosafeapp.ui.user.WeeklyReportActivity
import ua.raccreed.apzpyrosafeapp.utils.SessionManager
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val repo = PyroSafeRepository()
    private val session by lazy { SessionManager(this) }
    private val lastSensorValues = mutableMapOf<Int, Int>()
    private var alarmPlayer: MediaPlayer? = null
    private var lastAlarmAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding.tvUsername.text = session.getUsername()
        bindAdminEntry()

        binding.btnLogout.setOnClickWithFeedback {
            session.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnWeeklyReport.setOnClickWithFeedback {
            startActivity(Intent(this, WeeklyReportActivity::class.java))
        }
        binding.btnZonesSensors.setOnClickWithFeedback {
            startActivity(Intent(this, AddZoneSensorActivity::class.java))
        }
        binding.btnEvents.setOnClickWithFeedback {
            startActivity(Intent(this, AddEventScenarioActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) {
                    loadZonesAndSensors()
                    delay(3000)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized && session.isLoggedIn()) {
            bindAdminEntry()
        }
    }

    /** Кнопка адмінки лише при userRole=true у сесії (з відповіді логіну). */
    private fun bindAdminEntry() {
        if (session.isAdmin()) {
            binding.btnAdmin.visibility = View.VISIBLE
            binding.btnAdmin.setOnClickWithFeedback {
                startActivity(Intent(this, AdminPanelActivity::class.java))
            }
        } else {
            binding.btnAdmin.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        alarmPlayer?.release()
        alarmPlayer = null
        super.onDestroy()
    }

    private suspend fun loadZonesAndSensors() {
        try {
            val zones = repo.getZones()
            val sensors = repo.getSensors()
            binding.tvZonesLoading.visibility = View.GONE
            binding.progressZones.visibility = View.GONE

            binding.zonesContainer.removeAllViews()
            if (zones.isEmpty()) {
                binding.tvZonesLoading.visibility = View.VISIBLE
                binding.tvZonesLoading.text = "Немає створених зон"
                return
            }

            var hasAlarm = false
            val inflater = LayoutInflater.from(this)

            for (zone in zones) {
                val zoneSensors = sensors.filter { it.zoneID == zone.id }
                val cardBinding = ItemZoneCardBinding.inflate(inflater, binding.zonesContainer, false)
                val floor = zone.floor?.toString() ?: "?"
                val area = zone.area?.toString() ?: "?"
                cardBinding.tvZoneTitle.text =
                    "${zone.zoneName ?: "Зона"} (Поверх $floor • $area м²)"

                val firstSensorId = zoneSensors.firstOrNull()?.id
                cardBinding.root.setOnClickListener {
                    UiFeedback.playClickSound(cardBinding.root)
                    val i = Intent(this, AddEventScenarioActivity::class.java)
                    if (firstSensorId != null) i.putExtra(AddEventScenarioActivity.EXTRA_SENSOR_ID, firstSensorId)
                    startActivity(i)
                }

                for (s in zoneSensors) {
                    val row = ItemSensorRowBinding.inflate(inflater, cardBinding.sensorsContainer, false)
                    val value = s.sensorValue?.toIntOrNull() ?: 0
                    val isActive = s.status?.equals("active", ignoreCase = true) == true
                    val isAlarm = value > ALARM_THRESHOLD

                    if (isAlarm) hasAlarm = true

                    val old = lastSensorValues[s.id]
                    lastSensorValues[s.id] = value

                    row.tvSensorName.text = s.sensorName ?: "Без назви"
                    row.tvSensorType.text = s.sensorType.orEmpty()

                    row.statusDot.setBackgroundColor(
                        if (isActive) Color.parseColor("#00ff00") else Color.parseColor("#ff0000")
                    )

                    row.tvSensorValue.text = value.toString()
                    when {
                        old != null && value > old -> row.tvSensorValue.setTextColor(Color.parseColor("#ff5555"))
                        old != null && value < old -> row.tvSensorValue.setTextColor(Color.parseColor("#00ff00"))
                        else -> row.tvSensorValue.setTextColor(Color.parseColor("#00ffcc"))
                    }

                    if (isAlarm) {
                        row.root.setBackgroundColor(Color.parseColor("#4dff0000"))
                        row.tvAlarm.visibility = View.VISIBLE
                    } else {
                        row.root.setBackgroundColor(Color.parseColor("#1400bfff"))
                        row.tvAlarm.visibility = View.GONE
                    }

                    row.root.setOnClickListener {
                        UiFeedback.playClickSound(row.root)
                        startActivity(
                            Intent(this, AddEventScenarioActivity::class.java).apply {
                                putExtra(AddEventScenarioActivity.EXTRA_SENSOR_ID, s.id)
                            }
                        )
                    }
                    cardBinding.sensorsContainer.addView(row.root)
                }

                if (zoneSensors.isEmpty()) {
                    val empty = TextView(this).apply {
                        text = "Сенсорів немає"
                        setTextColor(Color.parseColor("#888888"))
                        textSize = 15f
                    }
                    cardBinding.sensorsContainer.addView(empty)
                }

                binding.zonesContainer.addView(cardBinding.root)
            }

            if (hasAlarm) triggerAlarm()
        } catch (e: Exception) {
            binding.tvZonesLoading.visibility = View.VISIBLE
            binding.tvZonesLoading.text = "Помилка: ${e.message ?: "невідома"}"
        }
    }

    private fun triggerAlarm() {
        val now = System.currentTimeMillis()
        if (now - lastAlarmAt < 8000L) return
        lastAlarmAt = now
        binding.alarmToast.visibility = View.VISIBLE
        binding.alarmToast.postDelayed({ binding.alarmToast.visibility = View.GONE }, 8000)
        try {
            if (alarmPlayer == null) {
                alarmPlayer = MediaPlayer().apply {
                    setAudioStreamType(AudioManager.STREAM_ALARM)
                    setDataSource(ALARM_SOUND_URL)
                    setOnPreparedListener { it.start() }
                    setOnCompletionListener { it.seekTo(0) }
                    prepareAsync()
                }
            } else {
                alarmPlayer?.start()
            }
        } catch (_: Exception) { }
    }

    companion object {
        private const val ALARM_THRESHOLD = 30
        private const val ALARM_SOUND_URL =
            "https://assets.mixkit.co/sfx/preview/mixkit-alarm-tone-1055.mp3"
    }
}
