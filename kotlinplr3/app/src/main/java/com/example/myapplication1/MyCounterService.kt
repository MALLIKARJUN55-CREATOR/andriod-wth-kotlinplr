package com.example.myapplication1

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log

class MyCounterService : Service() {

    private var counter = 0
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    private val runnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            counter++
            Log.d("MyCounterService", "Counter Value: $counter")
            val broadcastIntent = Intent("COUNTER_UPDATED")
            broadcastIntent.putExtra("counter_value", counter)
            sendBroadcast(broadcastIntent)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            counter = 0 // Reset counter on new start
            handler.postDelayed(runnable, 1000)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
        Log.d("MyCounterService", "Service Destroyed - Counter Stopped")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}