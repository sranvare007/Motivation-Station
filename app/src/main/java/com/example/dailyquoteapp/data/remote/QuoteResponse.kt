package com.example.dailyquoteapp.data.remote

import com.google.gson.annotations.SerializedName

// Response from ZenQuotes API
data class ZenQuoteResponse(
    @SerializedName("q")
    val quote: String,
    @SerializedName("a")
    val author: String,
    @SerializedName("h")
    val html: String?
)
