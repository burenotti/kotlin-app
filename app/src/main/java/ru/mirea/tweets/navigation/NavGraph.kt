package ru.mirea.tweets.navigation

import android.util.Log
import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mirea.tweets.api.RetrofitInstance
import ru.mirea.tweets.api.UserListResponse
import ru.mirea.tweets.model.SearchState
import ru.mirea.tweets.model.Tweet
import ru.mirea.tweets.model.User
import ru.mirea.tweets.ui.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Feed : Screen("feed")
    object CreateTweet : Screen("create_tweet")
    object Profile : Screen("profile/{userHandle}") {
        fun createRoute(userHandle: String) = "profile/$userHandle"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    // Mock data
    val mockTweets = remember {
        listOf(
            Tweet("1", "john_doe", "Just finished my first Android app! Excited to share it with everyone.", "2024-01-15 10:30"),
            Tweet("2", "jane_smith", "Loving the new Jetpack Compose features. Material 3 is amazing!", "2024-01-15 09:15"),
            Tweet("3", "dev_master", "Working on a new project. Any tips for optimizing RecyclerView performance?", "2024-01-14 22:45"),
            Tweet("4", "tech_guru", "Coffee and coding. Perfect morning combination.", "2024-01-14 08:00"),
            Tweet("5", "john_doe", "Learning Kotlin coroutines. The async/await pattern is really elegant.", "2024-01-13 16:20")
        )
    }

    val mockUsers = remember {
        listOf("john_doe", "jane_smith", "dev_master", "tech_guru", "android_dev", "kotlin_lover")
    }

    var searchHistory by remember { mutableStateOf(listOf<String>()) }
    var searchState by remember { mutableStateOf<SearchState>(SearchState.Idle) }
    var followingMap by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var lastSearchQuery by remember { mutableStateOf("") }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterClick = {
                    navController.navigate(Screen.Feed.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Feed.route) {
            fun performSearch(query: String) {
                lastSearchQuery = query
                if (query.isEmpty()) {
                    searchState = SearchState.Idle
                } else {
                    searchState = SearchState.Loading
                    // Выполняем поиск через API
                    RetrofitInstance.apiService.searchUsers(query)
                        .enqueue(object : Callback<UserListResponse> {
                            override fun onResponse(
                                call: Call<UserListResponse>,
                                response: Response<UserListResponse>
                            ) {
                                if (response.isSuccessful) {
                                    val users = response.body()?.users ?: emptyList()
                                    searchState = if (users.isEmpty()) {
                                        SearchState.Empty
                                    } else {
                                        SearchState.Success(users.map { it.handle })
                                    }
                                    Log.d("SEARCH_API", "Found ${users.size} users")
                                } else {
                                    Log.e("SEARCH_API", "Error: ${response.code()}")
                                    searchState = SearchState.Error
                                }
                            }

                            override fun onFailure(call: Call<UserListResponse>, t: Throwable) {
                                Log.e("SEARCH_API", "Failed to search users", t)
                                searchState = SearchState.Error
                            }
                        })
                }
            }

            FeedScreen(
                tweets = mockTweets,
                searchHistory = searchHistory,
                searchState = searchState,
                onSearchQueryChange = { query ->
                    performSearch(query)
                },
                onUserClick = { userHandle ->
                    if (searchHistory.isEmpty() || searchHistory.first() != userHandle) {
                        searchHistory = listOf(userHandle) + searchHistory.filter { it != userHandle }
                        if (searchHistory.size > 10) {
                            searchHistory = searchHistory.take(10)
                        }
                    }
                    navController.navigate(Screen.Profile.createRoute(userHandle))
                },
                onSearchHistoryItemClick = { userHandle ->
                    navController.navigate(Screen.Profile.createRoute(userHandle))
                },
                onClearSearchHistory = {
                    searchHistory = emptyList()
                },
                onRetrySearch = {
                    performSearch(lastSearchQuery)
                },
                onCreateTweetClick = {
                    navController.navigate(Screen.CreateTweet.route)
                }
            )
        }

        composable(Screen.CreateTweet.route) {
            CreateTweetScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onTweetCreated = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Profile.route,
            arguments = listOf(
                navArgument("userHandle") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userHandle = backStackEntry.arguments?.getString("userHandle") ?: ""
            val user = User(
                id = "user_$userHandle",
                handle = userHandle,
                email = "$userHandle@example.com",
                registrationDate = "2024-01-01"
            )
            val userTweets = mockTweets.filter { it.authorHandle == userHandle }
            val isFollowing = followingMap[userHandle] ?: false

            ProfileScreen(
                user = user,
                userTweets = userTweets,
                isFollowing = isFollowing,
                onBackClick = {
                    navController.popBackStack()
                },
                onFollowClick = {
                    followingMap = followingMap.toMutableMap().apply {
                        put(userHandle, !isFollowing)
                    }
                }
            )
        }
    }
}
