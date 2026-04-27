package ua.raccreed.apzpyrosafeapp.ui.admin

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ua.raccreed.apzpyrosafeapp.databinding.ItemAdminDashboardBinding
import ua.raccreed.apzpyrosafeapp.utils.UiFeedback

data class AdminDashboardItem(
    val title: String,
    val subtitle: String,
    val icon: String,
    val target: Class<out Activity>
)

class AdminDashboardAdapter(
    private val items: List<AdminDashboardItem>
) : RecyclerView.Adapter<AdminDashboardAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAdminDashboardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(private val binding: ItemAdminDashboardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AdminDashboardItem) {
            binding.tvIcon.text = item.icon
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
            binding.root.setOnClickListener {
                UiFeedback.playClickSound(binding.root)
                val ctx = binding.root.context
                ctx.startActivity(Intent(ctx, item.target))
            }
        }
    }
}
