package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.network.api.ImageApiService
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidImageURLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageDAO {
    private val tagsCache = mutableMapOf<String, List<String>>()
    private val imageTagService = WebImageTaggingService() // zamijeni sa pravim servisom
    private lateinit var apiService: ImageApiService

    suspend fun getTags(imageURL: String): List<String> = withContext(Dispatchers.IO) {
        if (!imageURL.startsWith("http")) throw InvalidImageURLException("Neispravan URL: $imageURL")
        tagsCache[imageURL]?.let { return@withContext it }

        val response = apiService.getTags(imageURL).toList()
        tagsCache[imageURL] = response
        return@withContext response
    }

    fun setApiService(apiService: ImageApiService) {
        this.apiService = apiService
    }
}
