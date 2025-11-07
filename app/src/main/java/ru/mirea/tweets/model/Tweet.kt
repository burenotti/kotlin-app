package ru.mirea.tweets.model

data class Tweet(
    val id: String,
    val authorHandle: String,
    val text: String,
    val createdAt: String
)
