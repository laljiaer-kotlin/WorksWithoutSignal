package com.workswithoutsignal.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.workswithoutsignal.domain.usecase.LogVisit
import com.workswithoutsignal.domain.usecase.ObserveTodayVisits
import com.workswithoutsignal.domain.usecase.RetryVisitSync
import com.workswithoutsignal.domain.usecase.DeleteVisit
import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.domain.repository.SyncWorkStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class VisitViewModel @Inject constructor(
    observeTodayVisits: ObserveTodayVisits,
    private val logVisit: LogVisit,
    private val retryVisitSync: RetryVisitSync,
    private val deleteVisit: DeleteVisit,
    connectivityObserver: ConnectivityObserver,
) : ViewModel() {
    val isOnline = connectivityObserver.online.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    private var visitsLoaded = false
    val isLoading = kotlinx.coroutines.flow.MutableStateFlow(true)
    val syncStatus = retryVisitSync.observeStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncWorkStatus.IDLE)
    val visits = observeTodayVisits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            visits.collect {
                if (!visitsLoaded) {
                    visitsLoaded = true
                    isLoading.value = false
                }
            }
        }
    }
    val syncedVisits = observeTodayVisits.synced()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveVisit(shop: String, outcome: String, note: String) {
        viewModelScope.launch { logVisit(shop, outcome, note) }
    }

    fun updateVisit(visit: Visit, shop: String, outcome: String, note: String) {
        viewModelScope.launch { logVisit(shop, outcome, note, visit) }
    }

    fun deleteVisit(visitId: String) { viewModelScope.launch { deleteVisit.invoke(visitId) } }

    fun retrySync() = retryVisitSync()
}
