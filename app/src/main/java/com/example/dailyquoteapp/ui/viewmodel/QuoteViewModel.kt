package com.example.dailyquoteapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquoteapp.data.local.AppDatabase
import com.example.dailyquoteapp.data.local.Quote
import com.example.dailyquoteapp.data.remote.RetrofitClient
import com.example.dailyquoteapp.data.repository.QuoteRepository
import com.example.dailyquoteapp.worker.WorkManagerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuoteUiState(
    val quote: Quote? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false
)

class QuoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuoteRepository by lazy {
        val database = AppDatabase.getDatabase(application)
        QuoteRepository(
            quoteDao = database.quoteDao(),
            apiService = RetrofitClient.quoteApiService
        )
    }

    private val _uiState = MutableStateFlow(QuoteUiState())
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()

    init {
        // Schedule periodic work when ViewModel is created
        WorkManagerHelper.schedulePeriodicQuoteFetch(getApplication())

        // Load today's quote from database
        loadTodayQuote()

        // Check if we need to fetch a new quote
        checkAndFetchQuote()
    }

    private fun loadTodayQuote() {
        viewModelScope.launch {
            repository.getTodayQuote().collect { quote ->
                _uiState.value = _uiState.value.copy(
                    quote = quote,
                    isLoading = false
                )
            }
        }
    }

    private fun checkAndFetchQuote() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val shouldFetch = repository.shouldFetchNewQuote()

            if (shouldFetch) {
                fetchNewQuote()
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun refreshQuote() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, error = null)

            val result = repository.fetchAndSaveNewQuote()

            _uiState.value = if (result.isSuccess) {
                _uiState.value.copy(
                    isRefreshing = false,
                    error = null
                )
            } else {
                _uiState.value.copy(
                    isRefreshing = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to fetch quote"
                )
            }

            // Also trigger WorkManager for notification
            WorkManagerHelper.triggerImmediateFetch(getApplication())
        }
    }

    private suspend fun fetchNewQuote() {
        val result = repository.fetchAndSaveNewQuote()

        if (result.isFailure) {
            // If fetch fails, try to show last cached quote
            val cachedQuote = repository.getLatestQuoteFromDb()
            _uiState.value = _uiState.value.copy(
                quote = cachedQuote,
                isLoading = false,
                error = "Using cached quote (offline)"
            )
        }
    }
}
