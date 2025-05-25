import etf.ri.rma.newsfeedapp.model.NewsItem

class WebNewsService {
    suspend fun fetchTopNewsByCategory(category: String): List<NewsItem> {
        return listOf(
            NewsItem(
                uuid = "mock1_$category",
                title = "Naslov 1 za $category",
                snippet = "Kratki sadržaj 1",
                imageUrl = "https://example.com/image1.jpg",
                category = category,
                isFeatured = true,
                source = "MockSource",
                publishedDate = "2025-04-10"
            ),
            NewsItem(
                uuid = "mock2_$category",
                title = "Naslov 2 za $category",
                snippet = "Kratki sadržaj 2",
                imageUrl = "https://example.com/image2.jpg",
                category = category,
                isFeatured = true,
                source = "MockSource",
                publishedDate = "2025-04-08"
            ),
            NewsItem(
                uuid = "mock3_$category",
                title = "Naslov 3 za $category",
                snippet = "Kratki sadržaj 3",
                imageUrl = "https://example.com/image3.jpg",
                category = category,
                isFeatured = true,
                source = "MockSource",
                publishedDate = "2025-04-05"
            )
        )
    }
}