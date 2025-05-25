package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.exceptions.InvalidImageURLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageDAO {
    private val tagsCache = mutableMapOf<String, List<String>>()
    private val imageTagService = WebImageTaggingService() // zamijeni sa pravim

    suspend fun getTags(imageURL: String): List<String> = withContext(Dispatchers.IO) {
        if (!imageURL.startsWith("http")) throw InvalidImageURLException("Neispravan URL: $imageURL")

        tagsCache[imageURL]?.let { return@withContext it }

        val tags = imageTagService.getTagsForImage(imageURL)
        tagsCache[imageURL] = tags
        return@withContext tags
    }
}