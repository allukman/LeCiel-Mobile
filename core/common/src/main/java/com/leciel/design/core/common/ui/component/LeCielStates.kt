package com.leciel.design.core.common.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.ui.theme.LeCielSpacing

@Composable
fun LeCielLoadingState(modifier: Modifier = Modifier, label: String = "Memuat koleksi…") {
    Column(modifier.fillMaxWidth().padding(LeCielSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)) {
        CircularProgressIndicator(Modifier.size(32.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

/** For empty catalog, empty wishlist, no results, and recoverable errors. */
@Composable
fun LeCielMessageState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isError: Boolean = false
) {
    Column(modifier.fillMaxWidth().padding(LeCielSpacing.lg).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)) {
        Text(title, style = MaterialTheme.typography.headlineSmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (actionLabel != null && onAction != null) LeCielButton(actionLabel, onAction, style = LeCielButtonStyle.Secondary)
    }
}

@Composable
fun LeCielNotice(message: String, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
        Text(message, Modifier.padding(LeCielSpacing.md), style = MaterialTheme.typography.bodyMedium)
    }
}
