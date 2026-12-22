package com.example.autorefresh

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.autorefresh.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private var isRunning = false
    private var reloadCount = 0
    private var secondsRemaining = 3

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return

            if (secondsRemaining > 0) {
                updateStatus("Next reload in ${secondsRemaining}s • $reloadCount reloads")
                secondsRemaining--
                handler.postDelayed(this, 1000L)
            } else {
                reloadCount++
                binding.webView.reload()
                secondsRemaining = getSelectedInterval()
                updateStatus("Reloading... • $reloadCount reloads")
                handler.postDelayed(this, 1000L)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWebView()
        setupControls()
        loadUrl(binding.etUrl.text.toString())
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
        }

        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                binding.progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun setupControls() {
        binding.btnLoad.setOnClickListener {
            loadUrl(binding.etUrl.text.toString())
        }

        binding.btnToggle.setOnClickListener {
            if (isRunning) stopAutoRefresh() else startAutoRefresh()
        }

        binding.chipGroupInterval.setOnCheckedStateChangeListener { _, _ ->
            if (isRunning) {
                secondsRemaining = getSelectedInterval()
                updateStatus("Next reload in ${secondsRemaining}s • $reloadCount reloads")
            }
        }
    }

    private fun loadUrl(rawUrl: String) {
        var url = rawUrl.trim()
        if (url.isEmpty()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
            binding.etUrl.setText(url)
        }
        binding.webView.loadUrl(url)
    }

    private fun getSelectedInterval(): Int {
        return when (binding.chipGroupInterval.checkedChipId) {
            R.id.chip3s -> 3
            R.id.chip4s -> 4
            R.id.chip5s -> 5
            R.id.chipRandom -> Random.nextInt(3, 6)
            else -> 3
        }
    }

    private fun startAutoRefresh() {
        isRunning = true
        secondsRemaining = getSelectedInterval()
        binding.btnToggle.text = "■ Stop"
        binding.btnToggle.setBackgroundColor(Color.parseColor("#EF4444"))
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    private fun stopAutoRefresh() {
        isRunning = false
        handler.removeCallbacks(tickRunnable)
        binding.btnToggle.text = "▶ Start Auto-Refresh"
        binding.btnToggle.setBackgroundColor(Color.parseColor("#10B981"))
        updateStatus("Stopped • $reloadCount reloads")
    }

    private fun updateStatus(text: String) {
        binding.tvStatus.text = text
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoRefresh()
    }
}
