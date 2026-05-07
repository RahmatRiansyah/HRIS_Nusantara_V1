package com.nusantara.hris.ui.employee

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nusantara.hris.R
import com.nusantara.hris.data.database.HrisDatabase
import kotlinx.coroutines.launch

class ChangePasswordActivity : AppCompatActivity() {

    private var userId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_change_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        userId = intent.getIntExtra("USER_ID", -1)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnSavePassword).setOnClickListener { changePassword() }
    }

    private fun changePassword() {
        val etOld     = findViewById<EditText>(R.id.etOldPassword)
        val etNew     = findViewById<EditText>(R.id.etNewPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)

        val oldPass  = etOld.text.toString()
        val newPass  = etNew.text.toString()
        val confirm  = etConfirm.text.toString()

        if (oldPass.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show(); return
        }
        if (newPass.length < 6) {
            Toast.makeText(this, "Password baru minimal 6 karakter!", Toast.LENGTH_SHORT).show(); return
        }
        if (newPass != confirm) {
            Toast.makeText(this, "Konfirmasi password tidak cocok!", Toast.LENGTH_SHORT).show()
            etConfirm.text.clear(); return
        }

        lifecycleScope.launch {
            val db   = HrisDatabase.getDatabase(applicationContext)
            val user = db.userDao().getUserById(userId)

            if (user == null) {
                runOnUiThread { Toast.makeText(this@ChangePasswordActivity, "User tidak ditemukan!", Toast.LENGTH_SHORT).show() }
                return@launch
            }
            if (user.password != oldPass) {
                runOnUiThread {
                    Toast.makeText(this@ChangePasswordActivity, "❌ Password lama salah!", Toast.LENGTH_SHORT).show()
                    etOld.text.clear()
                }
                return@launch
            }

            db.userDao().update(user.copy(password = newPass))
            runOnUiThread {
                Toast.makeText(this@ChangePasswordActivity, "✅ Password berhasil diubah!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
