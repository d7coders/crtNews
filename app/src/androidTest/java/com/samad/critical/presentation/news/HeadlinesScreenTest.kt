package com.samad.critical.presentation.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.samad.critical.app.ui.theme.CriticalTheme
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.model.SourceModel
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class HeadlinesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `headlinesScreen displays articles and Handles Clicks`() {
        val article1 = ArticleModel(
            id = "1",
            author = "Author 1",
            content = "Content 1",
            description = "Desc 1",
            publishedAt = "Date 1",
            source = SourceModel("id1", "Source 1"),
            title = "Title 1",
            url = "url1",
            urlToImage = "img1"
        )
        val article2 = article1.copy(id = "2", title = "Title 2")

        val pagingData = PagingData.from(
            listOf(article1, article2),
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = false),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = false)
            )
        )

        val onEvent: (HeadlinesEvents) -> Unit = mockk(relaxed = true)

        composeTestRule.setContent {
            CriticalTheme {
                val articles = flowOf(pagingData).collectAsLazyPagingItems()
                HeadlinesScreen(
                    articles = articles,
                    onEvent = onEvent,
                    uiActions = MutableSharedFlow(),
                    navigateTo = {},
                    showSnack = { _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Title 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Title 2").assertIsDisplayed()

        composeTestRule.onNodeWithText("Title 1").performClick()

        verify { onEvent(HeadlinesEvents.ShowArticle(article1)) }
    }

    @Test
    fun `headlines Screen shows ErrorSnackbar OnLoad Error`() {
        var snackbarMessage = ""
        val pagingData = PagingData.from<ArticleModel>(
            emptyList(),
            sourceLoadStates = LoadStates(
                refresh = LoadState.Error(RuntimeException("Network Error")),
                prepend = LoadState.NotLoading(true),
                append = LoadState.NotLoading(true)
            )
        )

        composeTestRule.setContent {
            CriticalTheme {
                val articles = flowOf(pagingData).collectAsLazyPagingItems()
                HeadlinesScreen(
                    articles = articles,
                    onEvent = {},
                    uiActions = MutableSharedFlow(),
                    navigateTo = {},
                    showSnack = { msg, _, _ -> snackbarMessage = msg }
                )
            }
        }

        assert(snackbarMessage == "Something went wrong")
    }
}
