package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.network.api.ImageApiService
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidImageURLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageDAO {
    private val cache = mutableMapOf<String, List<String>>()
    private lateinit var apiService: ImageApiService

    suspend fun getTags(imageUrl: String): List<String> = withContext(Dispatchers.IO) {
        if (!imageUrl.startsWith("http")) {
            throw InvalidImageURLException("Neispravan URL: $imageUrl")
        }

        cache[imageUrl]?.let { return@withContext it }

        val tags = apiService.getTags(imageUrl).toList()
        cache[imageUrl] = tags
        return@withContext tags
    }

    fun setApiService(service: ImageApiService) {
        apiService = service
        cache.clear()
    }
}