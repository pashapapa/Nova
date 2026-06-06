package com.nova.android.ui.screens.mars

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nova.analytics.ScreenNames
import com.nova.android.analytics.FirebaseAnalyticsService
import com.nova.android.ui.components.NovaLoadingIndicator
import com.nova.presentation.mars.MarsIntent
import com.nova.presentation.mars.MarsViewModel
import org.koin.compose.koinInject

private val CAMERA_KEYS = listOf("all", "navcam", "mastcam", "hazcam", "supercam")
private val CAMERA_LABELS = listOf("All", "NavCam", "Mastcam-Z", "Hazcam", "SuperCam")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarsScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) { FirebaseAnalyticsService.logScreen(ScreenNames.LAUNCH_MARS) }

    val viewModel: MarsViewModel = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mars Rover Photos") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Rover selector
            ScrollableTabRow(selectedTabIndex = CAMERA_KEYS.indexOf(state.selectedCamera).coerceAtLeast(0)) {
                CAMERA_KEYS.forEachIndexed { i, key ->
                    Tab(
                        selected = state.selectedCamera == key,
                        onClick = { viewModel.handleIntent(MarsIntent.SelectCamera(key)) },
                        text = { Text(CAMERA_LABELS[i]) }
                    )
                }
            }

            if (state.isLoading && state.photos.isEmpty()) {
                NovaLoadingIndicator(Modifier.fillMaxSize())
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.photos) { photo ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            AsyncImage(
                                model = photo.imgSrc,
                                contentDescription = photo.cameraFullName,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = photo.cameraName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(8.dp)
                            )
                            Text(
                                text = "Sol ${photo.sol}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
