package org.simpleapp.presentation.appdetails

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.simpleapp.R

@Composable
fun ScreenshotGallery(screenshots: List<String>, modifier: Modifier = Modifier) {
    if (screenshots.isEmpty()) return
    var openIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(screenshots) { index, path ->
            Screenshot(
                path = path,
                description = stringResource(R.string.screenshot_position, index + 1, screenshots.size),
                modifier = Modifier.size(120.dp, 200.dp).clickable { openIndex = index }
            )
        }
    }

    openIndex?.let { index ->
        ScreenshotViewer(
            screenshots = screenshots,
            index = index.coerceIn(screenshots.indices),
            onIndexChange = { openIndex = it },
            onClose = { openIndex = null }
        )
    }
}

@Composable
private fun ScreenshotViewer(
    screenshots: List<String>,
    index: Int,
    onIndexChange: (Int) -> Unit,
    onClose: () -> Unit
) {
    // Системная «Назад» в Dialog вызывает onDismissRequest.
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.screenshot_close))
                }
                val position = stringResource(R.string.screenshot_position, index + 1, screenshots.size)
                Screenshot(screenshots[index], position, Modifier.weight(1f).fillMaxWidth())
                Text(position)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(onClick = { onIndexChange(index - 1) }, enabled = index > 0) {
                        Text(stringResource(R.string.screenshot_previous))
                    }
                    Button(onClick = { onIndexChange(index + 1) }, enabled = index < screenshots.lastIndex) {
                        Text(stringResource(R.string.screenshot_next))
                    }
                }
            }
        }
    }
}

private sealed interface ImageState {
    data object Loading : ImageState
    data object Failed : ImageState
    data class Ready(val bitmap: android.graphics.Bitmap) : ImageState
}

/** Снимок из assets целиком, с сохранением пропорций. */
@Composable
private fun Screenshot(path: String, description: String, modifier: Modifier = Modifier) {
    val assets = LocalContext.current.assets
    // key не даёт показать прошлый снимок, пока грузится новый.
    key(path) {
        val state by produceState<ImageState>(ImageState.Loading) {
            value = withContext(Dispatchers.IO) {
                runCatching { assets.open(path).use(BitmapFactory::decodeStream) }
                    .getOrNull()?.let(ImageState::Ready) ?: ImageState.Failed
            }
        }
        Box(modifier, contentAlignment = Alignment.Center) {
            when (val current = state) {
                ImageState.Loading -> CircularProgressIndicator()
                ImageState.Failed -> Text(stringResource(R.string.screenshot_error))
                is ImageState.Ready -> Image(
                    bitmap = current.bitmap.asImageBitmap(),
                    contentDescription = description,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
