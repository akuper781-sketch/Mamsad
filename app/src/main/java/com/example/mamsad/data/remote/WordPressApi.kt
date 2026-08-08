package com.example.mamsad.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class WpPostTitle(
    val rendered: String? = null
)

data class WpPostContent(
    val rendered: String? = null
)

data class WpPostExcerpt(
    val rendered: String? = null
)

data class WpPost(
    val id: Long,
    val date: String? = null,
    val link: String? = null,
    val title: WpPostTitle? = null,
    val content: WpPostContent? = null,
    val excerpt: WpPostExcerpt? = null
)

interface WordPressApiService {
    @GET("wp-json/wp/v2/posts")
    suspend fun getPosts(
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null
    ): List<WpPost>
}
