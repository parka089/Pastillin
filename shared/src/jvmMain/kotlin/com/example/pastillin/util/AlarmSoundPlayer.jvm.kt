package com.example.pastillin.util

import java.awt.Toolkit
import kotlin.concurrent.thread

actual object AlarmSoundPlayer {
    private var isPlaying = false

    actual fun playAlarmSound() {
        stopAlarmSound()
        isPlaying = true
        thread(start = true) {
            while (isPlaying) {
                try {
                    Toolkit.getDefaultToolkit().beep()
                    Thread.sleep(600)
                } catch (e: Exception) {
                    break
                }
            }
        }
    }

    actual fun stopAlarmSound() {
        isPlaying = false
    }
}
