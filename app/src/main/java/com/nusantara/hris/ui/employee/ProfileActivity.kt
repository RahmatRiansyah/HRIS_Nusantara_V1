package com.nusantara.hris.ui.employee

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private var userId     = -1
    private var employeeId = -1
    private var username   = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        userId     = intent.getIntExtra("USER_ID",     -1)
        employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)
        username   = intent.getStringExtra("USERNAME") ?: ""

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Poin 5: Tombol ganti password
        findViewById<Button>(R.id.btnChangePassword).setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java)
                .putExtra("USER_ID", userId))
        }

        loadProfile()
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)

            var empId = employeeId
            if (empId == -1 && userId != -1) {
                val user = db.userDao().getUserById(userId)
                empId = user?.employeeId ?: -1
            }

            val employee    = if (empId != -1) db.employeeDao().getEmployeeById(empId) else null
            val attendances = if (empId != -1) db.attendanceDao().getAttendanceByEmployee(empId) else emptyList()
            val payrolls    = if (empId != -1) db.payrollDao().getPayrollByEmployee(empId)    else emptyList()
            val leaves      = if (empId != -1) db.leaveRequestDao().getLeaveByEmployee(empId) else emptyList()

            val totalHadir = attendances.count { it.status == "PRESENT" }
            val totalCuti  = leaves.size
            val lastGaji   = payrolls.sortedByDescending { it.id }.firstOrNull()

            runOnUiThread {
                val tvAvatar = findViewById<TextView>(R.id.tvAvatar)
                tvAvatar.text = username.firstOrNull()?.uppercase() ?: "?"

                if (employee != null) {
                    findViewById<TextView>(R.id.tvName).text       = employee.name
                    findViewById<TextView>(R.id.tvPosition).text   = "${employee.position} — ${employee.department}"
                    findViewById<TextView>(R.id.tvEmployeeId).text = "ID: ${employee.employeeCode}"
                    findViewById<TextView>(R.id.tvStatus).text     =
                        if (employee.status == "PERMANENT") "🟢 Karyawan Tetap" else "🟡 Karyawan Kontrak"
                    findViewById<TextView>(R.id.tvPhone).text    = employee.phone.ifEmpty { "-" }
                    findViewById<TextView>(R.id.tvEmail).text    = employee.email.ifEmpty { "-" }
                    findViewById<TextView>(R.id.tvJoinDate).text = employee.dateOfHire
                } else {
                    findViewById<TextView>(R.id.tvName).text       = username
                    findViewById<TextView>(R.id.tvPosition).text   = "Data karyawan belum ditautkan"
                    findViewById<TextView>(R.id.tvEmployeeId).text = "-"
                }

                val fmt = java.text.NumberFormat.getNumberInstance(java.util.Locale("id","ID"))
                findViewById<TextView>(R.id.tvStatHadir).text = totalHadir.toString()
                findViewById<TextView>(R.id.tvStatCuti).text  = totalCuti.toString()
                findViewById<TextView>(R.id.tvStatGaji).text  =
                    if (lastGaji != null) "Rp ${fmt.format(lastGaji.totalSalary)}" else "-"
            }
        }
    }
}
