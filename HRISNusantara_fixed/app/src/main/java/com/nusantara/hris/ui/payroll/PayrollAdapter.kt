package com.nusantara.hris.ui.payroll

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Payroll
import java.text.NumberFormat
import java.util.Locale

class PayrollAdapter(
    private var list: List<Payroll>,
    private val employeeNames: Map<Int, String> = emptyMap(),
    private val onStatusUpdate: ((Payroll) -> Unit)? = null
) : RecyclerView.Adapter<PayrollAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmployee: TextView  = view.findViewById(R.id.tvPayrollEmployee)
        val tvStatus: TextView    = view.findViewById(R.id.tvPayrollStatus)
        val tvMonth: TextView     = view.findViewById(R.id.tvPayrollMonth)
        val tvBasic: TextView     = view.findViewById(R.id.tvBasicSalary)
        val tvAllowance: TextView = view.findViewById(R.id.tvAllowance)
        val tvDeduction: TextView = view.findViewById(R.id.tvDeduction)
        val tvTotal: TextView     = view.findViewById(R.id.tvTotalSalary)
        val btnStatus: Button     = view.findViewById(R.id.btnUpdateStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_payroll, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val payroll = list[position]
        val fmt     = NumberFormat.getNumberInstance(Locale("id", "ID"))

        holder.tvEmployee.text  = employeeNames[payroll.employeeId] ?: "Karyawan #${payroll.employeeId}"
        holder.tvMonth.text     = "📅 Bulan: ${payroll.month}"
        holder.tvBasic.text     = "Rp ${fmt.format(payroll.basicSalary)}"
        holder.tvAllowance.text = "+ Rp ${fmt.format(payroll.allowance)}"
        holder.tvDeduction.text = "- Rp ${fmt.format(payroll.deduction)}"
        holder.tvTotal.text     = "Rp ${fmt.format(payroll.totalSalary)}"

        when (payroll.status) {
            "PENDING" -> {
                holder.tvStatus.text = "⏳ MENUNGGU"
                holder.tvStatus.setBackgroundColor(Color.parseColor("#F57F17"))
                holder.tvStatus.setTextColor(Color.WHITE)
                holder.btnStatus.visibility = if (onStatusUpdate != null) View.VISIBLE else View.GONE
                holder.btnStatus.text = "✅ Setujui"
                holder.btnStatus.setBackgroundColor(Color.parseColor("#1565C0"))
            }
            "APPROVED" -> {
                holder.tvStatus.text = "✅ DISETUJUI"
                holder.tvStatus.setBackgroundColor(Color.parseColor("#1565C0"))
                holder.tvStatus.setTextColor(Color.WHITE)
                holder.btnStatus.visibility = if (onStatusUpdate != null) View.VISIBLE else View.GONE
                holder.btnStatus.text = "💰 Tandai Dibayar"
                holder.btnStatus.setBackgroundColor(Color.parseColor("#2E7D32"))
            }
            "PAID" -> {
                holder.tvStatus.text = "💰 DIBAYAR"
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green)
                holder.tvStatus.setTextColor(Color.WHITE)
                holder.btnStatus.visibility = View.GONE
            }
            else -> {
                holder.tvStatus.text = payroll.status
                holder.tvStatus.setBackgroundColor(Color.GRAY)
                holder.btnStatus.visibility = View.GONE
            }
        }

        holder.btnStatus.setOnClickListener { onStatusUpdate?.invoke(payroll) }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Payroll>, names: Map<Int, String> = emptyMap()) {
        list = newList
        notifyDataSetChanged()
    }
}
