package com.example.iwant.ui.search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iwant.data.remote.ApiClient
import com.example.iwant.data.remote.SearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val results: List<SearchResult>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun performSearch(context: Context, query: String) {
        if (query.isBlank()) return
        _uiState.value = SearchUiState.Loading

        viewModelScope.launch {
            try {
                val apiService = ApiClient.getApiService(context)
                val response = apiService.performAiSearch(query = query)
                _uiState.value = SearchUiState.Success(response.results)
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error(e.localizedMessage ?: "An error occurred during search")
            }
        }
    }
}
