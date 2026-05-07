package com.nusantara.hris.ui.user

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.Employee
import com.nusantara.hris.data.model.User
import kotlinx.coroutines.launch

class UserManagementActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var adapter: UserAdapter
    private var userRole = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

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
            val employees = db.employeeDao().getAllEmployees()
            runOnUiThread {
                adapter = UserAdapter(
                    users,
                    onDelete  = { user -> confirmDeleteUser(user) },
                    onLink    = { user -> showLinkEmployeeDialog(user, employees, users) }
                )
                rvUsers.adapter = adapter
            }
        }
    }

    private fun showAddUserDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null)
        val etUsername  = view.findViewById<EditText>(R.id.etNewUsername)
        val etPassword  = view.findViewById<EditText>(R.id.etNewPassword)
        val spinRole    = view.findViewById<Spinner>(R.id.spinnerRole)
        val spinEmp     = view.findViewById<Spinner>(R.id.spinnerEmployee)
        val tvEmpLabel  = view.findViewById<TextView>(R.id.tvEmployeeLabel)

        val roles = if (userRole == "ADMIN")
            arrayOf("EMPLOYEE", "DEPT_MANAGER", "HR_MANAGER", "ADMIN")
        else
            arrayOf("EMPLOYEE", "DEPT_MANAGER")

        spinRole.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        // Load employees yang belum punya akun
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val allUsers = db.userDao().getAllUsers()
            val linkedIds = allUsers.mapNotNull { it.employeeId }.toSet()
            val freeEmps  = db.employeeDao().getAllEmployees().filter { it.id !in linkedIds }

            runOnUiThread {
                val empOptions = mutableListOf("— Tidak dihubungkan —")
                empOptions.addAll(freeEmps.map { "${it.name} (${it.employeeCode})" })

                spinEmp.adapter = ArrayAdapter(this@UserManagementActivity,
                    android.R.layout.simple_spinner_item, empOptions)
                    .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

                tvEmpLabel.visibility = android.view.View.VISIBLE
                spinEmp.visibility    = android.view.View.VISIBLE

                AlertDialog.Builder(this@UserManagementActivity)
                    .setTitle("Tambah Akun Baru")
                    .setView(view)
                    .setPositiveButton("Simpan") { _, _ ->
                        val uname = etUsername.text.toString().trim()
                        val pass  = etPassword.text.toString().trim()
                        val role  = roles[spinRole.selectedItemPosition]
                        val selIdx = spinEmp.selectedItemPosition
                        val linkedEmpId: Int? = if (selIdx > 0) freeEmps[selIdx - 1].id else null

                        if (uname.isEmpty() || pass.isEmpty()) {
                            Toast.makeText(this@UserManagementActivity,
                                "Username dan password wajib diisi!", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }

                        lifecycleScope.launch {
                            val dbInner = HrisDatabase.getDatabase(applicationContext)
                            val exist = dbInner.userDao().getUserByUsername(uname)
                            if (exist != null) {
                                runOnUiThread {
                                    Toast.makeText(this@UserManagementActivity,
                                        "Username sudah digunakan!", Toast.LENGTH_SHORT).show()
                                }
                                return@launch
                            }
                            dbInner.userDao().insert(User(
                                username   = uname,
                                password   = pass,
                                role       = role,
                                employeeId = linkedEmpId
                            ))
                            runOnUiThread {
                                val msg = if (linkedEmpId != null)
                                    "✅ Akun $uname dibuat & dihubungkan ke karyawan!"
                                else
                                    "✅ Akun $uname berhasil dibuat!"
                                Toast.makeText(this@UserManagementActivity, msg, Toast.LENGTH_SHORT).show()
                                loadUsers()
                            }
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun showLinkEmployeeDialog(user: User, allEmployees: List<Employee>, allUsers: List<User>) {
        val linkedIds = allUsers.mapNotNull { it.employeeId }.filter { it != user.employeeId }.toSet()
        val freeEmps  = allEmployees.filter { it.id !in linkedIds }

        val options = mutableListOf("— Putus koneksi —")
        options.addAll(freeEmps.map { "${it.name} (${it.employeeCode})" })

        var currentIdx = 0
        if (user.employeeId != null) {
            val idx = freeEmps.indexOfFirst { it.id == user.employeeId }
            if (idx >= 0) currentIdx = idx + 1
        }

        AlertDialog.Builder(this)
            .setTitle("🔗 Hubungkan Akun ke Karyawan")
            .setMessage("Akun: ${user.username} (${user.role})")
            .setSingleChoiceItems(options.toTypedArray(), currentIdx) { dialog, which ->
                val newEmpId: Int? = if (which == 0) null else freeEmps[which - 1].id
                lifecycleScope.launch {
                    val db = HrisDatabase.getDatabase(applicationContext)
                    db.userDao().update(user.copy(employeeId = newEmpId))
                    runOnUiThread {
                        val msg = if (newEmpId != null)
                            "✅ Akun ${user.username} terhubung ke ${freeEmps[which-1].name}"
                        else
                            "⚠️ Koneksi karyawan diputus dari ${user.username}"
                        Toast.makeText(this@UserManagementActivity, msg, Toast.LENGTH_SHORT).show()
                        loadUsers()
                        dialog.dismiss()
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
                        Toast.makeText(this@UserManagementActivity,
                            "Akun ${user.username} dihapus", Toast.LENGTH_SHORT).show()
                        loadUsers()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() { super.onResume(); loadUsers() }
}
