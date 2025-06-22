package etf.ri.rma.newsfeedapp.model

import etf.ri.rma.newsfeedapp.data.local.News

data class NewsItem(
    val uuid: String,
    val title: String,
    val snippet: String,
    val category: String,
    val imageUrl: String,
    val isFeatured: Boolean,
    val publishedDate: String,
    val source: String,
    var imageTags: ArrayList<Tag> = arrayListOf()
)

data class Tag(val value: String)

fun NewsItem.toNews(): News = News(
    uuid = uuid,
    title = title,
    snippet = snippet,
    category = category,
    imageUrl = imageUrl ?: "",
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate
)

