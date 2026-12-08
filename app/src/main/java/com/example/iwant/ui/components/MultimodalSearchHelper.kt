package com.example.iwant.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class MultimodalSearchController(
    val launchMic: () -> Unit,
    val launchCamera: () -> Unit,
)

@Composable
fun rememberMultimodalSearchController(
    onVoiceResult: (String) -> Unit,
    onCameraCaptured: () -> Unit,
): MultimodalSearchController {
    val context = LocalContext.current
    var pendingAction by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onVoiceResult(spoken)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            onCameraCaptured()
        }
    }

    fun startSpeech() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak what you want...")
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            speechLauncher.launch(intent)
        } else {
            Toast.makeText(context, "Voice input unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        when (pendingAction) {
            "mic" -> if (granted) startSpeech() else {
                Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
            }
            "camera" -> if (granted) cameraLauncher.launch(null) else {
                Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
            }
        }
        pendingAction = null
    }

    fun runWithPermission(action: String, permission: String, onGranted: () -> Unit) {
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            onGranted()
        } else {
            pendingAction = action
            permissionLauncher.launch(permission)
        }
    }

    return remember(context) {
        MultimodalSearchController(
            launchMic = { runWithPermission("mic", Manifest.permission.RECORD_AUDIO) { startSpeech() } },
            launchCamera = { runWithPermission("camera", Manifest.permission.CAMERA) { cameraLauncher.launch(null) } },
        )
    }
}
