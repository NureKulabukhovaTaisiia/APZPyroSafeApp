package ua.raccreed.apzpyrosafeapp.ui.user

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.databinding.ActivityWeeklyReportBinding
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.ui.auth.LoginActivity
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity
import ua.raccreed.apzpyrosafeapp.utils.SessionManager
import java.io.File
import java.util.Calendar

class WeeklyReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeeklyReportBinding
    private val repo = PyroSafeRepository()
    private val session by lazy { SessionManager(this) }

    /** null = не обрано; 0 = усі зони */
    private var zoneChoices: List<Pair<Int?, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeeklyReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding.btnHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        binding.spinnerZone.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val zid = zoneChoices.getOrNull(position)?.first
                if (zid == null) {
                    binding.zoneInfo.visibility = View.GONE
                } else {
                    loadZoneData(zid)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                binding.zoneInfo.visibility = View.GONE
            }
        }

        binding.btnGenerate.setOnClickListener { generateReport() }

        lifecycleScope.launch {
            loadZonesIntoSpinner()
        }
    }

    private suspend fun loadZonesIntoSpinner() {
        try {
            val zones = repo.getZones()
            zoneChoices = buildList {
                add(null to "— Оберіть зону —")
                add(0 to "Всі зони")
                zones.forEach { z ->
                    add(z.id to "${z.zoneName ?: "Зона"} (Поверх ${z.floor ?: "?"})")
                }
            }
            val labels = zoneChoices.map { it.second }
            binding.spinnerZone.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                labels
            )
        } catch (e: Exception) {
            showMessage("Помилка завантаження зон: ${e.message}", Color.parseColor("#ff5555"))
        }
    }

    private fun loadZoneData(zoneId: Int) {
        lifecycleScope.launch {
            try {
                binding.zoneInfo.visibility = View.VISIBLE
                binding.sensorsPreview.removeAllViews()
                binding.eventsPreview.removeAllViews()

                val weekAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis

                if (zoneId == 0) {
                    val zones = repo.getZones()
                    val sensors = repo.getSensors()
                    val events = repo.getEvents().filter {
                        (it.createdAt?.let { d -> parseDate(d) } ?: 0L) >= weekAgo
                    }
                    binding.tvZoneName.text = "Назва: Всі зони"
                    binding.tvZoneMeta.text =
                        "Поверх: ${zones.size} зон • Площа: ${zones.sumOf { it.area ?: 0.0 }} м²"
                    binding.tvSensorsHeader.text =
                        "Сенсори (${sensors.size}):"
                    binding.sensorsPreview.addView(
                        TextView(this@WeeklyReportActivity).apply {
                            text = "Деталі сенсорів по зонах у збереженому файлі"
                            setTextColor(Color.parseColor("#888888"))
                        }
                    )
                    binding.tvEventsHeader.text = "Івенти за тиждень (${events.size}):"
                    binding.eventsPreview.addView(
                        TextView(this@WeeklyReportActivity).apply {
                            text = "Деталі івентів по зонах у збереженому файлі"
                            setTextColor(Color.parseColor("#888888"))
                        }
                    )
                } else {
                    val zone = repo.getZone(zoneId)
                    val sensors = repo.getSensors().filter { it.zoneID == zone.id }
                    val sensorIds = sensors.map { it.id }.toSet()
                    val events = repo.getEvents().filter { e ->
                        e.sensorID != null && e.sensorID in sensorIds &&
                            (e.createdAt?.let { d -> parseDate(d) } ?: 0L) >= weekAgo
                    }

                    binding.tvZoneName.text = "Назва: ${zone.zoneName ?: "—"}"
                    binding.tvZoneMeta.text =
                        "Поверх: ${zone.floor ?: "—"} • Площа: ${zone.area ?: "—"} м²"
                    binding.tvSensorsHeader.text = "Сенсори в зоні (${sensors.size}):"
                    if (sensors.isEmpty()) {
                        binding.sensorsPreview.addView(
                            TextView(this@WeeklyReportActivity).apply {
                                text = "Немає сенсорів"
                                setTextColor(Color.parseColor("#888888"))
                            }
                        )
                    } else {
                        sensors.forEach { s ->
                            binding.sensorsPreview.addView(
                                TextView(this@WeeklyReportActivity).apply {
                                    text = "• ${s.sensorName} (${s.sensorType}) — ${s.sensorValue}"
                                    setTextColor(Color.parseColor("#cccccc"))
                                }
                            )
                        }
                    }
                    binding.tvEventsHeader.text = "Івенти за тиждень (${events.size}):"
                    if (events.isEmpty()) {
                        binding.eventsPreview.addView(
                            TextView(this@WeeklyReportActivity).apply {
                                text = "Немає івентів за тиждень"
                                setTextColor(Color.parseColor("#888888"))
                            }
                        )
                    } else {
                        events.forEach { e ->
                            val resolved =
                                if (e.status.equals("Resolved", true)) " (Вирішено)" else ""
                            binding.eventsPreview.addView(
                                TextView(this@WeeklyReportActivity).apply {
                                    text =
                                        "#${e.id} — ${e.sensorName ?: "—"} — ${e.severity}\n${e.createdAt}\n${e.description}$resolved"
                                    setTextColor(Color.parseColor("#cccccc"))
                                }
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                showMessage("Помилка даних зони: ${e.message}", Color.parseColor("#ff5555"))
            }
        }
    }

    private fun parseDate(iso: String): Long = try {
        java.time.Instant.parse(iso).toEpochMilli()
    } catch (_: Exception) {
        try {
            java.time.OffsetDateTime.parse(iso).toInstant().toEpochMilli()
        } catch (_: Exception) {
            0L
        }
    }

    private fun generateReport() {
        val pos = binding.spinnerZone.selectedItemPosition
        val zoneId = zoneChoices.getOrNull(pos)?.first
        if (zoneId == null) {
            showMessage("Оберіть зону!", Color.parseColor("#ffaa00"))
            return
        }
        val comment = binding.etComment.text?.toString()?.trim().orEmpty()
            .ifBlank { "Без коментарів" }

        lifecycleScope.launch {
            try {
                binding.progressReport.visibility = View.VISIBLE
                binding.btnGenerate.isEnabled = false
                showMessage("Генеруємо звіт...", Color.parseColor("#00ffff"))
                val (fileName, text) = repo.generateWeeklyReport(
                    zoneId,
                    comment,
                    session.getUsername()
                )
                val bytes = text.toByteArray(Charsets.UTF_8)
                val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
                val file = File(dir, fileName)
                file.writeBytes(bytes)
                showMessage("Звіт збережено:\n${file.absolutePath}", Color.parseColor("#00ffcc"))
            } catch (e: Exception) {
                showMessage("Помилка: ${e.message ?: "звіт"}", Color.parseColor("#ff5555"))
            } finally {
                binding.progressReport.visibility = View.GONE
                binding.btnGenerate.isEnabled = true
            }
        }
    }

    private fun showMessage(text: String, color: Int) {
        binding.tvReportResult.setTextColor(color)
        binding.tvReportResult.text = text
    }
}
