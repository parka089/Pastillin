package com.example.pastillin.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import kotlin.concurrent.thread

actual object AlarmSoundPlayer {
    private var ringtone: Ringtone? = null
    private var toneGenerator: ToneGenerator? = null
    private var isRinging = false
    var appContext: Context? = null

    actual fun playAlarmSound() {
        try {
            stopAlarmSound()
            isRinging = true
            val context = appContext

            if (context != null) {
                val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

                ringtone = RingtoneManager.getRingtone(context, alarmUri)?.apply {
                    audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                }
                ringtone?.play()
            }

            // Loud Tone Generator Fallback to guarantee audio ringing output on all hardware
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                thread(start = true) {
                    while (isRinging) {
                        try {
                            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                            Thread.sleep(800)
                        } catch (e: Exception) {
                            break
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun stopAlarmSound() {
        try {
            isRinging = false
            ringtone?.stop()
            ringtone = null
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
