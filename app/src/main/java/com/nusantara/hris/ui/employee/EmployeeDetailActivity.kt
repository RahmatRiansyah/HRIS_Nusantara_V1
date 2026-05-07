package com.nusantara.hris.ui.employee

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.data.database.HrisDatabase
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class EmployeeDetailActivity : AppCompatActivity() {

    private lateinit var tvDetail: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Buat layout programmatic
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 48, 48, 48)
        layout.setBackgroundColor(android.graphics.Color.parseColor("#F0F2F5"))

        tvDetail = TextView(this)
        tvDetail.textSize = 15f
        tvDetail.setTextColor(android.graphics.Color.parseColor("#212121"))
        tvDetail.setLineSpacing(0f, 1.5f)
        tvDetail.text = "Memuat data..."

        btnBack = Button(this)
        btnBack.text = "← Kembali"
        btnBack.setOnClickListener { finish() }

        layout.addView(tvDetail)
        layout.addView(btnBack)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(layout)

        // Load data
        val employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)
        loadEmployee(employeeId)
    }

    private fun loadEmployee(employeeId: Int) {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val employee = db.employeeDao().getEmployeeById(employeeId)

            runOnUiThread {
                if (employee != null) {
                    tvDetail.text = """
                        👤 DETAIL KARYAWAN
                        
                        ID        : ${employee.employeeCode}
                        Nama      : ${employee.name}
                        Departemen: ${employee.department}
                        Jabatan   : ${employee.position}
                        Tgl Masuk : ${employee.dateOfHire}
                        Status    : ${if (employee.status == "PERMANENT") "Karyawan Tetap" else "Karyawan Kontrak"}
                        No. HP    : ${employee.phone.ifEmpty { "-" }}
                        Email     : ${employee.email.ifEmpty { "-" }}
                    """.trimIndent()
                } else {
                    Toast.makeText(
                        this@EmployeeDetailActivity,
                        "Data tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }
    }
}