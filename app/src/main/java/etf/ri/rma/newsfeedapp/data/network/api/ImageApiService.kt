// etf/ri/rma/newsfeedapp/data/network/api/ImageApiService.kt
package etf.ri.rma.newsfeedapp.data.network.api

import retrofit2.http.GET
import retrofit2.http.Query

private const val IMAGGA_API_KEY = "<tvoj-apikey>"

interface ImageApiService {
    /** ✔ /v2/tags?image_url=…&api_key=… */
    @GET("v2/tags")
    suspend fun getTags(
        @Query("image_url") imageUrl: String,
        @Query("api_key") apiKey: String = IMAGGA_API_KEY
    ): ImaggaTagsDto
}

data class ImaggaTagsDto(val result: ResultDto) {
    data class ResultDto(val tags: List<TagWrapperDto>)
    data class TagWrapperDto(val tag: Map<String, String>)
    fun toList(): List<String> = result.tags.mapNotNull { it.tag["en"] }
}
