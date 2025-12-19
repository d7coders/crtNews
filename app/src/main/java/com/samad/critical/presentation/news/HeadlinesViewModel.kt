package com.samad.critical.presentation.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.samad.critical.app.navigation.NavRoutes
import com.samad.critical.domain.usecase.GetHeadlineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HeadlinesViewModel @Inject constructor(
    getHeadlineUseCase: GetHeadlineUseCase,
): ViewModel() {

    private val _eventFlow = MutableSharedFlow<HeadlinesActions>()
    val eventFlow = _eventFlow.asSharedFlow()

    private val _stateArticle = MutableStateFlow(ArticleState())
    val stateArticle: StateFlow<ArticleState> = _stateArticle.asStateFlow()

    val articles = getHeadlineUseCase(5)
        .cachedIn(viewModelScope)

    fun onEvent(event: HeadlinesEvents){

        when(event){
            is HeadlinesEvents.ShowArticle -> {
                viewModelScope.launch {
                    val selectedArticle = event.article
                    _stateArticle.update { it.copy(article = selectedArticle) }
                    _eventFlow.emit(HeadlinesActions.Navigate(NavRoutes.Article.route))
                }

            }

        }
        
    }


}