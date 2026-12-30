package com.dynamicisland.plus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.drawable.GradientDrawable

class IslandOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var islandView: LinearLayout? = null
    private var expanded = false
    private var headline = "Dynamic Island+"
    private var detail = "Ready"
    private var battery = 0
    private var charging = false
    private var mediaController: MediaController? = null
    private var mediaManager: MediaSessionManager? = null
    private var mediaListener: MediaSessionManager.OnActiveSessionsChangedListener? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            battery = if (level >= 0) (level * 100 / scale) else battery
            charging = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING ||
                intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_FULL
            if (expanded) render()
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createChannel()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        attachMediaSessions()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { removeOverlay(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf(); return START_NOT_STICKY }
            ACTION_NOTIFICATION -> {
                startForeground(41, foregroundNotification())
                headline = intent.getStringExtra("title")?.take(60)?.ifBlank { "Notification" } ?: "Notification"
                detail = intent.getStringExtra("text")?.take(100)?.ifBlank { "New notification" } ?: "New notification"
                expanded = true
                if (islandView == null && Settings.canDrawOverlays(this)) showOverlay() else render()
            }
            ACTION_START -> {
                startForeground(41, foregroundNotification())
                if (Settings.canDrawOverlays(this)) showOverlay()
            }
        }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Dynamic Island+", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun foregroundNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Dynamic Island+ is active")
            .setContentText("Floating island is running")
            .setOngoing(true).build()
    }

    private fun showOverlay() {
        if (islandView != null) { render(); return }
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(10), dp(18), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(28).toFloat()
                setStroke(dp(1), Color.rgb(52, 48, 68))
            }
        }
        islandView = view
        val params = WindowManager.LayoutParams(
            if (expanded) dp(290) else dp(166),
            if (expanded) dp(112) else dp(48),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = dp(12) }
        view.setOnClickListener { expanded = !expanded; render() }
        view.setOnTouchListener(object : View.OnTouchListener {
            private var downX = 0f
            private var downY = 0f
            private var startX = 0
            private var startY = 0
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; startX = params.x; startY = params.y; return true }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(8)) {
                            params.x = startX + dx
                            params.y = (startY + dy).coerceAtLeast(dp(4))
                            windowManager.updateViewLayout(v, params)
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val moved = kotlin.math.abs(event.rawX - downX) + kotlin.math.abs(event.rawY - downY) > dp(8)
                        if (!moved) { expanded = !expanded; render() }
                        return true
                    }
                }
                return false
            }
        })
        windowManager.addView(view, params)
        render()
    }

    private fun render() {
        val view = islandView ?: return
        view.removeAllViews()
        val title = TextView(this).apply {
            text = if (expanded) headline else "◉     𝅘𝅥𝅮"
            setTextColor(Color.WHITE); textSize = if (expanded) 13f else 17f
            maxLines = 1
        }
        view.addView(title)
        if (expanded) {
            val subtitle = TextView(this).apply {
                text = if (detail == "Ready") "Battery $battery%${if (charging) " • Charging" else ""}" else detail
                setTextColor(Color.LTGRAY); textSize = 11f; maxLines = 2
            }
            view.addView(subtitle)
            val controls = LinearLayout(this).apply { gravity = Gravity.CENTER }
            val play = TextView(this).apply {
                text = "   ⏮       ⏯       ⏭   "
                setTextColor(Color.rgb(155, 140, 255)); textSize = 18f
                setOnClickListener {
                    try {
                        val state = mediaController?.playbackState?.state
                        if (state == android.media.session.PlaybackState.STATE_PLAYING) mediaController?.transportControls?.pause()
                        else mediaController?.transportControls?.play()
                    } catch (_: Exception) { Toast.makeText(this@IslandOverlayService, "No active media session", Toast.LENGTH_SHORT).show() }
                }
            }
            controls.addView(play); view.addView(controls)
        }
        val params = view.layoutParams as WindowManager.LayoutParams
        params.width = if (expanded) dp(290) else dp(166)
        params.height = if (expanded) dp(112) else dp(48)
        windowManager.updateViewLayout(view, params)
    }

    private fun attachMediaSessions() {
        try {
            mediaManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val component = android.content.ComponentName(this, IslandNotificationListener::class.java)
            mediaListener = MediaSessionManager.OnActiveSessionsChangedListener { sessions ->
                mediaController = sessions?.firstOrNull()
                mediaController?.metadata?.let { metadata ->
                    headline = metadata.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: "Now playing"
                    detail = metadata.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: "Media session"
                    if (expanded) render()
                }
            }
            mediaManager?.addOnActiveSessionsChangedListener(mediaListener!!, component)
            val sessions = mediaManager?.getActiveSessions(component)
            mediaController = sessions?.firstOrNull()
        } catch (_: Exception) { /* Notification access may not have been granted yet. */ }
    }

    companion object {
        const val ACTION_START = "com.dynamicisland.plus.START"
        const val ACTION_STOP = "com.dynamicisland.plus.STOP"
        const val ACTION_NOTIFICATION = "com.dynamicisland.plus.NOTIFICATION"
        private const val CHANNEL_ID = "dynamic_island_active"
        fun updateNotification(context: Context, title: String, text: String) {
            val intent = Intent(context, IslandOverlayService::class.java).setAction(ACTION_NOTIFICATION)
                .putExtra("title", title).putExtra("text", text)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                else context.startService(intent)
            } catch (_: Exception) { /* Background start may be restricted by Android/OEM policy. */ }
        }
    }

    private fun removeOverlay() {
        islandView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        islandView = null
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removeOverlay()
        try { unregisterReceiver(batteryReceiver) } catch (_: Exception) {}
        try { mediaListener?.let { mediaManager?.removeOnActiveSessionsChangedListener(it) } } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
