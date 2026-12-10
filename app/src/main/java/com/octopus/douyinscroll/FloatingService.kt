package com.octopus.douyinscroll
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var floatView: View? = null
    private var panelView: View? = null
    private lateinit var params: WindowManager.LayoutParams
    private var countText: TextView? = null
    private var toggleBtn: Button? = null
    private var intervalEdit: EditText? = null
    private var jitterSwitch: Switch? = null
    private val prefs by lazy { getSharedPreferences("settings", Context.MODE_PRIVATE) }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingBall()
    }
    private fun startForegroundWithNotification() {
        val channelId = "float_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(channelId, "悬浮窗控制", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(channel)
        }
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("章鱼刷抖音运行中")
            .setContentText("悬浮球可拖动，点击展开控制面板")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
        startForeground(1001, notification)
    }
    private fun showFloatingBall() {
        val ball = LayoutInflater.from(this).inflate(R.layout.floating_ball, null)
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 400
        }
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false
        ball.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager.updateViewLayout(ball, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) togglePanel()
                    true
                }
                else -> false
            }
        }
        floatView = ball
        windowManager.addView(ball, params)
    }
    private fun togglePanel() {
        if (panelView != null) {
            removePanel()
        } else {
            showPanel()
        }
    }
    private fun showPanel() {
        val panel = LayoutInflater.from(this).inflate(R.layout.floating_panel, null)
        val pParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
        countText = panel.findViewById(R.id.tvCount)
        toggleBtn = panel.findViewById(R.id.btnToggle)
        intervalEdit = panel.findViewById(R.id.etInterval)
        jitterSwitch = panel.findViewById(R.id.swJitter)
        // 载入上次设置
        intervalEdit?.setText((prefs.getInt("interval", 3)).toString())
        jitterSwitch?.isChecked = prefs.getBoolean("jitter", true)
        toggleBtn?.setOnClickListener {
            val svc = AutoScrollService.instance
            if (svc == null) {
                Toast.makeText(this, "请先开启无障碍服务", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (svc.isRunning()) {
                svc.stop()
                toggleBtn?.text = "开始"
            } else {
                val sec = intervalEdit?.text?.toString()?.toIntOrNull() ?: 3
                val safeSec = sec.coerceIn(1, 60)
                intervalEdit?.setText(safeSec.toString())
                svc.intervalMs = safeSec * 1000L
                svc.randomJitter = jitterSwitch?.isChecked ?: true
                prefs.edit().putInt("interval", safeSec)
                    .putBoolean("jitter", jitterSwitch?.isChecked ?: true).apply()
                svc.onSwiped = { c -> countText?.post { countText?.text = "已刷 $c 条" } }
                countText?.text = "已刷 0 条"
                svc.start()
                toggleBtn?.text = "暂停"
            }
        }
        panel.findViewById<ImageView>(R.id.btnClose)?.setOnClickListener {
            removePanel()
        }
        panelView = panel
        windowManager.addView(panel, pParams)
    }
    private fun removePanel() {
        panelView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        panelView = null
    }
    override fun onDestroy() {
        super.onDestroy()
        removePanel()
        floatView?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        floatView = null
        AutoScrollService.instance?.stop()
    }
}