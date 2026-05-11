package com.example.firebase_quiz.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebase_quiz.R
import com.example.firebase_quiz.databinding.ActivityComplaintFormBinding
import com.example.firebase_quiz.model.Complaint
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore

class ComplaintFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintFormBinding
    private val complaintsCollection by lazy {
        FirebaseFirestore.getInstance().collection("complaints")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val categories = resources.getStringArray(R.array.categories)
        val priorities = resources.getStringArray(R.array.priorities)
        binding.dropdownCategory.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, categories)
        )
        binding.dropdownPriority.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, priorities)
        )

        clearErrorsOnInput()

        binding.btnSubmit.setOnClickListener { submit() }
    }

    private fun clearErrorsOnInput() {
        val pairs = listOf(
            binding.etStudentName to binding.tilStudentName,
            binding.etRollNumber to binding.tilRollNumber,
            binding.etTitle to binding.tilTitle,
            binding.etDescription to binding.tilDescription
        )
        pairs.forEach { (edit, til) ->
            edit.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) til.error = null }
        }
        binding.dropdownCategory.setOnItemClickListener { _, _, _, _ -> binding.tilCategory.error = null }
        binding.dropdownPriority.setOnItemClickListener { _, _, _, _ -> binding.tilPriority.error = null }
    }

    private fun submit() {
        val studentName = binding.etStudentName.text?.toString()?.trim().orEmpty()
        val rollNumber = binding.etRollNumber.text?.toString()?.trim().orEmpty()
        val title = binding.etTitle.text?.toString()?.trim().orEmpty()
        val category = binding.dropdownCategory.text?.toString()?.trim().orEmpty()
        val priority = binding.dropdownPriority.text?.toString()?.trim().orEmpty()
        val description = binding.etDescription.text?.toString()?.trim().orEmpty()

        val errMsg = getString(R.string.error_required)
        val checks: List<Pair<String, TextInputLayout>> = listOf(
            studentName to binding.tilStudentName,
            rollNumber to binding.tilRollNumber,
            title to binding.tilTitle,
            category to binding.tilCategory,
            priority to binding.tilPriority,
            description to binding.tilDescription
        )
        var firstInvalid: TextInputLayout? = null
        checks.forEach { (value, til) ->
            if (value.isEmpty()) {
                til.error = errMsg
                if (firstInvalid == null) firstInvalid = til
            } else {
                til.error = null
            }
        }
        if (firstInvalid != null) {
            firstInvalid?.requestFocus()
            return
        }

        setLoading(true)

        val complaint = Complaint(
            studentName = studentName,
            rollNumber = rollNumber,
            title = title,
            category = category,
            priority = priority,
            description = description,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )

        complaintsCollection.add(complaint)
            .addOnSuccessListener {
                Toast.makeText(this, R.string.msg_submit_success, Toast.LENGTH_SHORT).show()
                clearForm()
                finish()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(
                    this,
                    getString(R.string.msg_submit_failure, e.localizedMessage ?: "Unknown error"),
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun setLoading(loading: Boolean) {
        binding.loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSubmit.isEnabled = !loading
    }

    private fun clearForm() {
        binding.etStudentName.text = null
        binding.etRollNumber.text = null
        binding.etTitle.text = null
        binding.etDescription.text = null
        binding.dropdownCategory.setText("", false)
        binding.dropdownPriority.setText("", false)
    }
}
