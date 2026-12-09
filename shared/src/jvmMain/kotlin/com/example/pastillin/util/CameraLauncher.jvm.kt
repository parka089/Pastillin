package com.example.pastillin.util

import androidx.compose.runtime.Composable

@Composable
actual fun CameraLauncher(
    onPhotoCaptured: (String?) -> Unit
): () -> Unit {
    return {
        onPhotoCaptured("photo_captured")
    }
}
