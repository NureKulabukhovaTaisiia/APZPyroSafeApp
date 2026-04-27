package ua.raccreed.apzpyrosafeapp.ui.user

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAddEventScenarioBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateEventRequest
import ua.raccreed.apzpyrosafeapp.data.model.CreateScenarioRequest
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity

class AddEventScenarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventScenarioBinding
    private val repo = PyroSafeRepository()

    private var sensorIds: List<Int> = emptyList()
    private var scenarioPick: List<Pair<Int?, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        binding.spinnerScenarioPriority.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Low", "Medium", "High", "Critical")
        )
        binding.spinnerEventSeverity.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Info", "Warning", "Critical")
        )
        binding.spinnerEventStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Active", "Resolved")
        )

        binding.btnCreateScenario.setOnClickListener { createScenario() }
        binding.btnCreateEvent.setOnClickListener { createEvent() }

        binding.cbShowResolved.setOnCheckedChangeListener { _, _ ->
            lifecycleScope.launch { loadEvents() }
        }

        lifecycleScope.launch {
            loadScenariosUi()
            loadSelects()
            loadEvents()
        }
    }

    private suspend fun loadSelects() {
        val sensors = repo.getSensors()
        sensorIds = sensors.map { it.id }
        val sensorLabels = sensors.map { "${it.sensorName} (${it.sensorType})" }
        binding.spinnerEventSensor.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            sensorLabels
        )

        val scenarios = repo.getScenarios()
        scenarioPick = buildList {
            add(null to "— Без сценарію —")
            scenarios.forEach { s ->
                add(s.id to "${s.scenarioType} (${s.priority})")
            }
        }
        binding.spinnerEventScenario.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            scenarioPick.map { it.second }
        )

        val pre = intent.getIntExtra(EXTRA_SENSOR_ID, -1)
        if (pre >= 0) {
            val idx = sensorIds.indexOf(pre)
            if (idx >= 0) binding.spinnerEventSensor.setSelection(idx)
        }
    }

    private fun createScenario() {
        val type = binding.etScenarioType.text?.toString()?.trim().orEmpty()
        if (type.isEmpty()) {
            showScenario("Введіть тип сценарію!", Color.parseColor("#ffaa00"))
            return
        }
        val desc = binding.etScenarioDesc.text?.toString()?.trim().orEmpty()
        val priority = binding.spinnerScenarioPriority.selectedItem?.toString() ?: "Low"
        val active = binding.cbScenarioActive.isChecked
        lifecycleScope.launch {
            try {
                repo.createScenario(CreateScenarioRequest(type, desc, priority, active))
                showScenario("Сценарій створено!", Color.parseColor("#00ffcc"))
                binding.etScenarioType.text?.clear()
                binding.etScenarioDesc.text?.clear()
                loadScenariosUi()
                loadSelects()
            } catch (e: Exception) {
                showScenario(e.message ?: "Помилка", Color.parseColor("#ff5555"))
            }
        }
    }

    private fun createEvent() {
        val sPos = binding.spinnerEventSensor.selectedItemPosition
        val sensorId = sensorIds.getOrNull(sPos)
        val scPos = binding.spinnerEventScenario.selectedItemPosition
        val scenarioId = scenarioPick.getOrNull(scPos)?.first
        val desc = binding.etEventDesc.text?.toString()?.trim().orEmpty()
        val severity = binding.spinnerEventSeverity.selectedItem?.toString() ?: "Info"
        val status = binding.spinnerEventStatus.selectedItem?.toString() ?: "Active"
        if (sensorId == null || desc.isEmpty()) {
            showEvent("Оберіть сенсор та введіть опис!", Color.parseColor("#ffaa00"))
            return
        }
        lifecycleScope.launch {
            try {
                repo.createEvent(
                    CreateEventRequest(sensorId, scenarioId, desc, severity, status)
                )
                showEvent("Івент створено!", Color.parseColor("#00ffcc"))
                binding.etEventDesc.text?.clear()
                loadEvents()
            } catch (e: Exception) {
                showEvent(e.message ?: "Помилка", Color.parseColor("#ff5555"))
            }
        }
    }

    private suspend fun loadScenariosUi() {
        try {
            binding.scenariosContainer.removeAllViews()
            val scenarios = repo.getScenarios()
            if (scenarios.isEmpty()) {
                binding.scenariosContainer.addView(
                    TextView(this).apply {
                        text = "Немає сценаріїв"
                        setTextColor(Color.parseColor("#888888"))
                        gravity = Gravity.CENTER
                    }
                )
                return
            }
            scenarios.forEach { s ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(16)
                    setBackgroundColor(Color.parseColor("#1400bfff"))
                }
                val header = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val title = TextView(this).apply {
                    text = "${s.scenarioType} — ${s.priority} — ${if (s.isActive == true) "активний" else "неактивний"}"
                    setTextColor(Color.parseColor("#ffffff"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                val del = MaterialButton(this).apply {
                    text = "Видалити"
                    setBackgroundColor(Color.parseColor("#ff3333"))
                    setOnClickListener {
                        AlertDialog.Builder(this@AddEventScenarioActivity)
                            .setMessage("Видалити сценарій?")
                            .setPositiveButton("Так") { _, _ ->
                                lifecycleScope.launch {
                                    try {
                                        repo.deleteScenario(s.id)
                                        showScenario("Видалено", Color.parseColor("#00ffcc"))
                                        loadScenariosUi()
                                        loadSelects()
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(
                                            this@AddEventScenarioActivity,
                                            e.message,
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                            .setNegativeButton("Ні", null)
                            .show()
                    }
                }
                header.addView(title)
                header.addView(del)
                val desc = TextView(this).apply {
                    text = s.description ?: "Без опису"
                    setTextColor(Color.parseColor("#cccccc"))
                }
                row.addView(header)
                row.addView(desc)
                binding.scenariosContainer.addView(row)
            }
        } catch (e: Exception) {
            binding.scenariosContainer.removeAllViews()
            binding.scenariosContainer.addView(
                TextView(this).apply {
                    text = "Помилка: ${e.message}"
                    setTextColor(Color.parseColor("#ff5555"))
                }
            )
        }
    }

    private suspend fun loadEvents() {
        try {
            binding.eventsContainer.removeAllViews()
            val events = repo.getEvents()
            val showResolved = binding.cbShowResolved.isChecked
            val filtered = if (showResolved) events else events.filter { it.status != "Resolved" }
            if (filtered.isEmpty()) {
                binding.eventsContainer.addView(
                    TextView(this).apply {
                        text = "Немає івентів"
                        setTextColor(Color.parseColor("#888888"))
                        gravity = Gravity.CENTER
                    }
                )
                return
            }
            filtered.forEach { e ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(16)
                    setBackgroundColor(
                        if (e.status == "Resolved") Color.parseColor("#2200ff00")
                        else Color.parseColor("#1400bfff")
                    )
                }
                val t = TextView(this).apply {
                    text = buildString {
                        append("Івент #${e.id} — ${e.severity}\n")
                        append("Сенсор: ${e.sensorName ?: "—"}\n")
                        append("Сценарій: ${e.scenarioName ?: "—"}\n")
                        append(e.description ?: "")
                        append("\n")
                        if (e.resolvedAt != null) {
                            append("Вирішено: ${e.resolvedAt}")
                            if (e.resolvedByName != null) append(" — ${e.resolvedByName}")
                        } else append("Активний")
                    }
                    setTextColor(Color.parseColor("#cccccc"))
                }
                val actions = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }
                if (e.status != "Resolved") {
                    val resolve = MaterialButton(this).apply {
                        text = "Вирішити"
                        setBackgroundColor(Color.parseColor("#00ff00"))
                        setTextColor(Color.parseColor("#000000"))
                        setOnClickListener {
                            AlertDialog.Builder(this@AddEventScenarioActivity)
                                .setMessage("Позначити як вирішений?")
                                .setPositiveButton("Так") { _, _ ->
                                    lifecycleScope.launch {
                                        try {
                                            repo.resolveEvent(e.id)
                                            showEvent("Вирішено", Color.parseColor("#00ffcc"))
                                            loadEvents()
                                        } catch (ex: Exception) {
                                            android.widget.Toast.makeText(
                                                this@AddEventScenarioActivity,
                                                ex.message,
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                                .setNegativeButton("Ні", null)
                                .show()
                        }
                    }
                    actions.addView(resolve)
                }
                val delete = MaterialButton(this).apply {
                    text = "Видалити"
                    setBackgroundColor(Color.parseColor("#ff3333"))
                    setOnClickListener {
                        AlertDialog.Builder(this@AddEventScenarioActivity)
                            .setMessage("Видалити івент?")
                            .setPositiveButton("Так") { _, _ ->
                                lifecycleScope.launch {
                                    try {
                                        repo.deleteEvent(e.id)
                                        loadEvents()
                                    } catch (_: Exception) {
                                        android.widget.Toast.makeText(
                                            this@AddEventScenarioActivity,
                                            "Помилка видалення",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                            .setNegativeButton("Ні", null)
                            .show()
                    }
                }
                actions.addView(delete)
                card.addView(t)
                card.addView(actions)
                binding.eventsContainer.addView(card)
            }
        } catch (e: Exception) {
            binding.eventsContainer.removeAllViews()
            binding.eventsContainer.addView(
                TextView(this).apply {
                    text = "Помилка: ${e.message}"
                    setTextColor(Color.parseColor("#ff5555"))
                }
            )
        }
    }

    private fun showScenario(msg: String, color: Int) {
        binding.tvScenarioResult.setTextColor(color)
        binding.tvScenarioResult.text = msg
    }

    private fun showEvent(msg: String, color: Int) {
        binding.tvEventResult.setTextColor(color)
        binding.tvEventResult.text = msg
    }

    companion object {
        const val EXTRA_SENSOR_ID = "sensorId"
    }
}
