package com.samad.critical.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.repository.NewsRepository
import kotlin.math.ceil

class HeadlinesPagingSource(
    private val repository: NewsRepository,
    private val pageSize: Int
) : PagingSource<Int, ArticleModel>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ArticleModel> {
        val page = params.key ?: 1

        return try {
            val model = repository.getHeadlines(page, pageSize).getOrThrow()

            val totalPages = ceil(
                model.totalResults / pageSize.toDouble()
            ).toInt()

            LoadResult.Page(
                data = model.articles,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page >= totalPages) null else page + 1
            )
        } catch (e: Throwable) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ArticleModel>): Int? {
        return state.anchorPosition?.let { pos ->
            state.closestPageToPosition(pos)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(pos)?.nextKey?.minus(1)
        }
    }
}


