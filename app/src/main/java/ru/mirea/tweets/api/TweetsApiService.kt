package ru.mirea.tweets.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TweetsApiService {
    @POST("/auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("/auth/register")
    fun register(@Body request: RegisterRequest): Call<UserInfoResponse>

    @GET("/auth/me")
    fun getCurrentUser(): Call<UserInfoResponse>

    @GET("/users/search")
    fun searchUsers(@Query("q") query: String): Call<UserListResponse>

    @GET("/feed")
    fun getFeed(
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20
    ): Call<TweetListResponse>

    @GET("/tweets/user/{handle}")
    fun getUserTweets(@Path("handle") handle: String): Call<TweetListResponse>

    @GET("/users/{handle}")
    fun getUserProfile(@Path("handle") handle: String): Call<UserProfileResponse>

    @POST("/subscriptions")
    fun subscribeToUser(@Body request: SubscriptionRequest): Call<SubscriptionResponse>

    @HTTP(method = "DELETE", path = "/subscriptions", hasBody = true)
    fun unsubscribeFromUser(@Body request: SubscriptionRequest): Call<Void>
}
