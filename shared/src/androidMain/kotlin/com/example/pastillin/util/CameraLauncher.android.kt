package com.example.pastillin.util

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

@Composable
actual fun CameraLauncher(
    onPhotoCaptured: (String?) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            onPhotoCaptured("photo_captured")
        } else {
            onPhotoCaptured(null)
        }
    }

    return {
        try {
            launcher.launch(null)
        } catch (e: Exception) {
            e.printStackTrace()
            onPhotoCaptured(null)
        }
    }
}
