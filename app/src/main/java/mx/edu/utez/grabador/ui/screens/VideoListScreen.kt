package mx.edu.utez.grabador.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import com.google.accompanist.pager.rememberPagerState
import mx.edu.utez.grabador.viewmodel.MediaViewModel

private val V.uri: Any

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun VideoListScreen(mediaViewModel: MediaViewModel) {
    val videoList by mediaViewModel.allVideos.collectAsState()
    val pagerState = rememberPagerState(pageCount = { videoList.size })

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mis Videos") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            if (videoList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay videos guardados.")
                }
            } else {

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) { page ->

                    val item = videoList[page]

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {

                        VideoPlayer(
                            uri = item.uri.toUri(),
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }

                if (pagerState.pageCount > 1) {
                    HorizontalPagerIndicator(
                        pagerState = pagerState,
                        pageCount = pagerState.pageCount,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

/* ---------------------- VIDEO PLAYER -------------------------- */

@Composable
fun VideoPlayer(uri: Uri, modifier: Modifier = Modifier) {

    AndroidView(
        modifier = modifier,
        factory = { context ->

            VideoView(context).apply {
                setVideoURI(uri)

                val controller = MediaController(context)
                controller.setAnchorView(this)

                setMediaController(controller)
                start()
            }
        },
        update = { view ->
            view.setVideoURI(uri)
            view.start()
        }
    )
}