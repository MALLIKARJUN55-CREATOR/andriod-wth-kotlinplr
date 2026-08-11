package com.example.myapplication1

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class MyWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    private val CHANNEL_ID = "PDF_DOWNLOAD_CHANNEL"

    override fun doWork(): Result {
        Log.d("MyWorker", "PDF Download Worker Started...")
        
        val pdfUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"
        val fileName = "downloaded_document_${System.currentTimeMillis()}.pdf"
        
        return try {
            val url = URL(pdfUrl)
            val connection = url.openConnection()
            connection.connect()
            
            val inputStream = connection.getInputStream()
            val file = File(applicationContext.filesDir, fileName)
            val outputStream = FileOutputStream(file)
            
            val buffer = ByteArray(1024)
            var len: Int
            while (inputStream.read(buffer).also { len = it } != -1) {
                outputStream.write(buffer, 0, len)
            }
            
            outputStream.flush()
            outputStream.close()
            inputStream.close()
            
            Log.d("MyWorker", "PDF Downloaded Successfully: ${file.absolutePath}")
            
            showNotification("PDF Downloaded", "New PDF saved: $fileName")
            
            Result.success()
        } catch (e: Exception) {
            Log.e("MyWorker", "Error downloading PDF: ${e.message}")
            Result.retry()
        }
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "PDF Download Notifications", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}