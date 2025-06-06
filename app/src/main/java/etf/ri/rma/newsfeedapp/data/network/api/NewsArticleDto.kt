package etf.ri.rma.newsfeedapp.data.network.api
data class NewsItem(
    val uuid: String,
    val title: String,
    val description: String?,
    val url: String,
    val imageUrl: String?,
    val publishedDate: String,
    val category: String  // ako ga imaš u modelu, moraš ga dodati negdje
)


