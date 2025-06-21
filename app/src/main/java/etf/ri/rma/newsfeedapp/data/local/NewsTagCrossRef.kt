package etf.ri.rma.newsfeedapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import etf.ri.rma.newsfeedapp.model.News

@Entity(
    primaryKeys = ["newsId", "tagId"],
    tableName = "NewsTags",
    foreignKeys = [
        ForeignKey(entity = News::class, parentColumns = ["id"], childColumns = ["newsId"]),
        ForeignKey(entity = TagEntity::class, parentColumns = ["id"], childColumns = ["tagId"])
    ],
    indices = [Index("newsId"), Index("tagId")]
)
data class NewsTagCrossRef(
    val newsId: Int,
    val tagId: Int
)