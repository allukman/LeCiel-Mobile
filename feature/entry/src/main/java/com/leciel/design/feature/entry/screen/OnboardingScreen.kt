package com.leciel.design.feature.entry.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.ui.component.LeCielProductImage
import com.leciel.design.core.common.ui.component.leCielAssetUri
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.feature.entry.R
import kotlinx.coroutines.launch

private val titles = listOf(R.string.entry_explore_title, R.string.entry_save_title, R.string.entry_consult_title)
private val descriptions = listOf(R.string.entry_explore_body, R.string.entry_save_body, R.string.entry_consult_body)
private val chapters = listOf(R.string.entry_chapter_discover, R.string.entry_chapter_save, R.string.entry_chapter_consult)
private val photoAssets = listOf("dikala_1.jpg", "oriental_symphony.jpg", "crown_aurelia_1.jpg")

@Composable
fun OnboardingScreen(
    saving: Boolean,
    saveError: Boolean,
    onEnterAsGuest: () -> Unit,
    authError: Boolean = false,
    onSignInWithGoogle: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { titles.size })
    val scope = rememberCoroutineScope()

    BackHandler(enabled = pagerState.currentPage > 0 || saving) {
        if (!saving && pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        }
    }

    OnboardingPagerLayout(
        pagerState = pagerState,
        saving = saving,
        saveError = saveError,
        authError = authError,
        onNext = {
            if (pagerState.currentPage < titles.lastIndex) {
                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        },
        onPrevious = {
            if (pagerState.currentPage > 0) {
                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
            }
        },
        onSelectPage = { target ->
            if (!saving) {
                scope.launch { pagerState.animateScrollToPage(target) }
            }
        },
        onEnterAsGuest = onEnterAsGuest,
        onSignInWithGoogle = onSignInWithGoogle
    )
}

/** Preview helper that renders any chapter without changing stored preferences. */
@Composable
internal fun OnboardingContent(
    page: Int,
    saving: Boolean,
    saveError: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onEnterAsGuest: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = page.coerceIn(0, titles.lastIndex),
        pageCount = { titles.size }
    )
    OnboardingPagerLayout(
        pagerState = pagerState,
        saving = saving,
        saveError = saveError,
        authError = false,
        onNext = onNext,
        onPrevious = onPrevious,
        onSelectPage = {},
        onEnterAsGuest = onEnterAsGuest,
        onSignInWithGoogle = {}
    )
}

@Composable
private fun OnboardingPagerLayout(
    pagerState: PagerState,
    saving: Boolean,
    saveError: Boolean,
    authError: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onEnterAsGuest: () -> Unit,
    onSignInWithGoogle: () -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val currentPage = pagerState.currentPage
    val currentPhotoUri = leCielAssetUri(photoAssets[currentPage])

    Surface(Modifier.fillMaxSize(), color = bgColor) {
        Box(Modifier.fillMaxSize()) {
            // Swipeable full-bleed editorial pages (photo + chapter copy slide together)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !saving,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(Modifier.fillMaxSize()) {
                    LeCielProductImage(
                        imageUrl = leCielAssetUri(photoAssets[page]),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.76f)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.28f),
                                    0.25f to Color.Transparent,
                                    0.50f to bgColor.copy(alpha = 0.0f),
                                    0.68f to bgColor.copy(alpha = 0.92f),
                                    0.80f to bgColor
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .safeDrawingPadding()
                            .padding(horizontal = LeCielSpacing.screen)
                            .padding(bottom = if (page == titles.lastIndex) 208.dp else 148.dp),
                        verticalArrangement = Arrangement.spacedBy(LeCielSpacing.xs)
                    ) {
                        Text(
                            text = stringResource(chapters[page]).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(titles[page]),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(descriptions[page]),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Anchored top bar (brand + Skip pill)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.entry_brand),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = !saving, role = Role.Button, onClick = onEnterAsGuest)
                ) {
                    Text(
                        text = stringResource(R.string.entry_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // Anchored bottom controls (dots + pill CTA)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.sm)
            ) {
                if (saveError || authError) {
                    Text(
                        text = stringResource(if (authError) R.string.entry_google_error else R.string.entry_save_error),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val progress = stringResource(R.string.entry_page, currentPage + 1, titles.size)
                    Row(
                        modifier = Modifier.semantics { contentDescription = progress },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(titles.size) { index ->
                            Box(
                                Modifier
                                    .height(6.dp)
                                    .width(if (index == currentPage) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == currentPage) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                                    .clickable(enabled = !saving) { onSelectPage(index) }
                            )
                        }
                    }
                    if (currentPage > 0) {
                        TextButton(onClick = onPrevious, enabled = !saving) {
                            Text(stringResource(R.string.entry_previous))
                        }
                    } else {
                        Spacer(Modifier.height(40.dp))
                    }
                }

                val isLast = currentPage == titles.lastIndex
                val ctaLabel = stringResource(if (isLast) R.string.entry_guest else R.string.entry_next)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            enabled = !saving,
                            role = Role.Button,
                            onClick = if (isLast) onEnterAsGuest else onNext
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LeCielProductImage(
                            imageUrl = currentPhotoUri,
                            contentDescription = null,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = ctaLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = "›››",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    }
                }

                if (isLast) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                enabled = !saving,
                                role = Role.Button,
                                onClick = onSignInWithGoogle
                            )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "G",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.entry_google_sign_in),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
