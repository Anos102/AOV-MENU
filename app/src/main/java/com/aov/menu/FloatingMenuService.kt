package com.aov.menu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class FloatingMenuService : Service() {

    companion object {
        private var nativeLoaded = false
        init {
            try {
                System.loadLibrary("aov_menu")
                nativeLoaded = true
            } catch (_: UnsatisfiedLinkError) {
                nativeLoaded = false
            }
        }
    }

    private external fun nativeSetMapHack(enabled: Boolean)
    private external fun nativeSetAutoPunish(enabled: Boolean, dragonSlayer: Boolean, buffs: Boolean, rangeMeters: Float, marginHp: Int)
    private external fun nativeGetStatusText(): String

    private lateinit var windowManager: WindowManager
    private lateinit var rootView: LinearLayout
    private lateinit var panelView: LinearLayout
    private lateinit var params: WindowManager.LayoutParams

    private var autoPunish = false
    private var dragonSlayer = true
    private var buffs = true
    private var rangeMeters = 6.5f
    private var marginHp = 50

    override fun onCreate() {
        super.onCreate()
        try {
            startForegroundNotification()

            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 40
                y = 180
            }

            buildMenuViews()
            windowManager.addView(rootView, params)
        } catch (e: Throwable) {
            Toast.makeText(this, "Loi mo menu: ${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
            stopSelf()
        }
    }

    private fun buildMenuViews() {
        rootView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(220, 22, 24, 30))
            setPadding(24, 18, 24, 18)
        }

        val toggleBtn = Button(this).apply {
            text = "MDAT MENU"
            setOnClickListener {
                panelView.visibility = if (panelView.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        }
        attachDragHandler(toggleBtn)

        panelView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 12, 0, 0)
        }

        val statusTv = TextView(this).apply {
            text = if (nativeLoaded) nativeGetStatusText() else "Loi: khong nap duoc libaov_menu.so"
            setTextColor(Color.rgb(255, 180, 90))
            textSize = 12f
        }

        val cbMap = CheckBox(this).apply {
            text = "Map Sang (Hack Map)"
            setTextColor(Color.WHITE)
            setOnCheckedChangeListener { _, checked ->
                if (nativeLoaded) nativeSetMapHack(checked)
            }
        }

        val cbPunish = CheckBox(this).apply {
            text = "Auto Trung Tri"
            setTextColor(Color.WHITE)
            setOnCheckedChangeListener { _, checked ->
                autoPunish = checked
                syncPunish()
            }
        }

        val cbDragon = CheckBox(this).apply {
            text = "  - Rong / Caesar"
            isChecked = true
            setTextColor(Color.LTGRAY)
            setOnCheckedChangeListener { _, checked ->
                dragonSlayer = checked
                syncPunish()
            }
        }

        val cbBuff = CheckBox(this).apply {
            text = "  - Bua Xanh / Bua Do"
            isChecked = true
            setTextColor(Color.LTGRAY)
            setOnCheckedChangeListener { _, checked ->
                buffs = checked
                syncPunish()
            }
        }

        val rangeLabel = TextView(this).apply {
            text = "Tam Trung Tri: 6.5 m"
            setTextColor(Color.WHITE)
            textSize = 12f
        }
        val rangeSeek = SeekBar(this).apply {
            max = 70
            progress = 35
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    rangeMeters = 3.0f + p / 10.0f
                    rangeLabel.text = "Tam Trung Tri: %.1f m".format(rangeMeters)
                    syncPunish()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        panelView.addView(statusTv)
        panelView.addView(cbMap)
        panelView.addView(cbPunish)
        panelView.addView(cbDragon)
        panelView.addView(cbBuff)
        panelView.addView(rangeLabel)
        panelView.addView(rangeSeek)

        rootView.addView(toggleBtn)
        rootView.addView(panelView)
    }

    private fun syncPunish() {
        if (nativeLoaded) {
            nativeSetAutoPunish(autoPunish, dragonSlayer, buffs, rangeMeters, marginHp)
        }
    }

    private fun attachDragHandler(view: View) {
        var initX = 0
        var initY = 0
        var touchX = 0f
        var touchY = 0f
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initX = params.x; initY = params.y
                    touchX = event.rawX; touchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initX + (event.rawX - touchX).toInt()
                    params.y = initY + (event.rawY - touchY).toInt()
                    windowManager.updateViewLayout(rootView, params)
                    true
                }
                else -> false
            }
        }
    }

    private fun startForegroundNotification() {
        val channelId = "aov_menu_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "MDAT MENU", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
            val notification = Notification.Builder(this, channelId)
                .setContentTitle("MDAT MENU dang chay")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(1, notification)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::rootView.isInitialized && rootView.isAttachedToWindow) {
            windowManager.removeView(rootView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
