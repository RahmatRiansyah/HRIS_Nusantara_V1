package com.nusantara.hris.ui.attendance

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.*
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import com.nusantara.hris.data.model.Attendance
import com.nusantara.hris.ui.settings.SettingsActivity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AttendanceActivity : AppCompatActivity() {

    private lateinit var tvCurrentTime: TextView
    private lateinit var tvCurrentDate: TextView
    private lateinit var tvClockIn: TextView
    private lateinit var tvClockOut: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnClockIn: Button
    private lateinit var btnClockOut: Button
    private lateinit var rvAttendance: RecyclerView
    private lateinit var adapter: AttendanceAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val handler = Handler(Looper.getMainLooper())
    private var employeeId: Int = -1
    private var userId: Int = -1
    private var todayAttendance: Attendance? = null

    companion object {
        private const val REQUEST_LOCATION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_attendance)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)
        userId     = intent.getIntExtra("USER_ID", -1)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        tvCurrentTime = findViewById(R.id.tvCurrentTime)
        tvCurrentDate = findViewById(R.id.tvCurrentDate)
        tvClockIn     = findViewById(R.id.tvClockIn)
        tvClockOut    = findViewById(R.id.tvClockOut)
        tvStatus      = findViewById(R.id.tvStatus)
        btnClockIn    = findViewById(R.id.btnClockIn)
        btnClockOut   = findViewById(R.id.btnClockOut)
        rvAttendance  = findViewById(R.id.rvAttendance)

        adapter = AttendanceAdapter(emptyList())
        rvAttendance.layoutManager = LinearLayoutManager(this)
        rvAttendance.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        startClock()

        // Poin 1: resolveEmployeeId jika employeeId belum diketahui
        resolveEmployeeId()

        btnClockIn.setOnClickListener  { checkLocationAndClockIn() }
        btnClockOut.setOnClickListener { doClockOut() }
    }

    // Poin 1: Cari employeeId dari userId di database (untuk Admin/HR/Manager)
    private fun resolveEmployeeId() {
        if (employeeId != -1) {
            loadTodayAttendance()
            loadHistory()
            return
        }
        if (userId == -1) {
            Toast.makeText(this, "⚠️ Data karyawan tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val db   = HrisDatabase.getDatabase(applicationContext)
            val user = db.userDao().getUserById(userId)
            employeeId = user?.employeeId ?: -1
            runOnUiThread {
                if (employeeId == -1) {
                    Toast.makeText(this@AttendanceActivity,
                        "⚠️ Akun Anda belum ditautkan ke data karyawan.\nHubungi Admin.", Toast.LENGTH_LONG).show()
                } else {
                    loadTodayAttendance()
                    loadHistory()
                }
            }
        }
    }

    private fun startClock() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                val now = Date()
                tvCurrentTime.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now)
                tvCurrentDate.text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id","ID")).format(now)
                handler.postDelayed(this, 1000)
            }
        }, 0)
    }

    private fun getTodayDate()  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private fun getCurrentTime() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    private fun loadTodayAttendance() {
        if (employeeId == -1) return
        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            todayAttendance = db.attendanceDao().getTodayAttendance(employeeId, getTodayDate())
            runOnUiThread { updateStatusUI() }
        }
    }

    private fun loadHistory() {
        if (employeeId == -1) return
        lifecycleScope.launch {
            val db      = HrisDatabase.getDatabase(applicationContext)
            val history = db.attendanceDao().getAttendanceByEmployee(employeeId)
            runOnUiThread { adapter.updateData(history.sortedByDescending { it.date }) }
        }
    }

    private fun updateStatusUI() {
        val att = todayAttendance
        if (att != null) {
            tvClockIn.text  = if (att.clockIn.isNotEmpty())  att.clockIn  else "Belum absen"
            tvClockOut.text = if (att.clockOut.isNotEmpty()) att.clockOut else "Belum absen"
            tvStatus.text   = when (att.status) {
                "PRESENT" -> "✅ Hadir"; "LATE" -> "⚠️ Terlambat"; else -> att.status
            }
            if (att.clockIn.isNotEmpty() && att.clockOut.isEmpty()) {
                btnClockIn.isEnabled  = false
                btnClockIn.setBackgroundResource(R.drawable.bg_button_disabled)
                btnClockOut.isEnabled = true
                btnClockOut.setBackgroundResource(R.drawable.bg_button_red)
            } else if (att.clockOut.isNotEmpty()) {
                btnClockIn.isEnabled  = false
                btnClockIn.setBackgroundResource(R.drawable.bg_button_disabled)
                btnClockOut.isEnabled = false
                btnClockOut.setBackgroundResource(R.drawable.bg_button_disabled)
            }
        } else {
            tvClockIn.text  = "Belum absen"
            tvClockOut.text = "Belum absen"
            tvStatus.text   = "-"
            btnClockIn.isEnabled  = true
            btnClockOut.isEnabled = false
        }
    }

    // Poin 2: Cek lokasi sebelum Clock In
    private fun checkLocationAndClockIn() {
        val prefs  = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
        val latStr = prefs.getString(SettingsActivity.KEY_OFFICE_LAT, "")
        val lngStr = prefs.getString(SettingsActivity.KEY_OFFICE_LNG, "")

        // Jika koordinat kantor belum diatur, langsung absen (fallback)
        if (latStr.isNullOrEmpty() || lngStr.isNullOrEmpty() ||
            latStr.toDoubleOrNull() == null || lngStr.toDoubleOrNull() == null) {
            doClockIn(null)
            return
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION),
                REQUEST_LOCATION
            )
            return
        }
        getLastLocation()
    }

    @SuppressLint("MissingPermission")
    private fun getLastLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                doClockIn(location)
            } else {
                // lastLocation null — minta fresh location
                val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).build()
                fusedLocationClient.requestLocationUpdates(req, object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        fusedLocationClient.removeLocationUpdates(this)
                        doClockIn(result.lastLocation)
                    }
                }, Looper.getMainLooper())
            }
        }.addOnFailureListener {
            Toast.makeText(this, "⚠️ Gagal mendapatkan lokasi GPS", Toast.LENGTH_SHORT).show()
        }
    }

    private fun doClockIn(location: Location?) {
        val prefs     = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
        val officeLat = prefs.getString(SettingsActivity.KEY_OFFICE_LAT, null)?.toDoubleOrNull()
        val officeLng = prefs.getString(SettingsActivity.KEY_OFFICE_LNG, null)?.toDoubleOrNull()
        val radius    = prefs.getString(SettingsActivity.KEY_GEOFENCE_RADIUS, "100")?.toFloatOrNull() ?: 100f

        // Validasi geofence jika koordinat kantor tersedia
        if (location != null && officeLat != null && officeLng != null) {
            val officeLocation = Location("office").apply {
                latitude  = officeLat
                longitude = officeLng
            }
            val distanceMeter = location.distanceTo(officeLocation)
            if (distanceMeter > radius) {
                val dist = "%.0f".format(distanceMeter)
                Toast.makeText(
                    this,
                    "❌ Anda berada ${dist}m dari kantor!\nRadius absensi: ${radius.toInt()}m",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        val currentTime = getCurrentTime()
        val clockInLimit = prefs.getString(SettingsActivity.KEY_CLOCK_IN, "08:00") ?: "08:00"
        val tolerance    = prefs.getString(SettingsActivity.KEY_LATE_TOLERANCE, "15")?.toIntOrNull() ?: 15
        // Hitung batas toleransi
        val (h, m) = clockInLimit.split(":").map { it.toInt() }
        val limitMinutes = h * 60 + m + tolerance
        val (ch, cm)     = currentTime.split(":").map { it.toInt() }
        val nowMinutes   = ch * 60 + cm
        val status       = if (nowMinutes > limitMinutes) "LATE" else "PRESENT"

        lifecycleScope.launch {
            val db = HrisDatabase.getDatabase(applicationContext)
            val attendance = Attendance(
                employeeId = employeeId,
                date       = getTodayDate(),
                clockIn    = currentTime,
                status     = status
            )
            db.attendanceDao().insert(attendance)
            todayAttendance = attendance
            runOnUiThread {
                val msg = if (status == "LATE") "⚠️ Clock In TERLAMBAT: $currentTime" else "✅ Clock In berhasil: $currentTime"
                Toast.makeText(this@AttendanceActivity, msg, Toast.LENGTH_SHORT).show()
                updateStatusUI()
                loadHistory()
            }
        }
    }

    private fun doClockOut() {
        val att = todayAttendance ?: return
        val currentTime = getCurrentTime()
        lifecycleScope.launch {
            val db      = HrisDatabase.getDatabase(applicationContext)
            val updated = att.copy(clockOut = currentTime)
            db.attendanceDao().update(updated)
            todayAttendance = updated
            runOnUiThread {
                Toast.makeText(this@AttendanceActivity, "✅ Clock Out berhasil: $currentTime", Toast.LENGTH_SHORT).show()
                updateStatusUI()
                loadHistory()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION &&
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLastLocation()
        } else {
            Toast.makeText(this, "⚠️ Izin GPS ditolak. Absensi tidak bisa dilakukan.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
