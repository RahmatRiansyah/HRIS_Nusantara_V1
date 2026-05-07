package com.nusantara.hris.ui.recruitment

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.Applicant
import kotlinx.coroutines.launch

class AddApplicantActivity : AppCompatActivity() {

    private var recruitmentId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_add_applicant)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        recruitmentId = intent.getIntExtra("RECRUITMENT_ID", -1)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSave).setOnClickListener { saveApplicant() }
    }

    private fun saveApplicant() {
        val etName       = findViewById<EditText>(R.id.etName)
        val etEmail      = findViewById<EditText>(R.id.etEmail)
        val etPhone      = findViewById<EditText>(R.id.etPhone)
        val etAddress    = findViewById<EditText>(R.id.etAddress)
        val etEducation  = findViewById<EditText>(R.id.etEducation)
        val etExperience = findViewById<EditText>(R.id.etExperience)
        val etCvLink     = findViewById<EditText>(R.id.etCvLink)
        val etNotes      = findViewById<EditText>(R.id.etNotes)

        val name       = etName.text.toString().trim()
        val email      = etEmail.text.toString().trim()
        val phone      = etPhone.text.toString().trim()
        val address    = etAddress.text.toString().trim()
        val education  = etEducation.text.toString().trim()
        val experience = etExperience.text.toString().trim()
        val cvLink     = etCvLink.text.toString().trim()
        val notes      = etNotes.text.toString().trim()

        // Validasi wajib
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Nama, Email, dan No. HP wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        // Validasi format email sederhana
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format email tidak valid!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            db.applicantDao().insert(
                Applicant(
                    recruitmentId = recruitmentId,
                    name          = name,
                    email         = email,
                    phone         = phone,
                    address       = address,
                    education     = education,
                    experience    = experience,
                    cvLink        = cvLink,
                    notes         = notes,
                    status        = "SCREENING"
                )
            )
            runOnUiThread {
                Toast.makeText(this@AddApplicantActivity,
                    "✅ Pelamar $name berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
