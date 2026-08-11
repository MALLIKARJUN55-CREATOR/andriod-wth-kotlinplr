package com.example.myapplication1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val username = findViewById<EditText>(R.id.uid)
        val password = findViewById<EditText>(R.id.pwd)
        val loginBtn = findViewById<Button>(R.id.loginBtn)
        val clearBtn = findViewById<Button>(R.id.clearBtn)

        loginBtn.setOnClickListener {
            val user = username.text.toString()
            val pass = password.text.toString()

            if (user.isEmpty() && pass.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show()
            } else if (user.isEmpty()) {
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show()
            } else if (pass.isEmpty()) {
                Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, loginresultscreen::class.java)
                intent.putExtra("username", user)
                intent.putExtra("password", pass)
                startActivity(intent)
            }
        }

        clearBtn.setOnClickListener {
            username.setText("")
            password.setText("")
        }
    }
}
