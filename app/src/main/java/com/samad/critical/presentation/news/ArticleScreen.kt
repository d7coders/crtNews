package com.samad.critical.presentation.news

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.samad.critical.R
import com.samad.critical.app.ui.theme.CriticalTheme
import com.samad.critical.domain.model.ArticleModel
import com.samad.critical.domain.model.SourceModel
import java.util.UUID

@Composable
fun ArticleScreen(state: ArticleState) {

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ArticleResponsiveContent(
            state = state,
            isLandscape = maxWidth > maxHeight
        )
    }
}


@Composable
private fun ArticleResponsiveContent(
    state: ArticleState,
    isLandscape: Boolean
) {
    val scrollState = rememberScrollState()

    if (state.article == null) return

    if (isLandscape) {
        Row(modifier = Modifier.fillMaxSize()) {
            ArticleImage(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                imageUrl = state.article.urlToImage
            )

            ArticleContent(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                state = state
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArticleImage(
                modifier = Modifier.fillMaxWidth(),
                imageUrl = state.article.urlToImage
            )

            ArticleContent(
                modifier = Modifier.padding(top = 16.dp),
                state = state
            )
        }
    }
}


@Composable
private fun ArticleImage(
    modifier: Modifier,
    imageUrl: String?
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        placeholder = painterResource(R.drawable.image_loading),
        contentDescription = "article image",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}


@Composable
private fun ArticleContent(
    modifier: Modifier,
    state: ArticleState
) {
    Column(modifier = modifier.padding(start = 12.dp)) {

        Text(
            text = state.article?.title ?: "",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = state.article?.description ?: "",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.secondary,
            fontStyle = FontStyle.Italic
        )

        Text(
            modifier = Modifier.padding(top = 12.dp),
            text = state.article?.content ?: "",
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}



@Preview(showBackground = true)
@Composable
fun ArticleScreenPreview() {
    CriticalTheme {

        val fakeArticle = ArticleModel(
            id = UUID.randomUUID().toString(),
            author = "Joel Khalili",
            content = "As Kent Halliburton stood in a bathroom at the Rosewood Hotel in central Amsterdam, thousands of miles from home, running his fingers through an envelope filled with 10,000 in crisp banknotes, he sta… [+2362 chars]",
            description = "Sophisticated crypto scams are on the rise. But few of them go to the lengths one bitcoin mining executive experienced earlier this year.",
            publishedAt = "2025-11-17T10:00:00Z",
            source = SourceModel(id = "", name = "BBC"),
            title = "Inside a Wild Bitcoin Heist: Five-Star Hotels, Cash-Stuffed Envelopes, and Vanishing Funds",
            url = "https://gizmodo.com/app/uploads/2023/11/f49a044d19bd3b833ac04154d28540ee.jpg",
            urlToImage = "https://media.wired.com/photos/6913b909f757bec53ccf7811/191:100/w_1280,c_limit/Bitcoin-Heist-Business-1304706668.jpg",
        )

        val state: ArticleState = remember { ArticleState(fakeArticle) }


        ArticleScreen(
            state = state,
        )


    }
}