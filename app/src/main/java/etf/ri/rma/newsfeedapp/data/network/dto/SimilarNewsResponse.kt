package etf.ri.rma.newsfeedapp.data.network.dto

import com.google.gson.annotations.SerializedName
import etf.ri.rma.newsfeedapp.model.NewsItem

data class SimilarNewsResponse(
    @SerializedName("data")
    val data: List<NewsItem>
)
