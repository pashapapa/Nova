package com.nova.android.ui.screens.neo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.analytics.ScreenNames
import com.nova.android.analytics.FirebaseAnalyticsService
import com.nova.android.ui.components.NovaLoadingIndicator
import com.nova.android.ui.theme.SupernovaRed
import com.nova.domain.model.NearEarthObject
import com.nova.presentation.neo.NeoIntent
import com.nova.presentation.neo.NeoViewModel
import org.koin.compose.koinInject
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeoScreen(onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        FirebaseAnalyticsService.logScreen(ScreenNames.LAUNCH_NEO)
        // Load current week
    }

    val viewModel: NeoViewModel = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        val today = LocalDate.now()
        val endDate = today.plusDays(7)
        viewModel.handleIntent(
            NeoIntent.LoadFeed(
                startDate = today.toString(),
                endDate   = endDate.toString()
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Near Earth Objects") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                },
                actions = {
                    FilterChip(
                        selected = state.hazardousOnly,
                        onClick  = { viewModel.handleIntent(NeoIntent.ToggleHazardousFilter) },
                        label    = { Text("Hazardous") },
                        leadingIcon = { Icon(Icons.Default.Warning, null, tint = SupernovaRed) }
                    )
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            NovaLoadingIndicator(Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(state.filtered) { neo -> NeoCard(neo) }
            }
        }
    }
}

@Composable
fun NeoCard(neo: NearEarthObject) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (neo.isPotentiallyHazardous)
                SupernovaRed.copy(alpha = 0.12f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(neo.name, style = MaterialTheme.typography.titleSmall)
                if (neo.isPotentiallyHazardous) {
                    Icon(Icons.Default.Warning, null, tint = SupernovaRed)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Approach", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(neo.closeApproachDate, style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Velocity", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${neo.relativeVelocityKmPerSec.take(6)} km/s", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Diameter: ${"%.3f".format(neo.estimatedDiameterMinKm)} – ${"%.3f".format(neo.estimatedDiameterMaxKm)} km",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
