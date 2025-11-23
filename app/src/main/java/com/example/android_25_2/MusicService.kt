package com.example.android_25_2

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat

class MusicService: Service(){
    private var mediaPlayer: MediaPlayer? = null
    var currentMusic: MusicItem? = null
    private val binder = MusicBinder()
    private var musicChangeListener: ((MusicItem?) -> Unit)? = null

    inner class MusicBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    fun setOnMusicChangeListener(listener: (MusicItem?) -> Unit) {
        musicChangeListener = listener
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startID: Int): Int{
        when (intent?.action) {
            "ACTION_PLAY" -> {
                val title = intent.getStringExtra("MUSIC_TITLE")?: ""
                val artist = intent.getStringExtra("MUSIC_ARTIST")?: ""
                val uriString = intent.getStringExtra("MUSIC_URI")?: ""
                val uri = Uri.parse(uriString)

                val music = MusicItem(title, 0, artist, uri)
                playMusic(music)
            }
            "ACTION_STOP" -> {
                stopMusic()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun playMusic(music: MusicItem) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(applicationContext, music.uri)
                prepare()
                start()
            }

            currentMusic = music
            musicChangeListener?.invoke(music)
            startForeground(1, createNotification(music))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentMusic = null
        musicChangeListener?.invoke(null)
    }

    private fun createNotification(music: MusicItem): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MusicService::class.java).apply {
            action = "ACTION_STOP"
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, "music_channel")
            .setContentTitle(music.displayName)
            .setContentText(music.artist)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMusic()
    }
}