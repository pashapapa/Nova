package com.nova.android.ui.screens.journal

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.analytics.ScreenNames
import com.nova.android.analytics.FirebaseAnalyticsService
import com.nova.android.ui.components.NovaLoadingIndicator
import com.nova.android.ui.components.NovaPrimaryButton
import com.nova.android.ui.components.NovaTextField
import com.nova.presentation.journal.JournalIntent
import com.nova.presentation.journal.JournalViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(userId: Long, onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        FirebaseAnalyticsService.logScreen(ScreenNames.LAUNCH_JOURNAL)
    }

    val viewModel: JournalViewModel = koinInject()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        viewModel.handleIntent(JournalIntent.Load(userId))
    }

    var newTitle by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Observation Journal") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.handleIntent(JournalIntent.ShowAddDialog) }) {
                Icon(Icons.Default.Add, "Add entry")
            }
        }
    ) { padding ->
        if (state.isLoading) {
            NovaLoadingIndicator(Modifier.fillMaxSize().padding(padding))
        } else if (state.entries.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "No entries yet.\nTap + to record your first observation!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(state.entries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    entry.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    entry.date.take(10),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = {
                                viewModel.handleIntent(JournalIntent.DeleteEntry(entry.id, userId))
                            }) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Add entry dialog
        if (state.showAddDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.handleIntent(JournalIntent.HideAddDialog) },
                title = { Text("New Observation") },
                text = {
                    Column {
                        NovaTextField(value = newTitle, onValueChange = { newTitle = it }, label = "Title")
                        Spacer(Modifier.height(12.dp))
                        NovaTextField(
                            value = newContent,
                            onValueChange = { newContent = it },
                            label = "Notes",
                            singleLine = false
                        )
                    }
                },
                confirmButton = {
                    NovaPrimaryButton(
                        text = "Save",
                        onClick = {
                            viewModel.handleIntent(
                                JournalIntent.AddEntry(userId, newTitle, newContent)
                            )
                            newTitle = ""; newContent = ""
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.handleIntent(JournalIntent.HideAddDialog) }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
