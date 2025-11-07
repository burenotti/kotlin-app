package ru.mirea.tweets.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface TweetsApiService {
    @GET("/users/search")
    fun searchUsers(@Query("q") query: String): Call<UserListResponse>
}
