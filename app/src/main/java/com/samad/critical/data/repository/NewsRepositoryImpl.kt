package com.samad.critical.data.repository

import com.samad.critical.BuildConfig
import com.samad.critical.data.dto.toModel
import com.samad.critical.data.remote.NewsApi
import com.samad.critical.domain.ApiError
import com.samad.critical.domain.model.HeadlineModel
import com.samad.critical.domain.repository.NewsRepository
import jakarta.inject.Inject
import okio.IOException
import retrofit2.HttpException

class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApi
): NewsRepository{


    override suspend fun getHeadlines(page: Int, pageSize: Int): Result<HeadlineModel> {

        return runCatching {
            api.getHeadlines(
                sources = BuildConfig.NEWS_SOURCE,
                page = page,
                pageSize = pageSize
            ).toModel()
        }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { e ->
                e.printStackTrace()
                when (e) {
                    is HttpException -> Result.failure(mapHttpException(e))
                    is IOException -> Result.failure(ApiError.Network)
                    else -> Result.failure(ApiError.Unknown(e))
                }
            }
        )
    }

    private fun mapHttpException(e: HttpException): ApiError =
        when (e.code()) {
            401 -> ApiError.Unauthorized
            404 -> ApiError.NotFound
            in 500..599 -> ApiError.Server(e.code(), e.response()?.errorBody()?.string() ?: "Http error")
            else -> ApiError.Unknown(e)
        }
}