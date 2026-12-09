package com.example.pastillin.domain.camera

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.pastillin.domain.audio.AndroidContextHolder
import java.io.File
import java.io.FileOutputStream

@Composable
actual fun rememberCameraLauncher(onPhotoCaptured: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    AndroidContextHolder.context = context.applicationContext

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val photoFile = File(context.cacheDir, "med_photo_${System.currentTimeMillis()}.jpg")
                FileOutputStream(photoFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                onPhotoCaptured("file://${photoFile.absolutePath}")
            } catch (e: Exception) {
                println("⚠️ Error guardando foto de la cámara: ${e.message}")
            }
        }
    }

    return {
        launcher.launch(null)
    }
}
