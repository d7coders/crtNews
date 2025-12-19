package com.samad.critical.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.samad.critical.domain.repository.NewsRepository
import io.mockk.mockk
import org.junit.Before
import org.junit.Test

class GetHeadlineUseCaseTest {

    private lateinit var getHeadlineUseCase: GetHeadlineUseCase
    private val repository: NewsRepository = mockk()

    @Before
    fun setUp() {
        getHeadlineUseCase = GetHeadlineUseCase(repository)
    }

    @Test
    fun `invoke returns flow of paging data`() {
        val result = getHeadlineUseCase(20)
        assertThat(result).isNotNull()
    }
}
