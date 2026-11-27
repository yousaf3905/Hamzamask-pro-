
package com.hamza.maskpro

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*

class MapPickerActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var coordinates: TextView

    private var selectedLat = 30.1575
    private var selectedLon = 71.5249

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val heading = TextView(this).apply {
            text = "SELECT TEST LOCATION"
            textSize = 21f
            setTextColor(Color.BLACK)
            setPadding(16, 18, 16, 12)
        }

        coordinates = TextView(this).apply {
            text = "Latitude: $selectedLat\nLongitude: $selectedLon"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(16, 10, 16, 10)
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            addJavascriptInterface(MapBridge(), "AndroidBridge")
        }

        val resetButton = Button(this).apply {
            text = "RESET MAP TO MULTAN"
            setOnClickListener {
                webView.evaluateJavascript("resetMap()", null)
            }
        }

        val useButton = Button(this).apply {
            text = "USE THIS LOCATION"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 130, 115))

            setOnClickListener {
                val result = Intent().apply {
                    putExtra("latitude", selectedLat)
                    putExtra("longitude", selectedLon)
                }

                setResult(Activity.RESULT_OK, result)
                finish()
            }
        }

        layout.addView(heading)
        layout.addView(coordinates)

        layout.addView(
            webView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        layout.addView(resetButton)
        layout.addView(useButton)

        setContentView(layout)

        webView.loadDataWithBaseURL(
            "https://localhost/",
            mapHtml,
            "text/html",
            "UTF-8",
            null
        )
    }

    inner class MapBridge {

        @JavascriptInterface
        fun updateLocation(lat: Double, lon: Double) {

            if (!lat.isFinite() || !lon.isFinite()) return
            if (lat !in -90.0..90.0) return
            if (lon !in -180.0..180.0) return

            runOnUiThread {
                selectedLat = lat
                selectedLon = lon

                coordinates.text =
                    "Latitude: $selectedLat\nLongitude: $selectedLon"
            }
        }
    }

    private val mapHtml = """
        <!DOCTYPE html>
        <html>
        <head>

        <meta name="viewport"
              content="width=device-width, initial-scale=1">

        <link rel="stylesheet"
              href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>

        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>

        <style>
            html, body, #map {
                height: 100%;
                margin: 0;
            }
        </style>

        </head>

        <body>

        <div id="map"></div>

        <script>

            var map = L.map('map').setView(
                [30.1575, 71.5249], 13
            );

            L.tileLayer(
                'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                {
                    maxZoom: 19,
                    attribution: '&copy; OpenStreetMap'
                }
            ).addTo(map);

            var marker = L.marker(
                [30.1575, 71.5249],
                {draggable: true}
            ).addTo(map);

            function sendCoordinates() {
                var p = marker.getLatLng();

                AndroidBridge.updateLocation(
                    p.lat,
                    p.lng
                );
            }

            marker.on('dragend', sendCoordinates);

            map.on('click', function(e) {
                marker.setLatLng(e.latlng);
                sendCoordinates();
            });

            function resetMap() {
                map.setView([30.1575, 71.5249], 13);

                marker.setLatLng([
                    30.1575,
                    71.5249
                ]);

                sendCoordinates();
            }

            setTimeout(sendCoordinates, 1000);

        </script>

        </body>
        </html>
    """.trimIndent()
}
