package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for article operations
 */
interface ArticleRepository {
    /**
     * Get all articles (offline-first)
     * @param category Optional category filter
     * @return Flow of list of articles
     */
    fun getArticles(category: String? = null): Flow<List<Article>>
    
    /**
     * Get article by ID (offline-first)
     * @param articleId Article ID
     * @return Flow of article or null
     */
    fun getArticleById(articleId: String): Flow<Article?>
    
    /**
     * Fetch articles from API and sync with local database
     * @param category Optional category filter
     * @return Result indicating success or error
     */
    suspend fun syncArticles(category: String? = null): Result<Unit>
    
    /**
     * Increment article view count
     * @param articleId Article ID
     * @return Result indicating success or error
     */
    suspend fun incrementViewCount(articleId: String): Result<Unit>
    
    /**
     * Clear all cached articles
     */
    suspend fun clearCache()
    
    /**
     * Get approved articles
     * @param category Optional category filter
     * @return Result containing list of approved articles or error
     */
    suspend fun getApprovedArticles(category: String? = null): Result<List<Article>>
}
