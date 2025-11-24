package mx.edu.utez.grabador.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import mx.edu.utez.grabador.data.helper.AudioRecorder
import mx.edu.utez.grabador.data.model.MediaType
import mx.edu.utez.grabador.viewmodel.MediaViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordingScreen(
    mediaViewModel: MediaViewModel,
    audioRecorder: AudioRecorder
) {
    val context = LocalContext.current
    var hasPermissions by remember { mutableStateOf(false) }

    var isRecordingAudio by remember { mutableStateOf(false) }
    var currentAudioFile by remember { mutableStateOf<File?>(null) }

    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempVideoUri by remember { mutableStateOf<Uri?>(null) }

    val requiredPermissions = getRequiredPermissions()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermissions = permissions.values.all { it }
    }

    LaunchedEffect(Unit) {
        hasPermissions = requiredPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (!hasPermissions) permissionLauncher.launch(requiredPermissions)
    }

    // Launchers
    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) tempImageUri?.let { mediaViewModel.insertMediaFromUri(it, MediaType.IMAGE) }
        tempImageUri = null
    }

    val videoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success) tempVideoUri?.let { mediaViewModel.insertMediaFromUri(it, MediaType.VIDEO) }
        tempVideoUri = null
    }

    // UI Moderna
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Centro de Grabación",
            color = Color.White,
            fontSize = 28.sp,
            modifier = Modifier.padding(bottom = 40.dp)
        )

        if (!hasPermissions) {
            Text(
                "Se requieren permisos de cámara y micrófono.",
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 20.dp)
            )
            ModernButton(
                text = "Otorgar Permisos",
                icon = Icons.Default.LockOpen,
                color = Color(0xFF1E88E5)
            ) {
                permissionLauncher.launch(requiredPermissions)
            }
        } else {

            // Grabación de AUDIO
            ModernButton(
                text = if (isRecordingAudio) "Detener Grabación" else "Iniciar Grabación",
                icon = if (isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic,
                color = if (isRecordingAudio) Color(0xFFD32F2F) else Color(0xFF1E88E5)
            ) {
                if (isRecordingAudio) {
                    audioRecorder.stop()
                    currentAudioFile?.let { mediaViewModel.insertMediaFromFile(it, MediaType.AUDIO) }
                    currentAudioFile = null
                } else {
                    val audioFile = createTempFile(context, MediaType.AUDIO)
                    currentAudioFile = audioFile
                    audioRecorder.start(audioFile)
                }
                isRecordingAudio = !isRecordingAudio
            }

            Spacer(Modifier.height(24.dp))

            // Captura IMAGEN
            ModernButton(
                text = "Capturar Imagen",
                icon = Icons.Default.CameraAlt,
                color = Color(0xFF43A047),
                enabled = !isRecordingAudio
            ) {
                val uri = createTempUri(context, MediaType.IMAGE)
                tempImageUri = uri
                imageLauncher.launch(uri)
            }

            Spacer(Modifier.height(24.dp))

            // Captura VIDEO
            ModernButton(
                text = "Capturar Video",
                icon = Icons.Default.Videocam,
                color = Color(0xFF8E24AA),
                enabled = !isRecordingAudio
            ) {
                val uri = createTempUri(context, MediaType.VIDEO)
                tempVideoUri = uri
                videoLauncher.launch(uri)
            }
        }
    }
}

@Composable
private fun ModernButton(
    text: String,
    icon: ImageVector,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = ButtonDefaults.buttonElevation(8.dp)
    ) {
        Icon(icon, contentDescription = text, tint = Color.White, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(16.dp))
        Text(text, fontSize = 17.sp, color = Color.White)
    }
}

private fun getRequiredPermissions(): Array<String> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    } else {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }
}

private fun createTempFile(context: Context, mediaType: MediaType): File {
    val (dir, extension) = when (mediaType) {
        MediaType.AUDIO -> Pair(Environment.DIRECTORY_MUSIC, ".mp3")
        MediaType.IMAGE -> Pair(Environment.DIRECTORY_PICTURES, ".jpg")
        MediaType.VIDEO -> Pair(Environment.DIRECTORY_MOVIES, ".mp4")
    }
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val fileName = "${mediaType.name}_${timestamp}$extension"
    val storageDir = context.getExternalFilesDir(dir)
    return File(storageDir, fileName)
}

private fun createTempUri(context: Context, mediaType: MediaType): Uri {
    val file = createTempFile(context, mediaType)
    val authority = "${context.packageName}.fileprovider"
    return FileProvider.getUriForFile(context, authority, file)
}
