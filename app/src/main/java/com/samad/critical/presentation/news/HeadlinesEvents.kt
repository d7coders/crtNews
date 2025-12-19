package com.samad.critical.presentation.news

import com.samad.critical.domain.model.ArticleModel

sealed class HeadlinesEvents {
    data class ShowArticle(val article: ArticleModel): HeadlinesEvents()
}