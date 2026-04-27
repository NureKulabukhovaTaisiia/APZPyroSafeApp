package ua.raccreed.apzpyrosafeapp.ui.admin

import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAdminCrudBinding
import ua.raccreed.apzpyrosafeapp.databinding.DialogEventFormBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateEventRequest
import ua.raccreed.apzpyrosafeapp.data.model.EventItem
import ua.raccreed.apzpyrosafeapp.data.model.Scenario
import ua.raccreed.apzpyrosafeapp.data.model.Sensor
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminEventsActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminCrudBinding
    private val repo = PyroSafeRepository()
    private lateinit var adapter: EventAdapter
    private val events = mutableListOf<EventItem>()
    private var sensorsCache: List<Sensor> = emptyList()
    private var scenarioPick: List<Pair<Int?, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = "Івенти"
        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.menu_admin_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_refresh) {
                load()
                true
            } else false
        }

        adapter = EventAdapter(
            events,
            onEdit = { showDialog(it) },
            onResolve = { resolve(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.fabAdd.setOnClickWithFeedback { showDialog(null) }
        loadCachesAndList()
    }

    private fun loadCachesAndList() {
        lifecycleScope.launch {
            try {
                sensorsCache = repo.getSensors()
                val scenarios: List<Scenario> = repo.getScenarios()
                scenarioPick = buildList {
                    add(null to "— Без сценарію —")
                    scenarios.forEach { s ->
                        add(s.id to "${s.scenarioType} (${s.priority})")
                    }
                }
                adapter.updateItems(repo.getEvents())
            } catch (e: Exception) {
                Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun load() = loadCachesAndList()

    private fun showDialog(event: EventItem?) {
        val dialogBinding = DialogEventFormBinding.inflate(layoutInflater)
        val sensorIds = sensorsCache.map { it.id }
        dialogBinding.spinnerSensor.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            sensorsCache.map { "${it.sensorName} (${it.sensorType})" }
        )
        dialogBinding.spinnerScenario.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            scenarioPick.map { it.second }
        )
        dialogBinding.spinnerSeverity.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Info", "Warning", "Critical")
        )
        dialogBinding.spinnerStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Active", "Resolved")
        )

        event?.let { e ->
            dialogBinding.etDesc.setText(e.description.orEmpty())
            val si = sensorIds.indexOf(e.sensorID ?: -1)
            if (si >= 0) dialogBinding.spinnerSensor.setSelection(si)
            val scenId = e.scenarioID
            val spi = scenarioPick.indexOfFirst { it.first == scenId }
            if (spi >= 0) dialogBinding.spinnerScenario.setSelection(spi)
            val sev = listOf("Info", "Warning", "Critical").indexOf(e.severity ?: "")
            if (sev >= 0) dialogBinding.spinnerSeverity.setSelection(sev)
            val st = listOf("Active", "Resolved").indexOfFirst {
                it.equals(e.status, ignoreCase = true)
            }
            if (st >= 0) dialogBinding.spinnerStatus.setSelection(st)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (event == null) "Новий івент" else "Редагувати івент")
            .setView(dialogBinding.root)
            .create()
        dialogBinding.btnCancel.setOnClickWithFeedback { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickWithFeedback {
            val sPos = dialogBinding.spinnerSensor.selectedItemPosition
            val sid = sensorIds.getOrNull(sPos) ?: run {
                Snackbar.make(binding.recycler, "Оберіть сенсор", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            val scPos = dialogBinding.spinnerScenario.selectedItemPosition
            val scenarioId = scenarioPick.getOrNull(scPos)?.first
            val desc = dialogBinding.etDesc.text?.toString()?.trim().orEmpty()
            if (desc.isEmpty()) {
                Snackbar.make(binding.recycler, "Введіть опис", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            val severity = dialogBinding.spinnerSeverity.selectedItem?.toString() ?: "Info"
            val status = dialogBinding.spinnerStatus.selectedItem?.toString() ?: "Active"
            val req = CreateEventRequest(sid, scenarioId, desc, severity, status)
            lifecycleScope.launch {
                try {
                    if (event == null) repo.createEvent(req) else repo.updateEvent(event.id, req)
                    dialog.dismiss()
                    load()
                    Snackbar.make(binding.recycler, "Збережено", Snackbar.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
                }
            }
        }
        dialog.show()
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun resolve(event: EventItem) {
        AlertDialog.Builder(this)
            .setTitle("Вирішити івент?")
            .setPositiveButton("Так") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.resolveEvent(event.id)
                        load()
                        Snackbar.make(binding.recycler, "Оновлено", Snackbar.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Ні", null)
            .show()
    }

    private fun confirmDelete(event: EventItem) {
        AlertDialog.Builder(this)
            .setTitle("Видалити івент?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteEvent(event.id)
                        load()
                        Snackbar.make(binding.recycler, "Видалено", Snackbar.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }
}
