package com.tripsift.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.content.Context
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class MainActivity : Activity() {
    private lateinit var minTrip: TextInputEditText
    private lateinit var maxTrip: TextInputEditText
    private lateinit var minPickup: TextInputEditText
    private lateinit var minRate: TextInputEditText
    private lateinit var status: TextView
    private lateinit var readerToggle: SwitchMaterial
    private val prefs by lazy { getSharedPreferences("tripsift", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        minTrip = findViewById(R.id.min_trip)
        maxTrip = findViewById(R.id.max_trip)
        minPickup = findViewById(R.id.min_pickup)
        minRate = findViewById(R.id.min_rate)
        status = findViewById(R.id.reader_status)
        readerToggle = findViewById(R.id.reader_toggle)

        findViewById<MaterialButton>(R.id.save_rules).setOnClickListener { saveRules() }
        readerToggle.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                status.text = "Booking reader is being enabled. Turn on TripSift in Accessibility Settings."
            } else {
                status.text = "Booking reader is off. Turn off TripSift in Accessibility Settings."
            }
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        loadRules()
    }

    override fun onResume() {
        super.onResume()
        updateReaderState()
    }

    private fun updateReaderState() {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        val isEnabled = enabledServices.split(':').any {
            it.endsWith("com.tripsift.app/.BookingReaderService", ignoreCase = true) ||
                it.endsWith("com.tripsift.app/com.tripsift.app.BookingReaderService", ignoreCase = true)
        }
        readerToggle.setOnCheckedChangeListener(null)
        readerToggle.isChecked = isEnabled
        readerToggle.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                status.text = "Booking reader is being enabled. Turn on TripSift in Accessibility Settings."
            } else {
                status.text = "Booking reader is off. Turn off TripSift in Accessibility Settings."
            }
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        status.text = if (isEnabled) {
            "Booking reader is ON"
        } else {
            "Booking reader is OFF"
        }
        status.setBackgroundColor(
            ContextCompat.getColor(
                this,
                if (isEnabled) R.color.success_background else R.color.off_background
            )
        )
        status.setTextColor(
            ContextCompat.getColor(
                this,
                if (isEnabled) R.color.success else R.color.off
            )
        )
    }

    private fun saveRules() {
        val a = minTrip.text.toString().toDoubleOrNull()
        val b = maxTrip.text.toString().toDoubleOrNull()
        val c = minPickup.text.toString().toDoubleOrNull()
        val d = minRate.text.toString().toDoubleOrNull()
        if (a == null || b == null || c == null || d == null || a < 0 || b < a || c < 0 || d < 0) {
            status.text = "Enter valid values. Maximum trip must be greater than or equal to minimum trip."
            return
        }
        prefs.edit().putFloat("min_trip", a.toFloat()).putFloat("max_trip", b.toFloat())
            .putFloat("min_pickup", c.toFloat()).putFloat("min_rate", d.toFloat()).apply()
        status.text = "Rules saved on this device."
    }

    private fun loadRules() {
        minTrip.setText(prefs.getFloat("min_trip", 3f).toString())
        maxTrip.setText(prefs.getFloat("max_trip", 20f).toString())
        minPickup.setText(prefs.getFloat("min_pickup", 1f).toString())
        minRate.setText(prefs.getFloat("min_rate", 12f).toString())
    }
}
