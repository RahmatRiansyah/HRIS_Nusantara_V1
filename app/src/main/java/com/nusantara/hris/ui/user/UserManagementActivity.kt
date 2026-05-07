package com.nusantara.hris.ui.user

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.User
import kotlinx.coroutines.launch

class UserManagementActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var adapter: UserAdapter
    private var userRole = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_user_management)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        userRole = intent.getStringExtra("USER_ROLE") ?: ""

        rvUsers = findViewById(R.id.rvUsers)
        rvUsers.layoutManager = LinearLayoutManager(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(
            R.id.fabAddUser).setOnClickListener { showAddUserDialog() }

        loadUsers()
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            val db    = HrisDatabase.getDatabase(applicationContext)
            val users = db.userDao().getAllUsers()
            runOnUiThread {
                adapter = UserAdapter(users) { user -> confirmDeleteUser(user) }
                rvUsers.adapter = adapter
            }
        }
    }

    private fun showAddUserDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null)
        val etUsername = view.findViewById<EditText>(R.id.etNewUsername)
        val etPassword = view.findViewById<EditText>(R.id.etNewPassword)
        val spinRole   = view.findViewById<Spinner>(R.id.spinnerRole)

        val roles = if (userRole == "ADMIN")
            arrayOf("EMPLOYEE", "DEPT_MANAGER", "HR_MANAGER", "ADMIN")
        else
            arrayOf("EMPLOYEE", "DEPT_MANAGER")

        spinRole.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        AlertDialog.Builder(this)
            .setTitle("Tambah Akun Baru")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->
                val uname = etUsername.text.toString().trim()
                val pass  = etPassword.text.toString().trim()
                val role  = roles[spinRole.selectedItemPosition]

                if (uname.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Username dan password wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    val db   = HrisDatabase.getDatabase(applicationContext)
                    val exist = db.userDao().getUserByUsername(uname)
                    if (exist != null) {
                        runOnUiThread { Toast.makeText(this@UserManagementActivity, "Username sudah digunakan!", Toast.LENGTH_SHORT).show() }
                        return@launch
                    }
                    db.userDao().insert(User(username = uname, password = pass, role = role))
                    runOnUiThread {
                        Toast.makeText(this@UserManagementActivity, "✅ Akun $uname berhasil dibuat!", Toast.LENGTH_SHORT).show()
                        loadUsers()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteUser(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Akun")
            .setMessage("Hapus akun '${user.username}' (${user.role})?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    val db = HrisDatabase.getDatabase(applicationContext)
                    db.userDao().delete(user)
                    runOnUiThread {
                        Toast.makeText(this@UserManagementActivity, "Akun ${user.username} dihapus", Toast.LENGTH_SHORT).show()
                        loadUsers()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() { super.onResume(); loadUsers() }
}
