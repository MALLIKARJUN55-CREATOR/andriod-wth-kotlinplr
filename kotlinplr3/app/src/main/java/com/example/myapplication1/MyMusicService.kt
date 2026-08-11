package com.example.myapplication1

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import android.util.Log

class MyMusicService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (mediaPlayer == null) {
            try {
                // Using the default ringtone URI
                val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                mediaPlayer = MediaPlayer.create(this, ringtoneUri)
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
                Log.d("MyMusicService", "Ringtone Started")
            } catch (e: Exception) {
                Log.e("MyMusicService", "Error starting ringtone: ${e.message}")
            }
        } else if (!mediaPlayer!!.isPlaying) {
            mediaPlayer?.start()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        Log.d("MyMusicService", "Ringtone Stopped")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}