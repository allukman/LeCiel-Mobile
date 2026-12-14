package com.leciel.design.feature.consultation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.request.CustomerRequest
import com.leciel.design.core.data.model.request.RequestType
import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.RequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

enum class MyRequestsFilter { ALL, RENTAL, APPOINTMENT }

data class MyRequestsUiState(
    val isSignedIn: Boolean = false,
    val loading: Boolean = true,
    val filter: MyRequestsFilter = MyRequestsFilter.ALL,
    val requests: List<CustomerRequest> = emptyList()
) {
    val filteredRequests: List<CustomerRequest>
        get() = when (filter) {
            MyRequestsFilter.ALL -> requests
            MyRequestsFilter.RENTAL -> requests.filter { it.type == RequestType.RENTAL }
            MyRequestsFilter.APPOINTMENT -> requests.filter { it.type == RequestType.APPOINTMENT }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MyRequestsViewModel @Inject constructor(
    authRepository: AuthRepository,
    requestRepository: RequestRepository
) : ViewModel() {
    private val filterFlow = MutableStateFlow(MyRequestsFilter.ALL)

    private val requestsFlow = authRepository.session.flatMapLatest { session ->
        when (session) {
            AuthSession.Guest -> flowOf(false to emptyList())
            is AuthSession.SignedIn -> requestRepository
                .observeUserRequests(session.user.id)
                .combine(flowOf(true)) { list, signedIn -> signedIn to list }
        }
    }

    val uiState: StateFlow<MyRequestsUiState> = combine(
        requestsFlow,
        filterFlow
    ) { (signedIn, list), filter ->
        MyRequestsUiState(
            isSignedIn = signedIn,
            loading = false,
            filter = filter,
            requests = list
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MyRequestsUiState(loading = true)
    )

    fun onSelectFilter(filter: MyRequestsFilter) {
        filterFlow.value = filter
    }
}
