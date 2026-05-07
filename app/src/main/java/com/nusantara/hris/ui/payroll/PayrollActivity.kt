package com.nusantara.hris.ui.payroll

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.nusantara.hris.data.model.Employee
import com.nusantara.hris.data.model.Payroll
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class PayrollActivity : AppCompatActivity() {

    private lateinit var spinnerEmployee: Spinner
    private lateinit var etMonth: EditText
    private lateinit var etBasicSalary: EditText
    private lateinit var etAllowance: EditText
    private lateinit var etDeduction: EditText
    private lateinit var tvTotalSalary: TextView
    private lateinit var btnCalculate: Button
    private lateinit var rvPayroll: RecyclerView
    private lateinit var adapter: PayrollAdapter

    private var employees = listOf<Employee>()
    private val format = NumberFormat.getNumberInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_payroll)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        spinnerEmployee = findViewById(R.id.spinnerEmployee)
        etMonth         = findViewById(R.id.etMonth)
        etBasicSalary   = findViewById(R.id.etBasicSalary)
        etAllowance     = findViewById(R.id.etAllowance)
        etDeduction     = findViewById(R.id.etDeduction)
        tvTotalSalary   = findViewById(R.id.tvTotalSalary)
        btnCalculate    = findViewById(R.id.btnCalculate)
        rvPayroll       = findViewById(R.id.rvPayroll)

        adapter = PayrollAdapter(emptyList(), emptyMap()) { payroll -> updatePayrollStatus(payroll) }
        rvPayroll.layoutManager = LinearLayoutManager(this)
        rvPayroll.adapter = adapter

        // DatePicker untuk bulan
        etMonth.isFocusable = false
        etMonth.setOnClickListener {
            val cal = android.app.DatePickerDialog(this, { _, year, month, _ ->
                etMonth.setText(String.format("%04d-%02d", year, month + 1))
            }, java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
               java.util.Calendar.getInstance().get(java.util.Calendar.MONTH), 1)
            cal.show()
        }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calculateTotal() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        etBasicSalary.addTextChangedListener(watcher)
        etAllowance.addTextChangedListener(watcher)
        etDeduction.addTextChangedListener(watcher)

        btnCalculate.setOnClickListener { savePayroll() }

        loadEmployees()
        loadPayrollHistory()
    }

    private fun calculateTotal() {
        val basic     = etBasicSalary.text.toString().toDoubleOrNull() ?: 0.0
        val allowance = etAllowance.text.toString().toDoubleOrNull() ?: 0.0
        val deduction = etDeduction.text.toString().toDoubleOrNull() ?: 0.0
        tvTotalSalary.text = "Rp ${format.format(basic + allowance - deduction)}"
    }

    private fun loadEmployees() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            employees = db.employeeDao().getAllEmployees()
            runOnUiThread {
                spinnerEmployee.adapter = ArrayAdapter(
                    this@PayrollActivity,
                    android.R.layout.simple_spinner_item,
                    employees.map { "${it.employeeCode} - ${it.name}" }
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            }
        }
    }

    private fun savePayroll() {
        if (employees.isEmpty()) { Toast.makeText(this, "Belum ada karyawan!", Toast.LENGTH_SHORT).show(); return }

        val month   = etMonth.text.toString().trim()
        val basic   = etBasicSalary.text.toString().toDoubleOrNull()
        val allowance = etAllowance.text.toString().toDoubleOrNull() ?: 0.0
        val deduction = etDeduction.text.toString().toDoubleOrNull() ?: 0.0

        if (month.isEmpty() || basic == null) {
            Toast.makeText(this, "Bulan dan Gaji Pokok wajib diisi!", Toast.LENGTH_SHORT).show(); return
        }

        val selectedEmployee = employees[spinnerEmployee.selectedItemPosition]
        val total = basic + allowance - deduction

        val payroll = Payroll(
            employeeId  = selectedEmployee.id,
            month       = month,
            basicSalary = basic,
            allowance   = allowance,
            deduction   = deduction,
            totalSalary = total,
            status      = "PENDING"   // Status awal: menunggu persetujuan
        )

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            db.payrollDao().insert(payroll)
            runOnUiThread {
                Toast.makeText(this@PayrollActivity,
                    "✅ Penggajian ${selectedEmployee.name} berhasil disimpan!\n" +
                    "Total: Rp ${format.format(total)}\nStatus: Menunggu Persetujuan",
                    Toast.LENGTH_LONG).show()
                etMonth.text.clear(); etBasicSalary.text.clear()
                etAllowance.text.clear(); etDeduction.text.clear()
                tvTotalSalary.text = "Rp 0"
                loadPayrollHistory()
            }
        }
    }

    private fun updatePayrollStatus(payroll: Payroll) {
        val nextStatus = when (payroll.status) {
            "PENDING"  -> "APPROVED"
            "APPROVED" -> "PAID"
            else       -> return
        }
        val label = when (nextStatus) {
            "APPROVED" -> "Disetujui ✅"
            "PAID"     -> "Dibayar 💰"
            else       -> nextStatus
        }
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            db.payrollDao().update(payroll.copy(status = nextStatus))
            runOnUiThread {
                Toast.makeText(this@PayrollActivity, "Status diubah ke: $label", Toast.LENGTH_SHORT).show()
                loadPayrollHistory()
            }
        }
    }

    private fun loadPayrollHistory() {
        lifecycleScope.launch {
            val db     = HrisDatabase.getDatabase(applicationContext)
            val allEmp = db.employeeDao().getAllEmployees()
            val empMap = allEmp.associate { it.id to it.name }
            val list   = mutableListOf<Payroll>()
            allEmp.forEach { list.addAll(db.payrollDao().getPayrollByEmployee(it.id)) }
            runOnUiThread {
                adapter = PayrollAdapter(list.sortedByDescending { it.id }, empMap) { p -> updatePayrollStatus(p) }
                rvPayroll.adapter = adapter
            }
        }
    }

    override fun onResume() { super.onResume(); loadPayrollHistory() }
}
