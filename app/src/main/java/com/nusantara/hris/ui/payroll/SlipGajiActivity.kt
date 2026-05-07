package com.nusantara.hris.ui.payroll

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class SlipGajiActivity : AppCompatActivity() {

    private lateinit var rvSlipGaji: RecyclerView
    private lateinit var adapter: PayrollAdapter
    private var employeeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_slip_gaji)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)

        rvSlipGaji = findViewById(R.id.rvSlipGaji)
        adapter = PayrollAdapter(emptyList())
        rvSlipGaji.layoutManager = LinearLayoutManager(this)
        rvSlipGaji.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        loadSlipGaji()
    }

    private fun loadSlipGaji() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val payrollList = db.payrollDao().getPayrollByEmployee(employeeId)
            val employee = db.employeeDao().getEmployeeById(employeeId)
            val empMap = if (employee != null) mapOf(employee.id to employee.name) else emptyMap()

            runOnUiThread {
                if (payrollList.isEmpty()) {
                    Toast.makeText(
                        this@SlipGajiActivity,
                        "Belum ada data slip gaji",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                adapter = PayrollAdapter(payrollList.sortedByDescending { it.id }, empMap)
                rvSlipGaji.adapter = adapter
            }
        }
    }
}