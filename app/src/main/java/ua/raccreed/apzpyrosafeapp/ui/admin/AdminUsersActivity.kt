package ua.raccreed.apzpyrosafeapp.ui.admin

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ua.raccreed.apzpyrosafeapp.R
import ua.raccreed.apzpyrosafeapp.databinding.ActivityAdminCrudBinding
import ua.raccreed.apzpyrosafeapp.databinding.DialogUserFormBinding
import ua.raccreed.apzpyrosafeapp.data.model.RegisterRequest
import ua.raccreed.apzpyrosafeapp.data.model.UpdateUserRequest
import ua.raccreed.apzpyrosafeapp.data.model.UserListItem
import ua.raccreed.apzpyrosafeapp.data.repository.PyroSafeRepository
import ua.raccreed.apzpyrosafeapp.utils.SessionManager
import ua.raccreed.apzpyrosafeapp.utils.setNavigationOnClickWithFeedback
import ua.raccreed.apzpyrosafeapp.utils.setOnClickWithFeedback

class AdminUsersActivity : AdminBaseActivity() {

    private lateinit var binding: ActivityAdminCrudBinding
    private val repo = PyroSafeRepository()
    private val session by lazy { SessionManager(this) }
    private lateinit var adapter: UserAdapter
    private val users = mutableListOf<UserListItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAdmin()) return
        binding = ActivityAdminCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title = "Користувачі"
        binding.toolbar.setNavigationOnClickWithFeedback { onBackPressedDispatcher.onBackPressed() }
        binding.toolbar.inflateMenu(R.menu.menu_admin_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_refresh) {
                load()
                true
            } else false
        }

        adapter = UserAdapter(
            users,
            currentUserId = session.getUserId(),
            onEdit = { showUserDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.fabAdd.setOnClickWithFeedback { showUserDialog(null) }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                adapter.updateItems(repo.getUsers())
            } catch (e: Exception) {
                Snackbar.make(
                    binding.recycler,
                    e.message ?: "Перевірте GET /api/users на сервері",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showUserDialog(user: UserListItem?) {
        val dialogBinding = DialogUserFormBinding.inflate(layoutInflater)
        val isCreate = user == null
        dialogBinding.tvPasswordHint.visibility = if (isCreate) View.GONE else View.VISIBLE
        if (isCreate) {
            dialogBinding.tilPassword.hint = "Пароль *"
        } else {
            dialogBinding.tilPassword.hint = "Новий пароль (необов’язково)"
        }
        user?.let { u ->
            dialogBinding.etUsername.setText(u.username.orEmpty())
            dialogBinding.etEmail.setText(u.email.orEmpty())
            dialogBinding.etPhone.setText(u.phone.orEmpty())
            dialogBinding.switchAdmin.isChecked = u.userRole == true
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (isCreate) "Новий користувач" else "Редагувати користувача")
            .setView(dialogBinding.root)
            .create()
        dialogBinding.btnCancel.setOnClickWithFeedback { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickWithFeedback {
            val username = dialogBinding.etUsername.text?.toString()?.trim().orEmpty()
            val email = dialogBinding.etEmail.text?.toString()?.trim().orEmpty()
            val phone = dialogBinding.etPhone.text?.toString()?.trim().orEmpty()
            val role = dialogBinding.switchAdmin.isChecked
            val password = dialogBinding.etPassword.text?.toString()?.trim().orEmpty()

            if (username.isEmpty() || email.isEmpty()) {
                Snackbar.make(binding.recycler, "Ім’я та email обов’язкові", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }
            if (isCreate && password.length < 3) {
                Snackbar.make(binding.recycler, "Пароль мінімум 3 символи", Snackbar.LENGTH_SHORT).show()
                return@setOnClickWithFeedback
            }

            val existing = user
            lifecycleScope.launch {
                try {
                    if (isCreate) {
                        repo.createUser(
                            RegisterRequest(
                                username = username,
                                email = email,
                                phone = phone.ifBlank { "—" },
                                password = password,
                                userRole = role
                            )
                        )
                    } else {
                        val u = existing ?: return@launch
                        repo.updateUser(
                            u.id,
                            UpdateUserRequest(
                                username = username,
                                email = email,
                                phone = phone.ifBlank { null },
                                userRole = role,
                                password = password
                            )
                        )
                    }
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

    private fun confirmDelete(user: UserListItem) {
        if (user.id == session.getUserId()) {
            Snackbar.make(binding.recycler, "Не можна видалити поточний акаунт", Snackbar.LENGTH_LONG).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Видалити користувача?")
            .setPositiveButton("Видалити") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repo.deleteUser(user.id)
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
