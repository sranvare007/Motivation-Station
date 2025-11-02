package com.example.dailyquoteapp.data.repository

import com.example.dailyquoteapp.data.local.Quote
import com.example.dailyquoteapp.data.local.QuoteDao
import com.example.dailyquoteapp.data.remote.QuoteApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class QuoteRepository(
    private val quoteDao: QuoteDao,
    private val apiService: QuoteApiService
) {

    // Get today's quote from local database
    fun getTodayQuote(): Flow<Quote?> = quoteDao.getTodayQuote()

    // Get recent quotes
    fun getRecentQuotes(limit: Int = 10): Flow<List<Quote>> = quoteDao.getRecentQuotes(limit)

    // Fetch new quote from API and save to database
    suspend fun fetchAndSaveNewQuote(): Result<Quote> {
        return try {
            val response = apiService.getTodayQuote()

            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                val quoteResponse = response.body()!!.first()

                // Clear previous "today" flag
                quoteDao.clearTodayFlag()

                // Create new quote entity
                val quote = Quote(
                    text = quoteResponse.quote,
                    author = quoteResponse.author,
                    fetchedDate = System.currentTimeMillis(),
                    isToday = true
                )

                // Save to database
                quoteDao.insertQuote(quote)

                // Clean up old quotes (keep last 10)
                quoteDao.deleteOldQuotes(10)

                Result.success(quote)
            } else {
                Result.failure(Exception("Failed to fetch quote: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get latest quote from database (for offline mode)
    suspend fun getLatestQuoteFromDb(): Quote? {
        return quoteDao.getLatestQuote()
    }

    // Check if we need to fetch a new quote
    suspend fun shouldFetchNewQuote(): Boolean {
        val todayQuote = getTodayQuote().firstOrNull()

        if (todayQuote == null) return true

        // Check if the quote is from today
        val currentTime = System.currentTimeMillis()
        val quoteTime = todayQuote.fetchedDate
        val timeDifference = currentTime - quoteTime
        val hoursDifference = timeDifference / (1000 * 60 * 60)

        // Fetch new quote if last one is older than 24 hours
        return hoursDifference >= 24
    }
}
