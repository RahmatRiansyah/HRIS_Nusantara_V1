package com.nusantara.hris.ui.attendance

import android.app.DatePickerDialog
import android.os.Bundle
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
import com.nusantara.hris.data.model.LeaveRequest
import com.nusantara.hris.ui.settings.SettingsActivity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

class LeaveRequestActivity : AppCompatActivity() {

    private lateinit var spinnerLeaveType: Spinner
    private lateinit var etStartDate: EditText
    private lateinit var etEndDate: EditText
    private lateinit var etReason: EditText
    private lateinit var btnSubmit: Button
    private lateinit var rvLeaveHistory: RecyclerView
    private lateinit var adapter: LeaveAdapter

    private var employeeId: Int = -1
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_leave_request)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)
        userId     = intent.getIntExtra("USER_ID", -1)

        spinnerLeaveType = findViewById(R.id.spinnerLeaveType)
        etStartDate      = findViewById(R.id.etStartDate)
        etEndDate        = findViewById(R.id.etEndDate)
        etReason         = findViewById(R.id.etReason)
        btnSubmit        = findViewById(R.id.btnSubmit)
        rvLeaveHistory   = findViewById(R.id.rvLeaveHistory)

        val leaveTypes = arrayOf("Cuti Tahunan","Cuti Sakit","Cuti Darurat","Cuti Melahirkan","Cuti Menikah")
        spinnerLeaveType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, leaveTypes)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        adapter = LeaveAdapter(emptyList())
        rvLeaveHistory.layoutManager = LinearLayoutManager(this)
        rvLeaveHistory.adapter = adapter

        etStartDate.isFocusable = false
        etStartDate.setOnClickListener { showDatePicker(etStartDate) }
        etEndDate.isFocusable = false
        etEndDate.setOnClickListener { showDatePicker(etEndDate) }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnSubmit.setOnClickListener { submitLeave() }

        resolveEmployeeId()
    }

    private fun resolveEmployeeId() {
        if (employeeId != -1) { loadHistory(); return }
        if (userId == -1) return
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val user = db.userDao().getUserById(userId)
            employeeId = user?.employeeId ?: -1
            runOnUiThread { loadHistory() }
        }
    }

    private fun showDatePicker(target: EditText) {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            target.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onResume() { super.onResume(); loadHistory() }

    private fun getLeaveTypeCode(position: Int) = when (position) {
        0 -> "ANNUAL"; 1 -> "SICK"; 2 -> "EMERGENCY"; 3 -> "MATERNITY"; 4 -> "MARRIAGE"
        else -> "ANNUAL"
    }

    // Hitung jumlah hari antara dua tanggal (inklusif)
    private fun countDays(startDate: String, endDate: String): Int {
        return try {
            val sdf   = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val start = sdf.parse(startDate)!!
            val end   = sdf.parse(endDate)!!
            val diff  = abs(end.time - start.time)
            (diff / (1000 * 60 * 60 * 24)).toInt() + 1
        } catch (e: Exception) { 1 }
    }

    private fun submitLeave() {
        val startDate = etStartDate.text.toString().trim()
        val endDate   = etEndDate.text.toString().trim()
        val reason    = etReason.text.toString().trim()

        if (startDate.isEmpty() || endDate.isEmpty() || reason.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show(); return
        }
        if (startDate > endDate) {
            Toast.makeText(this, "Tanggal selesai tidak boleh sebelum tanggal mulai!", Toast.LENGTH_SHORT).show(); return
        }

        val requestedDays = countDays(startDate, endDate)
        val leaveType     = getLeaveTypeCode(spinnerLeaveType.selectedItemPosition)

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)

            // Poin 7: Validasi kuota — hanya berlaku untuk Cuti Tahunan
            if (leaveType == "ANNUAL") {
                val prefs       = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                val maxPerYear  = prefs.getString(SettingsActivity.KEY_MAX_LEAVE_YEAR,  "12")?.toIntOrNull() ?: 12
                val maxPerMonth = prefs.getString(SettingsActivity.KEY_MAX_LEAVE_MONTH, "3")?.toIntOrNull()  ?: 3

                val allLeaves   = db.leaveRequestDao().getLeaveByEmployee(employeeId)
                val currentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
                val yearMonthNow = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
                val startMonth  = startDate.substring(0, 7) // yyyy-MM

                // Total hari cuti tahun ini (APPROVED + PENDING)
                val usedThisYear = allLeaves
                    .filter { it.type == "ANNUAL" && it.status != "REJECTED"
                            && it.startDate.startsWith(currentYear) }
                    .sumOf { countDays(it.startDate, it.endDate) }

                // Total hari cuti bulan pengajuan
                val usedThisMonth = allLeaves
                    .filter { it.type == "ANNUAL" && it.status != "REJECTED"
                            && it.startDate.startsWith(startMonth) }
                    .sumOf { countDays(it.startDate, it.endDate) }

                if (usedThisYear + requestedDays > maxPerYear) {
                    val sisa = maxPerYear - usedThisYear
                    runOnUiThread {
                        Toast.makeText(this@LeaveRequestActivity,
                            "❌ Kuota cuti tahunan habis!\nSisa: $sisa hari (maks $maxPerYear hari/tahun)",
                            Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }
                if (usedThisMonth + requestedDays > maxPerMonth) {
                    val sisa = maxPerMonth - usedThisMonth
                    runOnUiThread {
                        Toast.makeText(this@LeaveRequestActivity,
                            "❌ Kuota cuti bulan ini habis!\nSisa: $sisa hari (maks $maxPerMonth hari/bulan)",
                            Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }
            }

            db.leaveRequestDao().insert(
                LeaveRequest(
                    employeeId = employeeId,
                    startDate  = startDate,
                    endDate    = endDate,
                    reason     = reason,
                    type       = leaveType,
                    status     = "PENDING"
                )
            )
            runOnUiThread {
                Toast.makeText(this@LeaveRequestActivity,
                    "✅ Pengajuan cuti $requestedDays hari berhasil dikirim!", Toast.LENGTH_SHORT).show()
                etStartDate.text.clear(); etEndDate.text.clear(); etReason.text.clear()
                loadHistory()
            }
        }
    }

    private fun loadHistory() {
        if (employeeId == -1) return
        lifecycleScope.launch {
            val db      = HrisDatabase.getDatabase(applicationContext)
            val history = db.leaveRequestDao().getLeaveByEmployee(employeeId)
            runOnUiThread { adapter.updateData(history.sortedByDescending { it.id }) }
        }
    }
}
