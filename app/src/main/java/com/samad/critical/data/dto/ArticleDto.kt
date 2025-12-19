package com.samad.critical.data.dto


import com.google.gson.annotations.SerializedName
import com.samad.critical.domain.model.ArticleModel

data class ArticleDto(
    @SerializedName("author")
    val author: String?,
    @SerializedName("content")
    val content: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("publishedAt")
    val publishedAt: String?,
    @SerializedName("source")
    val source: SourceDto,
    @SerializedName("title")
    val title: String?,
    @SerializedName("url")
    val url: String?,
    @SerializedName("urlToImage")
    val urlToImage: String?
)

fun ArticleDto.toModel(id: String): ArticleModel{
    return ArticleModel(
        id = id,
        author = author ?: "",
        content = content ?: "",
        description = description ?: "",
        publishedAt = publishedAt ?: "",
        source = source.toModel(),
        title = title ?: "",
        url = url ?: "",
        urlToImage = urlToImage ?: "",
    )
}