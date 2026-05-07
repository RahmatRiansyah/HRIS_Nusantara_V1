package com.nusantara.hris.ui.evaluation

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
import com.nusantara.hris.data.model.Employee
import com.nusantara.hris.data.model.Evaluation
import kotlinx.coroutines.launch
import java.util.Calendar

class EvaluationActivity : AppCompatActivity() {

    private lateinit var spinnerEmployee: Spinner
    private lateinit var etPeriod: EditText
    private lateinit var seekProductivity: SeekBar
    private lateinit var seekAttendance: SeekBar
    private lateinit var seekTeamwork: SeekBar
    private lateinit var seekDiscipline: SeekBar
    private lateinit var tvProductivityScore: TextView
    private lateinit var tvAttendanceScore: TextView
    private lateinit var tvTeamworkScore: TextView
    private lateinit var tvDisciplineScore: TextView
    private lateinit var tvTotalScore: TextView
    private lateinit var tvGradeLabel: TextView
    private lateinit var etNotes: EditText
    private lateinit var btnSaveEvaluation: Button
    private lateinit var btnAutoAttendance: Button
    private lateinit var rvEvaluations: RecyclerView
    private lateinit var adapter: EvaluationAdapter

    private var employees = listOf<Employee>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_evaluation)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        initViews()
        setupSeekBars()
        setupRecyclerView()

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnSaveEvaluation.setOnClickListener { saveEvaluation() }

        // DatePicker untuk periode evaluasi
        etPeriod.isFocusable = false
        etPeriod.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, _ ->
                etPeriod.setText(String.format("%04d-%02d", year, month + 1))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1).show()
        }

        // Tombol auto-hitung skor kehadiran dari data absensi
        btnAutoAttendance.setOnClickListener {
            if (employees.isEmpty()) {
                Toast.makeText(this, "Pilih karyawan dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selectedEmployee = employees[spinnerEmployee.selectedItemPosition]
            autoFillAttendanceScore(selectedEmployee.id)
        }

        // Auto-fill saat ganti pilihan karyawan
        spinnerEmployee.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, pos: Int, id: Long) {
                if (employees.isNotEmpty()) autoFillAttendanceScore(employees[pos].id)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        loadEmployees()
        loadEvaluations()
    }

    private fun initViews() {
        spinnerEmployee     = findViewById(R.id.spinnerEmployee)
        etPeriod            = findViewById(R.id.etPeriod)
        seekProductivity    = findViewById(R.id.seekProductivity)
        seekAttendance      = findViewById(R.id.seekAttendance)
        seekTeamwork        = findViewById(R.id.seekTeamwork)
        seekDiscipline      = findViewById(R.id.seekDiscipline)
        tvProductivityScore = findViewById(R.id.tvProductivityScore)
        tvAttendanceScore   = findViewById(R.id.tvAttendanceScore)
        tvTeamworkScore     = findViewById(R.id.tvTeamworkScore)
        tvDisciplineScore   = findViewById(R.id.tvDisciplineScore)
        tvTotalScore        = findViewById(R.id.tvTotalScore)
        tvGradeLabel        = findViewById(R.id.tvGradeLabel)
        etNotes             = findViewById(R.id.etNotes)
        btnSaveEvaluation   = findViewById(R.id.btnSaveEvaluation)
        btnAutoAttendance   = findViewById(R.id.btnAutoAttendance)
        rvEvaluations       = findViewById(R.id.rvEvaluations)
    }

    /** Hitung skor kehadiran otomatis dari data absensi nyata */
    private fun autoFillAttendanceScore(employeeId: Int) {
        lifecycleScope.launch {
            val db      = HrisDatabase.getDatabase(applicationContext)
            val records = db.attendanceDao().getAttendanceByEmployee(employeeId)

            if (records.isEmpty()) {
                runOnUiThread {
                    Toast.makeText(this@EvaluationActivity,
                        "Belum ada data absensi karyawan ini", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            val total     = records.size
            val hadir     = records.count { it.status == "PRESENT" }
            val terlambat = records.count { it.status == "LATE" }
            val izin      = records.count { it.status == "LEAVE" }
            // Formula: hadir=100%, terlambat=60%, izin=80%, absent=0%
            val score = ((hadir * 100.0) + (terlambat * 60.0) + (izin * 80.0)) / (total * 100.0) * 100.0

            runOnUiThread {
                seekAttendance.progress = score.toInt().coerceIn(0, 100)
                Toast.makeText(this@EvaluationActivity,
                    "✅ Skor kehadiran diisi otomatis: ${score.toInt()}%\n" +
                    "(Hadir: $hadir, Terlambat: $terlambat, Izin: $izin dari $total hari)",
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupSeekBars() {
        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { updateScores() }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
        seekProductivity.setOnSeekBarChangeListener(listener)
        seekAttendance.setOnSeekBarChangeListener(listener)
        seekTeamwork.setOnSeekBarChangeListener(listener)
        seekDiscipline.setOnSeekBarChangeListener(listener)
        updateScores()
    }

    private fun updateScores() {
        val productivity = seekProductivity.progress.toDouble()
        val attendance   = seekAttendance.progress.toDouble()
        val teamwork     = seekTeamwork.progress.toDouble()
        val discipline   = seekDiscipline.progress.toDouble()

        tvProductivityScore.text = productivity.toInt().toString()
        tvAttendanceScore.text   = attendance.toInt().toString()
        tvTeamworkScore.text     = teamwork.toInt().toString()
        tvDisciplineScore.text   = discipline.toInt().toString()

        val total = (productivity * 0.4) + (attendance * 0.2) + (teamwork * 0.2) + (discipline * 0.2)
        tvTotalScore.text = String.format("%.1f", total)

        tvGradeLabel.text = "Grade: " + when {
            total >= 85 -> "A - Sangat Baik ⭐"
            total >= 70 -> "B - Baik 👍"
            total >= 55 -> "C - Cukup"
            else        -> "D - Perlu Perbaikan ⚠️"
        }
    }

    private fun setupRecyclerView() {
        adapter = EvaluationAdapter(emptyList())
        rvEvaluations.layoutManager = LinearLayoutManager(this)
        rvEvaluations.adapter = adapter
    }

    private fun loadEmployees() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            employees = db.employeeDao().getAllEmployees()
            runOnUiThread {
                val names = employees.map { "${it.employeeCode} - ${it.name}" }
                spinnerEmployee.adapter = ArrayAdapter(
                    this@EvaluationActivity,
                    android.R.layout.simple_spinner_item, names
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            }
        }
    }

    private fun saveEvaluation() {
        if (employees.isEmpty()) { Toast.makeText(this, "Belum ada karyawan!", Toast.LENGTH_SHORT).show(); return }
        val period = etPeriod.text.toString().trim()
        if (period.isEmpty()) { Toast.makeText(this, "Periode wajib diisi!", Toast.LENGTH_SHORT).show(); return }

        val selectedEmployee = employees[spinnerEmployee.selectedItemPosition]
        val productivity = seekProductivity.progress.toDouble()
        val attendance   = seekAttendance.progress.toDouble()
        val teamwork     = seekTeamwork.progress.toDouble()
        val discipline   = seekDiscipline.progress.toDouble()
        val total        = (productivity * 0.4) + (attendance * 0.2) + (teamwork * 0.2) + (discipline * 0.2)

        val evaluation = Evaluation(
            employeeId   = selectedEmployee.id,
            period       = period,
            productivity = productivity,
            attendance   = attendance,
            teamwork     = teamwork,
            discipline   = discipline,
            totalScore   = total,
            notes        = etNotes.text.toString().trim()
        )

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            db.evaluationDao().insert(evaluation)
            val grade = when { total >= 85 -> "A"; total >= 70 -> "B"; total >= 55 -> "C"; else -> "D" }
            runOnUiThread {
                Toast.makeText(this@EvaluationActivity,
                    "✅ Evaluasi ${selectedEmployee.name} disimpan!\nSkor: ${String.format("%.1f", total)} | Grade: $grade",
                    Toast.LENGTH_LONG).show()
                etPeriod.text.clear(); etNotes.text.clear()
                seekProductivity.progress = 50; seekAttendance.progress = 50
                seekTeamwork.progress = 50; seekDiscipline.progress = 50
                loadEvaluations()
            }
        }
    }

    private fun loadEvaluations() {
        lifecycleScope.launch {
            val db     = HrisDatabase.getDatabase(applicationContext)
            val allEmp = db.employeeDao().getAllEmployees()
            val empMap = allEmp.associate { it.id to it.name }
            val evalList = mutableListOf<Evaluation>()
            allEmp.forEach { evalList.addAll(db.evaluationDao().getEvaluationByEmployee(it.id)) }
            runOnUiThread {
                adapter = EvaluationAdapter(evalList.sortedByDescending { it.id }, empMap)
                rvEvaluations.adapter = adapter
            }
        }
    }

    override fun onResume() { super.onResume(); loadEvaluations() }
}
