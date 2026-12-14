package com.aov.menu

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val statusText = TextView(this).apply {
            text = "AOV Menu Loader (arm64-v8a)\nCap quyen Hien thi tren ung dung khac de mo menu noi."
            textSize = 15f
        }

        val startBtn = Button(this).apply {
            text = "Mo Menu Noi"
            setOnClickListener { ensureOverlayAndStart() }
        }

        val stopBtn = Button(this).apply {
            text = "Tat Menu Noi"
            setOnClickListener {
                stopService(Intent(this@MainActivity, FloatingMenuService::class.java))
            }
        }

        root.addView(statusText)
        root.addView(startBtn)
        root.addView(stopBtn)
        setContentView(root)
    }

    private fun ensureOverlayAndStart() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        val serviceIntent = Intent(this, FloatingMenuService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
