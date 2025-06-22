package etf.ri.rma.newsfeedapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import etf.ri.rma.newsfeedapp.data.local.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.local.TagEntity
import etf.ri.rma.newsfeedapp.data.local.News

@Database(
    entities = [News::class, TagEntity::class, NewsTagCrossRef::class],
    version = 2
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun savedNewsDAO(): SavedNewsDAO
}
