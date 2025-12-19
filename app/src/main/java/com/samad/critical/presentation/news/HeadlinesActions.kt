package com.samad.critical.presentation.news

import androidx.compose.material3.SnackbarDuration
import com.samad.critical.app.ui.components.CustomSnackBarType

sealed class HeadlinesActions {
    data class ShowSnackbar(val message: String, val duration: SnackbarDuration, val type: CustomSnackBarType): HeadlinesActions()
    data class Navigate(val route: String): HeadlinesActions()
}