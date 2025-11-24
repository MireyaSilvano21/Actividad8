package mx.edu.utez.grabador.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.ui.PlayerView
import mx.edu.utez.grabador.viewmodel.PlaybackViewModel

@Composable
fun VideoPlayerScreen(
    uri: Uri,
    playbackViewModel: PlaybackViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Inicia la reproducción cuando cambia el video
    LaunchedEffect(uri) {
        playbackViewModel.playMedia(uri.toString())
    }

    // Controla el ExoPlayer según el estado del ciclo de vida
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> playbackViewModel.exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> playbackViewModel.exoPlayer.play()
                Lifecycle.Event.ON_DESTROY -> playbackViewModel.releasePlayer()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            playbackViewModel.exoPlayer.pause()
        }
    }

    // Contenedor del reproductor
    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            factory = {
                PlayerView(context).apply {
                    player = playbackViewModel.exoPlayer
                    useController = true  // Controles de reproducción visibles
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = {
                it.player = playbackViewModel.exoPlayer
            }
        )
    }
}
