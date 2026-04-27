package ua.raccreed.apzpyrosafeapp.ui.admin

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.data.model.UserListItem
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminUserRowBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

class UserAdapter(
    private val items: MutableList<UserListItem>,
    private val currentUserId: Int,
    private val onEdit: (UserListItem) -> Unit,
    private val onDelete: (UserListItem) -> Unit
) : RecyclerView.Adapter<UserAdapter.VH>() {

    fun updateItems(new: List<UserListItem>) {
        items.clear()
        items.addAll(new)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAdminUserRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, currentUserId, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemAdminUserRowBinding,
        private val currentUserId: Int,
        private val onEdit: (UserListItem) -> Unit,
        private val onDelete: (UserListItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(u: UserListItem) {
            binding.tvTitle.text = u.username ?: "id=${u.id}"
            binding.tvSubtitle.text = u.email ?: ""
            val admin = u.userRole == true
            binding.chipRole.text = if (admin) "Адмін" else "Охоронець"
            binding.chipRole.setTextColor(Color.parseColor("#0a0a0a"))
            binding.chipRole.chipBackgroundColor = ColorStateList.valueOf(
                if (admin) Color.parseColor("#ffaa00") else Color.parseColor("#00bfff")
            )

            binding.btnMenu.setOnClickListener { v ->
                UiFeedback.playClickSound(v)
                PopupMenu(v.context, v).apply {
                    menuInflater.inflate(R.menu.menu_entity_actions, menu)
                    menu.findItem(R.id.action_delete).isVisible = u.id != currentUserId
                    setOnMenuItemClickListener { mi ->
                        when (mi.itemId) {
                            R.id.action_edit -> {
                                onEdit(u); true
                            }
                            R.id.action_delete -> {
                                onDelete(u); true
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
