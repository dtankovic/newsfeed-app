package etf.ri.rma.newsfeedapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import etf.ri.rma.newsfeedapp.data.local.News
import etf.ri.rma.newsfeedapp.data.local.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.local.NewsWithTags
import etf.ri.rma.newsfeedapp.data.local.TagEntity
import etf.ri.rma.newsfeedapp.data.local.toEntity
import etf.ri.rma.newsfeedapp.data.local.toNewsItem
import etf.ri.rma.newsfeedapp.model.NewsItem

@Dao
interface SavedNewsDAO {

    @Transaction
    @Query("SELECT * FROM News")
    suspend fun allNewsWithTags(): List<NewsWithTags>

    suspend fun allNews(): List<NewsItem> = allNewsWithTags().map { it.toNewsItem() }

    @Transaction
    @Query("SELECT * FROM News WHERE category = :category")
    suspend fun getNewsWithCategoryWithTags(category: String): List<NewsWithTags>

    suspend fun getNewsWithCategory(category: String): List<NewsItem> = getNewsWithCategoryWithTags(category).map { it.toNewsItem() }

    @Transaction
    @Query("SELECT * FROM News WHERE uuid = :uuid LIMIT 1")
    suspend fun findByUUIDWithTags(uuid: String): NewsWithTags?

    suspend fun findByUUID(uuid: String): NewsItem? = findByUUIDWithTags(uuid)?.toNewsItem()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNews(news: News): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewsTagCrossRef(ref: NewsTagCrossRef)

    @Query("SELECT * FROM Tags WHERE value IN (:tags)")
    suspend fun getTagsByValue(tags: List<String>): List<TagEntity>

    @Query("""
        SELECT value FROM Tags
        INNER JOIN NewsTags ON Tags.id = NewsTags.tagId
        WHERE NewsTags.newsId = :newsId
    """)
    suspend fun getTags(newsId: Int): List<String>

    @Transaction
    suspend fun saveNews(news: NewsItem): Boolean {
        if (findByUUID(news.uuid) != null) return false
        val id = insertNews(news.toEntity())
        return id > 0
    }

    @Transaction
    suspend fun addTags(tags: List<String>, newsId: Int): Int {
        var addedCount = 0
        for (tag in tags) {
            var tagId = insertTag(TagEntity(value = tag))
            if (tagId == -1L) {
                val existing = getTagsByValue(listOf(tag)).firstOrNull()
                tagId = existing?.id?.toLong() ?: continue
            }
            insertNewsTagCrossRef(NewsTagCrossRef(newsId = newsId, tagId = tagId.toInt()))
            if (tagId > 0) addedCount++
        }
        return addedCount
    }

    @Transaction
    @Query("""
        SELECT * FROM News
        WHERE id IN (
            SELECT newsId FROM NewsTags
            WHERE tagId IN (
                SELECT id FROM Tags WHERE value IN (:tags)
            )
        )
        ORDER BY publishedDate DESC
        LIMIT 5
    """)
    suspend fun getSimilarNewsWithTags(tags: List<String>): List<NewsWithTags>

    suspend fun getSimilarNews(tags: List<String>): List<NewsItem> = getSimilarNewsWithTags(tags).map { it.toNewsItem() }

    @Query("SELECT * FROM Tags")
    suspend fun getAllTags(): List<TagEntity>
}
