// File: etf/ri/rma/newsfeedapp/data/NewsDAO.kt
package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.data.network.api.toNewsItem
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidUUIDException
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.regex.Pattern

object NewsDAO {

    /* ------------------ Privatni cache & state ------------------ */
    private val allStories = mutableListOf<NewsItem>()
    private val categoryCacheTimestamps = mutableMapOf<String, Long>()
    private val categoryCacheStories = mutableMapOf<String, List<NewsItem>>()
    private val similarStoriesCache = mutableMapOf<String, List<NewsItem>>()
    private var initialized = false
    private lateinit var apiService: NewsApiService

    private const val CACHE_TTL_MS = 30_000L    // 30 s

    /* ------------------ KATEGORIJE ------------------ */

    /** Dozvoljene vrijednosti na API-ju */
    private val apiCategories = setOf(
        "general", "science", "sports", "business",
        "health", "entertainment", "tech", "politics",
        "food", "travel"
    )

    /** Mapa: naziv/chip-id na UI-u  →  eng. naziv za API */
    private val categoryMap = mapOf(
        // UI string-ovi
        "politika" to "politics",
        "sport" to "sports",
        "nauka/tehnologija" to "science",   // može i "tech" – odaberi po želji
        "sve" to "general",
        "kultura" to "entertainment",
        "moda" to "entertainment",
        "biznis" to "business",
        "oglasi" to "general",

        // Chip ID-evi iz xml-a
        "filter_chip_pol"  to "politics",
        "filter_chip_spo"  to "sports",
        "filter_chip_sci"  to "science",
        "filter_chip_all"  to "general",
        "filter_chip_kult" to "entertainment",
        "filter_chip_moda" to "entertainment",
        "filter_chip_biz"  to "business",
        "filter_chip_ogl"  to "general"
    )

    /**
     * Pretvara ono što stiže iz UI-a (`category`) u validnu
     * vrijednost koju API razumije.
     */
    private fun mapToApiCategory(category: String): String =
        categoryMap[category.lowercase()]                // mapiraj ako postoji
            ?: if (apiCategories.contains(category))      // možda je već OK
                category
            else
                "general"                                // fallback

    /* ------------------ JAVNE METODE ------------------ */

    /**
     * Vraća 3 *featured* vijesti za traženu kategoriju,
     * keširane 30 s po API kategoriji.
     */
    suspend fun getTopStoriesByCategory(category: String): List<NewsItem> =
        withContext(Dispatchers.IO) {
            val apiCategory = mapToApiCategory(category)
            val now = System.currentTimeMillis()
            val last = categoryCacheTimestamps[apiCategory] ?: 0

            if (last != 0L && now - last < CACHE_TTL_MS && categoryCacheStories.containsKey(apiCategory))
            {
                return@withContext categoryCacheStories[apiCategory]!!
            }

            val fetched = apiService.getTopNews(apiCategory).data
                .map { it.toNewsItem() }
                .take(3)
                .map { it.copy(isFeatured = true) }

            /* dodaj u globalnu listu ako nema duplikata */
            val newOnes = fetched.filter { f -> allStories.none { it.uuid == f.uuid } }
            allStories += newOnes

            /* sačuvaj u cache */
            categoryCacheStories[apiCategory] = fetched
            categoryCacheTimestamps[apiCategory] = now

            return@withContext fetched
        }

    /**
     * Vraća 2 slične vijesti; keš po UUID-u.
     */
    suspend fun getSimilarStories(uuid: String): List<NewsItem> =
        withContext(Dispatchers.IO) {
            if (!isValidUUID(uuid)) throw InvalidUUIDException("UUID nije ispravan: $uuid")
            similarStoriesCache[uuid]?.let { return@withContext it }

            val fetched = apiService.getSimilar(uuid).data
                .map { it.toNewsItem() }
                .take(2)

            similarStoriesCache[uuid] = fetched
            return@withContext fetched
        }

    /**
     * Sve vijesti prikupljene tokom jednog pokretanja aplikacije.
     */
    fun getAllStories(): List<NewsItem> {
        if (!initialized) {
            allStories.clear()
            allStories.addAll(NewsData.getAllNews())  // početne vijesti
            initialized = true
        }
        return allStories
    }

    /* ------------------ Pomoćne ------------------ */

    fun setApiService(apiService: NewsApiService) {
        this.apiService = apiService

        // Resetuj cache – bitno za testove koji koriste MockWebServer
        allStories.clear()
        categoryCacheTimestamps.clear()
        categoryCacheStories.clear()
        similarStoriesCache.clear()
        initialized = false
    }

    private fun isValidUUID(uuid: String): Boolean {
        val regex = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
        return Pattern.matches(regex, uuid)
    }
}
