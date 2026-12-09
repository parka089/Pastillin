package com.example.pastillin.domain.audio

import platform.AudioToolbox.AudioServicesPlaySystemSound

class IOSAudioPlayer : AlarmAudioPlayer {
    override fun playAlarmSound() {
        try {
            AudioServicesPlaySystemSound(1005u)
        } catch (e: Exception) {
            println("⚠️ Error sonido iOS: ${e.message}")
        }
    }

    override fun stopAlarmSound() {}
}

actual fun getAlarmAudioPlayer(): AlarmAudioPlayer = IOSAudioPlayer()
