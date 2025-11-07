package ru.mirea.tweets.model

sealed class SearchState {
    object Idle : SearchState()
    object Loading : SearchState()
    data class Success(val results: List<String>) : SearchState()
    object Empty : SearchState()
    object Error : SearchState()
}
