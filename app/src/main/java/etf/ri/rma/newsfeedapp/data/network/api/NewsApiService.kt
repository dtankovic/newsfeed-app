package etf.ri.rma.newsfeedapp.data.network.api

import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    companion object {
        private const val API_TOKEN = "0dSmrN4wCNeg0kxV0TS96o956GXINX4ATjeyjXUF"
    }

    @GET("news/top")
    suspend fun getTopNews(
        @Query("categories") categories: String,
        @Query("api_token") apiKey: String = API_TOKEN
    ): TopNewsResponseDto

    @GET("news/similar")
    suspend fun getSimilar(
        @Query("uuid") uuid: String,
        @Query("api_token") apiKey: String = API_TOKEN
    ): SimilarNewsResponseDto
}