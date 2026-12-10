package com.octopus.douyinscroll
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import kotlin.random.Random
/**
 * 无障碍服务：负责在抖音界面执行上滑手势。
 * 由 FloatingService 通过单例控制开始/暂停与间隔。
 */
class AutoScrollService : AccessibilityService() {
    companion object {
        private const val TAG = "AutoScrollService"
        @Volatile
        var instance: AutoScrollService? = null
            private set
    }
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    /** 基础间隔（毫秒） */
    @Volatile
    var intervalMs: Long = 3000L
    /** 是否开启随机抖动，防检测 */
    @Volatile
    var randomJitter: Boolean = true
    /** 已滑动次数回调 */
    var onSwiped: ((Int) -> Unit)? = null
    private var swipeCount = 0
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i(TAG, "无障碍服务已连接")
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // 不需要处理事件，仅依赖手势
    }
    override fun onInterrupt() {
        stop()
    }
    override fun onDestroy() {
        super.onDestroy()
        instance = null
        running = false
        handler.removeCallbacksAndMessages(null)
    }
    fun start() {
        if (running) return
        running = true
        swipeCount = 0
        scheduleNext(0)
        Log.i(TAG, "开始自动上滑，间隔=$intervalMs ms")
    }
    fun stop() {
        running = false
        handler.removeCallbacksAndMessages(null)
        Log.i(TAG, "停止自动上滑")
    }
    fun isRunning(): Boolean = running
    private fun scheduleNext(delay: Long) {
        handler.postDelayed({
            if (!running) return@postDelayed
            performSwipeUp()
            val base = intervalMs.coerceAtLeast(500L)
            val next = if (randomJitter) {
                // 在基础间隔上 ±25% 随机抖动
                val jitter = (base * 0.25).toLong()
                base + Random.nextLong(-jitter, jitter + 1)
            } else base
            scheduleNext(next)
        }, delay)
    }
    private fun performSwipeUp() {
        val metrics = resources.displayMetrics
        val w = metrics.widthPixels
        val h = metrics.heightPixels
        val x = w / 2f
        val startY = h * 0.78f
        val endY = h * 0.22f
        val path = Path().apply {
            moveTo(x, startY)
            lineTo(x, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 260L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                swipeCount++
                onSwiped?.invoke(swipeCount)
            }
            override fun onCancelled(gestureDescription: GestureDescription?) {
                Log.w(TAG, "手势被取消")
            }
        }, null)
    }
}