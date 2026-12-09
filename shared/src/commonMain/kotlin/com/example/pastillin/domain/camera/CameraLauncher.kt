package com.example.pastillin.domain.camera

import androidx.compose.runtime.Composable

@Composable
expect fun rememberCameraLauncher(onPhotoCaptured: (String) -> Unit): () -> Unit
