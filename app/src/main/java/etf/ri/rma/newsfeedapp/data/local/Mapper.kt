package etf.ri.rma.newsfeedapp.data.local

import etf.ri.rma.newsfeedapp.model.News
import etf.ri.rma.newsfeedapp.model.NewsItem

// Pretvaranje iz NewsItem u News (entitet)
fun NewsItem.toEntity(): News = News(
    uuid = uuid,
    title = title,
    snippet = snippet,
    imageUrl = imageUrl ?: "",  // rješavamo nullable ako treba
    category = category,
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate
)

// Pretvaranje iz News (entitet) u NewsItem
fun News.toNewsItem(): NewsItem = NewsItem(
    uuid = uuid,
    title = title,
    snippet = snippet,
    imageUrl = imageUrl ?: "",  // rješavamo nullable ako treba
    category = category,
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate,
    imageTags = arrayListOf()
)

// Pretvaranje iz NewsWithTags u NewsItem
fun NewsWithTags.toNewsItem(): NewsItem {
    val newsItem = this.news.toNewsItem()
    newsItem.imageTags = this.tags.map { it.value }.toCollection(ArrayList())
    return newsItem
}
