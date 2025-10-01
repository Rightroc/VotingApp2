package com.example.votingapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val textView = TextView(this)
        textView.text = "Google Services Test\n\nIf you see this, build worked! 🎉"
        textView.textSize = 18f
        setContentView(textView)

        Toast.makeText(this, "Build successful!", Toast.LENGTH_SHORT).show()
    }
}