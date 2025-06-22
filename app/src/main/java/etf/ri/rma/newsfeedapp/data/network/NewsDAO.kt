package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.SavedNewsDAO
import etf.ri.rma.newsfeedapp.data.local.toNewsItem
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.data.network.api.toNewsItem
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidUUIDException
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.regex.Pattern

object NewsDAO {
    private val allNews = mutableListOf<NewsItem>()
    private val timestamps = mutableMapOf<String, Long>()
    private val categoryCache = mutableMapOf<String, List<NewsItem>>()
    private val similarCache = mutableMapOf<String, List<NewsItem>>()
    private var initialized = false
    private lateinit var apiService: NewsApiService

    private const val TTL_MS = 30_000L

    private val validApiCategories = setOf(
        "general", "science", "sports", "business",
        "health", "entertainment", "tech", "politics",
        "food", "travel"
    )

    private val categoryMap = mapOf(
        "politika" to "politics",
        "sport" to "sports",
        "nauka/tehnologija" to "science",
        "sve" to "general",
        "kultura" to "entertainment",
        "moda" to "entertainment",
        "biznis" to "business",
        "oglasi" to "general",
        "filter_chip_pol" to "politics",
        "filter_chip_spo" to "sports",
        "filter_chip_sci" to "science",
        "filter_chip_all" to "general",
        "filter_chip_kult" to "entertainment",
        "filter_chip_moda" to "entertainment",
        "filter_chip_biz" to "business",
        "filter_chip_ogl" to "general"
    )

    private fun mapToApi(category: String): String {
        return categoryMap[category.lowercase()] ?: if (validApiCategories.contains(category)) category else "general"
    }

    suspend fun getTopStoriesByCategory(category: String, dao: SavedNewsDAO): List<NewsItem> =
        withContext(Dispatchers.IO) {
            val mapped = mapToApi(category)
            val now = System.currentTimeMillis()
            val last = timestamps[mapped] ?: 0

            if (last != 0L && now - last < TTL_MS && categoryCache.containsKey(mapped)) {
                return@withContext categoryCache[mapped]!!
            }

            val fetched = apiService.getTopNews(mapped).data
                .map { it.toNewsItem() }
                .take(3)
                .map { it.copy(isFeatured = true) }

            for (newsItem in fetched) {
                val saved = dao.saveNews(newsItem)
                if (saved) {
                    try {
                        if (!newsItem.imageUrl.isNullOrBlank()) {
                            val tags = ImageDAO.getTags(newsItem.imageUrl)
                            // PRIMJENA ISPRAVKE: trebaš pozvati dao.findByUUIDWithTags, da možeš dobiti entitet sa id-em za addTags
                            val savedEntityWithTags = dao.findByUUIDWithTags(newsItem.uuid)
                            val newsEntity = savedEntityWithTags?.news
                            if (newsEntity != null) {
                                dao.addTags(tags, newsEntity.id)
                            }
                        }
                    } catch (e: Exception) {
                        // Ignoriši grešku da ne padne app
                    }
                }
            }

            val newOnes = fetched.filterNot { f -> allNews.any { it.uuid == f.uuid } }
            allNews += newOnes
            categoryCache[mapped] = fetched
            timestamps[mapped] = now

            return@withContext fetched
        }

    suspend fun getSimilarStories(uuid: String): List<NewsItem> = withContext(Dispatchers.IO) {
        if (!isValidUuid(uuid)) throw InvalidUUIDException("UUID nije ispravan: $uuid")
        similarCache[uuid]?.let { return@withContext it }

        val fetched = apiService.getSimilar(uuid).data
            .map { it.toNewsItem() }
            .take(2)

        similarCache[uuid] = fetched
        return@withContext fetched
    }

    suspend fun getAllStories(dao: SavedNewsDAO): List<NewsItem> {
        // Ovo vraća List<NewsItem>, nema potrebe za daljim mapiranjem
        return dao.allNews()
    }

    fun setApiService(service: NewsApiService) {
        apiService = service
        allNews.clear()
        timestamps.clear()
        categoryCache.clear()
        similarCache.clear()
        initialized = false
    }

    private fun isValidUuid(uuid: String): Boolean {
        val pattern = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
        return Pattern.matches(pattern, uuid)
    }
}
