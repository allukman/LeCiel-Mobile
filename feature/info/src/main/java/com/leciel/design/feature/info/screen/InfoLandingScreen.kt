package com.leciel.design.feature.info.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.LeCielButton
import com.leciel.design.core.common.ui.component.LeCielButtonStyle
import com.leciel.design.core.common.ui.component.LeCielNotice
import com.leciel.design.core.common.ui.component.LeCielProductImage
import com.leciel.design.core.common.ui.component.leCielAssetUri
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.ConsultationRoute
import com.leciel.design.core.navigation.route.ConsultationGraph.MyRequestsRoute
import com.leciel.design.feature.info.R
import com.leciel.design.feature.info.viewmodel.InfoUiState
import com.leciel.design.feature.info.viewmodel.InfoViewModel

private const val URL_INSTAGRAM = "https://www.instagram.com/leciel.design/"
private const val URL_WEBSITE = "https://lecieldesign.com/"
private const val URL_LINKTREE = "https://linktr.ee/leciel.design"

@Composable
internal fun InfoRoute(
    navigator: Navigator,
    viewModel: InfoViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val openError = stringResource(R.string.info_open_link_error)
    val signedOutToast = stringResource(R.string.info_account_signed_out_toast)
    val signInErrorToast = stringResource(R.string.info_account_sign_in_error_toast)
    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0" }
    }

    InfoLandingScreen(
        state = state,
        versionName = versionName,
        onSignInWithGoogle = {
            viewModel.signInWithGoogle { result ->
                val message = result.fold(
                    onSuccess = { name -> context.getString(R.string.info_account_signed_in_toast, name) },
                    onFailure = { signInErrorToast }
                )
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        },
        onSignOut = {
            viewModel.signOut {
                Toast.makeText(context, signedOutToast, Toast.LENGTH_SHORT).show()
            }
        },
        onOpenMyRequests = { navigator.navigate(MyRequestsRoute) },
        onOpenConsultation = { navigator.navigate(ConsultationRoute()) },
        onOpenExternalLink = { url -> openExternalUrl(context, url, openError) }
    )
}

@Composable
internal fun InfoLandingScreen(
    state: InfoUiState,
    versionName: String = "1.0",
    onSignInWithGoogle: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenMyRequests: () -> Unit = {},
    onOpenConsultation: () -> Unit = {},
    onOpenExternalLink: (String) -> Unit = {}
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LeCielSpacing.screen, vertical = LeCielSpacing.md)
            ) {
                Text(
                    text = stringResource(R.string.info_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = stringResource(R.string.info_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = LeCielSpacing.screen,
                    end = LeCielSpacing.screen,
                    top = LeCielSpacing.xs,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // F-10 Account Status Card (Guest vs Google Signed-In)
                item(key = "account-card") {
                    AccountStatusCard(
                        session = state.session,
                        busy = state.authBusy,
                        onSignInWithGoogle = onSignInWithGoogle,
                        onSignOut = onSignOut
                    )
                }

                // F-11 My Requests entry (strictly Login-only per PRD v2.0)
                if (state.session.isSignedIn) {
                    item(key = "my-requests-entry") {
                        Surface(
                            onClick = onOpenMyRequests,
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.info_my_requests_title),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = stringResource(R.string.info_my_requests_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Text(
                                            text = stringResource(R.string.info_my_requests_count, state.requestCount),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "›",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Brand Editorial Hero Card
                item(key = "brand-hero") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.55f)
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            LeCielProductImage(
                                imageUrl = leCielAssetUri("dikala_3.jpg"),
                                contentDescription = stringResource(R.string.info_brand_name),
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.70f)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.76f)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.info_brand_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.info_brand_tagline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // F07.1 About Brand
                item(key = "about-brand") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.info_about_heading),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.info_about_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Showrooms + Direct CTA to Consultation (F06)
                item(key = "showrooms") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.info_showroom_heading),
                                style = MaterialTheme.typography.titleMedium
                            )
                            state.showrooms.forEachIndexed { index, showroom ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = showroom.city,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = showroom.locationNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = showroom.serviceHours,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (index < state.showrooms.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                            LeCielButton(
                                text = stringResource(R.string.info_showroom_cta),
                                onClick = onOpenConsultation,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // F07.2 Official Links
                item(key = "official-links") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.info_links_heading),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp)
                            )
                            OfficialLinkRow(
                                title = stringResource(R.string.info_link_instagram_title),
                                subtitle = stringResource(R.string.info_link_instagram_sub),
                                onClick = { onOpenExternalLink(URL_INSTAGRAM) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            OfficialLinkRow(
                                title = stringResource(R.string.info_link_website_title),
                                subtitle = stringResource(R.string.info_link_website_sub),
                                onClick = { onOpenExternalLink(URL_WEBSITE) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            OfficialLinkRow(
                                title = stringResource(R.string.info_link_linktree_title),
                                subtitle = stringResource(R.string.info_link_linktree_sub),
                                onClick = { onOpenExternalLink(URL_LINKTREE) }
                            )
                        }
                    }
                }

                // F07.3 Privacy & App Info
                item(key = "privacy-info") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.info_privacy_heading),
                            style = MaterialTheme.typography.titleMedium
                        )
                        LeCielNotice(message = stringResource(R.string.info_privacy_notice))
                        Text(
                            text = stringResource(R.string.info_app_version, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountStatusCard(
    session: AuthSession,
    busy: Boolean,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (session) {
                AuthSession.Guest -> {
                    Text(
                        text = stringResource(R.string.info_account_guest_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = stringResource(R.string.info_account_guest_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LeCielButton(
                        text = stringResource(R.string.info_account_google_cta),
                        onClick = onSignInWithGoogle,
                        modifier = Modifier.fillMaxWidth(),
                        loading = busy
                    )
                }
                is AuthSession.SignedIn -> {
                    val user = session.user
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user.displayName.firstOrNull()?.uppercase() ?: "L",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.info_account_google_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LeCielButton(
                        text = stringResource(R.string.info_account_sign_out),
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth(),
                        style = LeCielButtonStyle.Secondary,
                        loading = busy
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficialLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "↗",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun openExternalUrl(context: Context, url: String, errorMessage: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}
