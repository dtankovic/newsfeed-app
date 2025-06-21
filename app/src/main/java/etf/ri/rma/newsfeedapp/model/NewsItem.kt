package etf.ri.rma.newsfeedapp.model

data class NewsItem(
    val uuid: String,
    val title: String,
    val snippet: String,
    val imageUrl: String?,
    val category: String,
    val isFeatured: Boolean,
    val source: String,
    val publishedDate: String,
    var imageTags: ArrayList<String> = arrayListOf()
)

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

fun News.toNewsItem(): NewsItem = NewsItem(
    uuid = uuid,
    title = title,
    snippet = snippet,
    category = category,
    imageUrl = imageUrl,
    isFeatured = isFeatured,
    source = source,
    publishedDate = publishedDate
)
