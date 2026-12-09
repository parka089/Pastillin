package com.example.pastillin.util

import android.content.Context
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri

actual object AlarmSoundPlayer {
    private var ringtone: Ringtone? = null
    private var mediaPlayer: MediaPlayer? = null
    var appContext: Context? = null

    actual fun playAlarmSound() {
        try {
            stopAlarmSound()
            val context = appContext
            if (context != null) {
                val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ringtone = RingtoneManager.getRingtone(context, alarmUri)
                ringtone?.play()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun stopAlarmSound() {
        try {
            ringtone?.stop()
            ringtone = null
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
