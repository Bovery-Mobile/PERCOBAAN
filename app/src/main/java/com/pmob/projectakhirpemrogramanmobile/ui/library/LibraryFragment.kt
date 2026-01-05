package com.pmob.projectakhirpemrogramanmobile.ui.library

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.pmob.projectakhirpemrogramanmobile.LibraryBookAdapter
import com.pmob.projectakhirpemrogramanmobile.MainActivity
import com.pmob.projectakhirpemrogramanmobile.PdfReaderActivity
import com.pmob.projectakhirpemrogramanmobile.Purchase
import com.pmob.projectakhirpemrogramanmobile.R
import com.pmob.projectakhirpemrogramanmobile.databinding.FragmentLibraryBinding

class LibraryFragment : Fragment(R.layout.fragment_library) {

    private lateinit var binding: FragmentLibraryBinding
    private val purchaseList = mutableListOf<Purchase>()
    private lateinit var adapter: LibraryBookAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding = FragmentLibraryBinding.bind(view)

        setupAdapter()
        setupListeners()
        loadLibrary()
    }

    private fun setupAdapter() {
        adapter = LibraryBookAdapter(purchaseList) { purchase ->
            // Handle book click - open PDF reader
            if (purchase.pdfUrl.isNotEmpty()) {
                val intent = Intent(requireContext(), PdfReaderActivity::class.java).apply {
                    putExtra(PdfReaderActivity.EXTRA_PDF_URL, purchase.pdfUrl)
                    putExtra(PdfReaderActivity.EXTRA_BOOK_TITLE, purchase.title)
                }
                startActivity(intent)
            } else {
                Toast.makeText(
                    requireContext(),
                    "PDF tidak tersedia untuk buku ini",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        binding.rvLibrary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLibrary.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBrowseBooks.setOnClickListener {
            // Navigate to home tab to browse books
            (activity as? MainActivity)?.navigateToHome()
        }
    }

    private fun loadLibrary() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            showEmptyState()
            return
        }

        showLoading()

        val dbRef = FirebaseDatabase.getInstance()
            .getReference("purchases")
            .child(uid)

        dbRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                purchaseList.clear()

                for (data in snapshot.children) {
                    val purchase = data.getValue(Purchase::class.java)
                    // Only show books with successful payment
                    if (purchase != null && purchase.status.lowercase() == "success") {
                        purchaseList.add(purchase)
                    }
                }

                // Sort by newest first
                purchaseList.sortByDescending { it.timestamp }

                // Update UI
                hideLoading()
                if (purchaseList.isEmpty()) {
                    showEmptyState()
                } else {
                    showBookList()
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                hideLoading()
                showEmptyState()
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat koleksi buku",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e("LibraryFragment", error.message)
            }
        })
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvLibrary.visibility = View.GONE
        binding.emptyView.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    private fun showEmptyState() {
        binding.rvLibrary.visibility = View.GONE
        binding.emptyView.visibility = View.VISIBLE
    }

    private fun showBookList() {
        binding.rvLibrary.visibility = View.VISIBLE
        binding.emptyView.visibility = View.GONE
    }
}
