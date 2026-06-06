package com.nova.android.ui.screens.apod

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nova.analytics.ScreenNames
import com.nova.android.analytics.FirebaseAnalyticsService
import com.nova.android.ui.components.NovaErrorText
import com.nova.android.ui.components.NovaLoadingIndicator
import com.nova.presentation.apod.ApodIntent
import com.nova.presentation.apod.ApodViewModel
import org.koin.compose.koinInject

@Composable
fun ApodScreen(
    onNavigateToMars: () -> Unit,
    onNavigateToNeo: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    LaunchedEffect(Unit) { FirebaseAnalyticsService.logScreen(ScreenNames.LAUNCH_APOD) }

    val viewModel: ApodViewModel = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Star, null) },
                    label = { Text("APOD") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMars,
                    icon = { Icon(Icons.Default.Public, null) },
                    label = { Text("Mars") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToNeo,
                    icon = { Icon(Icons.Default.AutoAwesome, null) },
                    label = { Text("Asteroids") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToJournal,
                    icon = { Icon(Icons.Default.Book, null) },
                    label = { Text("Journal") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfile,
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> NovaLoadingIndicator(
                Modifier.fillMaxSize().padding(padding)
            )
            state.error != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NovaErrorText(state.error!!)
            }
            state.apod != null -> {
                val apod = state.apod!!
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero image
                    AsyncImage(
                        model = apod.url,
                        contentDescription = apod.title,
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = apod.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            apod.copyright?.let {
                                Text(
                                    text = "© $it",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(apod.title, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = apod.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
