package com.example.pastillin.util

import androidx.compose.runtime.Composable

@Composable
expect fun CameraLauncher(
    onPhotoCaptured: (String?) -> Unit
): () -> Unit
