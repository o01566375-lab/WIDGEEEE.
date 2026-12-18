package com.thirteenthstarlab.widgeee

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btn_refresh).setOnClickListener {
            CyberClockWidget.refreshAll(this)
            Toast.makeText(this, "Widget refreshed", Toast.LENGTH_SHORT).show()
        }
    }
}
