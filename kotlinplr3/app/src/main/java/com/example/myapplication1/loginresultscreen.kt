package com.example.myapplication1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class loginresultscreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loginresultscreen)

        val res_name = intent.getStringExtra("username")
        val res_pass = intent.getStringExtra("password")
        val textView = findViewById<TextView>(R.id.textView)
        val okBtn = findViewById<Button>(R.id.okBtn)

        val Usrname = "malli"
        val passwd = "malli@55"

        val isSuccess = res_name == Usrname && res_pass == passwd

        if(!isSuccess) {
            textView.text = "${res_name}: Login Failed"
        } else {
            textView.text = "${res_name}: Login Successful"
        }

        okBtn.setOnClickListener {
            if (isSuccess) {
                val dashboardIntent = Intent(this, DashboardActivity::class.java)
                startActivity(dashboardIntent)
                finish()
            } else {
                val mainIntent = Intent(this, MainActivity::class.java)
                startActivity(mainIntent)
                finish()
            }
        }
    }
}