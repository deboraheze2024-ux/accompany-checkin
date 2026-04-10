package com.accompany.checkin.ui.screens.phases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accompany.checkin.domain.model.Phase
import com.accompany.checkin.domain.repository.PhaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhasesUiState(
    val phases: List<Phase> = emptyList(),
    val currentPhase: Phase? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class PhasesViewModel @Inject constructor(
    private val phaseRepository: PhaseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhasesUiState())
    val uiState: StateFlow<PhasesUiState> = _uiState.asStateFlow()

    init {
        loadPhases()
    }

    private fun loadPhases() {
        viewModelScope.launch {
            phaseRepository.getAllPhases().collect { phases ->
                val currentPhase = phases.find { it.status == com.accompany.checkin.domain.model.PhaseStatus.IN_PROGRESS }
                val completedCount = phases.count { it.status == com.accompany.checkin.domain.model.PhaseStatus.COMPLETED }
                _uiState.update { it.copy(
                    phases = phases,
                    currentPhase = currentPhase,
                    completedCount = completedCount,
                    totalCount = phases.size,
                    isLoading = false
                )}
            }
        }
    }

    fun advancePhase(phaseId: Long) {
        viewModelScope.launch {
            phaseRepository.updatePhaseStatus(phaseId, "COMPLETED")
            // Set next phase to IN_PROGRESS
            val phases = _uiState.value.phases
            val nextPhase = phases.find { it.id > phaseId }
            nextPhase?.let {
                phaseRepository.updatePhaseStatus(it.id, "IN_PROGRESS")
            }
        }
    }
}
