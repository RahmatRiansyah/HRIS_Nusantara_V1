package com.nusantara.hris.ui.employee

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.Employee
import com.nusantara.hris.data.model.User
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEmployeeActivity : AppCompatActivity() {

    private lateinit var etEmployeeCode: EditText
    private lateinit var etName: EditText
    private lateinit var etDepartment: EditText
    private lateinit var etPosition: EditText
    private lateinit var etDateOfHire: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var rgStatus: RadioGroup
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_add_employee)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        etEmployeeCode = findViewById(R.id.etEmployeeCode)
        etName         = findViewById(R.id.etName)
        etDepartment   = findViewById(R.id.etDepartment)
        etPosition     = findViewById(R.id.etPosition)
        etDateOfHire   = findViewById(R.id.etDateOfHire)
        etPhone        = findViewById(R.id.etPhone)
        etEmail        = findViewById(R.id.etEmail)
        rgStatus       = findViewById(R.id.rgStatus)
        btnSave        = findViewById(R.id.btnSave)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // DatePickerDialog saat klik tanggal
        etDateOfHire.isFocusable = false
        etDateOfHire.setOnClickListener { showDatePicker() }

        // Auto-generate ID karyawan saat departemen kehilangan fokus
        etDepartment.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && etDepartment.text.isNotEmpty() && etEmployeeCode.text.isEmpty()) {
                autoGenerateCode(etDepartment.text.toString().trim())
            }
        }

        btnSave.setOnClickListener { saveEmployee() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            etDateOfHire.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun autoGenerateCode(dept: String) {
        lifecycleScope.launch {
            val db     = HrisDatabase.getDatabase(applicationContext)
            val prefix = getDeptPrefix(dept)
            val all    = db.employeeDao().getAllEmployees()
            val count  = all.count { it.employeeCode.startsWith(prefix) }
            val code   = "$prefix-${(count + 1).toString().padStart(3, '0')}"
            runOnUiThread { etEmployeeCode.setText(code) }
        }
    }

    private fun getDeptPrefix(dept: String) = when (dept.uppercase().trim()) {
        "IT", "TEKNOLOGI", "INFORMATION TECHNOLOGY" -> "IT"
        "HRD", "HR", "HUMAN RESOURCE"               -> "HR"
        "KEUANGAN", "FINANCE", "AKUNTANSI"           -> "FIN"
        "PRODUKSI", "MANUFACTURING"                  -> "PRD"
        "MARKETING", "PEMASARAN"                     -> "MKT"
        "OPERASIONAL", "OPERATIONAL"                 -> "OPS"
        "LEGAL"                                      -> "LGL"
        else -> dept.take(3).uppercase().replace(" ", "")
    }

    private fun saveEmployee() {
        val code  = etEmployeeCode.text.toString().trim()
        val name  = etName.text.toString().trim()
        val dept  = etDepartment.text.toString().trim()
        val pos   = etPosition.text.toString().trim()
        val date  = etDateOfHire.text.toString().trim()

        if (code.isEmpty() || name.isEmpty() || dept.isEmpty() || pos.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Mohon isi semua field yang wajib (*)", Toast.LENGTH_SHORT).show()
            return
        }

        val status = if (rgStatus.checkedRadioButtonId == R.id.rbPermanent) "PERMANENT" else "CONTRACT"

        val employee = Employee(
            employeeCode = code,
            name         = name,
            department   = dept,
            position     = pos,
            dateOfHire   = date,
            status       = status,
            phone        = etPhone.text.toString().trim(),
            email        = etEmail.text.toString().trim()
        )

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)

            // Cek apakah kode sudah dipakai
            val existing = db.employeeDao().getAllEmployees().find { it.employeeCode == code }
            if (existing != null) {
                runOnUiThread {
                    Toast.makeText(this@AddEmployeeActivity, "ID $code sudah digunakan!", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            db.employeeDao().insert(employee)

            // Ambil ID yang baru saja di-insert
            val inserted = db.employeeDao().getAllEmployees().find { it.employeeCode == code }

            // Buat akun user otomatis
            val username = name.lowercase().replace(" ", ".").take(20)
            val usernameExists = db.userDao().getUserByUsername(username)
            val finalUsername = if (usernameExists != null) "${username}.${inserted?.id ?: ""}" else username

            val newUser = User(
                username   = finalUsername,
                password   = "karyawan123",
                role       = "EMPLOYEE",
                employeeId = inserted?.id
            )
            db.userDao().insert(newUser)

            runOnUiThread {
                Toast.makeText(
                    this@AddEmployeeActivity,
                    "✅ Karyawan $name berhasil ditambahkan!\n" +
                    "🔑 Akun: $finalUsername / karyawan123",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }
}
