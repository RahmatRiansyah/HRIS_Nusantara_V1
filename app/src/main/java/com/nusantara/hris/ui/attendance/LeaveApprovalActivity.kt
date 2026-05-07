package com.nusantara.hris.ui.attendance

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.LeaveRequest
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class LeaveApprovalActivity : AppCompatActivity() {

    private lateinit var rvPendingLeaves: RecyclerView
    private lateinit var tvPendingCount: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: LeaveAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_leave_approval)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        rvPendingLeaves = findViewById(R.id.rvPendingLeaves)
        tvPendingCount = findViewById(R.id.tvPendingCount)
        layoutEmpty = findViewById(R.id.layoutEmpty)

        adapter = LeaveAdapter(
            list = emptyList(),
            showActions = true,
            onApprove = { leave -> updateLeaveStatus(leave, "APPROVED") },
            onReject = { leave -> updateLeaveStatus(leave, "REJECTED") }
        )
        rvPendingLeaves.layoutManager = LinearLayoutManager(this)
        rvPendingLeaves.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        loadPendingLeaves()
    }

    override fun onResume() {
        super.onResume()
        loadPendingLeaves()
    }

    private fun loadPendingLeaves() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val pendingLeaves = db.leaveRequestDao().getPendingLeaves()

            // Ambil nama karyawan
            val employeeNames = mutableMapOf<Int, String>()
            pendingLeaves.forEach { leave ->
                val emp = db.employeeDao().getEmployeeById(leave.employeeId)
                emp?.let { employeeNames[it.id] = it.name }
            }

            runOnUiThread {
                tvPendingCount.text = "${pendingLeaves.size} Pending"
                if (pendingLeaves.isEmpty()) {
                    rvPendingLeaves.visibility = View.GONE
                    layoutEmpty.visibility = View.VISIBLE
                } else {
                    rvPendingLeaves.visibility = View.VISIBLE
                    layoutEmpty.visibility = View.GONE
                    adapter = LeaveAdapter(
                        list = pendingLeaves,
                        showActions = true,
                        employeeNames = employeeNames,
                        onApprove = { leave -> updateLeaveStatus(leave, "APPROVED") },
                        onReject = { leave -> updateLeaveStatus(leave, "REJECTED") }
                    )
                    rvPendingLeaves.adapter = adapter
                }
            }
        }
    }

    private fun updateLeaveStatus(leave: LeaveRequest, status: String) {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val updated = leave.copy(status = status)
            db.leaveRequestDao().update(updated)

            runOnUiThread {
                val msg = if (status == "APPROVED") "✅ Cuti disetujui!" else "❌ Cuti ditolak!"
                Toast.makeText(this@LeaveApprovalActivity, msg, Toast.LENGTH_SHORT).show()
                loadPendingLeaves()
            }
        }
    }
}