package etf.ri.rma.newsfeedapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [NewsEntity::class, TagEntity::class, NewsTagCrossRef::class],
    version = 2
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun savedNewsDAO(): SavedNewsDAO
}