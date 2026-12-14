package com.leciel.design.core.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.leciel.design.core.common.ui.theme.LeCielSpacing

/** Null/missing images have a local fallback; no sample URL or unverified product data. */
@Composable
fun LeCielProductImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    unavailableLabel: String = "Foto belum tersedia",
    imageRes: Int? = null
) {
    if (imageRes != null) {
        Image(painterResource(imageRes), contentDescription, modifier, contentScale = ContentScale.Crop)
        return
    }
    SubcomposeAsyncImage(
        model = imageUrl, contentDescription = contentDescription,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Crop,
        loading = { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp)) } },
        error = {
            Box(Modifier.padding(LeCielSpacing.md), contentAlignment = Alignment.Center) {
                Text(unavailableLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun LeCielFavoriteButton(
    favorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    addLabel: String = "Simpan ke wishlist",
    removeLabel: String = "Hapus dari wishlist"
) {
    IconToggleButton(checked = favorite, onCheckedChange = onFavoriteChange,
        modifier = modifier.sizeIn(minWidth = LeCielSpacing.touchTarget, minHeight = LeCielSpacing.touchTarget)) {
        // A vector path avoids adding an icon-library dependency.
        Icon(
            imageVector = FavoriteIcon,
            contentDescription = if (favorite) removeLabel else addLabel,
            tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val FavoriteIcon by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = "Favorite", defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).apply {
        addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(
                "M12,21 L10.55,19.68 C5.4,15.01 2,11.92 2,8.13 C2,5.04 4.42,2.62 7.5,2.62 C9.24,2.62 10.91,3.43 12,4.71 C13.09,3.43 14.76,2.62 16.5,2.62 C19.58,2.62 22,5.04 22,8.13 C22,11.92 18.6,15.01 13.45,19.69 Z"
            ).toNodes(),
            fill = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color.Black)
        )
    }.build()
}

@Composable
fun LeCielProductCard(
    name: String,
    collection: String,
    imageUrl: String?,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    imageRes: Int? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box {
            LeCielProductImage(
                imageUrl = imageUrl,
                contentDescription = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f),
                imageRes = imageRes
            )
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(LeCielSpacing.sm)
                    .size(38.dp)
            ) {
                LeCielFavoriteButton(favorite, onFavoriteChange)
            }
        }
        Column(Modifier.padding(horizontal = LeCielSpacing.md, vertical = 12.dp)) {
            Text(
                text = collection,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LeCielCollectionCard(title: String, imageUrl: String?, onClick: () -> Unit, modifier: Modifier = Modifier, imageRes: Int? = null) {
    Card(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.small) {
        LeCielProductImage(imageUrl, null, Modifier.fillMaxWidth().aspectRatio(1.5f), imageRes = imageRes)
        Text(title, Modifier.padding(LeCielSpacing.md), style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
fun LeCielSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
        if (actionLabel != null && onAction != null) TextButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun LeCielCampaignBanner(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    imageRes: Int? = null,
    imageAspectRatio: Float = 1.8f
) {
    Surface(modifier, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
        Column {
            if (imageUrl != null || imageRes != null) LeCielProductImage(imageUrl, null, Modifier.fillMaxWidth().aspectRatio(imageAspectRatio), imageRes = imageRes)
            Column(Modifier.padding(LeCielSpacing.lg), verticalArrangement = Arrangement.spacedBy(LeCielSpacing.md)) {
                Text(title, style = MaterialTheme.typography.headlineLarge)
                Text(description, style = MaterialTheme.typography.bodyMedium)
                LeCielButton(actionLabel, onAction)
            }
        }
    }
}
