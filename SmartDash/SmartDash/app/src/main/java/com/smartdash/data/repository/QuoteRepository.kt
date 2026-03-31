package com.smartdash.data.repository

import com.smartdash.data.api.QuoteApiService
import com.smartdash.data.local.OfflineQuotes
import com.smartdash.data.model.Quote
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteRepository @Inject constructor(
    private val quoteApi: QuoteApiService
) {
    private var cachedQuote: Quote? = null
    private var lastFetchTime: Long = 0
    private val cacheValidityMs = 60 * 60 * 1000L // 1 hour

    suspend fun getQuote(forceRefresh: Boolean = false): Quote {
        // Return cached if valid
        if (!forceRefresh && cachedQuote != null &&
            System.currentTimeMillis() - lastFetchTime < cacheValidityMs
        ) {
            return cachedQuote!!
        }

        // Try API first
        return try {
            val response = quoteApi.getRandomQuote()
            val apiQuote = response.firstOrNull()?.let {
                Quote(text = it.q, author = it.a, isOffline = false)
            } ?: getOfflineQuote()

            cachedQuote = apiQuote
            lastFetchTime = System.currentTimeMillis()
            apiQuote
        } catch (e: Exception) {
            // Fallback to offline
            val offlineQuote = getOfflineQuote()
            cachedQuote = offlineQuote
            lastFetchTime = System.currentTimeMillis()
            offlineQuote
        }
    }

    suspend fun getTodaysQuote(): Quote {
        return try {
            val response = quoteApi.getTodaysQuote()
            response.firstOrNull()?.let {
                Quote(text = it.q, author = it.a, isOffline = false)
            } ?: OfflineQuotes.getQuoteOfTheDay()
        } catch (e: Exception) {
            OfflineQuotes.getQuoteOfTheDay()
        }
    }

    private fun getOfflineQuote(): Quote = OfflineQuotes.getRandomQuote()
}
