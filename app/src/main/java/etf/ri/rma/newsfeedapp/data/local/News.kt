package etf.ri.rma.newsfeedapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "News")
data class News(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val uuid: String,
    val title: String,
    val snippet: String,
    val category: String,
    val imageUrl: String?,
    val isFeatured: Boolean,
    val source: String,
    val publishedDate: String
)
