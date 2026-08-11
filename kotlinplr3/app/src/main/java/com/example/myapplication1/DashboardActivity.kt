package com.example.myapplication1

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class DashboardActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val counterReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val count = intent?.getIntExtra("counter_value", 0)
            Log.d("CounterService", "Counter Value: $count")
        }
    }

    private val airplaneModeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val isAirplaneModeOn = intent?.getBooleanExtra("state", false) ?: false
            if (isAirplaneModeOn) {
                Toast.makeText(context, "Flight mode turned on", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Flight mode turned off", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        checkNotificationPermission()

        val startWorkerBtn = findViewById<Button>(R.id.start_worker_btn)
        val batteryInfoBtn = findViewById<Button>(R.id.battery_info_btn)
        val contactsBtn = findViewById<Button>(R.id.contacts_btn)
        val contactDetailBtn = findViewById<Button>(R.id.contact_detail_btn)
        val openBrowserBtn = findViewById<Button>(R.id.open_browser_btn)
        val openCameraBtn = findViewById<Button>(R.id.open_camera_btn)
        val openDialerBtn = findViewById<Button>(R.id.open_dailer_btn)
        val startServiceBtn = findViewById<Button>(R.id.start_service_btn)
        val stopServiceBtn = findViewById<Button>(R.id.stop_service_btn)
        val startPlayerBtn = findViewById<Button>(R.id.start_player_btn)
        val stopPlayerBtn = findViewById<Button>(R.id.stop_player_btn)
        val fragmentsBtn = findViewById<Button>(R.id.fragments_btn)
        val logoutBtn = findViewById<Button>(R.id.logout_btn)

        startWorkerBtn.setOnClickListener {
            val workRequest = PeriodicWorkRequestBuilder<MyWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "PDFDownloadWorker",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
            Toast.makeText(this, "Periodic PDF Download Started (15 min interval)", Toast.LENGTH_LONG).show()
        }

        batteryInfoBtn.setOnClickListener {
            showFullBatteryInfo()
        }

        contactsBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/"))
            startActivity(intent)
        }

        contactDetailBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:8341145055"))
            startActivity(intent)
        }

        openBrowserBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            startActivity(intent)
        }

        openCameraBtn.setOnClickListener {
            val popup = PopupMenu(this, openCameraBtn)
            popup.menu.add("Click Photo")
            popup.menu.add("Video")
            popup.menu.add("GPS Camera")
            
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "Click Photo" -> {
                        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                        startActivity(intent)
                    }
                    "Video" -> {
                        val intent = Intent(MediaStore.INTENT_ACTION_VIDEO_CAMERA)
                        startActivity(intent)
                    }
                    "GPS Camera" -> {
                        Toast.makeText(this, "Opening GPS Camera Mode...", Toast.LENGTH_SHORT).show()
                    }
                }
                true
            }
            popup.show()
        }

        openDialerBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            startActivity(intent)
        }

        startServiceBtn.setOnClickListener {
            val intent = Intent(this, MyCounterService::class.java)
            startService(intent)
            Toast.makeText(this, "Service Started", Toast.LENGTH_SHORT).show()
        }

        stopServiceBtn.setOnClickListener {
            val intent = Intent(this, MyCounterService::class.java)
            stopService(intent)
            Toast.makeText(this, "Service Stopped", Toast.LENGTH_SHORT).show()
        }

        startPlayerBtn.setOnClickListener {
            val intent = Intent(this, MyMusicService::class.java)
            startService(intent)
            showMediaPlayerDialog()
        }

        stopPlayerBtn.setOnClickListener {
            val intent = Intent(this, MyMusicService::class.java)
            stopService(intent)
            Toast.makeText(this, "Music Player Stopped", Toast.LENGTH_SHORT).show()
        }

        fragmentsBtn.setOnClickListener {
            val intent = Intent(this, FragmentsActivity::class.java)
            startActivity(intent)
        }

        logoutBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showMediaPlayerDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_media_player, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialogView.findViewById<TextView>(R.id.btn_minimize).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<TextView>(R.id.btn_stop_music).setOnClickListener {
            val intent = Intent(this, MyMusicService::class.java)
            stopService(intent)
            dialog.dismiss()
            Toast.makeText(this, "Music Player Stopped", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun showFullBatteryInfo() {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val technology = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Unknown"
        val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1

        val batteryPct = level * 100 / scale.toFloat()
        val tempCelsius = temp / 10.0

        val info = """
            Level: ${batteryPct.toInt()}%
            Voltage: $voltage mV
            Temperature: $tempCelsius °C
            Technology: $technology
            Health Code: $health
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Full Battery Information")
            .setMessage(info)
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        ContextCompat.registerReceiver(
            this,
            counterReceiver,
            IntentFilter("COUNTER_UPDATED"),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        registerReceiver(airplaneModeReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED))
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(counterReceiver)
        unregisterReceiver(airplaneModeReceiver)
    }
}