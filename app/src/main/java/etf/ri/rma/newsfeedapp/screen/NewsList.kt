package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import etf.ri.rma.newsfeedapp.model.NewsItem

@Composable
fun NewsList(news: List<NewsItem>, onItemClick: (NewsItem) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("news_list"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
    ) {
        items(
            items = news,
            key = { item -> item.uuid },
            contentType = { item -> item.isFeatured }
        ) { item ->
            when {
                item.isFeatured -> FeaturedNewsCard(item = item, onClick = { onItemClick(item) })
                else -> StandardNewsCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}