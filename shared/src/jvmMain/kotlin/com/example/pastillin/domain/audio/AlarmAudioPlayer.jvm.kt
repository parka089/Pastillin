package com.example.pastillin.domain.audio

import java.awt.Toolkit

class JVMAudioPlayer : AlarmAudioPlayer {
    override fun playAlarmSound() {
        try {
            Toolkit.getDefaultToolkit().beep()
        } catch (e: Exception) {
            println("⚠️ Error sonido desktop: ${e.message}")
        }
    }

    override fun stopAlarmSound() {}
}

actual fun getAlarmAudioPlayer(): AlarmAudioPlayer = JVMAudioPlayer()
