package com.codmcrosshair.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.codmcrosshair.app.MainActivity
import com.codmcrosshair.app.R
import com.codmcrosshair.app.data.Prefs
import com.codmcrosshair.app.model.CrosshairConfig
import com.codmcrosshair.app.model.Presets
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Foreground service that owns the single crosshair overlay window.
 *
 * Design notes:
 *  - The window is NOT_TOUCHABLE so every tap goes to the game.
 *  - The window is only as big as the reticle itself (not full-screen). A full-screen
 *    translucent layer forces the compositor to blend the whole display on every frame,
 *    which can cost FPS; a tiny window around the reticle is almost free.
 *  - On Android 12+ the window alpha is capped by the system's touch pass-through
 *    limit, otherwise taps passing through the overlay would be blocked.
 *  - The overlay hides itself while this app's own UI is in front so it never
 *    covers the controls you are using to tune it.
 *  - The notification offers Hide/Show and Stop without leaving the game.
 */
class CrosshairOverlayService : Service() {

    companion object {
        private const val CHANNEL_ID = "crosshair_overlay"
        private const val NOTIFICATION_ID = 4201
        private const val MIN_WINDOW_DP = 56f
        private const val WINDOW_PADDING_DP = 8f
        private const val ACTION_START = "com.codmcrosshair.app.action.START"
        private const val ACTION_SYNC = "com.codmcrosshair.app.action.SYNC"
        private const val ACTION_TOGGLE_VISIBLE = "com.codmcrosshair.app.action.TOGGLE_VISIBLE"
        private const val ACTION_STOP = "com.codmcrosshair.app.action.STOP"

        private val mainHandler = Handler(Looper.getMainLooper())

        @Volatile
        private var instance: CrosshairOverlayService? = null

        @Volatile
        var isRunning: Boolean = false
            private set

        /** Mirrors whether MainActivity is resumed. Written by the activity lifecycle. */
        @Volatile
        var appInForeground: Boolean = false

        /** Starts the foreground overlay service. Returns false if permission is missing or the OS refuses. */
        fun start(context: Context): Boolean {
            if (!Settings.canDrawOverlays(context)) return false
            return try {
                val intent = Intent(context, CrosshairOverlayService::class.java).setAction(ACTION_START)
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Throwable) {
                false
            }
        }

        /** Re-reads the saved crosshair and repaints the live overlay. */
        fun refresh(context: Context) {
            if (!isRunning) return
            val service = instance
            if (service != null) {
                // Fast path: repaint directly on the main thread instead of sending a
                // startService() intent on every slider tick.
                mainHandler.post { service.syncFromPrefs() }
                return
            }
            try {
                val intent = Intent(context, CrosshairOverlayService::class.java).setAction(ACTION_SYNC)
                context.startService(intent)
            } catch (_: Throwable) {
                // Service is already foreground; if the OS still refuses, the next sync catches up.
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, CrosshairOverlayService::class.java))
            } catch (_: Throwable) {
                // Nothing else to do.
            }
        }

        /**
         * Called from MainActivity.onResume/onPause. While our own UI is visible the overlay
         * is hidden; as soon as the user leaves the app (e.g. opens CODM) it appears.
         */
        fun setAppForeground(context: Context, foreground: Boolean) {
            appInForeground = foreground
            if (isRunning) refresh(context)
        }
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: CrosshairOverlayView? = null
    private var overlayAdded = false
    private var visible = true
    private var notificationShown = false
    private var notificationKey: String? = null
    private var layoutWidth = 0
    private var layoutHeight = 0
    private var layoutX = 0
    private var layoutY = 0

    override fun onCreate() {
        super.onCreate()
        instance = this
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createChannel()
        attachOverlay()
    }

    /** Direct, intent-free refresh used while the app is in the foreground (Studio drags, lifecycle). */
    private fun syncFromPrefs() {
        if (!isRunning || !Settings.canDrawOverlays(this)) return
        if (!overlayAdded) attachOverlay()
        if (!overlayAdded) return
        val config = Prefs.loadConfig(this)
        applyConfigToWindow(config)
        applyVisibility()
        updateNotificationIfChanged()
    }

    private fun windowSidePx(config: CrosshairConfig, density: Float): Int {
        val halfDp = CrosshairRenderer.halfExtentDp(config) + WINDOW_PADDING_DP
        val minPx = MIN_WINDOW_DP * density
        return ceil(halfDp * 2f * density).toInt().coerceAtLeast(minPx.toInt())
    }

    private fun buildLayoutParams(config: CrosshairConfig): WindowManager.LayoutParams {
        val density = resources.displayMetrics.density
        val side = windowSidePx(config, density)
        return WindowManager.LayoutParams().apply {
            width = side
            height = side
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.CENTER
            x = (config.offsetX * density).roundToInt()
            y = (config.offsetY * density).roundToInt()
            // Required on Android 12+ so touches pass through to the game underneath.
            alpha = OverlaySpec.maxWindowAlpha(this@CrosshairOverlayService)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun attachOverlay() {
        if (overlayAdded) return
        val view = CrosshairOverlayView(this)
        val config = Prefs.loadConfig(this)
        view.updateConfig(config)
        val params = buildLayoutParams(config)
        try {
            windowManager.addView(view, params)
            overlayView = view
            overlayAdded = true
            layoutWidth = params.width
            layoutHeight = params.height
            layoutX = params.x
            layoutY = params.y
        } catch (_: Throwable) {
            overlayView = null
            overlayAdded = false
        }
    }

    /** Repaints the view and, only when the geometry changed, resizes/moves the tiny window. */
    private fun applyConfigToWindow(config: CrosshairConfig) {
        val view = overlayView ?: return
        view.updateConfig(config)
        val density = resources.displayMetrics.density
        val side = windowSidePx(config, density)
        val x = (config.offsetX * density).roundToInt()
        val y = (config.offsetY * density).roundToInt()
        if (side != layoutWidth || side != layoutHeight || x != layoutX || y != layoutY) {
            val params = buildLayoutParams(config)
            try {
                windowManager.updateViewLayout(view, params)
                layoutWidth = side
                layoutHeight = side
                layoutX = x
                layoutY = y
            } catch (_: Throwable) {
                // View was detached concurrently — the next sync will catch up.
            }
        }
    }

    private fun detachOverlay() {
        val view = overlayView
        if (view != null) {
            try {
                windowManager.removeView(view)
            } catch (_: Throwable) {
                // Already detached.
            }
        }
        overlayView = null
        overlayAdded = false
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            return failStart()
        }
        if (action == ACTION_TOGGLE_VISIBLE) {
            visible = !visible
        }

        if (!overlayAdded) attachOverlay()
        if (!overlayAdded) {
            return failStart()
        }

        val config = Prefs.loadConfig(this)
        applyConfigToWindow(config)
        applyVisibility()

        // The first call must promote us to a foreground service. Later syncs (every
        // slider drag, preset change, visibility toggle) only refresh the notification
        // when its text actually changed, which keeps Studio drags smooth.
        val presetName = Presets.byId(Prefs.loadActivePreset(this))?.name ?: getString(R.string.custom_crosshair)
        val key = "$presetName|$visible"
        if (!notificationShown || action == ACTION_START) {
            val started = try {
                startForeground(NOTIFICATION_ID, buildNotification(presetName))
                true
            } catch (_: Throwable) {
                false
            }
            if (!started) {
                stopSelf()
                return START_NOT_STICKY
            }
            notificationShown = true
            notificationKey = key
        } else {
            updateNotificationIfChanged()
        }
        return START_STICKY
    }

    private fun updateNotificationIfChanged() {
        if (!notificationShown) return
        val presetName = Presets.byId(Prefs.loadActivePreset(this))?.name ?: getString(R.string.custom_crosshair)
        val key = "$presetName|$visible"
        if (key == notificationKey) return
        notificationKey = key
        try {
            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification(presetName))
        } catch (_: Throwable) {
            // Notification permission missing — the service still runs.
        }
    }

    /**
     * Stops after an early failure. If the OS launched us with startForegroundService()
     * we still have to call startForeground() once, otherwise Android throws
     * "did not then call Service.startForeground()" as a crash.
     */
    private fun failStart(): Int {
        if (!notificationShown) {
            try {
                startForeground(NOTIFICATION_ID, buildNotification(getString(R.string.custom_crosshair)))
            } catch (_: Throwable) {
                // Nothing else we can do.
            }
        }
        stopSelf()
        return START_NOT_STICKY
    }

    private fun applyVisibility() {
        val view = overlayView ?: return
        val target = if (visible && !appInForeground) View.VISIBLE else View.INVISIBLE
        if (view.visibility != target) {
            view.visibility = target
            if (target == View.VISIBLE) view.invalidate()
        }
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        detachOverlay()
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(presetName: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val togglePending = servicePending(1, ACTION_TOGGLE_VISIBLE)
        val stopPending = servicePending(2, ACTION_STOP)

        val textRes = if (visible) R.string.notif_text_visible else R.string.notif_text_hidden

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_crosshair)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(textRes, presetName))
            .setContentIntent(openPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(
                R.drawable.ic_stat_crosshair,
                getString(if (visible) R.string.notif_action_hide else R.string.notif_action_show),
                togglePending
            )
            .addAction(R.drawable.ic_stat_crosshair, getString(R.string.notif_action_stop), stopPending)
            .build()
    }

    private fun servicePending(requestCode: Int, action: String): PendingIntent {
        val intent = Intent(this, CrosshairOverlayService::class.java).setAction(action)
        return PendingIntent.getService(
            this, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
