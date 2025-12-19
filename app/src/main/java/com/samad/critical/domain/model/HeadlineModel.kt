package com.samad.critical.domain.model

data class HeadlineModel(
    val articles: List<ArticleModel>,
    val totalResults: Int
)