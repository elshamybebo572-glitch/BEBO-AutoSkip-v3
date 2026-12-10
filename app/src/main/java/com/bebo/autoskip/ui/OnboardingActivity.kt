package com.bebo.autoskip.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bebo.autoskip.R
import com.bebo.autoskip.data.PrefsManager
import com.bebo.autoskip.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var prefs: PrefsManager
    private var stepIndex = 0

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.getSharedPreferences("bebo_autoskip_prefs", Context.MODE_PRIVATE)
            .getString("language_code", "ar") ?: "ar"
        super.attachBaseContext(LocaleHelper.applyLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val titles = listOf(
            getString(R.string.ob_1_title),
            getString(R.string.ob_2_title),
            getString(R.string.ob_3_title)
        )
        val descs = listOf(
            getString(R.string.ob_1_desc),
            getString(R.string.ob_2_desc),
            getString(R.string.ob_3_desc)
        )

        fun renderStep() {
            binding.tvObTitle.text = titles[stepIndex]
            binding.tvObDesc.text = descs[stepIndex]
            binding.btnNextOnboarding.text = if (stepIndex == titles.lastIndex) {
                getString(R.string.start_now)
            } else {
                getString(R.string.next_step)
            }
        }

        renderStep()

        binding.btnSkipOnboarding.setOnClickListener { finishOnboarding() }

        binding.btnNextOnboarding.setOnClickListener {
            if (stepIndex < titles.lastIndex) {
                stepIndex++
                renderStep()
            } else {
                finishOnboarding()
            }
        }
    }

    private fun finishOnboarding() {
        prefs.isOnboardingDone = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
