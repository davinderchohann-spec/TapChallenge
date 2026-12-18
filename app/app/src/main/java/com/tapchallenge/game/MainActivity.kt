package com.tapchallenge.game

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : Activity() {

    private val bannerId = "ca-app-pub-3940256099942544/6300978111"
    private val interstitialId = "ca-app-pub-3940256099942544/1033173712"

    private var interstitial: InterstitialAd? = null
    private var adView: AdView? = null
    private lateinit var scoreText: TextView
    private lateinit var timeText: TextView
    private lateinit var tapButton: Button
    private lateinit var startButton: Button

    private var score = 0
    private var rounds = 0
    private var running = false
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        buildScreen()

        MobileAds.initialize(this) {
            runOnUiThread {
                loadBanner()
                loadInterstitial()
            }
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 12)
            setBackgroundColor(Color.rgb(23, 19, 43))
        }

        root.addView(TextView(this).apply {
            text = "TAP CHALLENGE"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 70))

        root.addView(TextView(this).apply {
            text = "10 seconds • Tap as fast as you can!"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, 48))

        scoreText = TextView(this).apply {
            text = "SCORE  0"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(scoreText, LinearLayout.LayoutParams(-1, 100))

        timeText = TextView(this).apply {
            text = "TIME  10"
            textSize = 22f
            setTextColor(Color.YELLOW)
            gravity = Gravity.CENTER
        }
        root.addView(timeText, LinearLayout.LayoutParams(-1, 60))

        tapButton = Button(this).apply {
            text = "TAP!"
            textSize = 26f
            isEnabled = false
            setOnClickListener {
                if (running) {
                    score++
                    scoreText.text = "SCORE  $score"
                }
            }
        }
        root.addView(tapButton, LinearLayout.LayoutParams(-1, 150))

        startButton = Button(this).apply {
            text = "START GAME"
            setOnClickListener { startRound() }
        }
        root.addView(startButton, LinearLayout.LayoutParams(-1, 60))

        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))

        setContentView(root)
    }

    private fun loadBanner() {
        try {
            val banner = AdView(this)
            banner.adUnitId = bannerId
            banner.setAdSize(AdSize.BANNER)
            adView = banner

            val root = findViewById<LinearLayout>(android.R.id.content)
                .getChildAt(0) as LinearLayout

            root.addView(banner)
            banner.loadAd(AdRequest.Builder().build())
        } catch (e: Exception) {
            adView = null
        }
    }

    private fun loadInterstitial() {
        try {
            InterstitialAd.load(
                this,
                interstitialId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitial = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitial = null
                    }
                }
            )
        } catch (e: Exception) {
            interstitial = null
        }
    }

    private fun startRound() {
        timer?.cancel()
        score = 0
        running = true
        scoreText.text = "SCORE  0"
        timeText.text = "TIME  10"
        tapButton.isEnabled = true
        startButton.isEnabled = false

        timer = object : CountDownTimer(10000, 1000) {
            override fun onTick(ms: Long) {
                timeText.text = "TIME  ${ms / 1000}"
            }

            override fun onFinish() {
                running = false
                tapButton.isEnabled = false
                startButton.isEnabled = true
                startButton.text = "PLAY AGAIN"
                timeText.text = "TIME  0"

                Toast.makeText(
                    this@MainActivity,
                    "Your score: $score",
                    Toast.LENGTH_LONG
                ).show()

                rounds++

                if (rounds % 2 == 0 && interstitial != null) {
                    val ad = interstitial
                    interstitial = null
                    ad?.show(this@MainActivity)
                }

                loadInterstitial()
            }
        }.start()
    }

    override fun onPause() {
        adView?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView?.resume()
    }

    override fun onDestroy() {
        timer?.cancel()
        adView?.destroy()
        adView = null
        super.onDestroy()
    }
}
