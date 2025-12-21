package com.healthradar.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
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
