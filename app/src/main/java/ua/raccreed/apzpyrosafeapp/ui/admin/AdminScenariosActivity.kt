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
import ua.raccreed.apzpyrosafeapp.databinding.DialogScenarioFormBinding
import ua.raccreed.apzpyrosafeapp.data.model.CreateScenarioRequest
import ua.raccreed.apzpyrosafeapp.data.model.Scenario
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminScenariosActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminCrudBinding
    private val repo = PyroSafeRepository()
    private lateinit var adapter: ScenarioAdapter
    private val scenarios = mutableListOf<Scenario>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = "Сценарії"
        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.menu_admin_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_refresh) {
                load()
                true
            } else false
        }

        adapter = ScenarioAdapter(scenarios, onEdit = { showDialog(it) }, onDelete = { confirmDelete(it) })
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.fabAdd.setOnClickWithFeedback { showDialog(null) }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                adapter.updateItems(repo.getScenarios())
            } catch (e: Exception) {
                Snackbar.make(binding.recycler, e.message ?: "Помилка", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun showDialog(scenario: Scenario?) {
        val dialogBinding = DialogScenarioFormBinding.inflate(layoutInflater)
        dialogBinding.spinnerPriority.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Low", "Medium", "High", "Critical")
        )
        scenario?.let { s ->
            dialogBinding.etType.setText(s.scenarioType.orEmpty())
            dialogBinding.etDesc.setText(s.description.orEmpty())
            val pi = listOf("Low", "Medium", "High", "Critical").indexOf(s.priority ?: "")
            if (pi >= 0) dialogBinding.spinnerPriority.setSelection(pi)
            dialogBinding.cbActive.isChecked = s.isActive != false
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (scenario == null) "Новий сценарій" else "Редагувати сценарій")
            .setView(dialogBinding.root)
            .create()
        dialogBinding.btnCancel.setOnClickWithFeedback { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickWithFeedback {
            val type = dialogBinding.etType.text?.toString()?.trim().orEmpty()
            if (type.isEmpty()) {
                Snackbar.make(binding.recycler, "Введіть тип", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            val desc = dialogBinding.etDesc.text?.toString()?.trim().orEmpty()
            val priority = dialogBinding.spinnerPriority.selectedItem?.toString() ?: "Low"
            val active = dialogBinding.cbActive.isChecked
            val req = CreateScenarioRequest(type, desc, priority, active)
            lifecycleScope.launch {
                try {
                    if (scenario == null) repo.createScenario(req) else repo.updateScenario(scenario.id, req)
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

    private fun confirmDelete(scenario: Scenario) {
        AlertDialog.Builder(this)
            .setTitle("Видалити сценарій?")
            .setMessage("Якщо є пов’язані івенти, сервер може відхилити операцію.")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteScenario(scenario.id)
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
