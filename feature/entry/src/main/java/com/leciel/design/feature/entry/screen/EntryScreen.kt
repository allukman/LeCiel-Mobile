package com.leciel.design.feature.entry.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.leciel.design.core.common.ui.component.*
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.feature.entry.R
import com.leciel.design.feature.entry.viewmodel.EntryStage
import com.leciel.design.feature.entry.viewmodel.EntryUiState

/** Entry is outside the main back stack: Back from Home never reopens onboarding. */
@Composable
fun EntryScreen(
    state: EntryUiState,
    onRetry: () -> Unit,
    onEnterAsGuest: () -> Unit,
    onSignInWithGoogle: () -> Unit = {},
    mainContent: @Composable () -> Unit
) {
    when (state.stage) {
        EntryStage.Ready -> mainContent()
        EntryStage.Loading -> EntrySplashScreen()
        EntryStage.Onboarding -> OnboardingScreen(
            saving = state.saving,
            saveError = state.saveError,
            authError = state.authError,
            onEnterAsGuest = onEnterAsGuest,
            onSignInWithGoogle = onSignInWithGoogle
        )
        EntryStage.ReadError -> Surface(Modifier.fillMaxSize()) {
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
                LeCielMessageState(
                    stringResource(R.string.entry_read_error_title), stringResource(R.string.entry_read_error_body),
                    actionLabel = stringResource(R.string.entry_retry), onAction = onRetry, isError = true
                )
            }
        }
    }
}
@Composable
fun EntrySplashScreen() {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(LeCielSpacing.screen).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.entry_brand), style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(LeCielSpacing.sm))
            Text(stringResource(R.string.entry_tagline), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            LeCielLoadingState(label = stringResource(R.string.entry_loading))
        }
    }
}
