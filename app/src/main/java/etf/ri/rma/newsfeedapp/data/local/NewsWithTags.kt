package etf.ri.rma.newsfeedapp.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class NewsWithTags(
    @Embedded val news: News,
    @Relation(
        parentColumn = "id",       // id iz News entiteta
        entityColumn = "id",       // id iz TagEntity
        associateBy = Junction(
            value = NewsTagCrossRef::class,
            parentColumn = "newsId",  // kolona u NewsTagCrossRef koja pokazuje na News.id
            entityColumn = "tagId"    // kolona u NewsTagCrossRef koja pokazuje na TagEntity.id
        )
    )
    val tags: List<TagEntity>
)

