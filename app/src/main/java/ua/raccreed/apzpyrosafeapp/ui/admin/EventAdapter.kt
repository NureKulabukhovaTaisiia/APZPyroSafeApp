package ua.raccreed.apzpyrosafeapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.data.model.EventItem
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminEntityRowBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

class EventAdapter(
    private val items: MutableList<EventItem>,
    private val onEdit: (EventItem) -> Unit,
    private val onResolve: (EventItem) -> Unit,
    private val onDelete: (EventItem) -> Unit
) : RecyclerView.Adapter<EventAdapter.VH>() {

    fun updateItems(new: List<EventItem>) {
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
        return VH(binding, onEdit, onResolve, onDelete)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemAdminEntityRowBinding,
        private val onEdit: (EventItem) -> Unit,
        private val onResolve: (EventItem) -> Unit,
        private val onDelete: (EventItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(e: EventItem) {
            binding.tvTitle.text = "Івент #${e.id} — ${e.severity ?: "—"}"
            binding.tvSubtitle.text =
                "${e.sensorName ?: "—"} • ${e.status ?: "—"} • ${e.createdAt ?: ""}"
            binding.btnMenu.setOnClickListener { v ->
                UiFeedback.playClickSound(v)
                PopupMenu(v.context, v).apply {
                    menuInflater.inflate(R.menu.menu_event_actions, menu)
                    val resolved = e.status.equals("Resolved", ignoreCase = true)
                    menu.findItem(R.id.action_resolve).isVisible = !resolved
                    setOnMenuItemClickListener { mi ->
                        when (mi.itemId) {
                            R.id.action_edit -> {
                                onEdit(e); true
                            }
                            R.id.action_resolve -> {
                                onResolve(e); true
                            }
                            R.id.action_delete -> {
                                onDelete(e); true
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
