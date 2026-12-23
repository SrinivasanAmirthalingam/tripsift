package com.tripsift.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.content.Context
import android.graphics.Typeface
import android.widget.*

class MainActivity : Activity() {
    private lateinit var minTrip: EditText
    private lateinit var maxTrip: EditText
    private lateinit var minPickup: EditText
    private lateinit var minRate: EditText
    private lateinit var status: TextView
    private lateinit var page: LinearLayout
    private val prefs by lazy { getSharedPreferences("tripsift", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(0xFFF6F7FB.toInt())
        }
        page.addView(TextView(this).apply {
            text = "TripSift"; textSize = 30f; setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172554.toInt())
        })
        page.addView(label("Smart ride filters — runs on this phone"))
        minTrip = field("Minimum trip distance (km)", "3")
        maxTrip = field("Maximum trip distance (km)", "20")
        minPickup = field("Minimum pickup distance (km)", "1")
        minRate = field("Minimum rate (₹ per km)", "12")
        page.addView(Button(this).apply { text = "Save rules"; setOnClickListener { saveRules() } })
        page.addView(Button(this).apply {
            text = "Enable booking reader"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        status = label("Reader status: open Accessibility Settings and enable TripSift.")
        page.addView(status)
        page.addView(label("TripSift reads visible booking text to evaluate your filters. This starter version does not automatically accept or reject rides. Results depend on what the ride app exposes to Android accessibility."))
        setContentView(ScrollView(this).apply { addView(page) })
        loadRules()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value; textSize = 15f; setTextColor(0xFF334155.toInt())
        setPadding(0, 12, 0, 12)
    }

    private fun field(caption: String, default: String): EditText {
        page.addView(label(caption))
        return EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true); setText(default); setPadding(14, 8, 14, 8)
            setBackgroundColor(0xFFFFFFFF.toInt())
            page.addView(this)
        }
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
