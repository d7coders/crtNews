package com.samad.critical.domain.usecase

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.samad.critical.data.repository.HeadlinesPagingSource
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.repository.NewsRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetHeadlineUseCase @Inject constructor(
    private val repository: NewsRepository
) {

    operator fun invoke(pageSize: Int): Flow<PagingData<ArticleModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                prefetchDistance = 2,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                HeadlinesPagingSource(repository, pageSize)
            }
        ).flow
    }
}