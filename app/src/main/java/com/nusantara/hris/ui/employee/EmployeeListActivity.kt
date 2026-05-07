package com.nusantara.hris.ui.employee

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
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
import kotlinx.coroutines.launch

class EmployeeListActivity : AppCompatActivity() {

    private lateinit var rvEmployees: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var tvCount: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: EmployeeAdapter
    private lateinit var btnAdd: ImageButton

    private var allEmployees = listOf<Employee>()
    private var userRole = ""
    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_employee_list)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        userRole = intent.getStringExtra("USER_ROLE") ?: ""
        userId   = intent.getIntExtra("USER_ID", -1)

        rvEmployees = findViewById(R.id.rvEmployees)
        etSearch    = findViewById(R.id.etSearch)
        tvCount     = findViewById(R.id.tvCount)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        btnAdd      = findViewById(R.id.btnAdd)

        // Manager hanya lihat, tidak bisa tambah karyawan
        if (userRole == "DEPT_MANAGER") {
            btnAdd.visibility = View.GONE
        }

        adapter = EmployeeAdapter(emptyList()) { employee ->
            val intent = Intent(this, EmployeeDetailActivity::class.java)
            intent.putExtra("EMPLOYEE_ID", employee.id)
            startActivity(intent)
        }
        rvEmployees.layoutManager = LinearLayoutManager(this)
        rvEmployees.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnAdd.setOnClickListener {
            startActivity(Intent(this, AddEmployeeActivity::class.java))
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { filterEmployees(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        loadEmployees()
    }

    override fun onResume() { super.onResume(); loadEmployees() }

    private fun loadEmployees() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)

            allEmployees = if (userRole == "DEPT_MANAGER" && userId != -1) {
                // Manager hanya melihat karyawan di divisinya
                val managerUser     = db.userDao().getUserById(userId)
                val managerEmployee = managerUser?.employeeId?.let { db.employeeDao().getEmployeeById(it) }
                val dept            = managerEmployee?.department ?: ""
                if (dept.isNotEmpty())
                    db.employeeDao().getEmployeesByDepartment(dept)
                else
                    db.employeeDao().getAllEmployees()
            } else {
                db.employeeDao().getAllEmployees()
            }

            runOnUiThread { updateUI(allEmployees) }
        }
    }

    private fun filterEmployees(query: String) {
        val filtered = if (query.isEmpty()) allEmployees
        else allEmployees.filter {
            it.name.contains(query, true) ||
            it.department.contains(query, true) ||
            it.position.contains(query, true) ||
            it.employeeCode.contains(query, true)
        }
        updateUI(filtered)
    }

    private fun updateUI(list: List<Employee>) {
        val label = if (userRole == "DEPT_MANAGER") getString(R.string.label_team_members) else getString(R.string.label_employees)
        tvCount.text = getString(R.string.employee_count_format, list.size, label)
        rvEmployees.visibility  = if (list.isEmpty()) View.GONE  else View.VISIBLE
        layoutEmpty.visibility  = if (list.isEmpty()) View.VISIBLE else View.GONE
        if (list.isNotEmpty()) adapter.updateData(list)
    }
}
