package ua.raccreed.apzpyrosafeapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.data.model.Scenario
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminEntityRowBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

class ScenarioAdapter(
    private val items: MutableList<Scenario>,
    private val onEdit: (Scenario) -> Unit,
    private val onDelete: (Scenario) -> Unit
) : RecyclerView.Adapter<ScenarioAdapter.VH>() {

    fun updateItems(new: List<Scenario>) {
        items.clear()
        items.addAll(new)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAdminEntityRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemAdminEntityRowBinding,
        private val onEdit: (Scenario) -> Unit,
        private val onDelete: (Scenario) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(s: Scenario) {
            binding.tvTitle.text = s.scenarioType ?: "Сценарій #${s.id}"
            binding.tvSubtitle.text =
                "${s.priority ?: "—"} • ${if (s.isActive == true) "активний" else "неактивний"} • id=${s.id}"
            binding.btnMenu.setOnClickListener { v ->
                UiFeedback.playClickSound(v)
                PopupMenu(v.context, v).apply {
                    menuInflater.inflate(R.menu.menu_entity_actions, menu)
                    setOnMenuItemClickListener { mi ->
                        when (mi.itemId) {
                            R.id.action_edit -> {
                                onEdit(s); true
                            }
                            R.id.action_delete -> {
                                onDelete(s); true
                            }
                            else -> false
                        }
                    }
                    show()
                }
            }
        }
    }
}
