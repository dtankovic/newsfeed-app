// etf/ri/rma/newsfeedapp/data/network/api/NewsApiService.kt
package etf.ri.rma.newsfeedapp.data.network.api

import retrofit2.http.GET
import retrofit2.http.Query

// ⚠️  Ubaci stvarni API-key, npr. BuildConfig.NEWS_API_KEY
private const val API_TOKEN = "0dSmrN4wCNeg0kxV0TS96o956GXINX4ATjeyjXUF"

interface NewsApiService {

    /**  ->  https://api.thenewsapi.com/v1/news/top?... */
    @GET("news/top")
    suspend fun getTopNews(
        @Query("categories") categories: String,
        @Query("api_token") apiKey: String = API_TOKEN
    ): TopNewsResponseDto

    /**  ->  https://api.thenewsapi.com/v1/news/similar?... */
    @GET("news/similar")
    suspend fun getSimilar(
        @Query("uuid") uuid: String,
        @Query("api_token") apiKey: String = API_TOKEN
    ): SimilarNewsResponseDto
}
