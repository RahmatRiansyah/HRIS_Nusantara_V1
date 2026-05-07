package com.nusantara.hris.ui.recruitment

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Applicant

class ApplicantAdapter(
    private var list: List<Applicant>,
    private val onStatusChanged: (Applicant, String) -> Unit
) : RecyclerView.Adapter<ApplicantAdapter.ViewHolder>() {

    private val statusOptions = listOf("SCREENING", "INTERVIEW", "ACCEPTED", "REJECTED")

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvApplicantName: TextView = view.findViewById(R.id.tvApplicantName)
        val tvApplicantStatus: TextView = view.findViewById(R.id.tvApplicantStatus)
        val tvApplicantEmail: TextView = view.findViewById(R.id.tvApplicantEmail)
        val tvApplicantPhone: TextView = view.findViewById(R.id.tvApplicantPhone)
        val spinnerApplicantStatus: Spinner = view.findViewById(R.id.spinnerApplicantStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_applicant, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val applicant = list[position]
        holder.tvApplicantName.text = applicant.name
        holder.tvApplicantEmail.text = "📧 ${applicant.email}"
        holder.tvApplicantPhone.text = "📱 ${applicant.phone}"

        // Status badge
        when (applicant.status) {
            "SCREENING" -> {
                holder.tvApplicantStatus.text = "SCREENING"
                holder.tvApplicantStatus.setBackgroundColor(Color.parseColor("#E65100"))
            }
            "INTERVIEW" -> {
                holder.tvApplicantStatus.text = "INTERVIEW"
                holder.tvApplicantStatus.setBackgroundColor(Color.parseColor("#0277BD"))
            }
            "ACCEPTED" -> {
                holder.tvApplicantStatus.text = "DITERIMA"
                holder.tvApplicantStatus.setBackgroundResource(R.drawable.bg_badge_green)
            }
            "REJECTED" -> {
                holder.tvApplicantStatus.text = "DITOLAK"
                holder.tvApplicantStatus.setBackgroundColor(Color.parseColor("#C62828"))
            }
        }

        // Spinner status
        val spinnerAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_item,
            statusOptions
        )
        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item)
        holder.spinnerApplicantStatus.adapter = spinnerAdapter
        holder.spinnerApplicantStatus.setSelection(
            statusOptions.indexOf(applicant.status))

        holder.spinnerApplicantStatus.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?,
                    pos: Int, id: Long) {
                    val newStatus = statusOptions[pos]
                    if (newStatus != applicant.status) {
                        onStatusChanged(applicant, newStatus)
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Applicant>) {
        list = newList
        notifyDataSetChanged()
    }
}