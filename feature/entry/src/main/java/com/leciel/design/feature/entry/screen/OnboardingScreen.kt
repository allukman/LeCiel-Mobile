package com.leciel.design.feature.entry.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.feature.entry.R

private val titles = listOf(R.string.entry_explore_title, R.string.entry_save_title, R.string.entry_consult_title)
private val descriptions = listOf(R.string.entry_explore_body, R.string.entry_save_body, R.string.entry_consult_body)
private val chapters = listOf(R.string.entry_chapter_discover, R.string.entry_chapter_save, R.string.entry_chapter_consult)
private val photos = listOf(R.drawable.onboarding_discover, R.drawable.onboarding_keepsake, R.drawable.onboarding_consult)

@Composable
fun OnboardingScreen(saving: Boolean, saveError: Boolean, onEnterAsGuest: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = page > 0 || saving) { if (!saving) page-- }
    OnboardingContent(page, saving, saveError, { page++ }, { page-- }, onEnterAsGuest)
}

/** Stateless layout also lets previews inspect every chapter without changing stored preferences. */
@Composable
internal fun OnboardingContent(
    page: Int,
    saving: Boolean,
    saveError: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onEnterAsGuest: () -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val photoHeight = (maxHeight * 0.43f).coerceIn(LeCielSpacing.section * 3, LeCielSpacing.section * 8)
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.entry_brand), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    LeCielButton(stringResource(R.string.entry_skip), onEnterAsGuest,
                        style = LeCielButtonStyle.Text, enabled = !saving)
                }
                key(page) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        Image(
                            painterResource(photos[page]), contentDescription = null,
                            modifier = Modifier.fillMaxWidth().height(photoHeight), contentScale = ContentScale.Crop
                        )
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
                        ) {
                            Text(stringResource(chapters[page]), style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Text(stringResource(titles[page]), Modifier.semantics { heading() },
                                style = MaterialTheme.typography.headlineLarge)
                            Text(stringResource(descriptions[page]), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = LeCielSpacing.screen).padding(bottom = LeCielSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
                ) {
                    if (saveError) {
                        Text(stringResource(R.string.entry_save_error),
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        val progress = stringResource(R.string.entry_page, page + 1, titles.size)
                        Row(Modifier.weight(1f).semantics { contentDescription = progress },
                            horizontalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)) {
                            repeat(titles.size) { index ->
                                Box(Modifier.height(LeCielSpacing.xs)
                                    .width(if (index == page) LeCielSpacing.lg else LeCielSpacing.sm)
                                    .background(if (index == page) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant, CircleShape))
                            }
                        }
                        if (page > 0) LeCielButton(stringResource(R.string.entry_previous), onPrevious,
                            style = LeCielButtonStyle.Text, enabled = !saving)
                        else Spacer(Modifier.height(LeCielSpacing.touchTarget))
                    }
                    LeCielButton(
                        text = stringResource(if (page == titles.lastIndex) R.string.entry_guest else R.string.entry_next),
                        onClick = if (page == titles.lastIndex) onEnterAsGuest else onNext,
                        modifier = Modifier.fillMaxWidth(), enabled = !saving, loading = saving
                    )
                    Text(stringResource(R.string.entry_no_account), Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
