package com.leciel.design.feature.home.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.data.model.home.*
import com.leciel.design.feature.home.screen.HomeLandingScreen
import com.leciel.design.feature.home.viewmodel.HomeUiState

private val previewContent = HomeContent(
    HomeBanner("Detail kecil,\nmomen yang berarti.", "Sebuah eksplorasi aksesori bridal.", "demo-bridal", "bridal"),
    listOf(HomeCollection("demo-bridal", "Contoh Bridal", "bridal"), HomeCollection("demo-jewelry", "Contoh Jewelry", "jewelry")),
    listOf(HomeProduct("demo-comb", "demo-bridal", "Contoh Pearl Comb", "bridal"),
        HomeProduct("demo-earrings", "demo-jewelry", "Contoh Earrings", "jewelry"))
)

@Preview(name = "Home - Editorial", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "Home - Large font", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.5f)
@Composable
private fun HomePreview() {
    LeCielDesignTheme(darkTheme = false) { HomeLandingScreen(HomeUiState(previewContent, false), {}) }
}

@Preview(name = "Home - Dark", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeDarkPreview() {
    LeCielDesignTheme(darkTheme = true) { HomeLandingScreen(HomeUiState(previewContent, false), {}) }
}

@Preview(name = "Home - Loading", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeLoadingPreview() {
    LeCielDesignTheme(darkTheme = false) { HomeLandingScreen(HomeUiState(), {}) }
}

@Preview(name = "Home - Error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeErrorPreview() {
    LeCielDesignTheme(darkTheme = false) { HomeLandingScreen(HomeUiState(loading = false, error = true), {}) }
}

@Preview(name = "Home - Empty", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeEmptyPreview() {
    LeCielDesignTheme(darkTheme = false) { HomeLandingScreen(HomeUiState(HomeContent(null, emptyList(), emptyList()), false), {}) }
}

@Preview(name = "Home - Refresh error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeRefreshErrorPreview() {
    LeCielDesignTheme(darkTheme = false) { HomeLandingScreen(HomeUiState(previewContent, false, true), {}) }
}
