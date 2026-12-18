package com.robobuddy.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(8, 18, 38))
        }
        val title = TextView(this).apply {
            text = "🤖 RoboBuddy"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Seu pequeno companheiro digital"
            textSize = 16f
            setTextColor(Color.rgb(160, 205, 255))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 22)
        }
        val start = Button(this).apply {
            text = "Ativar meu robô"
            setOnClickListener { activateRobot() }
        }
        val stop = Button(this).apply {
            text = "Guardar robô"
            setOnClickListener { stopService(Intent(this@MainActivity, RobotOverlayService::class.java)); updateStatus() }
        }
        val tip = TextView(this).apply {
            text = "Depois de ativar, o robô aparece por cima dos aplicativos. Arraste para mover e toque nele para brincar."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(start)
        root.addView(stop)
        root.addView(tip)
        setContentView(root)
        updateStatus()
    }

    private fun activateRobot() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            status.text = "Autorize Exibir sobre outros apps e volte aqui."
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 42)
        }
        val intent = Intent(this, RobotOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        status.text = "RoboBuddy está passeando pela sua tela! 🤖"
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        status.text = if (Settings.canDrawOverlays(this)) "Permissão de mascote flutuante liberada." else "Precisamos liberar a sobreposição para o robô aparecer."
    }
}
