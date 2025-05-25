import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.data.NewsData
import etf.ri.rma.newsfeedapp.exceptions.InvalidUUIDException
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object NewsDAO {
    private val allStories = mutableListOf<NewsItem>()
    private val categoryCacheTimestamps = mutableMapOf<String, Long>()
    private val categoryCacheStories = mutableMapOf<String, List<NewsItem>>()
    private val similarStoriesCache = mutableMapOf<String, List<NewsItem>>()

    private val validCategories = setOf(
        "general", "science", "sports", "business",
        "health", "entertainment", "tech", "politics", "food", "travel"
    )

    private val newsApi = WebNewsService() // zamijeni sa pravim servisom

    private var initialized = false

    suspend fun getTopStoriesByCategory(category: String): List<NewsItem> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cachedTime = categoryCacheTimestamps[category] ?: 0

        if ((now - cachedTime) < 30_000 && categoryCacheStories.containsKey(category)) {
            return@withContext categoryCacheStories[category]!!
        }

        val fetched = newsApi.fetchTopNewsByCategory(category).take(3)
        val nonDuplicate = fetched.filter { fetchedItem ->
            allStories.none { it.uuid == fetchedItem.uuid }
        }

        allStories.addAll(nonDuplicate)
        categoryCacheStories[category] = fetched
        categoryCacheTimestamps[category] = now
        return@withContext fetched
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
        if (similarStoriesCache.containsKey(uuid)) return@withContext similarStoriesCache[uuid]!!

        val baseNews = allStories.find { it.uuid == uuid } ?: throw InvalidUUIDException("UUID nije pronađen")
        val similar = allStories
            .filter { it.category == baseNews.category && it.uuid != baseNews.uuid }
            .sortedBy {
                kotlin.math.abs(parseDate(it.publishedDate) - parseDate(baseNews.publishedDate))
            }
            .take(2)

        similarStoriesCache[uuid] = similar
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
        val pattern = Pattern.compile("^[a-zA-Z0-9_-]{3,}$")
        return pattern.matcher(uuid).matches()
    }
}