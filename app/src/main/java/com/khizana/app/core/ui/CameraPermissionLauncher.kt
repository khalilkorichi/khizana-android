package com.khizana.app.core.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Safely requests runtime [Manifest.permission.CAMERA] before launching
 * [ActivityResultContracts.TakePicturePreview]. Required whenever an app declares
 * `<uses-permission android:name="android.permission.CAMERA" />` in the manifest.
 */
@Composable
fun rememberSafeCameraLauncher(
    onBitmapCaptured: (Bitmap) -> Unit,
    onPermissionDenied: () -> Unit = {},
): () -> Unit {
    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            onBitmapCaptured(bitmap)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(null) }
        } else {
            onPermissionDenied()
        }
    }

    return remember(context, cameraLauncher, permissionLauncher) {
        {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                runCatching { cameraLauncher.launch(null) }
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
}
