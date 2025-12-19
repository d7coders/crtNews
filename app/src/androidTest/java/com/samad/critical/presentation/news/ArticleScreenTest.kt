package com.samad.critical.presentation.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.samad.critical.app.ui.theme.CriticalTheme
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.model.SourceModel
import org.junit.Rule
import org.junit.Test

class ArticleScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `article details are displayed`() {
        val fakeArticle = ArticleModel(
            id = "1",
            author = "John Doe",
            content = "Detailed content of the article.",
            description = "Short description.",
            publishedAt = "2023-10-27T10:00:00Z",
            source = SourceModel(id = "bbc", name = "BBC"),
            title = "Breaking News Title",
            url = "https://example.com",
            urlToImage = "https://example.com/image.jpg"
        )
        val state = ArticleState(article = fakeArticle)

        composeTestRule.setContent {
            CriticalTheme {
                ArticleScreen(state = state)
            }
        }

        composeTestRule.onNodeWithText("Breaking News Title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Short description.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Detailed content of the article.").assertIsDisplayed()
    }

    @Test
    fun `empty state does not display details`() {
        val state = ArticleState(article = null)

        composeTestRule.setContent {
            CriticalTheme {
                ArticleScreen(state = state)
            }
        }

        composeTestRule.onNodeWithText("Detailed content").assertDoesNotExist()
    }
}
