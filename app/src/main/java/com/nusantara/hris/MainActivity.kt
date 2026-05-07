package com.nusantara.hris

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.User
import com.nusantara.hris.ui.dashboard.DashboardActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin   = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)

        createDefaultUsers()

        btnLogin.setOnClickListener {
            val u = etUsername.text.toString().trim()
            val p = etPassword.text.toString().trim()
            if (u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_empty_credentials), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            doLogin(u, p)
        }
    }

    private fun doLogin(username: String, password: String) {
        progressBar.visibility = View.VISIBLE
        btnLogin.isEnabled = false
        lifecycleScope.launch {
            val db   = HrisDatabase.getDatabase(applicationContext)
            val user = db.userDao().login(username, password)
            runOnUiThread {
                progressBar.visibility = View.GONE
                btnLogin.isEnabled = true
                if (user != null) {
                    val intent = Intent(this@MainActivity, DashboardActivity::class.java)
                    intent.putExtra("USER_ROLE",    user.role)
                    intent.putExtra("USER_ID",      user.id)
                    intent.putExtra("USERNAME",     user.username)
                    intent.putExtra("EMPLOYEE_ID",  user.employeeId ?: -1)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@MainActivity, getString(R.string.error_invalid_credentials), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun createDefaultUsers() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            if (db.userDao().getAllUsers().isEmpty()) {
                db.userDao().insert(User(username = "admin",      password = "admin123", role = "ADMIN"))
                db.userDao().insert(User(username = "hrmanager",  password = "hr123",    role = "HR_MANAGER"))
                db.userDao().insert(User(username = "manager",    password = "mgr123",   role = "DEPT_MANAGER"))
                db.userDao().insert(User(username = "employee",   password = "emp123",   role = "EMPLOYEE"))
            }
        }
    }
}
