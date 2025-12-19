package com.samad.critical.data.dto


import com.google.gson.annotations.SerializedName
import com.samad.critical.domain.model.HeadlineModel
import java.util.UUID

data class HeadlineDto(
    @SerializedName("articles")
    val articles: List<ArticleDto>,
    @SerializedName("status")
    val status: String,
    @SerializedName("totalResults")
    val totalResults: Int
)

fun HeadlineDto.toModel(): HeadlineModel{
    return HeadlineModel(
        articles = articles.map { it.toModel(UUID.randomUUID().toString()) },
        totalResults = totalResults,
    )
}