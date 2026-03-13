package com.pratik.learning.familyTree.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.pratik.learning.familyTree.data.local.dto.AppInsightsUiState
import com.pratik.learning.familyTree.data.repository.FamilyTreeRepository
import com.pratik.learning.familyTree.utils.logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import javax.inject.Inject

@HiltViewModel
class AppInsightsViewModel @Inject constructor(
    private val repository: FamilyTreeRepository
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(AppInsightsUiState())
    val uiState: StateFlow<AppInsightsUiState> = _uiState



    init {
        fetchAppInsightsData()
    }

    private fun fetchAppInsightsData() {
        logger("fetchAppInsightsData")
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = repository.getAppInsights()
        }
    }
}
