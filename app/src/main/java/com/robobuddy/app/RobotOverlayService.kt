package com.robobuddy.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager

class RobotOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var robotView: RobotView? = null
    private val channelId = "robobuddy_mascot"

    override fun onCreate() {
        super.onCreate()
        createNotification()
        startForeground(7, buildNotification())
        if (Settings.canDrawOverlays(this)) showRobot()
    }

    private fun showRobot() {
        if (robotView != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        robotView = RobotView(this)
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 260
        }
        windowManager.addView(robotView, params)
        robotView?.setWindowHost(windowManager, params)
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "RoboBuddy", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channelId) else Notification.Builder(this)
        return builder.setContentTitle("RoboBuddy está ativo")
            .setContentText("Toque no mascote para interagir. Use o app para guardar o robô.")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        robotView?.let { windowManager.removeView(it) }
        robotView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
