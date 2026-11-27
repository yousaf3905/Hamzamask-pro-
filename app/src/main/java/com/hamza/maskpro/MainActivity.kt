
package com.hamza.maskpro

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.content.pm.PackageManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.view.Gravity
import android.widget.*
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(15, 18, 30)
    private val card = Color.rgb(29, 34, 52)
    private val accent = Color.rgb(0, 190, 160)

    private lateinit var root: LinearLayout
    private lateinit var gpsStatus: TextView
    private lateinit var latitude: TextView
    private lateinit var longitude: TextView
    private lateinit var accuracy: TextView
    private lateinit var altitude: TextView
    private lateinit var speed: TextView
    private lateinit var provider: TextView
    private lateinit var testLocation: TextView

    private var locationManager: LocationManager? = null
    private var gpsListener: LocationListener? = null
    private var gpsScreen = false

    companion object {
        private const val LOCATION_REQUEST = 101
        private const val MAP_REQUEST = 102
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        locationManager = getSystemService(Context.LOCATION_SERVICE)
                as LocationManager

        showDashboard()
    }

    private lateinit var currentContent: LinearLayout

    private fun baseLayout(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(20, 22, 20, 20)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 22)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        content.addView(heading)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)

        currentContent = content
    }

    private fun showDashboard() {
        gpsScreen = false
        stopGps()

        baseLayout("HAMZA MASK PRO")

        addCard("GPS TOOLS", "Live GPS and Map Picker") {
            showGpsScreen()
        }

        addCard("CAMERA LAB", "Camera testing tools") {
            message("Camera Lab", "Coming soon")
        }

        addCard("DEVICE INFO", "Android device information") {
            message(
                "Device Information",
                "Model: ${Build.MODEL}\nManufacturer: ${Build.MANUFACTURER}\nAndroid: ${Build.VERSION.RELEASE}\nSDK: ${Build.VERSION.SDK_INT}"
            )
        }

        addCard("PRIVACY LAB", "Privacy and permissions") {
            message(
                "Privacy Lab",
                "Location permission is requested only when GPS Tools is opened."
            )
        }

        addCard("NETWORK LAB", "Network diagnostics") {
            message("Network Lab", "Coming soon")
        }

        addCard("TIME TOOLS", "Current date and time") {
            val date = SimpleDateFormat(
                "dd MMM yyyy, hh:mm:ss a",
                Locale.getDefault()
            ).format(Date())

            message("Time Tools", date)
        }
    }

    private fun showGpsScreen() {
        gpsScreen = true
        stopGps()

        baseLayout("GPS TOOLS")

        gpsStatus = addText("Status: Waiting for permission", 15f, accent)
        latitude = addText("Latitude: --", 16f, Color.WHITE)
        longitude = addText("Longitude: --", 16f, Color.WHITE)
        accuracy = addText("Accuracy: --", 16f, Color.WHITE)
        altitude = addText("Altitude: --", 16f, Color.WHITE)
        speed = addText("Speed: --", 16f, Color.WHITE)
        provider = addText("Provider: --", 16f, Color.WHITE)

        testLocation = addText(
            "Selected Test Location: Not selected",
            15f,
            accent
        )

        addButton("GET LIVE LOCATION") {
            requestGpsPermission()
        }

        addButton("SELECT TEST LOCATION - MAP") {
            stopGps()
            val intent = Intent(this, MapPickerActivity::class.java)
            startActivityForResult(intent, MAP_REQUEST)
        }

        addButton("STOP GPS") {
            stopGps()
            gpsStatus.text = "Status: GPS stopped"
        }

        addButton("BACK TO HOME") {
            showDashboard()
        }

        requestGpsPermission()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == MAP_REQUEST && resultCode == Activity.RESULT_OK) {
            val lat = data?.getDoubleExtra("latitude", 0.0) ?: 0.0
            val lon = data?.getDoubleExtra("longitude", 0.0) ?: 0.0

            testLocation.text =
                "Selected Test Location:\nLatitude: $lat\nLongitude: $lon"
        }
    }

    private fun addText(
        value: String,
        size: Float,
        color: Int
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(14, 12, 14, 12)
            setBackgroundColor(card)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 5, 0, 5)
        currentContent.addView(view, params)

        return view
    }

    private fun addButton(label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 130, 115))
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 8, 0, 8)
        currentContent.addView(button, params)
    }

    private fun addCard(
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            setBackgroundColor(card)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(accent)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 0)
        }

        box.addView(heading)
        box.addView(detail)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 7, 0, 7)
        currentContent.addView(box, params)
    }

    private fun requestGpsPermission() {
        val fine = checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) {
            startGps()
        } else {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_REQUEST
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (requestCode == LOCATION_REQUEST) {
            val fine = checkSelfPermission(
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val coarse = checkSelfPermission(
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (fine || coarse) {
                startGps()
            } else {
                gpsStatus.text = "Status: Location permission denied"
            }
        }
    }

    private fun startGps() {
        if (!gpsScreen) return

        try {
            val fine = checkSelfPermission(
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val manager = locationManager ?: return

            val selectedProvider = if (fine) {
                LocationManager.GPS_PROVIDER
            } else {
                LocationManager.NETWORK_PROVIDER
            }

            if (!manager.isProviderEnabled(selectedProvider)) {
                gpsStatus.text =
                    "Status: Please turn on Location in phone settings"
                return
            }

            stopGps()

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    latitude.text = "Latitude: ${location.latitude}"
                    longitude.text = "Longitude: ${location.longitude}"
                    accuracy.text = "Accuracy: ${location.accuracy} meters"
                    altitude.text = "Altitude: ${location.altitude} meters"
                    speed.text = "Speed: ${location.speed} m/s"
                    provider.text =
                        "Provider: ${location.provider ?: "Unknown"}"

                    gpsStatus.text = "Status: Location received"
                }

                override fun onProviderEnabled(name: String) {
                    gpsStatus.text = "Status: GPS provider enabled"
                }

                override fun onProviderDisabled(name: String) {
                    gpsStatus.text = "Status: GPS provider disabled"
                }

                override fun onStatusChanged(
                    name: String?,
                    status: Int,
                    extras: Bundle?
                ) {}
            }

            gpsListener = listener

            manager.requestLocationUpdates(
                selectedProvider,
                1000L,
                0f,
                listener
            )

            gpsStatus.text = "Status: Searching for location..."

        } catch (e: SecurityException) {
            gpsStatus.text = "Status: Location permission required"
        } catch (e: Exception) {
            gpsStatus.text = "GPS Error: ${e.message}"
        }
    }

    private fun stopGps() {
        try {
            gpsListener?.let {
                locationManager?.removeUpdates(it)
            }
        } catch (_: Exception) {
        }

        gpsListener = null
    }

    private fun message(title: String, text: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(text)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        stopGps()
    }

    override fun onResume() {
        super.onResume()
        if (gpsScreen) {
            requestGpsPermission()
        }
    }

    override fun onDestroy() {
        stopGps()
        super.onDestroy()
    }
}
