package com.samad.critical.data.remote

import com.samad.critical.data.dto.HeadlineDto
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("top-headlines?sortBy=publishedAt")
    suspend fun getHeadlines(
        @Query("sources") sources: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): HeadlineDto
}