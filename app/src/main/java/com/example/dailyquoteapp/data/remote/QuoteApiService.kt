package com.example.dailyquoteapp.data.remote

import retrofit2.Response
import retrofit2.http.GET

interface QuoteApiService {

    // ZenQuotes API - Free, no auth required
    // Returns a random quote
    @GET("api/random")
    suspend fun getRandomQuote(): Response<List<ZenQuoteResponse>>

    // Today's quote (same quote for everyone on a given day)
    @GET("api/today")
    suspend fun getTodayQuote(): Response<List<ZenQuoteResponse>>
}
