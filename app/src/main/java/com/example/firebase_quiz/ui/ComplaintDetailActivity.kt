package com.example.firebase_quiz.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.example.firebase_quiz.R
import com.example.firebase_quiz.databinding.ActivityComplaintDetailBinding
import com.example.firebase_quiz.model.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ComplaintDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COMPLAINT_ID = "extra_complaint_id"
    }

    private lateinit var binding: ActivityComplaintDetailBinding
    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })

        val id = intent.getStringExtra(EXTRA_COMPLAINT_ID)
        if (id.isNullOrEmpty()) {
            Toast.makeText(this, R.string.msg_complaint_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        FirebaseFirestore.getInstance()
            .collection("complaints")
            .document(id)
            .get()
            .addOnSuccessListener { doc ->
                val complaint = doc.toObject(Complaint::class.java)?.copy(id = doc.id)
                if (complaint == null) {
                    Toast.makeText(this, R.string.msg_complaint_not_found, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    bind(complaint)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, e.localizedMessage ?: "Error loading complaint", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun bind(c: Complaint) {
        binding.tvTitle.text = c.title
        binding.tvCategoryChip.text = c.category
        binding.tvPriority.text = c.priority
        binding.tvStudentName.text = c.studentName
        binding.tvRollNumber.text = c.rollNumber
        binding.tvStatus.text = c.status
        binding.tvDescription.text = c.description
        binding.tvCreatedAt.text = if (c.createdAt > 0) {
            getString(R.string.label_reported_on, dateFormat.format(Date(c.createdAt)))
        } else {
            getString(R.string.label_reported_on, "—")
        }

        val priorityColorRes = when (c.priority) {
            "Low" -> R.color.priority_low
            "Medium" -> R.color.priority_medium
            "High" -> R.color.priority_high
            "Urgent" -> R.color.priority_urgent
            else -> R.color.on_surface_muted
        }
        val priorityColor = ContextCompat.getColor(this, priorityColorRes)
        ViewCompat.setBackgroundTintList(
            binding.viewPriorityDot,
            ColorStateList.valueOf(priorityColor)
        )
        binding.tvPriority.setTextColor(priorityColor)

        val statusColorRes = when (c.status) {
            "Pending" -> R.color.status_pending
            "In Progress" -> R.color.status_in_progress
            "Resolved" -> R.color.status_resolved
            "Rejected" -> R.color.status_rejected
            else -> R.color.on_surface_muted
        }
        val statusColor = ContextCompat.getColor(this, statusColorRes)
        ViewCompat.setBackgroundTintList(
            binding.tvStatus,
            ColorStateList.valueOf(statusColor)
        )
    }
}
