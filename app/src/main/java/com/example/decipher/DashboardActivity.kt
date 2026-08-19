package com.example.decipher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var txtNetwork: TextView
    private lateinit var txtSecurity: TextView
    private lateinit var txtRisk: TextView
    private lateinit var txtAlert: TextView
    private lateinit var btnScan: Button

    // ✅ Database Helper
    private lateinit var db: DatabaseHelper

    private lateinit var btnHistory: Button
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        txtNetwork = findViewById(R.id.txtNetwork)
        txtSecurity = findViewById(R.id.txtSecurity)
        txtRisk = findViewById(R.id.txtRisk)
        txtAlert = findViewById(R.id.txtAlert)
        btnScan = findViewById(R.id.btnScan)
        btnLogout = findViewById(R.id.btnLogout)

        btnLogout.setOnClickListener {

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        btnHistory = findViewById(R.id.btnHistory)

        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // ✅ init database
        db = DatabaseHelper(this)

        requestLocationPermission()

        btnScan.setOnClickListener {

            txtAlert.text = "Scanning network..."

            btnScan.postDelayed({
                getWifiName()
            }, 1500)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.menu_about -> {
                startActivity(Intent(this, AboutActivity::class.java))
                return true
            }

            R.id.menu_history -> {
                startActivity(Intent(this, HistoryActivity::class.java))
                return true
            }

            R.id.menu_logout -> {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                100
            )
        }
    }

    private fun getWifiName() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Permission required", Toast.LENGTH_SHORT).show()
            return
        }

        val wifiManager =
            applicationContext.getSystemService(WIFI_SERVICE) as WifiManager

        val connectionInfo = wifiManager.connectionInfo
        var currentSSID = connectionInfo.ssid.replace("\"", "")

        txtNetwork.text = "Connected Network: $currentSSID"

        // ⚠️ Fake Wi-Fi warning
        if (currentSSID.lowercase().contains("free") ||
            currentSSID.lowercase().contains("public") ||
            currentSSID.lowercase().contains("wifi")) {

            txtAlert.text = "Warning: This may be a Fake/Public Hotspot ⚠️"
            txtAlert.setTextColor(resources.getColor(android.R.color.holo_red_dark))
        }

        val scanResults = wifiManager.scanResults

        for (network in scanResults) {

            if (network.SSID == currentSSID) {

                val capabilities = network.capabilities

                txtSecurity.text = "Security: $capabilities"

                val risk = calculateRisk(capabilities)
                txtRisk.text = "Risk Level: $risk"
                updateRiskColor(risk)
                txtAlert.text = getRiskExplanation(risk, capabilities)

                // Alert system
                when (risk) {

                    "VERY LOW" -> {
                        txtAlert.text = "Security Alert: Safe Network 🟢"
                        txtAlert.setTextColor(resources.getColor(android.R.color.holo_green_dark))
                    }

                    "LOW" -> {
                        txtAlert.text = "Security Alert: Generally Safe 🟡"
                        txtAlert.setTextColor(resources.getColor(android.R.color.holo_orange_dark))
                    }

                    "MEDIUM" -> {
                        txtAlert.text = "Security Alert: Caution Required ⚠️"
                        txtAlert.setTextColor(resources.getColor(android.R.color.holo_orange_light))
                    }

                    "HIGH" -> {
                        txtAlert.text = "Security Alert: DANGEROUS NETWORK 🚨"
                        txtAlert.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                    }
                }

                // ✅ SAVE TO DATABASE (NEW PART)
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(Date())

                db.insertScan(
                    currentSSID,
                    capabilities,
                    risk,
                    time
                )

                break
            }
        }
    }

    private fun calculateRisk(capabilities: String): String {

        return when {
            capabilities.contains("WPA3") -> "VERY LOW"
            capabilities.contains("WPA2") -> "LOW"
            capabilities.contains("WPA") -> "MEDIUM"
            else -> "HIGH"
        }
    }

    private fun updateRiskColor(risk: String) {

        when (risk) {

            "VERY LOW" -> {
                txtRisk.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark))
                txtRisk.setTextColor(resources.getColor(android.R.color.white))
            }

            "LOW" -> {
                txtRisk.setBackgroundColor(resources.getColor(android.R.color.holo_green_light))
                txtRisk.setTextColor(resources.getColor(android.R.color.black))
            }

            "MEDIUM" -> {
                txtRisk.setBackgroundColor(resources.getColor(android.R.color.holo_orange_light))
                txtRisk.setTextColor(resources.getColor(android.R.color.black))
            }

            "HIGH" -> {
                txtRisk.setBackgroundColor(resources.getColor(android.R.color.holo_red_dark))
                txtRisk.setTextColor(resources.getColor(android.R.color.white))
            }
        }
    }

    private fun getRiskExplanation(risk: String, capabilities: String): String {

        return when (risk) {

            "VERY LOW" ->
                "This network uses strong encryption (WPA3). It is highly secure for browsing."

            "LOW" ->
                "This network uses WPA2 encryption. Generally safe but still monitor sensitive activity."

            "MEDIUM" ->
                "This network uses WPA encryption. Moderate risk of interception exists."

            "HIGH" ->
                "This network is unencrypted or weak. Avoid banking or sensitive data."

            else ->
                "Risk cannot be determined. Stay cautious."
        }
    }
}