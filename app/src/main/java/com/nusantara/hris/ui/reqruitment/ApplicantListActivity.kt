package com.nusantara.hris.ui.recruitment

import android.content.Intent
import android.os.Bundle
import android.view.View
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

class ApplicantListActivity : AppCompatActivity() {

    private lateinit var rvApplicants: RecyclerView
    private lateinit var tvJobTitle: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: ApplicantAdapter

    private var recruitmentId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_applicant_list)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        recruitmentId = intent.getIntExtra("RECRUITMENT_ID", -1)
        val jobPosition = intent.getStringExtra("JOB_POSITION") ?: "Pelamar"

        rvApplicants = findViewById(R.id.rvApplicants)
        tvJobTitle = findViewById(R.id.tvJobTitle)
        layoutEmpty = findViewById(R.id.layoutEmpty)

        tvJobTitle.text = jobPosition

        adapter = ApplicantAdapter(emptyList()) { applicant, newStatus ->
            updateApplicantStatus(applicant.id, newStatus)
        }
        rvApplicants.layoutManager = LinearLayoutManager(this)
        rvApplicants.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnAddApplicant).setOnClickListener {
            val intent = Intent(this, AddApplicantActivity::class.java)
            intent.putExtra("RECRUITMENT_ID", recruitmentId)
            startActivity(intent)
        }

        loadApplicants()
    }

    override fun onResume() {
        super.onResume()
        loadApplicants()
    }

    private fun loadApplicants() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val applicants = db.applicantDao().getApplicantsByRecruitment(recruitmentId)

            runOnUiThread {
                if (applicants.isEmpty()) {
                    rvApplicants.visibility = View.GONE
                    layoutEmpty.visibility = View.VISIBLE
                } else {
                    rvApplicants.visibility = View.VISIBLE
                    layoutEmpty.visibility = View.GONE
                    adapter.updateData(applicants)
                }
            }
        }
    }

    private fun updateApplicantStatus(applicantId: Int, newStatus: String) {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val applicant = db.applicantDao()
                .getApplicantsByRecruitment(recruitmentId)
                .find { it.id == applicantId } ?: return@launch
            val updated = applicant.copy(status = newStatus)
            db.applicantDao().update(updated)
            loadApplicants()
        }
    }
}