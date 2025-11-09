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

// Auth Models
data class LoginRequest(
    @SerializedName("handle")
    val handle: String,
    @SerializedName("password")
    val password: String
)

data class LoginResponse(
    @SerializedName("token")
    val token: String
)

data class RegisterRequest(
    @SerializedName("handle")
    val handle: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class UserInfoResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("handle")
    val handle: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("createdAt")
    val createdAt: String
)

data class UserProfileResponse(
    @SerializedName("handle")
    val handle: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("isSubscribed")
    val isSubscribed: Boolean
)

data class SubscriptionRequest(
    @SerializedName("handle")
    val handle: String
)

data class SubscriptionResponse(
    @SerializedName("subscriberId")
    val subscriberId: Int,
    @SerializedName("subscribedToId")
    val subscribedToId: Int,
    @SerializedName("subscribedToHandle")
    val subscribedToHandle: String,
    @SerializedName("createdAt")
    val createdAt: String
)
