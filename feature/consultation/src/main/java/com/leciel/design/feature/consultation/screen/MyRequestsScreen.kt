package com.leciel.design.feature.consultation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.leciel.design.core.common.ui.component.AppTopBar
import com.leciel.design.core.common.ui.component.LeCielFilterChip
import com.leciel.design.core.common.ui.component.LeCielLoadingState
import com.leciel.design.core.common.ui.component.LeCielMessageState
import com.leciel.design.core.common.ui.component.attr.AppTopBarAttr
import com.leciel.design.core.common.ui.theme.LeCielSpacing
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RequestStatus
import com.leciel.design.core.data.model.request.RequestType
import com.leciel.design.core.navigation.helper.Navigator
import com.leciel.design.core.navigation.route.ConsultationGraph.RequestDetailRoute
import com.leciel.design.feature.consultation.R
import com.leciel.design.feature.consultation.viewmodel.MyRequestsFilter
import com.leciel.design.feature.consultation.viewmodel.MyRequestsUiState
import com.leciel.design.feature.consultation.viewmodel.MyRequestsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun MyRequestsRouteScreen(
    navigator: Navigator,
    viewModel: MyRequestsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MyRequestsScreen(
        state = state,
        onBack = navigator::goBack,
        onSelectFilter = viewModel::onSelectFilter,
        onOpenDetail = { requestId -> navigator.navigate(RequestDetailRoute(requestId)) }
    )
}

@Composable
internal fun MyRequestsScreen(
    state: MyRequestsUiState,
    onBack: () -> Unit,
    onSelectFilter: (MyRequestsFilter) -> Unit,
    onOpenDetail: (String) -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
        ) {
            AppTopBar(
                topBarArgs = AppTopBarAttr.TopBarArgs(
                    title = stringResource(R.string.my_requests_title),
                    onClickBack = onBack
                ),
                centerTopBar = false
            )

            when {
                state.loading -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielLoadingState()
                    }
                }
                !state.isSignedIn -> {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LeCielMessageState(
                            title = stringResource(R.string.my_requests_login_required_title),
                            message = stringResource(R.string.my_requests_login_required_body),
                            actionLabel = stringResource(R.string.my_requests_back),
                            onAction = onBack
                        )
                    }
                }
                else -> {
                    val visible = state.filteredRequests
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = LeCielSpacing.xl),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "filter-row") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = LeCielSpacing.screen),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item(key = "all") {
                                    LeCielFilterChip(
                                        label = stringResource(R.string.my_requests_filter_all),
                                        selected = state.filter == MyRequestsFilter.ALL,
                                        onClick = { onSelectFilter(MyRequestsFilter.ALL) }
                                    )
                                }
                                item(key = "rental") {
                                    LeCielFilterChip(
                                        label = stringResource(R.string.my_requests_filter_rental),
                                        selected = state.filter == MyRequestsFilter.RENTAL,
                                        onClick = { onSelectFilter(MyRequestsFilter.RENTAL) }
                                    )
                                }
                                item(key = "appointment") {
                                    LeCielFilterChip(
                                        label = stringResource(R.string.my_requests_filter_appointment),
                                        selected = state.filter == MyRequestsFilter.APPOINTMENT,
                                        onClick = { onSelectFilter(MyRequestsFilter.APPOINTMENT) }
                                    )
                                }
                            }
                        }

                        if (visible.isEmpty()) {
                            item(key = "empty") {
                                LeCielMessageState(
                                    title = stringResource(R.string.my_requests_empty_title),
                                    message = stringResource(R.string.my_requests_empty_body)
                                )
                            }
                        } else {
                            items(visible, key = { it.id }, contentType = { "request-card" }) { item ->
                                RequestListCard(
                                    request = item,
                                    onClick = { onOpenDetail(item.id) },
                                    modifier = Modifier.padding(horizontal = LeCielSpacing.screen)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestListCard(
    request: CustomerRequest,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = request.referenceCode,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                RequestStatusBadge(status = request.status)
            }

            val headline = when (request.type) {
                RequestType.RENTAL -> request.productName ?: stringResource(R.string.my_requests_filter_rental)
                RequestType.APPOINTMENT -> request.purpose ?: stringResource(R.string.my_requests_filter_appointment)
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val metaParts = buildList {
                add(
                    if (request.type == RequestType.RENTAL) stringResource(R.string.my_requests_filter_rental)
                    else stringResource(R.string.my_requests_filter_appointment)
                )
                request.showroomCity?.let { add(it) }
                request.eventDate?.let { add(it) }
            }
            Text(
                text = metaParts.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${stringResource(R.string.request_detail_submitted_at)}: ${formatTimestamp(request.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun RequestStatusBadge(status: RequestStatus) {
    val (labelRes, bgColor, fgColor) = when (status) {
        RequestStatus.PENDING -> Triple(R.string.request_status_pending, Color(0xFFF3E8D8), Color(0xFF7A5620))
        RequestStatus.CONFIRMED -> Triple(R.string.request_status_confirmed, Color(0xFFDCEEE2), Color(0xFF1F6A3B))
        RequestStatus.ONGOING -> Triple(R.string.request_status_ongoing, Color(0xFFDCE8F7), Color(0xFF1D4E89))
        RequestStatus.COMPLETED -> Triple(R.string.request_status_completed, Color(0xFFE7E4DF), Color(0xFF3E3832))
        RequestStatus.CANCELLED -> Triple(R.string.request_status_cancelled, Color(0xFFF3E1E1), Color(0xFF8A2C2C))
        RequestStatus.REJECTED -> Triple(R.string.request_status_rejected, Color(0xFFF3E1E1), Color(0xFF8A2C2C))
    }
    Surface(shape = RoundedCornerShape(50), color = bgColor) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

internal fun formatTimestamp(epochMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(epochMillis))
}
