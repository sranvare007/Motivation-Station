package com.example.dailyquoteapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Query("SELECT * FROM quotes WHERE isToday = 1 LIMIT 1")
    fun getTodayQuote(): Flow<Quote?>

    @Query("SELECT * FROM quotes ORDER BY fetchedDate DESC LIMIT 1")
    suspend fun getLatestQuote(): Quote?

    @Query("SELECT * FROM quotes ORDER BY fetchedDate DESC LIMIT :limit")
    fun getRecentQuotes(limit: Int = 10): Flow<List<Quote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: Quote)

    @Query("UPDATE quotes SET isToday = 0")
    suspend fun clearTodayFlag()

    @Query("DELETE FROM quotes WHERE id NOT IN (SELECT id FROM quotes ORDER BY fetchedDate DESC LIMIT :keepCount)")
    suspend fun deleteOldQuotes(keepCount: Int = 10)
}
