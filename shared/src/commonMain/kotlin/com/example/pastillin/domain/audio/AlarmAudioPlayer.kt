package com.example.pastillin.domain.audio

interface AlarmAudioPlayer {
    fun playAlarmSound()
    fun stopAlarmSound()
}

expect fun getAlarmAudioPlayer(): AlarmAudioPlayer
