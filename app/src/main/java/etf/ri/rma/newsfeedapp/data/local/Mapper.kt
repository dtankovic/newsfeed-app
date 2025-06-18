package etf.ri.rma.newsfeedapp.data.local

import etf.ri.rma.newsfeedapp.model.NewsItem

fun NewsItem.toEntity(): NewsEntity = NewsEntity(
    uuid = uuid,
    title = title,
    snippet = snippet,
    imageUrl = imageUrl,
    category = category,
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate
)

fun NewsWithTags.toNewsItem(): NewsItem = NewsItem(
    uuid = news.uuid,
    title = news.title,
    snippet = news.snippet,
    imageUrl = news.imageUrl,
    category = news.category,
    isFeatured = news.isFeatured,
    source = news.source,
    publishedDate = news.publishedDate,
    imageTags = ArrayList<String>().apply { addAll(tags.map { it.value }) }
)