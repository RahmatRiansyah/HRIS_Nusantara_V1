package com.nusantara.hris.ui.attendance

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.LeaveRequest

class LeaveAdapter(
    private var list: List<LeaveRequest>,
    private val showActions: Boolean = false,
    private val employeeNames: Map<Int, String> = emptyMap(),
    private val onApprove: ((LeaveRequest) -> Unit)? = null,
    private val onReject: ((LeaveRequest) -> Unit)? = null
) : RecyclerView.Adapter<LeaveAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmployeeName: TextView = view.findViewById(R.id.tvEmployeeName)
        val tvLeaveStatus: TextView = view.findViewById(R.id.tvLeaveStatus)
        val tvLeaveType: TextView = view.findViewById(R.id.tvLeaveType)
        val tvLeaveDates: TextView = view.findViewById(R.id.tvLeaveDates)
        val tvLeaveReason: TextView = view.findViewById(R.id.tvLeaveReason)
        val layoutActions: LinearLayout = view.findViewById(R.id.layoutActions)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnReject: Button = view.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_leave, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val leave = list[position]

        holder.tvEmployeeName.text = employeeNames[leave.employeeId] ?: "Karyawan #${leave.employeeId}"
        holder.tvLeaveDates.text = "${leave.startDate} s/d ${leave.endDate}"
        holder.tvLeaveReason.text = "📌 ${leave.reason}"

        // Jenis cuti
        holder.tvLeaveType.text = when (leave.type) {
            "SICK" -> "🤒 Cuti Sakit"
            "ANNUAL" -> "🌴 Cuti Tahunan"
            "EMERGENCY" -> "🚨 Cuti Darurat"
            else -> leave.type
        }

        // Status badge
        when (leave.status) {
            "PENDING" -> {
                holder.tvLeaveStatus.text = "PENDING"
                holder.tvLeaveStatus.setBackgroundColor(Color.parseColor("#E65100"))
            }
            "APPROVED" -> {
                holder.tvLeaveStatus.text = "DISETUJUI"
                holder.tvLeaveStatus.setBackgroundColor(Color.parseColor("#2E7D32"))
            }
            "REJECTED" -> {
                holder.tvLeaveStatus.text = "DITOLAK"
                holder.tvLeaveStatus.setBackgroundColor(Color.parseColor("#C62828"))
            }
        }

        // Tampilkan tombol approve/reject hanya untuk manager
        if (showActions && leave.status == "PENDING") {
            holder.layoutActions.visibility = View.VISIBLE
            holder.btnApprove.setOnClickListener { onApprove?.invoke(leave) }
            holder.btnReject.setOnClickListener { onReject?.invoke(leave) }
        } else {
            holder.layoutActions.visibility = View.GONE
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<LeaveRequest>) {
        list = newList
        notifyDataSetChanged()
    }
}