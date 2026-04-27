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
import ua.raccreed.apzpyrosafeapp.databinding.DialogSensorFormBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateSensorRequest
import ua.raccreed.apzpyrosafeapp.data.model.Sensor
import ua.raccreed.apzpyrosafeapp.data.model.Zone
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminSensorsActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminCrudBinding
    private val repo = PyroSafeRepository()
    private lateinit var adapter: SensorAdapter
    private val sensors = mutableListOf<Sensor>()
    private var zonesCache: List<Zone> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = "Сенсори"
        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.menu_admin_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_refresh) {
                load()
                true
            } else false
        }

        adapter = SensorAdapter(sensors, onEdit = { showDialog(it) }, onDelete = { confirmDelete(it) })
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.fabAdd.setOnClickWithFeedback { showDialog(null) }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                zonesCache = repo.getZones()
                val list = repo.getSensors()
                adapter.updateItems(list)
            } catch (e: Exception) {
                Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun showDialog(sensor: Sensor?) {
        val dialogBinding = DialogSensorFormBinding.inflate(layoutInflater)
        val zoneLabels = zonesCache.map { "${it.zoneName ?: "?"} (поверх ${it.floor})" }
        dialogBinding.spinnerZone.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            zoneLabels
        )
        dialogBinding.spinnerType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Gas", "Temperature", "Smoke")
        )
        dialogBinding.spinnerStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Active", "Inactive")
        )

        sensor?.let { s ->
            dialogBinding.etName.setText(s.sensorName.orEmpty())
            dialogBinding.etValue.setText(s.sensorValue.orEmpty())
            val zi = zonesCache.indexOfFirst { it.id == s.zoneID }
            if (zi >= 0) dialogBinding.spinnerZone.setSelection(zi)
            val ti = listOf("Gas", "Temperature", "Smoke").indexOf(s.sensorType ?: "")
            if (ti >= 0) dialogBinding.spinnerType.setSelection(ti)
            val si = listOf("Active", "Inactive").indexOfFirst {
                it.equals(s.status, ignoreCase = true)
            }
            if (si >= 0) dialogBinding.spinnerStatus.setSelection(si)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (sensor == null) "Новий сенсор" else "Редагувати сенсор")
            .setView(dialogBinding.root)
            .create()
        dialogBinding.btnCancel.setOnClickWithFeedback { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickWithFeedback {
            val zPos = dialogBinding.spinnerZone.selectedItemPosition
            val zone = zonesCache.getOrNull(zPos) ?: run {
                Snackbar.make(binding.recycler, "Оберіть зону", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            val name = dialogBinding.etName.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                Snackbar.make(binding.recycler, "Введіть назву", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            val type = dialogBinding.spinnerType.selectedItem?.toString() ?: "Gas"
            val status = dialogBinding.spinnerStatus.selectedItem?.toString() ?: "Active"
            val value = dialogBinding.etValue.text?.toString()?.trim().orEmpty().ifBlank { "0" }
            val req = CreateSensorRequest(name, value, type, status, zone.id)
            lifecycleScope.launch {
                try {
                    if (sensor == null) repo.createSensor(req) else repo.updateSensor(sensor.id, req)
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

    private fun confirmDelete(sensor: Sensor) {
        AlertDialog.Builder(this)
            .setTitle("Видалити сенсор?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteSensor(sensor.id)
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
