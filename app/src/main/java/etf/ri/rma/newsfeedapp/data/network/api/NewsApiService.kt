package etf.ri.rma.newsfeedapp.data.network.api

import etf.ri.rma.newsfeedapp.data.network.dto.TopNewsResponse
import etf.ri.rma.newsfeedapp.data.network.dto.SimilarNewsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NewsApiService {
    @GET("top-news")
    suspend fun fetchTopNewsByCategory(
        @Query("categories") category: String,
        @Query("api_token") token: String = API_TOKEN
    ): TopNewsResponse

    @GET("news/similar/{uuid}")
    suspend fun fetchSimilarNews(
        @Path("uuid") uuid: String,
        @Query("api_token") token: String = API_TOKEN
    ): SimilarNewsResponse

    companion object {
        const val API_TOKEN = "test"
    }
}
