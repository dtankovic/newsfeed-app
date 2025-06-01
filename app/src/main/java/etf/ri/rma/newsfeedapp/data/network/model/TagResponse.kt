package etf.ri.rma.newsfeedapp.data.network.model

import com.google.gson.annotations.SerializedName

// 1. Root objekat JSON-a:
data class TagResponse(
    @SerializedName("result")
    val result: TagResult
) {
    // iz `result.tags`, izvući ćemo samo niz stringova (engleske tagove)
    val tags: List<String>
        get() = result.tags.map { it.tag.en }
}

// 2. `result` ima polje `tags`:
data class TagResult(
    @SerializedName("tags")
    val tags: List<TagItem>
)

// 3. Svaki TagItem ima inner objekt `tag: { "en": "..." }`
data class TagItem(
    @SerializedName("tag")
    val tag: TagInner
)

// 4. `tag` sadrži property `en` (naziv taga na engleskom)
data class TagInner(
    @SerializedName("en")
    val en: String
)
