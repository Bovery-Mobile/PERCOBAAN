package com.pmob.projectakhirpemrogramanmobile

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pmob.projectakhirpemrogramanmobile.databinding.ActivityPdfReaderBinding
import android.view.View

class PdfReaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfReaderBinding
    private var pdfUrl: String = ""
    private var bookTitle: String = ""

    companion object {
        const val EXTRA_PDF_URL = "EXTRA_PDF_URL"
        const val EXTRA_BOOK_TITLE = "EXTRA_BOOK_TITLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPdfReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data from intent
        pdfUrl = intent.getStringExtra(EXTRA_PDF_URL) ?: ""
        bookTitle = intent.getStringExtra(EXTRA_BOOK_TITLE) ?: "Baca Buku"

        // Setup UI
        binding.tvTitle.text = bookTitle
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { loadPdf() }

        setupWebView()

        if (pdfUrl.isNotEmpty()) {
            loadPdf()
        } else {
            showError("URL PDF tidak valid")
        }
    }

    private fun setupWebView() {
        binding.webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            builtInZoomControls = true
            displayZoomControls = false
        }

        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                hideLoading()
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                showError("Error memuat halaman")
            }
        }
    }

    private fun loadPdf() {
        showLoading()
        // Gunakan Google Docs Viewer untuk menampilkan PDF dari URL
        val googleDocsUrl = "https://docs.google.com/gview?embedded=true&url=$pdfUrl"
        binding.webView.loadUrl(googleDocsUrl)
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.webView.visibility = View.GONE
        binding.errorView.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.webView.visibility = View.VISIBLE
        binding.errorView.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.webView.visibility = View.GONE
        binding.errorView.visibility = View.VISIBLE
        binding.tvError.text = message
    }
}
