
package com.hamza.maskpro

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Toast
import android.os.Build
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val bgColor = Color.rgb(15, 18, 30)
    private val cardColor = Color.rgb(29, 34, 52)
    private val accentColor = Color.rgb(0, 190, 160)
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showDashboard()
    }

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
            setPadding(20, 24, 20, 20)
        }

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "HAMZA MASK PRO"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 6)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "Android Utility & Testing Toolkit"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 25)
        }

        content.addView(heading)
        content.addView(subtitle)

        addCard("📍 GPS TOOLS", "Location and GPS testing") {
            showMessage("GPS Tools", "GPS testing module will be added next.")
        }

        addCard("📷 CAMERA LAB", "Test camera functions") {
            showMessage("Camera Lab", "Camera testing module will be added next.")
        }

        addCard("📱 DEVICE INFO", "View Android device information") {
            showDeviceInfo()
        }

        addCard("🔐 PRIVACY LAB", "Review app permissions and privacy") {
            showPermissionsInfo()
        }

        addCard("🌐 NETWORK LAB", "Network and connectivity tools") {
            showMessage("Network Lab", "Network diagnostics module will be added next.")
        }

        addCard("🕒 TIME TOOLS", "Current date and time") {
            showTimeInfo()
        }

        val footer = TextView(this).apply {
            text = "HAMZA MASK PRO • VERSION 1.0"
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 25, 0, 12)
        }

        content.addView(footer)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun addCard(
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cardColor)
            setPadding(18, 16, 18, 16)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(accentColor)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val descriptionView = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 0)
        }

        card.addView(titleView)
        card.addView(descriptionView)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 7, 0, 7)
        content.addView(card, params)
    }

    private fun showMessage(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDeviceInfo() {
        val info = """
            Device: ${Build.MODEL}
            Manufacturer: ${Build.MANUFACTURER}
            Android Version: ${Build.VERSION.RELEASE}
            SDK Version: ${Build.VERSION.SDK_INT}
            Device ID: ${
                Settings.Secure.getString(
                    contentResolver,
                    Settings.Secure.ANDROID_ID
                ) ?: "Unavailable"
            }
        """.trimIndent()

        showMessage("Device Information", info)
    }

    private fun showPermissionsInfo() {
        val info = """
            App: Hamza Mask Pro

            This prototype does not request
            location, camera or microphone access.

            You can review app permissions
            in Android Settings.
        """.trimIndent()

        showMessage("Privacy Lab", info)
    }

    private fun showTimeInfo() {
        val date = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale.getDefault()
        ).format(Date())

        val time = SimpleDateFormat(
            "hh:mm:ss a",
            Locale.getDefault()
        ).format(Date())

        showMessage(
            "Time Tools",
            "Date: $date\nTime: $time"
        )
    }
}
