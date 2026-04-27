package ua.raccreed.apzpyrosafeapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.data.model.Sensor
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminEntityRowBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

class SensorAdapter(
    private val items: MutableList<Sensor>,
    private val onEdit: (Sensor) -> Unit,
    private val onDelete: (Sensor) -> Unit
) : RecyclerView.Adapter<SensorAdapter.VH>() {

    fun updateItems(new: List<Sensor>) {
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
        private val onEdit: (Sensor) -> Unit,
        private val onDelete: (Sensor) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(s: Sensor) {
            binding.tvTitle.text = s.sensorName ?: "Сенсор #${s.id}"
            binding.tvSubtitle.text =
                "${s.sensorType ?: "—"} • ${s.sensorValue ?: "—"} • ${s.status ?: "—"} • zone=${s.zoneID} • id=${s.id}"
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
