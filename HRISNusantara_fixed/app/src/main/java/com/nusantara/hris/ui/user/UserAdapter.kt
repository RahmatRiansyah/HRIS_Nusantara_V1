package com.nusantara.hris.ui.user

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.User

class UserAdapter(
    private var list: List<User>,
    private val onDelete: (User) -> Unit,
    private val onLink:   (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatar:   TextView   = view.findViewById(R.id.tvUserAvatar)
        val tvUsername: TextView   = view.findViewById(R.id.tvUsername)
        val tvRole:     TextView   = view.findViewById(R.id.tvUserRole)
        val tvEmpLink:  TextView   = view.findViewById(R.id.tvEmpLink)
        val btnDelete:  ImageButton = view.findViewById(R.id.btnDeleteUser)
        val btnLink:    ImageButton = view.findViewById(R.id.btnLinkEmployee)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = list[position]

        holder.tvAvatar.text   = user.username.firstOrNull()?.uppercase() ?: "?"
        holder.tvUsername.text = user.username

        val (roleLabel, roleColor) = when (user.role) {
            "ADMIN"        -> Pair("🔧 Admin System",  "#1565C0")
            "HR_MANAGER"   -> Pair("👔 HR Manager",    "#6A1B9A")
            "DEPT_MANAGER" -> Pair("👨‍💼 Dept Manager", "#00695C")
            "EMPLOYEE"     -> Pair("👤 Karyawan",       "#37474F")
            else           -> Pair(user.role, "#757575")
        }
        holder.tvRole.text = roleLabel
        holder.tvRole.setTextColor(Color.parseColor(roleColor))

        if (user.employeeId != null) {
            holder.tvEmpLink.text = "🔗 Terhubung ke Karyawan #${user.employeeId}"
            holder.tvEmpLink.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.tvEmpLink.text = "⚠️ Belum terhubung ke karyawan"
            holder.tvEmpLink.setTextColor(Color.parseColor("#E65100"))
        }

        holder.btnDelete.setOnClickListener { onDelete(user) }
        holder.btnLink.setOnClickListener   { onLink(user) }
    }

    override fun getItemCount() = list.size
}
