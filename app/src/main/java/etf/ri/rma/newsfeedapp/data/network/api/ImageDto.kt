package etf.ri.rma.newsfeedapp.data.network.api

data class ImageDto(
    val id: String,
    val url: String,
    val thumbnailUrl: String?,
    val title: String?
)