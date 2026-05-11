package com.example.firebase_quiz.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firebase_quiz.databinding.ActivityComplaintListBinding
import com.example.firebase_quiz.model.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class ComplaintListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintListBinding
    private lateinit var adapter: ComplaintAdapter
    private val complaintsCollection by lazy {
        FirebaseFirestore.getInstance().collection("complaints")
    }
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ComplaintAdapter { complaint ->
            startActivity(
                Intent(this, ComplaintDetailActivity::class.java)
                    .putExtra(ComplaintDetailActivity.EXTRA_COMPLAINT_ID, complaint.id)
            )
        }
        binding.recyclerComplaints.layoutManager = LinearLayoutManager(this)
        binding.recyclerComplaints.adapter = adapter

        binding.fabNew.setOnClickListener {
            startActivity(Intent(this, ComplaintFormActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        listener = complaintsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, error.localizedMessage ?: "Error loading complaints", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(Complaint::class.java)?.copy(id = doc.id)
                }
                adapter.submit(list)
                binding.emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerComplaints.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            }
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
    }
}
