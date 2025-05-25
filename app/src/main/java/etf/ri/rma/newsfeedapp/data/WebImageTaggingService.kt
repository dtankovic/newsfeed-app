package etf.ri.rma.newsfeedapp.data

class WebImageTaggingService {
    suspend fun getTagsForImage(url: String): List<String> {
        return listOf("tag1", "tag2", "tag3")
    }
}