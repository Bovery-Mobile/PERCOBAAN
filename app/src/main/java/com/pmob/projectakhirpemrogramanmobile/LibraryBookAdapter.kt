package com.pmob.projectakhirpemrogramanmobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.pmob.projectakhirpemrogramanmobile.databinding.ItemLibraryBookBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryBookAdapter(
    private val books: List<Purchase>,
    private val onBookClick: (Purchase) -> Unit
) : RecyclerView.Adapter<LibraryBookAdapter.LibraryBookViewHolder>() {

    inner class LibraryBookViewHolder(
        private val binding: ItemLibraryBookBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(purchase: Purchase) = with(binding) {
            tvBookTitle.text = purchase.title
            tvBookAuthor.text = if (purchase.author.isNotEmpty()) purchase.author else "Penulis tidak diketahui"
            tvBookPrice.text = formatRupiah(purchase.price)
            tvPurchaseDate.text = "Dibeli: ${formatDate(purchase.timestamp)}"

            Glide.with(root.context)
                .load(purchase.bookCover)
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_placeholder)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(ivBookCover)

            root.setOnClickListener {
                onBookClick(purchase)
            }
        }

        private fun formatRupiah(value: Double): String {
            val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            formatter.maximumFractionDigits = 0
            formatter.minimumFractionDigits = 0
            return formatter.format(value)
        }

        private fun formatDate(timestamp: Long): String {
            return try {
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                sdf.format(Date(timestamp))
            } catch (e: Exception) {
                "-"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibraryBookViewHolder {
        val binding = ItemLibraryBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LibraryBookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LibraryBookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size
}
