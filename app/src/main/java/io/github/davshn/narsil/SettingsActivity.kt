package io.github.davshn.narsil

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings as AndroidSettings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import java.util.Calendar

// The topic /narsil movil gives, and the key of /narsil movil clave when there is one: kept on the phone only.
class SettingsActivity : ComponentActivity() {
    private lateinit var settings: Settings
    private lateinit var status: TextView
    private lateinit var battery: Button
    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) status.text = getString(R.string.settings_no_notifications)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val isDay = Daylight.isDay(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
        if (isDay) setTheme(R.style.Theme_Narsil_Settings_Day)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        settings = Settings(this)
        val topic = findViewById<EditText>(R.id.topic)
        val key = findViewById<EditText>(R.id.key)
        val save = findViewById<Button>(R.id.save)
        status = findViewById(R.id.status)
        battery = findViewById(R.id.battery)
        topic.setText(settings.topic.orEmpty())
        key.setText(settings.key.orEmpty())
        paintButtons(save, isDay)

        save.setOnClickListener {
            val wanted = topic.text.toString().trim()
            if (!Settings.isTopic(wanted)) {
                status.text = getString(R.string.settings_bad_topic)
                return@setOnClickListener
            }
            if (wanted != settings.topic) settings.topic = wanted
            settings.key = key.text.toString().trim()
            AlertService.start(this)
            status.text = getString(R.string.settings_saved)
            askForNotifications()
        }
        battery.setOnClickListener { askToRunInBackground() }
    }

    override fun onResume() {
        super.onResume()
        battery.isEnabled = !runsInBackground()
        battery.alpha = if (battery.isEnabled) 1f else 0.5f
        battery.text = getString(if (battery.isEnabled) R.string.settings_battery else R.string.settings_battery_done)
    }

    // Saving as Mastermind's filled send button, the battery as its outlined ones: both cut at two corners.
    private fun paintButtons(save: Button, isDay: Boolean) {
        val color = { night: Int, day: Int -> getColor(if (isDay) day else night) }
        val accent = color(R.color.narsil_accent, R.color.narsil_accent_day)
        val density = resources.displayMetrics.density
        val cut = 8 * density
        save.background = CutCornerDrawable(accent, accent, cut, 0f)
        save.setTextColor(color(R.color.narsil_on_accent, R.color.narsil_on_accent_day))
        battery.background = CutCornerDrawable(
            color(R.color.narsil_accent_soft, R.color.narsil_accent_soft_day),
            color(R.color.narsil_accent_edge, R.color.narsil_accent_edge_day),
            cut,
            density,
        )
        battery.setTextColor(color(R.color.narsil_ink, R.color.narsil_ink_day))
        status.setTextColor(accent)
        val padX = (16 * density).toInt()
        val padY = (12 * density).toInt()
        for (button in listOf(save, battery)) {
            button.stateListAnimator = null
            button.isAllCaps = false
            button.letterSpacing = 0.04f
            button.typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            button.setPadding(padX, padY, padX, padY)
        }
    }

    private fun runsInBackground() = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

    // Without it, Android cuts the connection while the phone sleeps and alerts come late.
    @SuppressLint("BatteryLife")
    private fun askToRunInBackground() {
        startActivity(Intent(AndroidSettings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:$packageName".toUri()))
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
