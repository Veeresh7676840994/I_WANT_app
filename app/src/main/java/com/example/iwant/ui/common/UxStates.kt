package com.example.iwant.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingStateCard(
    message: String = "Loading options...",
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator()
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if ((actionLabel != null) && (onAction != null)) {
                OutlinedButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Text(text = errorMessage, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun NoResultsStateCard(
    onAdjustFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyStateCard(
        title = "No matching results",
        description = "Try widening your budget, changing the location or distance, or adjusting your filters.",
        actionLabel = "Adjust Filters",
        onAction = onAdjustFilters,
        modifier = modifier,
    )
}

@Composable
fun OfflineBannerCard(
    modifier: Modifier = Modifier,
    preservedDraftNote: String = "Internet connection is unavailable. Saved drafts or recent state are preserved where possible.",
    onRetrySync: (() -> Unit)? = null,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Offline",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = preservedDraftNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            onRetrySync?.let { retry ->
                OutlinedButton(onClick = retry) {
                    Text("Retry Connection")
                }
            }
        }
    }
}

@Composable
fun StaleDataBadgeText(
    lastUpdatedLabel: String?,
    modifier: Modifier = Modifier,
) {
    val label = lastUpdatedLabel?.takeIf { it.isNotBlank() }
        ?: "Last updated: Not available"
    Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

fun String?.orNotAvailable(): String = this?.takeIf { it.isNotBlank() } ?: "Not available"
