package com.leciel.design.feature.entry.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.feature.entry.screen.EntryScreen
import com.leciel.design.feature.entry.screen.EntrySplashScreen
import com.leciel.design.feature.entry.screen.OnboardingScreen
import com.leciel.design.feature.entry.screen.OnboardingContent
import com.leciel.design.feature.entry.viewmodel.EntryStage
import com.leciel.design.feature.entry.viewmodel.EntryUiState

@Preview(name = "F01 · Splash", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SplashPreview() {
    LeCielDesignTheme(darkTheme = false) { EntrySplashScreen() }
}

@Preview(name = "F01 · Onboarding", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "F01 · Large text", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun OnboardingPreview() {
    LeCielDesignTheme(darkTheme = false) { OnboardingScreen(false, false, {}) }
}

@Preview(name = "F01 · Dark", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingDarkPreview() {
    LeCielDesignTheme(darkTheme = true) { OnboardingScreen(false, false, {}) }
}

@Preview(name = "Editorial - Wishlist", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WishlistChapterPreview() {
    LeCielDesignTheme(darkTheme = false) { OnboardingContent(1, false, false, {}, {}, {}) }
}

@Preview(name = "Editorial - Consultation", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ConsultationChapterPreview() {
    LeCielDesignTheme(darkTheme = false) { OnboardingContent(2, false, false, {}, {}, {}) }
}

@Preview(name = "Editorial - Landscape", showBackground = true, widthDp = 844, heightDp = 390)
@Composable
private fun LandscapeOnboardingPreview() {
    LeCielDesignTheme(darkTheme = false) { OnboardingContent(0, false, false, {}, {}, {}) }
}

@Preview(name = "F01 · Save error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingSaveErrorPreview() {
    LeCielDesignTheme(darkTheme = false) { OnboardingScreen(false, true, {}) }
}

@Preview(name = "F01 · Read error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EntryReadErrorPreview() {
    LeCielDesignTheme(darkTheme = false) { EntryScreen(EntryUiState(EntryStage.ReadError), {}, {}, {}, {}) }
}
