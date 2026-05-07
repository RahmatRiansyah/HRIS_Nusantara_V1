package com.nusantara.hris.ui.employee

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Employee

class EmployeeAdapter(
    private var employees: List<Employee>,
    private val onItemClick: (Employee) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatar: TextView = view.findViewById(R.id.tvAvatar)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPosition: TextView = view.findViewById(R.id.tvPosition)
        val tvDepartment: TextView = view.findViewById(R.id.tvDepartment)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val emp = employees[position]

        // Avatar huruf pertama nama
        holder.tvAvatar.text = emp.name.first().uppercase()

        // Warna avatar random tapi konsisten
        val colors = listOf("#1565C0", "#6A1B9A", "#00695C", "#E65100", "#AD1457", "#0277BD")
        val colorIndex = emp.name.length % colors.size
        holder.tvAvatar.setBackgroundColor(Color.parseColor(colors[colorIndex]))

        holder.tvName.text = emp.name
        holder.tvPosition.text = emp.position
        holder.tvDepartment.text = emp.department

        // Status badge
        if (emp.status == "PERMANENT") {
            holder.tvStatus.text = "Tetap"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green)
        } else {
            holder.tvStatus.text = "Kontrak"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_orange)
        }

        holder.itemView.setOnClickListener { onItemClick(emp) }
    }

    override fun getItemCount() = employees.size

    fun updateData(newList: List<Employee>) {
        employees = newList
        notifyDataSetChanged()
    }
}