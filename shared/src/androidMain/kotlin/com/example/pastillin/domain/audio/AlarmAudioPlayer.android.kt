package com.example.pastillin.domain.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

object AndroidContextHolder {
    var context: Context? = null
}

class AndroidAlarmAudioPlayer : AlarmAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun playAlarmSound() {
        try {
            stopAlarmSound()
            val ctx = AndroidContextHolder.context ?: return
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            // 1. Play Alarm Audio Stream using MediaPlayer with loop
            mediaPlayer = MediaPlayer().apply {
                setDataSource(ctx, alarmUri)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                } else {
                    @Suppress("DEPRECATION")
                    setAudioStreamType(AudioManager.STREAM_ALARM)
                }
                isLooping = true
                prepare()
                start()
            }

            // 2. Trigger Continuous Vibration
            vibrator = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.let { v ->
                if (v.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0))
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(longArrayOf(0, 500, 500), 0)
                    }
                }
            }

            println("🔊 Tono de alarma reproduciendo con éxito.")
        } catch (e: Exception) {
            println("⚠️ Error reproduciendo MediaPlayer de alarma (${e.message}), intentando fallback a Ringtone...")
            playFallbackRingtone()
        }
    }

    private fun playFallbackRingtone() {
        try {
            val ctx = AndroidContextHolder.context ?: return
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val ringtone = RingtoneManager.getRingtone(ctx, alarmUri)
            ringtone?.play()
        } catch (e: Exception) {
            println("⚠️ Error en fallback ringtone: ${e.message}")
        }
    }

    override fun stopAlarmSound() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            mediaPlayer = null

            vibrator?.cancel()
            vibrator = null

            println("🔇 Tono de alarma detenido correctamente.")
        } catch (e: Exception) {
            println("⚠️ Error deteniendo sonido de alarma: ${e.message}")
        }
    }
}

actual fun getAlarmAudioPlayer(): AlarmAudioPlayer = AndroidAlarmAudioPlayer()
