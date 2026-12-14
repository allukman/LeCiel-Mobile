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

val LeCielWishlistActiveColor = androidx.compose.ui.graphics.Color(0xFFC84B5B)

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
        Icon(
            imageVector = if (favorite) FavoriteFilledIcon else FavoriteOutlineIcon,
            contentDescription = if (favorite) removeLabel else addLabel,
            tint = if (favorite) LeCielWishlistActiveColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Non-clickable visual indicator shown on cards when a product is already in the wishlist. */
@Composable
fun LeCielWishlistBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = androidx.compose.foundation.shape.CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = modifier.size(32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = FavoriteFilledIcon,
                contentDescription = "Tersimpan di wishlist",
                tint = LeCielWishlistActiveColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private val FavoriteFilledIcon by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = "FavoriteFilled", defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).apply {
        addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(
                "M12,21.35 L10.55,20.03 C5.4,15.36 2,12.28 2,8.5 C2,5.42 4.42,3 7.5,3 C9.24,3 10.91,3.81 12,5.09 C13.09,3.81 14.76,3 16.5,3 C19.58,3 22,5.42 22,8.5 C22,12.28 18.6,15.36 13.45,20.04 Z"
            ).toNodes(),
            fill = androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color.Black)
        )
    }.build()
}

private val FavoriteOutlineIcon by lazy {
    androidx.compose.ui.graphics.vector.ImageVector.Builder(
        name = "FavoriteOutline", defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).apply {
        addPath(
            pathData = androidx.compose.ui.graphics.vector.PathParser().parsePathString(
                "M16.5,3 C14.76,3 13.09,3.81 12,5.09 C10.91,3.81 9.24,3 7.5,3 C4.42,3 2,5.42 2,8.5 C2,12.28 5.4,15.36 10.55,20.04 L12,21.35 L13.45,20.03 C18.6,15.36 22,12.28 22,8.5 C22,5.42 19.58,3 16.5,3 Z M12.1,18.55 L12,18.65 L11.9,18.55 C7.14,14.24 4,11.39 4,8.5 C4,6.5 5.5,5 7.5,5 C9.04,5 10.54,5.99 11.07,7.36 L12.94,7.36 C13.46,5.99 14.96,5 16.5,5 C18.5,5 20,6.5 20,8.5 C20,11.39 16.86,14.24 12.1,18.55 Z"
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
    favorite: Boolean = false,
    onClick: () -> Unit,
    onFavoriteChange: ((Boolean) -> Unit)? = null,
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
            if (onFavoriteChange != null) {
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
            } else if (favorite) {
                LeCielWishlistBadge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(LeCielSpacing.sm)
                )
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
