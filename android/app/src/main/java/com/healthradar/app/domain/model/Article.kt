package com.healthradar.app.domain.model

/**
 * Domain model for Article
 */
data class Article(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorType: String,
    val category: String,
    val imageUrl: String?,
    val tags: List<String>,
    val viewsCount: Int,
    val publishedAt: String?
)
