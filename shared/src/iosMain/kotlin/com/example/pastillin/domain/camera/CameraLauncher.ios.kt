package com.example.pastillin.domain.camera

import androidx.compose.runtime.Composable

@Composable
actual fun rememberCameraLauncher(onPhotoCaptured: (String) -> Unit): () -> Unit {
    return {
        onPhotoCaptured("https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400")
    }
}
