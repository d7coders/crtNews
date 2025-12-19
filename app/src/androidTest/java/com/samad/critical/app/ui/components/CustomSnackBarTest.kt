package com.samad.critical.app.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.samad.critical.app.ui.theme.CriticalTheme
import org.junit.Rule
import org.junit.Test

class CustomSnackBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun customSnackBar_displaysMessage() {
        val testMessage = "This is a test message"
        
        composeTestRule.setContent {
            CriticalTheme {
                CustomSnackBar(
                    message = testMessage,
                    type = CustomSnackBarType.DEFAULT
                )
            }
        }

        composeTestRule.onNodeWithText(testMessage).assertIsDisplayed()
    }

    @Test
    fun customSnackBar_errorType_displaysMessage() {
        val errorMessage = "An error occurred"
        
        composeTestRule.setContent {
            CriticalTheme {
                CustomSnackBar(
                    message = errorMessage,
                    type = CustomSnackBarType.ERROR
                )
            }
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }
}
