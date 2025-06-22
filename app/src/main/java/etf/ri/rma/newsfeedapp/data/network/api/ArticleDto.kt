package etf.ri.rma.newsfeedapp.data.network.api

import com.google.gson.annotations.SerializedName
import etf.ri.rma.newsfeedapp.model.NewsItem

data class ArticleDto(
    val uuid: String,
    val title: String,
    val description: String?,
    val snippet: String?,                    // može biti null u JSON-u
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("published_at") val publishedAt: String,
    val source: String,
    val categories: List<String>
)

/** mapiranje u domenski model */
fun ArticleDto.toNewsItem() = NewsItem(
    uuid = uuid,
    title = title,
    snippet = snippet ?: description.orEmpty(),
    imageUrl = imageUrl.orEmpty(),
    category = categories.firstOrNull() ?: "general",
    isFeatured = false,                      // biće prebojen kasnije u DAO-u
    source = source,
    publishedDate = publishedAt.take(10)     // "2025-05-29"
)