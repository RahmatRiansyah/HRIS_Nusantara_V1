package com.nusantara.hris.ui.recruitment

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.Recruitment
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class AddRecruitmentActivity : AppCompatActivity() {

    private lateinit var etPosition: EditText
    private lateinit var etDepartment: EditText
    private lateinit var etQuota: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_add_recruitment)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        etPosition = findViewById(R.id.etPosition)
        etDepartment = findViewById(R.id.etDepartment)
        etQuota = findViewById(R.id.etQuota)
        etDescription = findViewById(R.id.etDescription)
        btnSave = findViewById(R.id.btnSave)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnSave.setOnClickListener { saveRecruitment() }
    }

    private fun saveRecruitment() {
        val position = etPosition.text.toString().trim()
        val department = etDepartment.text.toString().trim()
        val quota = etQuota.text.toString().toIntOrNull()

        if (position.isEmpty() || department.isEmpty() || quota == null) {
            Toast.makeText(this, "Posisi, Departemen & Kuota wajib diisi!",
                Toast.LENGTH_SHORT).show()
            return
        }

        val recruitment = Recruitment(
            position = position,
            department = department,
            quota = quota,
            description = etDescription.text.toString().trim(),
            status = "OPEN"
        )

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            db.recruitmentDao().insert(recruitment)

            runOnUiThread {
                Toast.makeText(this@AddRecruitmentActivity,
                    "✅ Lowongan $position berhasil dibuka!",
                    Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}