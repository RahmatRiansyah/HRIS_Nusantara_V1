package com.nusantara.hris.ui.attendance

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Attendance

class AttendanceAdapter(
    private var list: List<Attendance>
) : RecyclerView.Adapter<AttendanceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvClockInOut: TextView = view.findViewById(R.id.tvClockInOut)
        val tvAttStatus: TextView = view.findViewById(R.id.tvAttStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val att = list[position]
        holder.tvDate.text = att.date

        val clockInfo = buildString {
            if (att.clockIn.isNotEmpty()) append("Masuk: ${att.clockIn}")
            if (att.clockOut.isNotEmpty()) append(" | Keluar: ${att.clockOut}")
            if (att.clockIn.isEmpty()) append("Belum ada data")
        }
        holder.tvClockInOut.text = clockInfo

        when (att.status) {
            "PRESENT" -> {
                holder.tvAttStatus.text = "Hadir"
                holder.tvAttStatus.setBackgroundResource(R.drawable.bg_badge_green)
            }
            "LATE" -> {
                holder.tvAttStatus.text = "Terlambat"
                holder.tvAttStatus.setBackgroundColor(Color.parseColor("#F57F17"))
            }
            "ABSENT" -> {
                holder.tvAttStatus.text = "Absen"
                holder.tvAttStatus.setBackgroundResource(R.drawable.bg_badge_orange)
            }
            "LEAVE" -> {
                holder.tvAttStatus.text = "Cuti"
                holder.tvAttStatus.setBackgroundColor(Color.parseColor("#0277BD"))
            }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Attendance>) {
        list = newList
        notifyDataSetChanged()
    }
}