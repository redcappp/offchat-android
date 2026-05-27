package com.research.offchat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var offChatManager: OffChatManager
    private val REQUEST_CODE_PERMISSIONS = 1001

    // Research Note: Android 12+ requires specific Bluetooth permissions
    // that are separate from Location.
    private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.NEARBY_WIFI_DEVICES
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val etNickname = findViewById<EditText>(R.id.etNickname)

        btnStart.setOnClickListener {
            if (allPermissionsGranted()) {
                val name = etNickname.text.toString()
                if (name.isNotEmpty()) {
                    startOffChat(name)
                } else {
                    Toast.makeText(this, "Please enter a nickname", Toast.LENGTH_SHORT).show()
                }
            } else {
                ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
            }
        }
    }

    private fun startOffChat(nickname: String) {
        offChatManager = OffChatManager(this, nickname)
        offChatManager.startAdvertising()
        offChatManager.startDiscovery()
        Toast.makeText(this, "OffChat is now discovering...", Toast.LENGTH_LONG).show()
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(rc: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(rc, perms, results)
        if (rc == REQUEST_CODE_PERMISSIONS && allPermissionsGranted()) {
            Toast.makeText(this, "Permissions Granted! Tap Start again.", Toast.LENGTH_SHORT).show()
        }
    }
}