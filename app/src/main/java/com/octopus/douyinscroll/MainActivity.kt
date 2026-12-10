package com.octopus.douyinscroll
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        statusText = findViewById(R.id.tvStatus)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "找到「章鱼刷抖音」并开启", Toast.LENGTH_LONG).show()
        }
        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                Toast.makeText(this, "悬浮窗权限已开启", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "请先开启悬浮窗权限", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startService(Intent(this, FloatingService::class.java))
            Toast.makeText(this, "悬浮球已出现，点它展开控制面板", Toast.LENGTH_LONG).show()
        }
        findViewById<Button>(R.id.btnVivo).setOnClickListener {
            openVivoAutoStart()
        }
    }
    override fun onResume() {
        super.onResume()
        val acc = isAccessibilityEnabled()
        val overlay = Settings.canDrawOverlays(this)
        statusText.text = buildString {
            append("无障碍服务：").append(if (acc) "✅ 已开启" else "❌ 未开启").append("\n")
            append("悬浮窗权限：").append(if (overlay) "✅ 已开启" else "❌ 未开启")
        }
    }
    private fun isAccessibilityEnabled(): Boolean {
        val expected = "$packageName/${AutoScrollService::class.java.name}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }
    private fun openVivoAutoStart() {
        // VIVO 自启动/后台管理页面
        val intents = listOf(
            Intent().setComponent(android.content.ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
            Intent().setComponent(android.content.ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"))
        )
        for (i in intents) {
            try {
                startActivity(i)
                return
            } catch (_: Exception) {}
        }
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        } catch (_: Exception) {
            Toast.makeText(this, "请手动到 i管家/设置 中开启自启动与后台运行", Toast.LENGTH_LONG).show()
        }
    }
}