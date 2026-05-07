package com.nusantara.hris.ui.settings

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.nusantara.hris.R

class SettingsActivity : AppCompatActivity() {

    companion object {
        const val PREFS               = "hris_settings"
        const val KEY_COMPANY         = "company_name"
        const val KEY_ADDRESS         = "company_address"
        const val KEY_CLOCK_IN        = "default_clock_in"
        const val KEY_CLOCK_OUT       = "default_clock_out"
        const val KEY_MIN_SALARY      = "min_salary"
        const val KEY_LATE_TOLERANCE  = "late_tolerance_minutes"
        // GPS Geofencing (Poin 2)
        const val KEY_OFFICE_LAT      = "office_latitude"
        const val KEY_OFFICE_LNG      = "office_longitude"
        const val KEY_GEOFENCE_RADIUS = "geofence_radius_meter"
        // Kuota Cuti (Poin 7)
        const val KEY_MAX_LEAVE_YEAR  = "max_leave_days_year"
        const val KEY_MAX_LEAVE_MONTH = "max_leave_days_month"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_settings)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        val etCompany    = findViewById<EditText>(R.id.etCompanyName)
        val etAddress    = findViewById<EditText>(R.id.etCompanyAddress)
        val etClockIn    = findViewById<EditText>(R.id.etDefaultClockIn)
        val etClockOut   = findViewById<EditText>(R.id.etDefaultClockOut)
        val etMinSalary  = findViewById<EditText>(R.id.etMinSalary)
        val etLateTol    = findViewById<EditText>(R.id.etLateTolerance)
        val etOfficeLat  = findViewById<EditText>(R.id.etOfficeLat)
        val etOfficeLng  = findViewById<EditText>(R.id.etOfficeLng)
        val etGeoRadius  = findViewById<EditText>(R.id.etGeofenceRadius)
        val etLeaveYear  = findViewById<EditText>(R.id.etMaxLeaveYear)
        val etLeaveMonth = findViewById<EditText>(R.id.etMaxLeaveMonth)

        // Load saved values
        etCompany.setText(prefs.getString(KEY_COMPANY,         "PT Nusantara Teknologi"))
        etAddress.setText(prefs.getString(KEY_ADDRESS,         "Jakarta, Indonesia"))
        etClockIn.setText(prefs.getString(KEY_CLOCK_IN,        "08:00"))
        etClockOut.setText(prefs.getString(KEY_CLOCK_OUT,      "17:00"))
        etMinSalary.setText(prefs.getString(KEY_MIN_SALARY,    "4000000"))
        etLateTol.setText(prefs.getString(KEY_LATE_TOLERANCE,  "15"))
        etOfficeLat.setText(prefs.getString(KEY_OFFICE_LAT,    "-6.2088"))
        etOfficeLng.setText(prefs.getString(KEY_OFFICE_LNG,    "106.8456"))
        etGeoRadius.setText(prefs.getString(KEY_GEOFENCE_RADIUS, "100"))
        etLeaveYear.setText(prefs.getString(KEY_MAX_LEAVE_YEAR,  "12"))
        etLeaveMonth.setText(prefs.getString(KEY_MAX_LEAVE_MONTH, "3"))

        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            val lat = etOfficeLat.text.toString().trim().toDoubleOrNull()
            val lng = etOfficeLng.text.toString().trim().toDoubleOrNull()
            if (lat == null || lat < -90 || lat > 90 ||
                lng == null || lng < -180 || lng > 180) {
                Toast.makeText(this, "⚠️ Koordinat kantor tidak valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit()
                .putString(KEY_COMPANY,          etCompany.text.toString().trim())
                .putString(KEY_ADDRESS,          etAddress.text.toString().trim())
                .putString(KEY_CLOCK_IN,         etClockIn.text.toString().trim())
                .putString(KEY_CLOCK_OUT,        etClockOut.text.toString().trim())
                .putString(KEY_MIN_SALARY,       etMinSalary.text.toString().trim())
                .putString(KEY_LATE_TOLERANCE,   etLateTol.text.toString().trim())
                .putString(KEY_OFFICE_LAT,       etOfficeLat.text.toString().trim())
                .putString(KEY_OFFICE_LNG,       etOfficeLng.text.toString().trim())
                .putString(KEY_GEOFENCE_RADIUS,  etGeoRadius.text.toString().trim())
                .putString(KEY_MAX_LEAVE_YEAR,   etLeaveYear.text.toString().trim())
                .putString(KEY_MAX_LEAVE_MONTH,  etLeaveMonth.text.toString().trim())
                .apply()
            Toast.makeText(this, "✅ Pengaturan berhasil disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<Button>(R.id.btnResetSettings).setOnClickListener {
            etCompany.setText("PT Nusantara Teknologi")
            etAddress.setText("Jakarta, Indonesia")
            etClockIn.setText("08:00")
            etClockOut.setText("17:00")
            etMinSalary.setText("4000000")
            etLateTol.setText("15")
            etOfficeLat.setText("-6.2088")
            etOfficeLng.setText("106.8456")
            etGeoRadius.setText("100")
            etLeaveYear.setText("12")
            etLeaveMonth.setText("3")
            Toast.makeText(this, "Pengaturan direset ke default", Toast.LENGTH_SHORT).show()
        }
    }
}
