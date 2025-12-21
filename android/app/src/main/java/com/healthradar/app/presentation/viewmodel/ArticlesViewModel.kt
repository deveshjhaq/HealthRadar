package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Article
import com.healthradar.app.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArticlesViewModel @Inject constructor(
    private val articleRepository: ArticleRepository
) : ViewModel() {

    private val _articlesState = MutableStateFlow(ArticlesState())
    val articlesState: StateFlow<ArticlesState> = _articlesState.asStateFlow()

    private val _articleDetailState = MutableStateFlow(ArticleDetailState())
    val articleDetailState: StateFlow<ArticleDetailState> = _articleDetailState.asStateFlow()

    private val _searchState = MutableStateFlow(ArticleSearchState())
    val searchState: StateFlow<ArticleSearchState> = _searchState.asStateFlow()

    private val _filterState = MutableStateFlow(ArticleFilterState())
    val filterState: StateFlow<ArticleFilterState> = _filterState.asStateFlow()

    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _articlesState.value = _articlesState.value.copy(isLoading = true, error = null)

            try {
                val result = articleRepository.getApprovedArticles()
                result.fold(
                    onSuccess = { articles ->
                        val categorizedArticles = categorizeArticles(articles)
                        val filteredArticles = applyFiltersAndSearch(articles)
                        
                        _articlesState.value = _articlesState.value.copy(
                            isLoading = false,
                            allArticles = articles,
                            filteredArticles = filteredArticles,
                            categories = categorizedArticles.keys.toList(),
                            isEmpty = articles.isEmpty()
                        )
                    },
                    onFailure = { error ->
                        _articlesState.value = _articlesState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load articles"
                        )
                    }
                )
            } catch (e: Exception) {
                _articlesState.value = _articlesState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load articles"
                )
            }
        }
    }

    fun loadArticleDetail(articleId: String) {
        viewModelScope.launch {
            _articleDetailState.value = _articleDetailState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                articleRepository.getArticleById(articleId).collectLatest { article ->
                    _articleDetailState.value = _articleDetailState.value.copy(
                        isLoading = false,
                        article = article
                    )
                    
                    // Increment view count if article is found
                    if (article != null) {
                        incrementViewCount(articleId)
                    }
                }
            } catch (e: Exception) {
                _articleDetailState.value = _articleDetailState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun incrementViewCount(articleId: String) {
        viewModelScope.launch {
            try {
                articleRepository.incrementViewCount(articleId)
            } catch (e: Exception) {
                // Silently handle error for view count increment
            }
        }
    }

    fun searchArticles(query: String) {
        _searchState.value = _searchState.value.copy(
            query = query,
            isSearching = query.isNotBlank()
        )
        applyCurrentFiltersAndSearch()
    }

    fun clearSearch() {
        _searchState.value = _searchState.value.copy(
            query = "",
            isSearching = false
        )
        applyCurrentFiltersAndSearch()
    }

    fun setCategoryFilter(category: String?) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
        applyCurrentFiltersAndSearch()
    }

    fun setAuthorTypeFilter(authorType: String?) {
        _filterState.value = _filterState.value.copy(selectedAuthorType = authorType)
        applyCurrentFiltersAndSearch()
    }

    fun setSortOrder(sortOrder: ArticleSortOrder) {
        _filterState.value = _filterState.value.copy(sortOrder = sortOrder)
        applyCurrentFiltersAndSearch()
    }

    fun clearFilters() {
        _filterState.value = ArticleFilterState()
        applyCurrentFiltersAndSearch()
    }

    private fun applyCurrentFiltersAndSearch() {
        val allArticles = _articlesState.value.allArticles
        val filteredArticles = applyFiltersAndSearch(allArticles)
        
        _articlesState.value = _articlesState.value.copy(
            filteredArticles = filteredArticles
        )
    }

    private fun applyFiltersAndSearch(articles: List<Article>): List<Article> {
        val search = _searchState.value
        val filter = _filterState.value
        var filtered = articles

        // Apply search
        if (search.isSearching && search.query.isNotBlank()) {
            val query = search.query.lowercase()
            filtered = filtered.filter { article ->
                article.title.lowercase().contains(query) ||
                article.summary.lowercase().contains(query) ||
                article.tags.any { it.lowercase().contains(query) }
            }
        }

        // Apply category filter
        filter.selectedCategory?.let { category ->
            filtered = filtered.filter { it.category == category }
        }

        // Apply author type filter
        filter.selectedAuthorType?.let { authorType ->
            filtered = filtered.filter { it.authorType == authorType }
        }

        // Apply sorting
        filtered = when (filter.sortOrder) {
            ArticleSortOrder.NEWEST -> filtered.sortedByDescending { it.publishedAt }
            ArticleSortOrder.OLDEST -> filtered.sortedBy { it.publishedAt }
            ArticleSortOrder.MOST_VIEWED -> filtered.sortedByDescending { it.viewsCount }
            ArticleSortOrder.TITLE -> filtered.sortedBy { it.title }
        }

        return filtered
    }

    private fun categorizeArticles(articles: List<Article>): Map<String, List<Article>> {
        return articles.groupBy { it.category }
    }

    fun getArticlesByCategory(category: String): List<Article> {
        return _articlesState.value.allArticles.filter { it.category == category }
    }

    fun getRelatedArticles(currentArticle: Article, limit: Int = 5): List<Article> {
        return _articlesState.value.allArticles
            .filter { it.id != currentArticle.id }
            .filter { article ->
                // Find articles with similar category or tags
                article.category == currentArticle.category ||
                article.tags.any { tag -> currentArticle.tags.contains(tag) }
            }
            .sortedByDescending { it.viewsCount }
            .take(limit)
    }

    fun refreshArticles() {
        loadArticles()
    }

    fun clearError() {
        _articlesState.value = _articlesState.value.copy(error = null)
        _articleDetailState.value = _articleDetailState.value.copy(error = null)
    }

    fun clearArticleDetail() {
        _articleDetailState.value = ArticleDetailState()
    }
}

// State data classes
data class ArticlesState(
    val isLoading: Boolean = false,
    val allArticles: List<Article> = emptyList(),
    val filteredArticles: List<Article> = emptyList(),
    val categories: List<String> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)

data class ArticleDetailState(
    val isLoading: Boolean = false,
    val article: Article? = null,
    val error: String? = null
)

data class ArticleSearchState(
    val query: String = "",
    val isSearching: Boolean = false
)

data class ArticleFilterState(
    val selectedCategory: String? = null,
    val selectedAuthorType: String? = null,
    val sortOrder: ArticleSortOrder = ArticleSortOrder.NEWEST
)

enum class ArticleSortOrder {
    NEWEST,
    OLDEST,
    MOST_VIEWED,
    TITLE
}