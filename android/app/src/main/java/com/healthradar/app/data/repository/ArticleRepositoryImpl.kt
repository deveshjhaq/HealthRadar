package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.ArticleDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.domain.model.Article
import com.healthradar.app.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ArticleRepository
 * Implements offline-first strategy with Room database
 */
@Singleton
class ArticleRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val articleDao: ArticleDao
) : ArticleRepository {

    override fun getArticles(category: String?): Flow<List<Article>> {
        return if (category != null) {
            articleDao.getArticlesByCategory(category).map { articles ->
                articles.map { it.toDomain() }
            }
        } else {
            articleDao.getAllArticles().map { articles ->
                articles.map { it.toDomain() }
            }
        }
    }

    override fun getArticleById(articleId: String): Flow<Article?> {
        return articleDao.getArticleById(articleId).map { it?.toDomain() }
    }

    override suspend fun syncArticles(category: String?): Result<Unit> {
        return try {
            val response = apiService.getArticles(category)
            
            if (response.isSuccessful && response.body() != null) {
                val articles = response.body()!!
                
                // Update local cache
                articleDao.insertArticles(articles.map { it.toEntity() })
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to sync articles"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun incrementViewCount(articleId: String): Result<Unit> {
        return try {
            val response = apiService.incrementArticleView(articleId)
            
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to increment view count"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        articleDao.deleteAllArticles()
    }

    override suspend fun getApprovedArticles(category: String?): Result<List<Article>> {
        return try {
            val response = apiService.getArticles(category)
            
            if (response.isSuccessful && response.body() != null) {
                val articles = response.body()!!
                
                // Cache articles locally
                articleDao.insertArticles(articles.map { it.toEntity() })
                
                Result.success(articles.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch articles"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
