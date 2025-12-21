package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.ArticleEntity
import com.healthradar.app.data.remote.dto.ArticleDto
import com.healthradar.app.domain.model.Article

/**
 * Convert ArticleDto to Article domain model
 */
fun ArticleDto.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        summary = summary,
        content = content,
        authorId = authorId,
        authorName = authorName,
        authorType = authorType,
        category = category,
        imageUrl = imageUrl,
        tags = tags,
        viewsCount = viewsCount,
        publishedAt = publishedAt
    )
}

/**
 * Convert ArticleDto to ArticleEntity for local storage
 */
fun ArticleDto.toEntity(): ArticleEntity {
    return ArticleEntity(
        id = id,
        title = title,
        summary = summary,
        content = content,
        authorId = authorId,
        authorName = authorName,
        authorType = authorType,
        category = category,
        imageUrl = imageUrl,
        tags = tags,
        viewsCount = viewsCount,
        publishedAt = publishedAt
    )
}

/**
 * Convert ArticleEntity to Article domain model
 */
fun ArticleEntity.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        summary = summary,
        content = content,
        authorId = authorId,
        authorName = authorName,
        authorType = authorType,
        category = category,
        imageUrl = imageUrl,
        tags = tags,
        viewsCount = viewsCount,
        publishedAt = publishedAt
    )
}

/**
 * Convert ArticleEntity to ArticleDto for API
 */
fun ArticleEntity.toDto(): ArticleDto {
    return ArticleDto(
        id = id,
        title = title,
        summary = summary,
        content = content,
        authorId = authorId,
        authorName = authorName,
        authorType = authorType,
        category = category,
        imageUrl = imageUrl,
        tags = tags,
        viewsCount = viewsCount,
        publishedAt = publishedAt
    )
}
