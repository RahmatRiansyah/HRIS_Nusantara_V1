package com.nusantara.hris.ui.settings

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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
        const val KEY_OFFICE_LAT      = "office_latitude"
        const val KEY_OFFICE_LNG      = "office_longitude"
        const val KEY_GEOFENCE_RADIUS = "geofence_radius_meter"
        const val KEY_MAX_LEAVE_YEAR  = "max_leave_days_year"
        const val KEY_MAX_LEAVE_MONTH = "max_leave_days_month"
        private const val REQ_LOCATION = 1001
    }

    private lateinit var etOfficeLat: EditText
    private lateinit var etOfficeLng: EditText
    private lateinit var tvGpsStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        val etCompany    = findViewById<EditText>(R.id.etCompanyName)
        val etAddress    = findViewById<EditText>(R.id.etCompanyAddress)
        val etClockIn    = findViewById<EditText>(R.id.etDefaultClockIn)
        val etClockOut   = findViewById<EditText>(R.id.etDefaultClockOut)
        val etMinSalary  = findViewById<EditText>(R.id.etMinSalary)
        val etLateTol    = findViewById<EditText>(R.id.etLateTolerance)
        etOfficeLat      = findViewById(R.id.etOfficeLat)
        etOfficeLng      = findViewById(R.id.etOfficeLng)
        val etGeoRadius  = findViewById<EditText>(R.id.etGeofenceRadius)
        val etLeaveYear  = findViewById<EditText>(R.id.etMaxLeaveYear)
        val etLeaveMonth = findViewById<EditText>(R.id.etMaxLeaveMonth)
        tvGpsStatus      = findViewById(R.id.tvGpsStatus)
        val btnPickLocation = findViewById<Button>(R.id.btnPickLocation)

        // Load saved values
        etCompany.setText(prefs.getString(KEY_COMPANY,         "PT Nusantara Teknologi"))
        etAddress.setText(prefs.getString(KEY_ADDRESS,         "Jakarta, Indonesia"))
        etClockIn.setText(prefs.getString(KEY_CLOCK_IN,        "08:00"))
        etClockOut.setText(prefs.getString(KEY_CLOCK_OUT,      "17:00"))
        etMinSalary.setText(prefs.getString(KEY_MIN_SALARY,    "4000000"))
        etLateTol.setText(prefs.getString(KEY_LATE_TOLERANCE,  "15"))
        etOfficeLat.setText(prefs.getString(KEY_OFFICE_LAT,    ""))
        etOfficeLng.setText(prefs.getString(KEY_OFFICE_LNG,    ""))
        etGeoRadius.setText(prefs.getString(KEY_GEOFENCE_RADIUS, "100"))
        etLeaveYear.setText(prefs.getString(KEY_MAX_LEAVE_YEAR,  "12"))
        etLeaveMonth.setText(prefs.getString(KEY_MAX_LEAVE_MONTH, "3"))

        // Tombol ambil lokasi otomatis
        btnPickLocation.setOnClickListener { requestCurrentLocation() }

        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            val latStr = etOfficeLat.text.toString().trim()
            val lngStr = etOfficeLng.text.toString().trim()

            // Boleh kosong → GPS dinonaktifkan
            if (latStr.isNotEmpty() || lngStr.isNotEmpty()) {
                val lat = latStr.toDoubleOrNull()
                val lng = lngStr.toDoubleOrNull()
                if (lat == null || lat < -90 || lat > 90 ||
                    lng == null || lng < -180 || lng > 180) {
                    Toast.makeText(this, "⚠️ Koordinat kantor tidak valid!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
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
            etOfficeLat.setText("")
            etOfficeLng.setText("")
            etGeoRadius.setText("100")
            etLeaveYear.setText("12")
            etLeaveMonth.setText("3")
            tvGpsStatus.text = "Koordinat dikosongkan — GPS absensi dinonaktifkan"
            Toast.makeText(this, "Pengaturan direset ke default", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                REQ_LOCATION
            )
            return
        }
        fetchLocation()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_LOCATION && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation()
        } else {
            Toast.makeText(this, "⚠️ Izin lokasi ditolak. Aktifkan di Pengaturan HP.", Toast.LENGTH_LONG).show()
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        tvGpsStatus.text = "⏳ Mendapatkan lokasi GPS..."
        val client = LocationServices.getFusedLocationProviderClient(this)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val lat = "%.6f".format(location.latitude)
                    val lng = "%.6f".format(location.longitude)
                    etOfficeLat.setText(lat)
                    etOfficeLng.setText(lng)
                    tvGpsStatus.text = "✅ Lokasi didapat! Akurasi ±${location.accuracy.toInt()}m — Tekan SIMPAN untuk menyimpan."
                } else {
                    // fallback ke last known
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            etOfficeLat.setText("%.6f".format(last.latitude))
                            etOfficeLng.setText("%.6f".format(last.longitude))
                            tvGpsStatus.text = "✅ Lokasi terakhir digunakan. Akurasi ±${last.accuracy.toInt()}m"
                        } else {
                            tvGpsStatus.text = "❌ Gagal mendapat lokasi. Pastikan GPS aktif & coba lagi."
                        }
                    }
                }
            }
            .addOnFailureListener {
                tvGpsStatus.text = "❌ Error: ${it.message}"
            }
    }
}
