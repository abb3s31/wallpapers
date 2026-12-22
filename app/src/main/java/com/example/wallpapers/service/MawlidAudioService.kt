package com.example.wallpapers.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import com.example.wallpapers.MainActivity
import com.example.wallpapers.R
import com.example.wallpapers.data.MawlidAudioStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MawlidAudioService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var mediaSession: MediaSession? = null
    private var currentSource: String? = null
    private var currentTrackTitle: String = "قصيدة / مولد الإمام علي (ع)"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initMediaSession()
    }

    private fun initMediaSession() {
        mediaSession = MediaSession(this, "MawlidAudioSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    startOrResume()
                }

                override fun onPause() {
                    pausePlayback()
                }

                override fun onStop() {
                    stopAndExit()
                }
            })
            isActive = true
        }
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
                updateMediaSessionState(isPlaying = true)
                startForeground(NOTIFICATION_ID, buildMediaNotification(isPlaying = true))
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
        updateMediaSessionMetadata()
        updateMediaSessionState(isPlaying = true)
        startForeground(NOTIFICATION_ID, buildMediaNotification(isPlaying = true))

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
                    updateMediaSessionMetadata()
                    updateMediaSessionState(isPlaying = true)
                    updateNotification(isPlaying = true)
                }
                setOnErrorListener { _, _, _ ->
                    _isPlaying.value = false
                    updateMediaSessionState(isPlaying = false)
                    updateNotification(isPlaying = false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _isPlaying.value = false
            updateMediaSessionState(isPlaying = false)
            updateNotification(isPlaying = false)
        }
    }

    private fun pausePlayback() {
        runCatching { mediaPlayer?.pause() }
        _isPlaying.value = false
        updateMediaSessionState(isPlaying = false)
        updateNotification(isPlaying = false)
    }

    private fun stopAndExit() {
        releasePlayer()
        _isPlaying.value = false
        currentSource = null
        mediaSession?.isActive = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releasePlayer() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun updateMediaSessionMetadata() {
        val art = runCatching {
            BitmapFactory.decodeResource(resources, R.drawable.wp_ali_najaf_night)
        }.getOrNull()
        val durationMs = runCatching { mediaPlayer?.duration?.toLong() ?: -1L }.getOrDefault(-1L)

        val builder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, currentTrackTitle)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, "مولد الإمام علي عليه السلام")
            .putString(MediaMetadata.METADATA_KEY_ALBUM, "Wallpapers")
        if (durationMs > 0) {
            builder.putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs)
        }
        if (art != null) {
            builder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
        }
        mediaSession?.setMetadata(builder.build())
    }

    private fun updateMediaSessionState(isPlaying: Boolean) {
        val pos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
        val state = if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        val speed = if (isPlaying) 1f else 0f
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_STOP
        mediaSession?.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(state, pos, speed)
                .build()
        )
    }

    private fun buildMediaNotification(isPlaying: Boolean): Notification {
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

        val art = runCatching {
            BitmapFactory.decodeResource(resources, R.drawable.wp_ali_najaf_night)
        }.getOrNull()

        val style = Notification.MediaStyle()
            .setMediaSession(mediaSession?.sessionToken)
            .setShowActionsInCompactView(0, 1)

        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(art)
            .setContentTitle(currentTrackTitle)
            .setContentText("مولد الإمام علي عليه السلام")
            .setContentIntent(openAppIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(Notification.Action.Builder(toggleIcon, toggleLabel, toggleIntent).build())
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "إغلاق",
                    stopIntent
                ).build()
            )
            .setStyle(style)
            .build()
    }

    private fun updateNotification(isPlaying: Boolean) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildMediaNotification(isPlaying))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مشغّل صوتيات المولد والقصائد",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "التحكم في القصيدة أو المولد من مشغّل الموسيقى الافتراضي للجهاز"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        releasePlayer()
        mediaSession?.release()
        mediaSession = null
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
