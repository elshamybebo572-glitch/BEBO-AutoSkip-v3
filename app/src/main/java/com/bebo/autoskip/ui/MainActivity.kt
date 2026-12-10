package com.bebo.autoskip.ui

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.appcompat.app.AppCompatActivity
import com.bebo.autoskip.R
import com.bebo.autoskip.data.PrefsManager
import com.bebo.autoskip.databinding.ActivityMainBinding
import com.bebo.autoskip.service.FloatingBubbleService
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PrefsManager

    override fun attachBaseContext(newBase: Context) {
        val lang = newBase.getSharedPreferences("bebo_autoskip_prefs", Context.MODE_PRIVATE)
            .getString("language_code", "ar") ?: "ar"
        super.attachBaseContext(LocaleHelper.applyLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCounter()
        setupToggles()
        setupSlider()
        setupCustomTexts()
        setupEncyclopedia()

        binding.btnOpenSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateLiveBadge()
        binding.tvSkippedCount.text = prefs.skippedCount.toString()
    }

    private fun updateLiveBadge() {
        val active = isAccessibilityEnabled()
        if (active) {
            binding.tvLiveBadge.text = getString(R.string.live_active)
            binding.tvLiveBadge.setBackgroundResource(R.drawable.bg_live_active)
        } else {
            binding.tvLiveBadge.text = getString(R.string.live_inactive)
            binding.tvLiveBadge.setBackgroundResource(R.drawable.bg_live_inactive)
            binding.tvLiveBadge.setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabled = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabled.any { it.resolveInfo.serviceInfo.packageName == packageName }
    }

    private fun setupCounter() {
        binding.tvSkippedCount.text = prefs.skippedCount.toString()
        binding.btnResetCounter.setOnClickListener {
            prefs.skippedCount = 0
            binding.tvSkippedCount.text = "0"
        }
    }

    private fun styleToggleButton(btn: MaterialButton, state: Boolean) {
        btn.text = if (state) getString(R.string.on_label) else getString(R.string.off_label)
        btn.setBackgroundResource(if (state) R.drawable.bg_toggle_on else R.drawable.bg_toggle_off)
    }

    private fun setupToggles() {
        styleToggleButton(binding.btnToggleApplyAll, prefs.applyAllApps)
        binding.btnToggleApplyAll.setOnClickListener {
            val next = !prefs.applyAllApps
            prefs.applyAllApps = next
            styleToggleButton(binding.btnToggleApplyAll, next)
        }

        styleToggleButton(binding.btnToggleBubble, prefs.floatingBubbleEnabled)
        binding.btnToggleBubble.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
                return@setOnClickListener
            }
            val next = !prefs.floatingBubbleEnabled
            prefs.floatingBubbleEnabled = next
            styleToggleButton(binding.btnToggleBubble, next)
            val intent = Intent(this, FloatingBubbleService::class.java)
            if (next) startService(intent) else stopService(intent)
        }

        styleToggleButton(binding.btnToggleGestures, prefs.cornerGesturesEnabled)
        binding.btnToggleGestures.setOnClickListener {
            val next = !prefs.cornerGesturesEnabled
            prefs.cornerGesturesEnabled = next
            styleToggleButton(binding.btnToggleGestures, next)
        }
    }

    private fun setupSlider() {
        binding.sliderDelay.value = prefs.skipDelaySeconds
        binding.tvDelayValue.text = String.format("%.1f s", prefs.skipDelaySeconds)
        binding.sliderDelay.addOnChangeListener { _, value, _ ->
            prefs.skipDelaySeconds = value
            binding.tvDelayValue.text = String.format("%.1f s", value)
        }
    }

    private fun setupCustomTexts() {
        binding.etCustomTexts.setText(prefs.customTexts)
        binding.etCustomTexts.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                prefs.customTexts = s?.toString() ?: ""
            }
        })
    }

    private fun setupEncyclopedia() {
        binding.btnExpandEncyclopedia.setOnClickListener {
            binding.layoutEncyclopediaBody.visibility =
                if (binding.layoutEncyclopediaBody.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        val items = listOf(
            Triple(binding.rowYoutube, "youtube", getString(R.string.plat_youtube)),
            Triple(binding.rowMeta, "meta", getString(R.string.plat_meta)),
            Triple(binding.rowTiktok, "tiktok", getString(R.string.plat_tiktok)),
            Triple(binding.rowSnapX, "snap_x", getString(R.string.plat_snap_x)),
            Triple(binding.rowAdsSdks, "ads_sdks", getString(R.string.plat_ads_sdks)),
            Triple(binding.rowPopups, "popups", getString(R.string.plat_popups))
        )

        fun refreshPlatformButtons() {
            items.forEach { (rowBinding, key, label) ->
                rowBinding.tvPlatformName.text = label
                val enabled = prefs.isPlatformEnabled(key)
                styleToggleButton(rowBinding.btnPlatformToggle, enabled)
                rowBinding.btnPlatformToggle.setOnClickListener {
                    val next = !prefs.isPlatformEnabled(key)
                    prefs.setPlatformEnabled(key, next)
                    styleToggleButton(rowBinding.btnPlatformToggle, next)
                }
            }
        }

        refreshPlatformButtons()

        binding.btnEncyclopediaEnableAll.setOnClickListener {
            prefs.setAllPlatformsEnabled(true)
            refreshPlatformButtons()
        }

        binding.btnEncyclopediaDisableAll.setOnClickListener {
            prefs.setAllPlatformsEnabled(false)
            refreshPlatformButtons()
        }
    }
}
