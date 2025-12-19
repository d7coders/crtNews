package com.samad.critical.presentation.news

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.samad.critical.R
import com.samad.critical.app.ui.components.CustomSnackBarType
import com.samad.critical.app.ui.theme.CriticalTheme
import com.samad.critical.domain.ApiError
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.model.SourceModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOf
import java.util.UUID


@Composable
fun HeadlinesScreen(
    articles: LazyPagingItems<ArticleModel>,
    onEvent: (HeadlinesEvents) -> Unit,
    uiActions: SharedFlow<HeadlinesActions>,
    navigateTo: (route: String) -> Unit,
    showSnack: (msg: String, duration: SnackbarDuration, type: CustomSnackBarType) -> Unit,
) {

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {

        val isLandscape = maxWidth > maxHeight
        val columns = if (isLandscape) 2 else 1

        HeadlinesContent(
            articles = articles,
            columns = columns,
            onEvent = onEvent,
            showSnack = showSnack
        )
    }

    LaunchedEffect(Unit) {
        uiActions.collectLatest { event ->
            when (event) {
                is HeadlinesActions.ShowSnackbar ->
                    showSnack(event.message, event.duration, event.type)

                is HeadlinesActions.Navigate ->
                    navigateTo(event.route)
            }
        }
    }
}


@Composable
private fun HeadlinesContent(
    articles: LazyPagingItems<ArticleModel>,
    columns: Int,
    onEvent: (HeadlinesEvents) -> Unit,
    showSnack: (msg: String, duration: SnackbarDuration, type: CustomSnackBarType) -> Unit,
) {

    val isRefreshing = articles.loadState.refresh is LoadState.Loading
    val pullRefreshState = rememberPullToRefreshState()
    val onRefresh = { articles.refresh() }

    Column(modifier = Modifier.fillMaxSize()) {

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier.fillMaxSize()
        )
        {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            )
            {

                items(
                    count = articles.itemCount,
                    key = articles.itemKey { it.id },
                    contentType = articles.itemContentType { it }
                ) { index ->
                    val article = articles[index]
                    article?.let {
                        HeadlinesCard(article = it) {
                            onEvent(HeadlinesEvents.ShowArticle(article))
                        }
                    }
                }


                if (articles.loadState.append is LoadState.Loading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(36.dp)
                            )
                        }
                    }
                }
            }
        }
        if (articles.loadState.refresh is LoadState.Error) {
            val error = (articles.loadState.refresh as LoadState.Error).error

            val message = when (error) {
                is ApiError.Network -> "No internet connection"
                is ApiError.Unauthorized -> "Unauthorized. Please login again."
                is ApiError.Server -> "Server error: ${error.code}"
                is ApiError.Unknown -> "Unknown error"
                else -> "Something went wrong"
            }

            LaunchedEffect(error) {
                showSnack(message, SnackbarDuration.Short, CustomSnackBarType.ERROR)
            }
        }
    }
}


@Composable
private fun HeadlinesCard(
    article: ArticleModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        ),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(article.urlToImage)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(R.drawable.image_loading),
                contentDescription = "article image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = article.title,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HeadlinesScreenPreview() {
    CriticalTheme {

        val fakeArticle: ArticleModel = ArticleModel(
            id = UUID.randomUUID().toString(),
            author = "Joel Khalili",
            content = "",
            description = "",
            publishedAt = "2025-11-17T10:00:00Z",
            source = SourceModel(id = "", name = "BBC"),
            title = "Inside a Wild Bitcoin Heist: Five-Star Hotels, Cash-Stuffed Envelopes, and Vanishing Funds",
            url = "",
            urlToImage = "https://media.wired.com/photos/6913b909f757bec53ccf7811/191:100/w_1280,c_limit/Bitcoin-Heist-Business-1304706668.jpg",
        )
        val fakeArticles = flowOf(
            PagingData.from(
                listOf(
                    fakeArticle,
                    fakeArticle.copy(id=UUID.randomUUID().toString()),
                    fakeArticle.copy(id=UUID.randomUUID().toString())
                ),
                sourceLoadStates =
                    LoadStates(
                        refresh = LoadState.NotLoading(true),
                        append = LoadState.NotLoading(true),
                        prepend = LoadState.NotLoading(true),
                    )
            )
        ).collectAsLazyPagingItems()


        val uiActions = MutableSharedFlow<HeadlinesActions>()

        HeadlinesScreen(
            navigateTo = {},
            onEvent = {},
            uiActions = uiActions,
            articles = fakeArticles,
            showSnack = { msg, duration, type -> }
        )


    }
}