package com.samad.critical.presentation.news

import app.cash.turbine.test
import com.samad.critical.app.navigation.NavRoutes
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.model.SourceModel
import com.samad.critical.domain.usecase.GetHeadlineUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HeadlinesViewModelTest {

    private lateinit var viewModel: HeadlinesViewModel
    private val getHeadlineUseCase: GetHeadlineUseCase = mockk()
    private val testDispatcher = UnconfinedTestDispatcher()

    private val sampleArticle = ArticleModel(
        id = "1",
        author = "Author",
        content = "Content",
        description = "Description",
        publishedAt = "2023-10-27",
        source = SourceModel(id = "bbc", name = "BBC"),
        title = "Title",
        url = "url",
        urlToImage = "image"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { getHeadlineUseCase(any()) } returns emptyFlow()
        viewModel = HeadlinesViewModel(getHeadlineUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init calls getHeadlineUseCase with page size 5`() = runTest {
        verify { getHeadlineUseCase(5) }
    }

    @Test
    fun `onEvent ShowArticle updates state and navigates`() = runTest {
        viewModel.eventFlow.test {
            viewModel.onEvent(HeadlinesEvents.ShowArticle(sampleArticle))

            assertEquals(sampleArticle, viewModel.stateArticle.value.article)

            val action = awaitItem()
            assert(action is HeadlinesActions.Navigate)
            assertEquals(NavRoutes.Article.route, (action as HeadlinesActions.Navigate).route)
        }
    }
}
