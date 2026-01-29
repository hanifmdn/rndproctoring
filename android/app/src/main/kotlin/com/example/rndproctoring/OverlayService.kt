package com.example.rndproctoring

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.IBinder
import android.view.*
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: View

    private var countdown = 3
    private val handler = Handler()

    private var player: MediaPlayer? = null
    private var alarmTriggered = false
    private var countdownRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_view, null)
        windowManager.addView(overlayView, params)

        val countdownText = overlayView.findViewById<TextView>(R.id.countdown_text)

        // Start countdown
        startCountdown(countdownText)

        overlayView.setOnTouchListener { _, _ ->
            returnToApp()
            true
        }
    }

    private fun startCountdown(countdownText: TextView) {
        countdownRunnable = object : Runnable {
            override fun run() {
                countdownText.text = countdown.toString()

                if (countdown <= 0) {
                    if (!alarmTriggered) {
                        alarmTriggered = true
                        playAlarmSound()
                    }
                    return
                }

                countdown--
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(countdownRunnable!!)
    }

    private fun playAlarmSound() {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
            0
        )

        player = MediaPlayer.create(this, R.raw.alert_sound)
        player?.isLooping = true
        player?.start()
    }

    private fun returnToApp() {
        // Stop countdown immediately when user returns
        countdownRunnable?.let {
            handler.removeCallbacks(it)
        }
        
        stopAlarm()

        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        intent.putExtra("fromOverlay", true)
        startActivity(intent)

        stopSelf()
    }

    private fun stopAlarm() {
        player?.stop()
        player?.release()
        player = null
    }

    override fun onDestroy() {
        super.onDestroy()
        
        // Cancel any pending countdown callbacks
        countdownRunnable?.let {
            handler.removeCallbacks(it)
        }
        
        stopAlarm()
        windowManager.removeView(overlayView)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
