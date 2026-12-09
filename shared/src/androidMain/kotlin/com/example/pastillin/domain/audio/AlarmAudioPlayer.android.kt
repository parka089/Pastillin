package com.example.pastillin.domain.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build

object AndroidContextHolder {
    var context: Context? = null
}

class AndroidAlarmAudioPlayer : AlarmAudioPlayer {
    private var ringtone: Ringtone? = null

    override fun playAlarmSound() {
        try {
            stopAlarmSound()
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val ctx = AndroidContextHolder.context
            if (ctx != null) {
                ringtone = RingtoneManager.getRingtone(ctx, alarmUri)?.apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        audioAttributes = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    }
                    play()
                }
            }
        } catch (e: Exception) {
            println("⚠️ Error reproduciendo tono de alarma: ${e.message}")
        }
    }

    override fun stopAlarmSound() {
        try {
            ringtone?.takeIf { it.isPlaying }?.stop()
            ringtone = null
        } catch (e: Exception) {
            println("⚠️ Error deteniendo tono de alarma: ${e.message}")
        }
    }
}

actual fun getAlarmAudioPlayer(): AlarmAudioPlayer = AndroidAlarmAudioPlayer()
