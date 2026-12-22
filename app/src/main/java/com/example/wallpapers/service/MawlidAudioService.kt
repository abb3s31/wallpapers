package com.example.wallpapers.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.wallpapers.MainActivity
import com.example.wallpapers.data.MawlidAudioStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MawlidAudioService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentSource: String? = null
    private var currentTrackTitle: String = "قصيدة / مولد الإمام علي (ع)"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> startOrResume()
            ACTION_PAUSE -> pausePlayback()
            ACTION_TOGGLE -> {
                if (_isPlaying.value) pausePlayback() else startOrResume()
            }
            ACTION_STOP -> stopAndExit()
            else -> startOrResume()
        }
        return START_NOT_STICKY
    }

    private fun startOrResume() {
        val config = MawlidAudioStore(this).load()
        if (config == null) {
            stopAndExit()
            return
        }
        currentTrackTitle = config.title
        _currentTitle.value = config.title

        if (mediaPlayer != null && currentSource == config.sourcePathOrUrl) {
            runCatching {
                mediaPlayer?.start()
                _isPlaying.value = true
                startForeground(NOTIFICATION_ID, buildNotification(isPlaying = true))
            }.onFailure {
                prepareAndPlay(config.sourcePathOrUrl)
            }
        } else {
            prepareAndPlay(config.sourcePathOrUrl)
        }
    }

    private fun prepareAndPlay(source: String) {
        releasePlayer()
        currentSource = source
        startForeground(NOTIFICATION_ID, buildNotification(isPlaying = true))

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                isLooping = true
                setDataSource(source)
                setOnPreparedListener {
                    it.start()
                    _isPlaying.value = true
                    updateNotification(isPlaying = true)
                }
                setOnErrorListener { _, _, _ ->
                    _isPlaying.value = false
                    updateNotification(isPlaying = false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _isPlaying.value = false
            updateNotification(isPlaying = false)
        }
    }

    private fun pausePlayback() {
        runCatching { mediaPlayer?.pause() }
        _isPlaying.value = false
        updateNotification(isPlaying = false)
    }

    private fun stopAndExit() {
        releasePlayer()
        _isPlaying.value = false
        currentSource = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun buildNotification(isPlaying: Boolean): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, MawlidAudioService::class.java).apply { action = ACTION_TOGGLE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, MawlidAudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIcon = if (isPlaying) android.R.drawable.ic_media_pause
        else android.R.drawable.ic_media_play
        val toggleLabel = if (isPlaying) "إيقاف مؤقت" else "تشغيل"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("مولد الإمام علي عليه السلام")
            .setContentText(currentTrackTitle)
            .setSubText(if (isPlaying) "يعمل الآن" else "متوقف مؤقتاً")
            .setContentIntent(openAppIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(toggleIcon, toggleLabel, toggleIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", stopIntent)
            .setColor(0xFFD4AF37.toInt())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(isPlaying: Boolean) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(isPlaying))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مشغّل صوتيات المولد والقصائد",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار التحكم في تشغيل القصيدة أو المولد في شريط الإشعارات"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        releasePlayer()
        _isPlaying.value = false
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "mawlid_audio_channel"
        private const val NOTIFICATION_ID = 1313

        const val ACTION_PLAY = "com.example.wallpapers.action.PLAY"
        const val ACTION_PAUSE = "com.example.wallpapers.action.PAUSE"
        const val ACTION_TOGGLE = "com.example.wallpapers.action.TOGGLE"
        const val ACTION_STOP = "com.example.wallpapers.action.STOP"

        private val _isPlaying = MutableStateFlow(false)
        val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

        private val _currentTitle = MutableStateFlow("")
        val currentTitle: StateFlow<String> = _currentTitle.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, MawlidAudioService::class.java).apply {
                action = ACTION_PLAY
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun toggle(context: Context) {
            val intent = Intent(context, MawlidAudioService::class.java).apply {
                action = ACTION_TOGGLE
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, MawlidAudioService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
