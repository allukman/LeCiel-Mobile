package com.leciel.design.core.common.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.leciel.design.core.common.ui.component.*
import com.leciel.design.core.common.ui.theme.LeCielDesignTheme
import com.leciel.design.core.common.ui.theme.LeCielSpacing

// All content is illustrative, without network requests or official brand claims.
@Preview(name = "DLS · Light", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun FoundationsLightPreview() = FoundationsPreview(false)

@Preview(name = "DLS · Dark", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun FoundationsDarkPreview() = FoundationsPreview(true)

@Composable
private fun FoundationsPreview(dark: Boolean) {
    PreviewPage(dark) {
        Text("Le Ciel Design", style = MaterialTheme.typography.displayMedium)
        Text("Design language · usulan visual", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Primary" to MaterialTheme.colorScheme.primary,
                "Surface" to MaterialTheme.colorScheme.surface,
                "Variant" to MaterialTheme.colorScheme.surfaceVariant).forEach { (name, color) ->
                Column(Modifier.weight(1f)) {
                    Box(Modifier.fillMaxWidth().height(48.dp).background(color))
                    Text(name, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Text("An editorial collection", style = MaterialTheme.typography.headlineLarge)
        Text("Poppins untuk informasi produk dan form yang mudah dibaca.", style = MaterialTheme.typography.bodyLarge)
        LeCielButton("Jelajahi koleksi", {}, Modifier.fillMaxWidth())
        LeCielButton("Konsultasi", {}, Modifier.fillMaxWidth(), style = LeCielButtonStyle.Secondary)
        LeCielButton("Tentang brand", {}, style = LeCielButtonStyle.Text)
        LeCielButton("Tidak tersedia", {}, enabled = false)
        LeCielButton("Memproses", {}, loading = true)
        var query by remember { mutableStateOf("") }
        LeCielSearchField(query, { query = it })
        var selected by remember { mutableStateOf(true) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LeCielFilterChip("Semua", selected, { selected = true })
            LeCielFilterChip("Koleksi contoh", !selected, { selected = false })
        }
    }
}

@Preview(name = "Catalog components", showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun CatalogPreview() {
    PreviewPage {
        LeCielCampaignBanner("Details to cherish", "Contoh area campaign dari brand.", "Lihat koleksi", {})
        LeCielSectionHeader("Produk pilihan", actionLabel = "Lihat semua", onAction = {})
        var favorite by remember { mutableStateOf(false) }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LeCielProductCard("Aksesori contoh A", "Koleksi contoh", null, favorite, {}, { favorite = it }, Modifier.weight(1f))
            LeCielProductCard("Aksesori contoh B", "Koleksi contoh", null, true, {}, {}, Modifier.weight(1f))
        }
        LeCielCollectionCard("Koleksi contoh", null, {})
    }
}

@Preview(name = "Consultation controls", showBackground = true, widthDp = 390, heightDp = 1100)
@Preview(name = "Consultation · large font", showBackground = true, widthDp = 390, heightDp = 1400, fontScale = 1.5f)
@Composable
private fun ConsultationPreview() {
    PreviewPage {
        Text("Konsultasi showroom", style = MaterialTheme.typography.headlineLarge)
        var showroom by remember { mutableStateOf("Jakarta") }
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Jakarta", "Surabaya").forEach { city ->
                LeCielChoiceRow(city, showroom == city, { showroom = city }, description = "Informasi resmi akan disediakan brand")
            }
        }
        var name by remember { mutableStateOf("") }
        LeCielTextField(name, { name = it }, "Nama lengkap")
        LeCielTextField("", {}, "Kontak", errorText = "Isi kontak yang dapat dihubungi")
        LeCielTextField("", {}, "Tanggal preferensi (opsional)", helperText = "Pemilihan tanggal tersedia di layar konsultasi")
        LeCielTextField("", {}, "Catatan (opsional)", singleLine = false)
        LeCielNotice("Tanggal merupakan preferensi. Jadwal perlu dikonfirmasi oleh tim showroom melalui WhatsApp.")
        LeCielButton("Lanjutkan ke WhatsApp", {}, Modifier.fillMaxWidth())
    }
}

@Preview(name = "Loading, empty, error, offline", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun StatesPreview() {
    PreviewPage {
        LeCielLoadingState()
        LeCielMessageState("Wishlist masih kosong", "Simpan produk yang Anda sukai untuk dilihat kembali.",
            actionLabel = "Jelajahi koleksi", onAction = {})
        LeCielMessageState("Produk tidak ditemukan", "Coba kata kunci atau filter lain.",
            actionLabel = "Reset pencarian", onAction = {})
        LeCielMessageState("Koleksi belum dapat dimuat", "Periksa koneksi lalu coba kembali.",
            actionLabel = "Coba lagi", onAction = {}, isError = true)
        LeCielNotice("Anda sedang offline. Favorit tersimpan di perangkat; foto mungkin belum tersedia.")
    }
}

@Composable
private fun PreviewPage(dark: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    LeCielDesignTheme(darkTheme = dark) {
        Surface {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LeCielSpacing.screen),
                verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md), content = content)
        }
    }
}
