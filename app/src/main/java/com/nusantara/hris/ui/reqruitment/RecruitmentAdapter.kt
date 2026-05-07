package com.nusantara.hris.ui.recruitment

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Recruitment

class RecruitmentAdapter(
    private var list: List<Recruitment>,
    private val onViewApplicants: (Recruitment) -> Unit
) : RecyclerView.Adapter<RecruitmentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvJobPosition: TextView = view.findViewById(R.id.tvJobPosition)
        val tvJobStatus: TextView = view.findViewById(R.id.tvJobStatus)
        val tvJobDept: TextView = view.findViewById(R.id.tvJobDept)
        val tvJobQuota: TextView = view.findViewById(R.id.tvJobQuota)
        val tvJobDesc: TextView = view.findViewById(R.id.tvJobDesc)
        val btnViewApplicants: Button = view.findViewById(R.id.btnViewApplicants)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recruitment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val job = list[position]
        holder.tvJobPosition.text = job.position
        holder.tvJobDept.text = "🏢 ${job.department}"
        holder.tvJobQuota.text = "👥 Kuota: ${job.quota} orang"
        holder.tvJobDesc.text = if (job.description.isNotEmpty())
            job.description else "Tidak ada deskripsi"

        if (job.status == "OPEN") {
            holder.tvJobStatus.text = "BUKA"
            holder.tvJobStatus.setBackgroundResource(R.drawable.bg_badge_green)
        } else {
            holder.tvJobStatus.text = "TUTUP"
            holder.tvJobStatus.setBackgroundColor(Color.parseColor("#757575"))
        }

        holder.btnViewApplicants.setOnClickListener { onViewApplicants(job) }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Recruitment>) {
        list = newList
        notifyDataSetChanged()
    }
}