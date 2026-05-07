package com.nusantara.hris.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.nusantara.hris.MainActivity
import com.nusantara.hris.R
import java.text.SimpleDateFormat
import java.util.*
import com.nusantara.hris.ui.employee.EmployeeListActivity
import com.nusantara.hris.ui.attendance.AttendanceActivity
import com.nusantara.hris.ui.attendance.LeaveRequestActivity
import com.nusantara.hris.ui.attendance.LeaveApprovalActivity
import com.nusantara.hris.ui.payroll.PayrollActivity
import com.nusantara.hris.ui.payroll.SlipGajiActivity
import com.nusantara.hris.ui.recruitment.RecruitmentActivity
import com.nusantara.hris.ui.evaluation.EvaluationActivity
import com.nusantara.hris.ui.employee.ProfileActivity
import com.nusantara.hris.ui.user.UserManagementActivity
import com.nusantara.hris.ui.settings.SettingsActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var tvRole: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvTime: TextView
    private lateinit var gridMenu: GridLayout
    private lateinit var btnLogout: MaterialButton
    private lateinit var tvAvatar: TextView

    private var userRole: String = ""
    private var username: String = ""
    private var userId: Int = -1
    private var employeeId: Int = -1
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        userRole   = intent.getStringExtra("USER_ROLE") ?: ""
        username   = intent.getStringExtra("USERNAME") ?: ""
        userId     = intent.getIntExtra("USER_ID", -1)
        employeeId = intent.getIntExtra("EMPLOYEE_ID", -1)

        tvWelcome = findViewById(R.id.tvWelcome)
        tvRole    = findViewById(R.id.tvRole)
        tvDate    = findViewById(R.id.tvDate)
        tvTime    = findViewById(R.id.tvTime)
        gridMenu  = findViewById(R.id.gridMenu)
        btnLogout = findViewById(R.id.btnLogout)
        tvAvatar  = findViewById(R.id.tvAvatar)

        tvAvatar.text  = username.firstOrNull()?.uppercase() ?: "U"
        tvWelcome.text = "Halo, $username! 👋"
        tvRole.text    = getRoleLabel(userRole)

        updateDateTime()
        startClock()
        setupMenuByRole()

        btnLogout.setOnClickListener {
            handler.removeCallbacksAndMessages(null)
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }

    private fun startClock() {
        handler.postDelayed(object : Runnable {
            override fun run() { updateDateTime(); handler.postDelayed(this, 1000) }
        }, 1000)
    }

    private fun updateDateTime() {
        val now = Date()
        tvDate.text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id","ID")).format(now)
        tvTime.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now)
    }

    private fun getRoleLabel(role: String) = when (role) {
        "ADMIN"        -> "🔧 Admin System"
        "HR_MANAGER"   -> "👔 HR Manager"
        "DEPT_MANAGER" -> "👨‍💼 Department Manager"
        "EMPLOYEE"     -> "👤 Karyawan"
        else           -> role
    }

    private fun setupMenuByRole() {
        val menus = when (userRole) {
            "ADMIN" -> listOf(
                Triple("👥", "Karyawan",    "#1565C0"),
                Triple("📋", "Rekrutmen",   "#6A1B9A"),
                Triple("🕐", "Absensi",     "#00695C"),
                Triple("💰", "Penggajian",  "#E65100"),
                Triple("⭐", "Evaluasi",    "#F57F17"),
                Triple("👤", "Kelola Akun", "#0277BD"),
                Triple("⚙️", "Pengaturan",  "#37474F")
            )
            "HR_MANAGER" -> listOf(
                Triple("👥", "Karyawan",    "#1565C0"),
                Triple("📋", "Rekrutmen",   "#6A1B9A"),
                Triple("🕐", "Absensi",     "#00695C"),
                Triple("💰", "Penggajian",  "#E65100"),
                Triple("⭐", "Evaluasi",    "#F57F17"),
                Triple("👤", "Kelola Akun", "#0277BD")
            )
            "DEPT_MANAGER" -> listOf(
                Triple("👥", "Tim Saya",    "#1565C0"),
                Triple("🕐", "Absensi Tim", "#00695C"),
                Triple("✅", "Approve Cuti","#AD1457"),
                Triple("⭐", "Evaluasi Tim","#F57F17")
            )
            "EMPLOYEE" -> listOf(
                Triple("👤", "Profil Saya", "#0277BD"),
                Triple("🕐", "Absensi",     "#00695C"),
                Triple("📝", "Ajukan Cuti", "#AD1457"),
                Triple("💰", "Slip Gaji",   "#E65100")
            )
            else -> emptyList()
        }
        menus.forEach { (icon, title, color) -> gridMenu.addView(createMenuCard(icon, title, color)) }
    }

    private fun createMenuCard(icon: String, title: String, colorHex: String): CardView {
        val card = CardView(this)
        val params = GridLayout.LayoutParams()
        params.width = 0; params.height = GridLayout.LayoutParams.WRAP_CONTENT
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        params.setMargins(10, 10, 10, 10)
        card.layoutParams = params; card.radius = 20f; card.cardElevation = 6f
        card.setCardBackgroundColor(android.graphics.Color.WHITE)

        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(20, 44, 20, 44)
        }

        val iconCont = CardView(this).apply {
            val ip = LinearLayout.LayoutParams(64, 64).also { it.bottomMargin = 14 }
            layoutParams = ip; radius = 18f; cardElevation = 0f
            setCardBackgroundColor(android.graphics.Color.parseColor(colorHex + "22"))
        }
        val iconTv = TextView(this).apply {
            text = icon; textSize = 26f; gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        }
        iconCont.addView(iconTv)

        val titleTv = TextView(this).apply {
            text = title; textSize = 13f; gravity = android.view.Gravity.CENTER
            setTextColor(android.graphics.Color.parseColor("#1A1A2E"))
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        inner.addView(iconCont); inner.addView(titleTv); card.addView(inner)
        card.isFocusable = true; card.isClickable = true
        card.foreground = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground)).getDrawable(0)

        card.setOnClickListener {
            when (title) {
                "Karyawan" -> {
                    val i = Intent(this, EmployeeListActivity::class.java)
                    i.putExtra("USER_ROLE", userRole); i.putExtra("USER_ID", userId)
                    startActivity(i)
                }
                "Tim Saya" -> {
                    val i = Intent(this, EmployeeListActivity::class.java)
                    i.putExtra("USER_ROLE", userRole); i.putExtra("USER_ID", userId)
                    startActivity(i)
                }
                "Absensi", "Absensi Tim" -> {
                    val i = Intent(this, AttendanceActivity::class.java)
                    i.putExtra("EMPLOYEE_ID", employeeId); i.putExtra("USER_ROLE", userRole); i.putExtra("USER_ID", userId)
                    startActivity(i)
                }
                "Ajukan Cuti" -> {
                    val i = Intent(this, LeaveRequestActivity::class.java)
                    i.putExtra("EMPLOYEE_ID", employeeId); i.putExtra("USER_ID", userId); startActivity(i)
                }
                "Approve Cuti" -> startActivity(Intent(this, LeaveApprovalActivity::class.java))
                "Penggajian"   -> startActivity(Intent(this, PayrollActivity::class.java))
                "Slip Gaji"    -> {
                    val i = Intent(this, SlipGajiActivity::class.java)
                    i.putExtra("EMPLOYEE_ID", employeeId); i.putExtra("USER_ID", userId); startActivity(i)
                }
                "Rekrutmen"    -> startActivity(Intent(this, RecruitmentActivity::class.java))
                "Evaluasi", "Evaluasi Tim" -> {
                    val i = Intent(this, EvaluationActivity::class.java)
                    i.putExtra("USER_ROLE", userRole); i.putExtra("USER_ID", userId)
                    startActivity(i)
                }
                "Profil Saya"  -> {
                    val i = Intent(this, ProfileActivity::class.java)
                    i.putExtra("USER_ID", userId); i.putExtra("EMPLOYEE_ID", employeeId)
                    i.putExtra("USERNAME", username)
                    startActivity(i)
                }
                "Kelola Akun"  -> {
                    val i = Intent(this, UserManagementActivity::class.java)
                    i.putExtra("USER_ROLE", userRole); startActivity(i)
                }
                "Pengaturan"   -> startActivity(Intent(this, SettingsActivity::class.java))
                else -> Toast.makeText(this, "$title segera hadir!", Toast.LENGTH_SHORT).show()
            }
        }
        return card
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
