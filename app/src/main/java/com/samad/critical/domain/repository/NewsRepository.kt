package com.samad.critical.domain.repository

import com.samad.critical.domain.model.HeadlineModel

interface NewsRepository {
    suspend fun getHeadlines(page: Int, pageSize: Int): Result<HeadlineModel>
}