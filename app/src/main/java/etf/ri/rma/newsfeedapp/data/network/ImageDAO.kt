package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.network.api.ImagaApiService
import etf.ri.rma.newsfeedapp.exceptions.InvalidImageURLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImagaDAO(private var apiService: ImagaApiService? = null) {

    private val tagsCache = mutableMapOf<String, List<String>>()

    fun setApiService(service: ImagaApiService) {
        this.apiService = service
    }

    suspend fun getTags(imageURL: String): List<String> = withContext(Dispatchers.IO) {
        // validacija URL-a
        if (!imageURL.startsWith("http")) throw InvalidImageURLException("Neispravan URL: $imageURL")

        tagsCache[imageURL]?.let { return@withContext it }

        val response = apiService?.getTagsForImage(imageURL)
        // TagResponse.tags sada vraća List<String>
        val tags = response?.tags ?: emptyList()

        tagsCache[imageURL] = tags
        return@withContext tags
    }

    private fun getApiService(): ImagaApiService {
        return apiService ?: throw IllegalStateException("ImagaApiService nije inicijaliziran.")
    }
}
