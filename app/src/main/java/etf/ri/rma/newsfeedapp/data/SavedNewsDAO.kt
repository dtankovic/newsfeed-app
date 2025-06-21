package etf.ri.rma.newsfeedapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import etf.ri.rma.newsfeedapp.model.News
import etf.ri.rma.newsfeedapp.data.local.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.local.NewsWithTags
import etf.ri.rma.newsfeedapp.data.local.TagEntity
@Dao
interface SavedNewsDAO {
    @Transaction
    @Query("SELECT * FROM News")
    suspend fun allNews(): List<NewsWithTags>

    @Transaction
    @Query("SELECT * FROM News WHERE category = :category")
    suspend fun getNewsWithCategory(category: String): List<NewsWithTags>

    @Transaction
    @Query("SELECT * FROM News WHERE uuid = :uuid LIMIT 1")
    suspend fun findByUUID(uuid: String): NewsWithTags?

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
    suspend fun saveNews(news: News): Boolean {
        if (findByUUID(news.uuid) != null) return false
        val id = insertNews(news)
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
""")
    suspend fun getSimilarNews(tags: List<String>): List<News>

    @Query("SELECT * FROM Tags")
    suspend fun getAllTags(): List<TagEntity>
}
