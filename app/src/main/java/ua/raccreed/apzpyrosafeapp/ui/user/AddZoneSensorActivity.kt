package ua.raccreed.apzpyrosafeapp.ui.user

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAddZoneSensorBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateSensorRequest
import ua.raccreed.apzpyrosafeapp.data.model.CreateZoneRequest
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.ui.home.HomeActivity

class AddZoneSensorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddZoneSensorBinding
    private val repo = PyroSafeRepository()

    private var zonesForPick: List<Pair<Int, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddZoneSensorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        binding.spinnerSensorType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Gas", "Temperature", "Smoke")
        )
        binding.spinnerSensorStatus.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Active", "Inactive")
        )

        binding.btnCreateZone.setOnClickListener { createZone() }
        binding.btnCreateSensor.setOnClickListener { createSensor() }
        binding.btnDeleteZone.setOnClickListener { deleteZone() }
        binding.btnDeleteSensor.setOnClickListener { deleteSensor() }

        binding.spinnerZoneForSensorDelete.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val zid = zoneIdFromSpinner(position)
                    if (zid != null) loadSensorsForZone(zid)
                    else {
                        binding.spinnerSensorDelete.adapter = ArrayAdapter(
                            this@AddZoneSensorActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            listOf("— Спочатку оберіть зону —")
                        )
                        binding.spinnerSensorDelete.tag = null
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        lifecycleScope.launch { refreshZoneSpinners() }
    }

    private suspend fun refreshZoneSpinners() {
        try {
            val zones = repo.getZones()
            zonesForPick = zones.map { it.id to "${it.zoneName ?: "Зона"} (поверх ${it.floor})" }
            val labels = zonesForPick.map { it.second }
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("— Оберіть зону —") + labels
            )
            binding.spinnerZoneAdd.adapter = adapter
            binding.spinnerZoneDelete.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("— Оберіть зону —") + labels
            )
            binding.spinnerZoneForSensorDelete.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("— Оберіть зону —") + labels
            )
        } catch (e: Exception) {
            binding.tvZoneResult.setTextColor(Color.parseColor("#ff5555"))
            binding.tvZoneResult.text = e.message
        }
    }

    private fun zoneIdFromSpinner(spinnerIndex: Int): Int? {
        if (spinnerIndex <= 0) return null
        return zonesForPick.getOrNull(spinnerIndex - 1)?.first
    }

    private fun createZone() {
        val name = binding.etZoneName.text?.toString()?.trim().orEmpty()
        val floor = binding.etFloor.text?.toString()?.toIntOrNull()
        val area = binding.etArea.text?.toString()?.toDoubleOrNull()
        if (name.isEmpty() || floor == null || area == null) {
            binding.tvZoneResult.setTextColor(Color.parseColor("#ffaa00"))
            binding.tvZoneResult.text = "Заповніть усі поля!"
            return
        }
        lifecycleScope.launch {
            try {
                repo.createZone(CreateZoneRequest(name, floor, area))
                binding.tvZoneResult.setTextColor(Color.parseColor("#00ffcc"))
                binding.tvZoneResult.text = "Зона \"$name\" створена!"
                binding.etZoneName.text?.clear()
                binding.etFloor.text?.clear()
                binding.etArea.text?.clear()
                refreshZoneSpinners()
            } catch (e: Exception) {
                binding.tvZoneResult.setTextColor(Color.parseColor("#ff5555"))
                binding.tvZoneResult.text = e.message
            }
        }
    }

    private fun createSensor() {
        val zid = zoneIdFromSpinner(binding.spinnerZoneAdd.selectedItemPosition)
        if (zid == null) {
            binding.tvSensorResult.setTextColor(Color.parseColor("#ffaa00"))
            binding.tvSensorResult.text = "Оберіть зону!"
            return
        }
        val sName = binding.etSensorName.text?.toString()?.trim().orEmpty()
        if (sName.isEmpty()) {
            binding.tvSensorResult.setTextColor(Color.parseColor("#ffaa00"))
            binding.tvSensorResult.text = "Введіть назву сенсора!"
            return
        }
        val type = binding.spinnerSensorType.selectedItem?.toString() ?: "Gas"
        val status = binding.spinnerSensorStatus.selectedItem?.toString() ?: "Active"
        val value = binding.etSensorValue.text?.toString()?.trim().orEmpty().ifBlank { "0" }
        lifecycleScope.launch {
            try {
                repo.createSensor(
                    CreateSensorRequest(sName, value, type, status, zid)
                )
                binding.tvSensorResult.setTextColor(Color.parseColor("#00ffcc"))
                binding.tvSensorResult.text = "Сенсор додано!"
                binding.etSensorName.text?.clear()
                binding.etSensorValue.text?.clear()
            } catch (e: Exception) {
                binding.tvSensorResult.setTextColor(Color.parseColor("#ff5555"))
                binding.tvSensorResult.text = e.message
            }
        }
    }

    private fun deleteZone() {
        val zid = zoneIdFromSpinner(binding.spinnerZoneDelete.selectedItemPosition)
        if (zid == null) {
            binding.tvDeleteZoneResult.setTextColor(Color.parseColor("#ffaa00"))
            binding.tvDeleteZoneResult.text = "Оберіть зону!"
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Підтвердження")
            .setMessage("УВАГА! Видалити всю зону та всі її сенсори?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteZone(zid)
                        binding.tvDeleteZoneResult.setTextColor(Color.parseColor("#00ffcc"))
                        binding.tvDeleteZoneResult.text = "Зона видалена!"
                        refreshZoneSpinners()
                    } catch (e: Exception) {
                        binding.tvDeleteZoneResult.setTextColor(Color.parseColor("#ff5555"))
                        binding.tvDeleteZoneResult.text = e.message
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun loadSensorsForZone(zoneId: Int) {
        lifecycleScope.launch {
            try {
                val sensors = repo.getSensors().filter { it.zoneID == zoneId }
                if (sensors.isEmpty()) {
                    binding.spinnerSensorDelete.adapter = ArrayAdapter(
                        this@AddZoneSensorActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        listOf("Немає сенсорів")
                    )
                    return@launch
                }
                val items = sensors.map { "${it.sensorName} (${it.sensorType}, ${it.status})" }
                binding.spinnerSensorDelete.adapter = ArrayAdapter(
                    this@AddZoneSensorActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    items
                )
                binding.spinnerSensorDelete.tag = sensors.map { it.id }
            } catch (_: Exception) {
                binding.spinnerSensorDelete.adapter = ArrayAdapter(
                    this@AddZoneSensorActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    listOf("Помилка")
                )
            }
        }
    }

    private fun deleteSensor() {
        val ids = binding.spinnerSensorDelete.tag as? List<*>
        val pos = binding.spinnerSensorDelete.selectedItemPosition
        val sensorId = (ids?.getOrNull(pos) as? Int)
        if (sensorId == null) {
            binding.tvDeleteSensorResult.setTextColor(Color.parseColor("#ffaa00"))
            binding.tvDeleteSensorResult.text = "Оберіть сенсор!"
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Підтвердження")
            .setMessage("Видалити цей сенсор?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteSensor(sensorId)
                        binding.tvDeleteSensorResult.setTextColor(Color.parseColor("#00ffcc"))
                        binding.tvDeleteSensorResult.text = "Сенсор видалено!"
                        val zid = zoneIdFromSpinner(binding.spinnerZoneForSensorDelete.selectedItemPosition)
                        if (zid != null) loadSensorsForZone(zid)
                    } catch (e: Exception) {
                        binding.tvDeleteSensorResult.setTextColor(Color.parseColor("#ff5555"))
                        binding.tvDeleteSensorResult.text = e.message
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }
}
