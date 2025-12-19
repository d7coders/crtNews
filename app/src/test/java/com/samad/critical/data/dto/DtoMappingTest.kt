package com.samad.critical.data.dto

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DtoMappingTest {

    @Test
    fun `SourceDto toModel maps correctly`() {
        val dto = SourceDto(id = "id", name = "name")
        val model = dto.toModel()
        
        assertThat(model.id).isEqualTo("id")
        assertThat(model.name).isEqualTo("name")
    }

    @Test
    fun `SourceDto toModel handles nulls`() {
        val dto = SourceDto(id = null, name = null)
        val model = dto.toModel()
        
        assertThat(model.id).isEmpty()
        assertThat(model.name).isEmpty()
    }

    @Test
    fun `ArticleDto toModel maps correctly`() {
        val sourceDto = SourceDto(id = "s-id", name = "s-name")
        val dto = ArticleDto(
            author = "author",
            content = "content",
            description = "desc",
            publishedAt = "date",
            source = sourceDto,
            title = "title",
            url = "url",
            urlToImage = "image"
        )
        
        val model = dto.toModel("test-id")
        
        assertThat(model.id).isEqualTo("test-id")
        assertThat(model.author).isEqualTo("author")
        assertThat(model.content).isEqualTo("content")
        assertThat(model.description).isEqualTo("desc")
        assertThat(model.publishedAt).isEqualTo("date")
        assertThat(model.source.id).isEqualTo("s-id")
        assertThat(model.title).isEqualTo("title")
        assertThat(model.url).isEqualTo("url")
        assertThat(model.urlToImage).isEqualTo("image")
    }

    @Test
    fun `ArticleDto toModel handles nulls`() {
        val sourceDto = SourceDto(id = null, name = null)
        val dto = ArticleDto(
            author = null,
            content = null,
            description = null,
            publishedAt = null,
            source = sourceDto,
            title = null,
            url = null,
            urlToImage = null
        )
        
        val model = dto.toModel("test-id")
        
        assertThat(model.author).isEmpty()
        assertThat(model.content).isEmpty()
        assertThat(model.description).isEmpty()
        assertThat(model.publishedAt).isEmpty()
        assertThat(model.title).isEmpty()
        assertThat(model.url).isEmpty()
        assertThat(model.urlToImage).isEmpty()
    }

    @Test
    fun `HeadlineDto toModel maps correctly`() {
        val articleDto = ArticleDto(
            author = "author",
            content = "content",
            description = "desc",
            publishedAt = "date",
            source = SourceDto("id", "name"),
            title = "title",
            url = "url",
            urlToImage = "image"
        )
        val dto = HeadlineDto(
            articles = listOf(articleDto),
            status = "ok",
            totalResults = 1
        )
        
        val model = dto.toModel()
        
        assertThat(model.totalResults).isEqualTo(1)
        assertThat(model.articles).hasSize(1)
        assertThat(model.articles[0].title).isEqualTo("title")
        assertThat(model.articles[0].id).isNotEmpty() // UUID check
    }
}
