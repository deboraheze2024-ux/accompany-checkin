package com.accompany.checkin.ui.screens.phrases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accompany.checkin.domain.model.Phrase
import com.accompany.checkin.domain.model.PhraseCategory
import com.accompany.checkin.domain.repository.PhraseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhrasesUiState(
    val categories: List<PhraseCategory> = PhraseCategory.entries,
    val phrasesByCategory: Map<PhraseCategory, List<Phrase>> = emptyMap(),
    val searchKeyword: String = "",
    val searchResults: List<Phrase> = emptyList(),
    val isSearching: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class PhrasesViewModel @Inject constructor(
    private val phraseRepository: PhraseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhrasesUiState())
    val uiState: StateFlow<PhrasesUiState> = _uiState.asStateFlow()

    private val _searchKeyword = MutableStateFlow("")

    init {
        loadPhrases()
    }

    private fun loadPhrases() {
        viewModelScope.launch {
            phraseRepository.getAllPhrases().collect { phrases ->
                val grouped = phrases.groupBy { it.category }
                _uiState.update { it.copy(
                    phrasesByCategory = grouped,
                    isLoading = false
                )}
            }
        }

        viewModelScope.launch {
            _searchKeyword.debounce(300).collect { keyword ->
                if (keyword.isNotBlank()) {
                    phraseRepository.searchPhrases(keyword).collect { results ->
                        _uiState.update { it.copy(
                            searchResults = results,
                            isSearching = true
                        )}
                    }
                } else {
                    _uiState.update { it.copy(
                        searchResults = emptyList(),
                        isSearching = false
                    )}
                }
            }
        }
    }

    fun updateSearchKeyword(keyword: String) {
        _uiState.update { it.copy(searchKeyword = keyword) }
        _searchKeyword.value = keyword
    }
}
