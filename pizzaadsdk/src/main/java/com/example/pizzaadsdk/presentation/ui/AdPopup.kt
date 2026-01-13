package com.example.pizzaadsdk.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.pizzaadsdk.presentation.viewmodel.AdPopupViewModel

@Composable
fun AdPopup(viewModel: AdPopupViewModel) {
    val state by viewModel.state.collectAsState()

    if (!state.isVisible || state.ads.isEmpty()) return

    // Prefetch images into Coil memory cache so popup shows instantly when opened
    val context = LocalContext.current
    val imageLoader = ImageLoader(context)
    LaunchedEffect(state.ads.map { it.imageUrl }) {
        state.ads.map { it.imageUrl }.forEach { url ->
            try {
                val req = ImageRequest.Builder(context)
                    .data(url)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(req)
            } catch (_: Throwable) {
                // ignore prefetch failures; fallback will load when shown
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        var aspectRatio by remember { mutableStateOf(1f) }
        val density = LocalDensity.current

        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            SubcomposeAsyncImage(
                model = state.ads[state.currentIndex].imageUrl,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
                onSuccess = { success ->
                    val size = success.painter.intrinsicSize
                    if (size.width > 0 && size.height > 0) {
                        aspectRatio = size.width / size.height
                    }
                }
            )

            IconButton(
                onClick = viewModel::dismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
        }
    }
}
