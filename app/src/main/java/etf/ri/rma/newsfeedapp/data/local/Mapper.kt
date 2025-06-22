package etf.ri.rma.newsfeedapp.data.local

import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.Tag

// Pretvaranje iz NewsItem u News (entitet)
fun NewsItem.toEntity(): News = News(
    uuid = uuid,
    title = title,
    snippet = snippet,
    imageUrl = imageUrl ?: "",  // nullable u String, rješavamo ako treba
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
    imageUrl = imageUrl ?: "",
    category = category,
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate,
    imageTags = arrayListOf()
)

// Pretvaranje iz NewsWithTags u NewsItem
fun NewsWithTags.toNewsItem(): NewsItem {
    return NewsItem(
        uuid = news.uuid,
        title = news.title,
        snippet = news.snippet,
        category = news.category,
        imageUrl = news.imageUrl.orEmpty(),
        isFeatured = news.isFeatured,
        publishedDate = news.publishedDate,
        source = news.source,
        imageTags = this.tags.map { Tag(it.value) }.toCollection(ArrayList())
    )
}
