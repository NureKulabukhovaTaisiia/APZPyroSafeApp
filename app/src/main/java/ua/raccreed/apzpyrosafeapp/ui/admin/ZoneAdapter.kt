package ua.raccreed.apzpyrosafeapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.data.model.Zone
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminEntityRowBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

class ZoneAdapter(
    private val items: MutableList<Zone>,
    private val onEdit: (Zone) -> Unit,
    private val onDelete: (Zone) -> Unit
) : RecyclerView.Adapter<ZoneAdapter.VH>() {

    fun updateItems(new: List<Zone>) {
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
        private val onEdit: (Zone) -> Unit,
        private val onDelete: (Zone) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(zone: Zone) {
            binding.tvTitle.text = zone.zoneName ?: "Зона #${zone.id}"
            binding.tvSubtitle.text =
                "Поверх ${zone.floor ?: "—"} • ${zone.area ?: "—"} м² • id=${zone.id}"
            binding.btnMenu.setOnClickListener { v ->
                UiFeedback.playClickSound(v)
                PopupMenu(v.context, v).apply {
                    menuInflater.inflate(R.menu.menu_entity_actions, menu)
                    setOnMenuItemClickListener { mi ->
                        when (mi.itemId) {
                            R.id.action_edit -> {
                                onEdit(zone); true
                            }
                            R.id.action_delete -> {
                                onDelete(zone); true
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
