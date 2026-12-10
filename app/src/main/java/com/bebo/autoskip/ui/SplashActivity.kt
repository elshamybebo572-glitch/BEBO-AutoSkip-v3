package com.bebo.autoskip.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.bebo.autoskip.data.PrefsManager
import com.bebo.autoskip.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivSplashLogo.scaleX = 0.4f
        binding.ivSplashLogo.scaleY = 0.4f
        binding.ivSplashLogo.alpha = 0f
        binding.ivSplashLogo.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(850)
            .setInterpolator(OvershootInterpolator())
            .start()

        binding.btnWhatsapp.setOnClickListener { openUrl("https://wa.me/201040287660") }
        binding.btnFacebook.setOnClickListener { openUrl("https://www.facebook.com/share/1Ezp6f98pg/") }
        binding.btnYoutube.setOnClickListener { openUrl("https://youtube.com/@elshamybebo572?si=rLR-MfduD9BmGolS") }

        binding.btnEnterApp.setOnClickListener {
            val target = if (prefs.isOnboardingDone) {
                MainActivity::class.java
            } else {
                OnboardingActivity::class.java
            }
            startActivity(Intent(this, target))
            finish()
        }
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
