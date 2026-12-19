package com.example.fitlifecoach

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        // Load animation
        val fadeAnimation =
            AnimationUtils.loadAnimation(
                this,
                R.anim.fade_in
            )

        // Find views
        val logo =
            findViewById<ImageView>(R.id.logoImage)

        val title =
            findViewById<TextView>(R.id.titleText)

        val tagline =
            findViewById<TextView>(R.id.taglineText)

        // Start animation
        logo.startAnimation(fadeAnimation)
        title.startAnimation(fadeAnimation)
        tagline.startAnimation(fadeAnimation)

        // Always go to Welcome screen
        Handler(
            Looper.getMainLooper()
        ).postDelayed({

            startActivity(
                Intent(
                    this,
                    WelcomeActivity::class.java
                )
            )

            finish()

        }, 2000)
    }
}