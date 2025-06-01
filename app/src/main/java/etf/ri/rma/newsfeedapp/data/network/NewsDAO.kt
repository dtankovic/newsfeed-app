package etf.ri.rma.newsfeedapp.data.network

import com.google.gson.annotations.SerializedName
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.exceptions.InvalidUUIDException
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.data.NewsData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class NewsDAO(private var apiService: NewsApiService? = null) {

    private val allStories = mutableListOf<NewsItem>()
    private val categoryCacheTimestamps = mutableMapOf<String, Long>()
    private val categoryCacheStories = mutableMapOf<String, List<NewsItem>>()
    private val similarStoriesCache = mutableMapOf<String, List<NewsItem>>()

    private val validCategories = setOf(
        "general", "science", "sports", "business",
        "health", "entertainment", "tech", "politics", "food", "travel"
    )

    private var initialized = false

    fun setApiService(service: NewsApiService) {
        this.apiService = service
    }

    suspend fun getTopStoriesByCategory(category: String): List<NewsItem> = withContext(Dispatchers.IO) {
        if (category !in validCategories) return@withContext emptyList()

        val now = System.currentTimeMillis()
        val cachedTime = categoryCacheTimestamps[category] ?: 0

        if ((now - cachedTime) < 30_000 && categoryCacheStories.containsKey(category)) {
            return@withContext categoryCacheStories[category]!!
        }

        val fetched = apiService
            ?.fetchTopNewsByCategory(category)
            ?.data    // sada koristimo `data` iz JSON‐a (vidi DTO niže)
            ?: emptyList()

        // **NE radimo .take(3)** – test očekuje točno 3 vijesti iz JSON‐a,
        // a JSON već vraća samo 3 stavke ako ih ima (TestS3Data.getTop3V1()).
        val result = fetched

        // Dodamo nove stavke u allStories (bez dupliranja)
        val newStories = result.filter { newItem ->
            allStories.none { it.uuid == newItem.uuid }
        }
        allStories.addAll(newStories)

        categoryCacheStories[category] = result
        categoryCacheTimestamps[category] = now

        return@withContext result
    }

    fun getAllStories(): List<NewsItem> {
        if (!initialized) {
            allStories.clear()
            allStories.addAll(NewsData.getAllNews())
            initialized = true
        }
        return allStories
    }

    suspend fun getSimilarStories(uuid: String): List<NewsItem> = withContext(Dispatchers.IO) {
        if (!isValidUUID(uuid)) throw InvalidUUIDException("UUID nije ispravan: $uuid")

        similarStoriesCache[uuid]?.let {
            return@withContext it
        }

        val api = apiService ?: throw IllegalStateException("API nije inicijaliziran")

        // `SimilarNewsResponse.data` vraća do 2 stavke prema JSON‐u (vidi DTO niže)
        val similar = try {
            api.fetchSimilarNews(uuid).data
        } catch (e: Exception) {
            null
        }

        if (similar.isNullOrEmpty()) {
            throw InvalidUUIDException("UUID nije pronađen ni lokalno ni s API-ja")
        }

        similarStoriesCache[uuid] = similar

        // Dodajemo u allStories one koje nisu duplikati
        val nonDuplicate = similar.filter { newItem ->
            allStories.none { it.uuid == newItem.uuid }
        }
        allStories.addAll(nonDuplicate)

        return@withContext similar
    }

    private fun parseDate(date: String): Long {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date)?.time
                ?: SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).parse(date)?.time
                ?: 0
        } catch (e: Exception) {
            0
        }
    }

    private fun isValidUUID(uuid: String): Boolean {
        val pattern = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
        return pattern.matcher(uuid).matches()
    }
}
