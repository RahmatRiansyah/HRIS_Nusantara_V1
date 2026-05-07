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

class RecruitmentActivity : AppCompatActivity() {

    private lateinit var rvRecruitment: RecyclerView
    private lateinit var tvOpenCount: TextView
    private lateinit var tvApplicantCount: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: RecruitmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_recruitment)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        rvRecruitment = findViewById(R.id.rvRecruitment)
        tvOpenCount = findViewById(R.id.tvOpenCount)
        tvApplicantCount = findViewById(R.id.tvApplicantCount)
        layoutEmpty = findViewById(R.id.layoutEmpty)

        adapter = RecruitmentAdapter(emptyList()) { job ->
            val intent = Intent(this, ApplicantListActivity::class.java)
            intent.putExtra("RECRUITMENT_ID", job.id)
            intent.putExtra("JOB_POSITION", job.position)
            startActivity(intent)
        }
        rvRecruitment.layoutManager = LinearLayoutManager(this)
        rvRecruitment.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnAddJob).setOnClickListener {
            startActivity(Intent(this, AddRecruitmentActivity::class.java))
        }

        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val jobs = db.recruitmentDao().getAllRecruitments()
            val openJobs = db.recruitmentDao().getOpenRecruitments()

            // Hitung total pelamar
            var totalApplicants = 0
            jobs.forEach { job ->
                totalApplicants += db.applicantDao()
                    .getApplicantsByRecruitment(job.id).size
            }

            runOnUiThread {
                tvOpenCount.text = openJobs.size.toString()
                tvApplicantCount.text = totalApplicants.toString()

                if (jobs.isEmpty()) {
                    rvRecruitment.visibility = View.GONE
                    layoutEmpty.visibility = View.VISIBLE
                } else {
                    rvRecruitment.visibility = View.VISIBLE
                    layoutEmpty.visibility = View.GONE
                    adapter.updateData(jobs)
                }
            }
        }
    }
}