package com.tapchallenge.game

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : Activity() {
    // Google test IDs are used during development. Replace with your live units only after testing.
    private val bannerId = "ca-app-pub-3940256099942544/6300978111"
    private val interstitialId = "ca-app-pub-3940256099942544/1033173712"
    private var interstitial: InterstitialAd? = null
    private lateinit var scoreText: TextView
    private lateinit var timeText: TextView
    private lateinit var tapButton: Button
    private lateinit var startButton: Button
    private lateinit var adView: AdView
    private var score = 0
    private var rounds = 0
    private var running = false
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        MobileAds.initialize(this) { runOnUiThread { loadBanner(); loadInterstitial() } }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 12)
            setBackgroundColor(Color.rgb(23, 19, 43))
        }
        val title = TextView(this).apply {
            text = "TAP CHALLENGE"
            textSize = 28f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 70))
        val subtitle = TextView(this).apply {
            text = "10 seconds • Tap as fast as you can!"
            textSize = 16f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, 48))
        scoreText = TextView(this).apply {
            text = "SCORE  0"; textSize = 32f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        root.addView(scoreText, LinearLayout.LayoutParams(-1, 100))
        timeText = TextView(this).apply {
            text = "TIME  10"; textSize = 22f; setTextColor(Color.rgb(255, 211, 90)); gravity = Gravity.CENTER
        }
        root.addView(timeText, LinearLayout.LayoutParams(-1, 60))
        tapButton = Button(this).apply {
            text = "TAP!"; textSize = 26f; isEnabled = false
            setOnClickListener { if (running) { score++; scoreText.text = "SCORE  $score" } }
        }
        root.addView(tapButton, LinearLayout.LayoutParams(-1, 150).apply { setMargins(0, 24, 0, 18) })
        startButton = Button(this).apply {
            text = "START GAME"; textSize = 18f
            setOnClickListener { startRound() }
        }
        root.addView(startButton, LinearLayout.LayoutParams(-1, 60))
        val spacer = View(this)
        root.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        adView = AdView(this).apply { adUnitId = bannerId; setAdSize(AdSize.BANNER) }
        root.addView(adView, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER })
        setContentView(root)
    }

    private fun loadBanner() { adView.loadAd(AdRequest.Builder().build()) }

    private fun loadInterstitial() {
        InterstitialAd.load(this, interstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
        })
    }

    private fun startRound() {
        timer?.cancel(); score = 0; running = true
        scoreText.text = "SCORE  0"; timeText.text = "TIME  10"
        tapButton.isEnabled = true; startButton.isEnabled = false
        timer = object : CountDownTimer(10_000, 1_000) {
            override fun onTick(ms: Long) { timeText.text = "TIME  ${ms / 1000}" }
            override fun onFinish() {
                running = false; tapButton.isEnabled = false; startButton.isEnabled = true
                timeText.text = "TIME  0"
                startButton.text = "PLAY AGAIN"
                Toast.makeText(this@MainActivity, "Round complete! Your score: $score", Toast.LENGTH_LONG).show()
                rounds++
                if (rounds % 2 == 0 && interstitial != null) {
                    interstitial?.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() { interstitial = null; loadInterstitial() }
                        override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) { interstitial = null; loadInterstitial() }
                    }
                    interstitial?.show(this@MainActivity)
                } else if (interstitial == null) loadInterstitial()
            }
        }.start()
    }

    override fun onPause() { adView.pause(); super.onPause() }
    override fun onResume() { super.onResume(); adView.resume() }
    override fun onDestroy() { timer?.cancel(); adView.destroy(); super.onDestroy() }
}
