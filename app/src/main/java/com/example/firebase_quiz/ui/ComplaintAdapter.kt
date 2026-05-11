package com.example.firebase_quiz.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.firebase_quiz.R
import com.example.firebase_quiz.databinding.ItemComplaintBinding
import com.example.firebase_quiz.model.Complaint

class ComplaintAdapter(
    private val onClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintAdapter.VH>() {

    private val items = mutableListOf<Complaint>()

    fun submit(list: List<Complaint>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemComplaintBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    inner class VH(private val binding: ItemComplaintBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(c: Complaint) {
            binding.tvTitle.text = c.title
            binding.tvStudentLine.text = "${c.studentName} • ${c.rollNumber}"
            binding.tvCategory.text = c.category
            binding.tvPriority.text = c.priority

            val ctx = binding.root.context
            val priorityColor = when (c.priority) {
                "Low" -> R.color.priority_low
                "Medium" -> R.color.priority_medium
                "High" -> R.color.priority_high
                "Urgent" -> R.color.priority_urgent
                else -> R.color.on_surface_muted
            }
            ViewCompat.setBackgroundTintList(
                binding.viewPriorityDot,
                ColorStateList.valueOf(ContextCompat.getColor(ctx, priorityColor))
            )
            binding.tvPriority.setTextColor(
                ContextCompat.getColor(ctx, priorityColor)
            )

            binding.root.setOnClickListener { onClick(c) }
        }
    }
}
