package com.nusantara.hris.ui.evaluation

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nusantara.hris.R
import com.nusantara.hris.data.model.Evaluation

class EvaluationAdapter(
    private var list: List<Evaluation>,
    private val employeeNames: Map<Int, String> = emptyMap()
) : RecyclerView.Adapter<EvaluationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmpName: TextView = view.findViewById(R.id.tvEmpName)
        val tvGrade: TextView = view.findViewById(R.id.tvGrade)
        val tvPeriod: TextView = view.findViewById(R.id.tvPeriod)
        val tvProductivity: TextView = view.findViewById(R.id.tvProductivity)
        val tvAttendanceEval: TextView = view.findViewById(R.id.tvAttendanceEval)
        val tvTeamworkEval: TextView = view.findViewById(R.id.tvTeamworkEval)
        val tvDisciplineEval: TextView = view.findViewById(R.id.tvDisciplineEval)
        val tvTotalEval: TextView = view.findViewById(R.id.tvTotalEval)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evaluation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val eval = list[position]

        holder.tvEmpName.text = employeeNames[eval.employeeId]
            ?: "Karyawan #${eval.employeeId}"
        holder.tvPeriod.text = "📅 Periode: ${eval.period}"
        holder.tvProductivity.text = "${eval.productivity}"
        holder.tvAttendanceEval.text = "${eval.attendance}"
        holder.tvTeamworkEval.text = "${eval.teamwork}"
        holder.tvDisciplineEval.text = "${eval.discipline}"
        holder.tvTotalEval.text = String.format("%.1f", eval.totalScore)

        // Grade berdasarkan skor
        val grade = getGrade(eval.totalScore)
        holder.tvGrade.text = grade
        val gradeColor = when (grade) {
            "A" -> "#2E7D32"
            "B" -> "#1565C0"
            "C" -> "#F57F17"
            "D" -> "#C62828"
            else -> "#757575"
        }
        holder.tvGrade.setBackgroundColor(Color.parseColor(gradeColor))
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Evaluation>, names: Map<Int, String> = emptyMap()) {
        list = newList
        notifyDataSetChanged()
    }

    private fun getGrade(score: Double): String {
        return when {
            score >= 85 -> "A"
            score >= 70 -> "B"
            score >= 55 -> "C"
            else -> "D"
        }
    }
}