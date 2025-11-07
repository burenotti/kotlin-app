package ru.mirea.tweets.api

import com.google.gson.annotations.SerializedName

data class UserSearchResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("handle")
    val handle: String
)

data class UserListResponse(
    @SerializedName("users")
    val users: List<UserSearchResponse>
)

data class TweetResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("userHandle")
    val userHandle: String,
    @SerializedName("text")
    val text: String,
    @SerializedName("createdAt")
    val createdAt: String
)

data class TweetListResponse(
    @SerializedName("tweets")
    val tweets: List<TweetResponse>,
    @SerializedName("total")
    val total: Int
)

data class ErrorResponse(
    @SerializedName("error")
    val error: String?,
    @SerializedName("message")
    val message: String?
)
