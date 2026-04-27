package ua.raccreed.apzpyrosafeapp.ui.admin

import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAdminCrudBinding
import ua.raccreed.apzpyrosafeapp.databinding.DialogZoneFormBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateZoneRequest
import ua.raccreed.apzpyrosafeapp.data.model.Zone
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminZonesActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminCrudBinding
    private val repo = PyroSafeRepository()
    private lateinit var adapter: ZoneAdapter
    private val zones = mutableListOf<Zone>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = "Зони"
        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(ua.raccreed.apzpyrosafeapp.R.menu.menu_admin_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == ua.raccreed.apzpyrosafeapp.R.id.action_refresh) {
                load()
                true
            } else false
        }

        adapter = ZoneAdapter(zones, onEdit = { showZoneDialog(it) }, onDelete = { confirmDelete(it) })
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.fabAdd.setOnClickWithFeedback { showZoneDialog(null) }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                val list = repo.getZones()
                adapter.updateItems(list)
            } catch (e: Exception) {
                Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun showZoneDialog(zone: Zone?) {
        val dialogBinding = DialogZoneFormBinding.inflate(layoutInflater)
        zone?.let {
            dialogBinding.etName.setText(it.zoneName.orEmpty())
            dialogBinding.etFloor.setText(it.floor?.toString().orEmpty())
            dialogBinding.etArea.setText(it.area?.toString().orEmpty())
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (zone == null) "Нова зона" else "Редагувати зону")
            .setView(dialogBinding.root)
            .create()
        dialogBinding.btnCancel.setOnClickWithFeedback { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickWithFeedback {
            val name = dialogBinding.etName.text?.toString()?.trim().orEmpty()
            val floor = dialogBinding.etFloor.text?.toString()?.toIntOrNull()
            val area = dialogBinding.etArea.text?.toString()?.toDoubleOrNull()
            if (name.isEmpty() || floor == null || area == null) {
                Snackbar.make(binding.recycler, "Заповніть коректно всі поля", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            lifecycleScope.launch {
                try {
                    val req = CreateZoneRequest(name, floor, area)
                    if (zone == null) repo.createZone(req) else repo.updateZone(zone.id, req)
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

    private fun confirmDelete(zone: Zone) {
        AlertDialog.Builder(this)
            .setTitle("Видалити зону?")
            .setMessage("Будуть видалені й пов’язані сенсори (якщо так налаштовано на сервері).")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteZone(zone.id)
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
