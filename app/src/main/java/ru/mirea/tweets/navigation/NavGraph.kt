package ru.mirea.tweets.navigation

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.mirea.tweets.R
import ru.mirea.tweets.api.RetrofitInstance
import ru.mirea.tweets.api.UserListResponse
import ru.mirea.tweets.api.LoginRequest
import ru.mirea.tweets.api.LoginResponse
import ru.mirea.tweets.api.RegisterRequest
import ru.mirea.tweets.api.UserInfoResponse
import ru.mirea.tweets.api.TweetListResponse
import ru.mirea.tweets.api.UserProfileResponse
import ru.mirea.tweets.api.SubscriptionRequest
import ru.mirea.tweets.api.SubscriptionResponse
import ru.mirea.tweets.auth.TokenManager
import ru.mirea.tweets.model.SearchState
import ru.mirea.tweets.model.Tweet
import ru.mirea.tweets.model.User
import ru.mirea.tweets.ui.screens.*
import ru.mirea.tweets.utils.SharedPreferencesManager

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Feed : Screen("feed")
    object CreateTweet : Screen("create_tweet")
    object Settings : Screen("settings")
    object Profile : Screen("profile/{userHandle}") {
        fun createRoute(userHandle: String) = "profile/$userHandle"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route,
    onThemeChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val preferencesManager = remember { SharedPreferencesManager(context) }
    val tokenManager = remember { TokenManager(context) }

    // Загружаем историю поиска из SharedPreferences
    var searchHistory by remember { mutableStateOf(preferencesManager.getSearchHistory()) }
    var searchState by remember { mutableStateOf<SearchState>(SearchState.Idle) }
    var followingMap by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var lastSearchQuery by remember { mutableStateOf("") }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val context = LocalContext.current
            var handle by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }
            var errorMessage by remember { mutableStateOf<String?>(null) }

            LoginScreen(
                handle = handle,
                password = password,
                onHandleChange = { handle = it },
                onPasswordChange = { password = it },
                onLoginClick = {
                    isLoading = true
                    errorMessage = null
                    RetrofitInstance.apiService.login(LoginRequest(handle, password))
                        .enqueue(object : Callback<LoginResponse> {
                            override fun onResponse(
                                call: Call<LoginResponse>,
                                response: Response<LoginResponse>
                            ) {
                                isLoading = false
                                if (response.isSuccessful && response.body() != null) {
                                    val token = response.body()!!.token
                                    tokenManager.saveToken(token)
                                    Log.d("LOGIN", "Login successful, token: $token")
                                    navController.navigate(Screen.Feed.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                } else {
                                    errorMessage = context.getString(R.string.login_error_invalid)
                                    Log.e("LOGIN", "Login failed: ${response.code()}")
                                }
                            }

                            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                                isLoading = false
                                errorMessage = context.getString(R.string.login_error_connection)
                                Log.e("LOGIN", "Login error", t)
                            }
                        })
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                },
                isLoading = isLoading,
                errorMessage = errorMessage
            )
        }

        composable(Screen.Register.route) {
            val context = LocalContext.current
            var email by remember { mutableStateOf("") }
            var handle by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }
            var errorMessage by remember { mutableStateOf<String?>(null) }

            RegisterScreen(
                email = email,
                handle = handle,
                password = password,
                onEmailChange = { email = it },
                onHandleChange = { handle = it },
                onPasswordChange = { password = it },
                onRegisterClick = {
                    isLoading = true
                    errorMessage = null
                    RetrofitInstance.apiService.register(RegisterRequest(handle, email, password))
                        .enqueue(object : Callback<UserInfoResponse> {
                            override fun onResponse(
                                call: Call<UserInfoResponse>,
                                response: Response<UserInfoResponse>
                            ) {
                                isLoading = false
                                if (response.isSuccessful && response.body() != null) {
                                    Log.d("REGISTER", "Registration successful for user: ${response.body()!!.handle}")
                                    // После успешной регистрации возвращаемся на экран логина
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Register.route) { inclusive = true }
                                    }
                                } else {
                                    errorMessage = context.getString(R.string.register_error_failed)
                                    Log.e("REGISTER", "Registration failed: ${response.code()}")
                                }
                            }

                            override fun onFailure(call: Call<UserInfoResponse>, t: Throwable) {
                                isLoading = false
                                errorMessage = context.getString(R.string.register_error_connection)
                                Log.e("REGISTER", "Registration error", t)
                            }
                        })
                },
                onBackToLoginClick = {
                    navController.popBackStack()
                },
                isLoading = isLoading,
                errorMessage = errorMessage
            )
        }

        composable(Screen.Feed.route) {
            val context = LocalContext.current
            val handler = remember { Handler(Looper.getMainLooper()) }
            val searchRunnable = remember { mutableStateOf<Runnable?>(null) }
            var tweets by remember { mutableStateOf<List<Tweet>>(emptyList()) }
            var isFeedLoading by remember { mutableStateOf(true) }
            var feedError by remember { mutableStateOf<String?>(null) }

            fun loadFeed() {
                isFeedLoading = true
                feedError = null
                RetrofitInstance.apiService.getFeed()
                    .enqueue(object : Callback<TweetListResponse> {
                        override fun onResponse(
                            call: Call<TweetListResponse>,
                            response: Response<TweetListResponse>
                        ) {
                            isFeedLoading = false
                            if (response.isSuccessful && response.body() != null) {
                                val tweetResponses = response.body()!!.tweets
                                tweets = tweetResponses.map { tweetResponse ->
                                    Tweet(
                                        id = tweetResponse.id.toString(),
                                        authorHandle = tweetResponse.userHandle,
                                        text = tweetResponse.text,
                                        createdAt = tweetResponse.createdAt
                                    )
                                }
                                Log.d("FEED", "Loaded ${tweets.size} tweets")
                            } else {
                                feedError = context.getString(R.string.feed_error)
                                Log.e("FEED", "Failed to load feed: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<TweetListResponse>, t: Throwable) {
                            isFeedLoading = false
                            feedError = context.getString(R.string.feed_error)
                            Log.e("FEED", "Failed to load feed", t)
                        }
                    })
            }

            // Загружаем твиты при создании экрана
            LaunchedEffect(Unit) {
                loadFeed()
            }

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

            fun searchDebounce(query: String) {
                // Удаляем предыдущую задачу
                searchRunnable.value?.let { handler.removeCallbacks(it) }

                // Создаем новую задачу
                val newRunnable = Runnable {
                    performSearch(query)
                }
                searchRunnable.value = newRunnable

                // Запускаем с задержкой 2 секунды
                handler.postDelayed(newRunnable, 2000L)
            }

            DisposableEffect(Unit) {
                onDispose {
                    // Очищаем все отложенные задачи при выходе с экрана
                    searchRunnable.value?.let { handler.removeCallbacks(it) }
                }
            }

            FeedScreen(
                tweets = tweets,
                searchHistory = searchHistory,
                searchState = searchState,
                isFeedLoading = isFeedLoading,
                feedError = feedError,
                onSearchQueryChange = { query ->
                    searchDebounce(query)
                },
                onUserClick = { userHandle ->
                    if (searchHistory.isEmpty() || searchHistory.first() != userHandle) {
                        searchHistory = listOf(userHandle) + searchHistory.filter { it != userHandle }
                        if (searchHistory.size > 10) {
                            searchHistory = searchHistory.take(10)
                        }
                        // Сохраняем историю в SharedPreferences
                        preferencesManager.saveSearchHistory(searchHistory)
                    }
                    navController.navigate(Screen.Profile.createRoute(userHandle))
                },
                onSearchHistoryItemClick = { userHandle ->
                    navController.navigate(Screen.Profile.createRoute(userHandle))
                },
                onClearSearchHistory = {
                    searchHistory = emptyList()
                    // Очищаем историю в SharedPreferences
                    preferencesManager.clearSearchHistory()
                },
                onRetrySearch = {
                    performSearch(lastSearchQuery)
                },
                onRetryFeed = {
                    loadFeed()
                },
                onCreateTweetClick = {
                    navController.navigate(Screen.CreateTweet.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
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

        composable(Screen.Settings.route) {
            var currentUser by remember { mutableStateOf<UserInfoResponse?>(null) }
            var isLoading by remember { mutableStateOf(true) }
            var isError by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                RetrofitInstance.apiService.getCurrentUser()
                    .enqueue(object : Callback<UserInfoResponse> {
                        override fun onResponse(
                            call: Call<UserInfoResponse>,
                            response: Response<UserInfoResponse>
                        ) {
                            isLoading = false
                            if (response.isSuccessful) {
                                currentUser = response.body()
                            } else {
                                isError = true
                                Log.e("SETTINGS", "Error: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<UserInfoResponse>, t: Throwable) {
                            isLoading = false
                            isError = true
                            Log.e("SETTINGS", "Failed to get current user", t)
                        }
                    })
            }

            SettingsScreen(
                user = currentUser,
                isLoading = isLoading,
                isError = isError,
                onBackClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    // Очищаем токен
                    tokenManager.clearToken()
                    Log.d("LOGOUT", "Token cleared, redirecting to login")
                    // Переходим на экран логина
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Feed.route) { inclusive = true }
                    }
                },
                onThemeChange = onThemeChange
            )
        }

        composable(
            route = Screen.Profile.route,
            arguments = listOf(
                navArgument("userHandle") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userHandle = backStackEntry.arguments?.getString("userHandle") ?: ""
            var user by remember { mutableStateOf<User?>(null) }
            var userTweets by remember { mutableStateOf<List<Tweet>>(emptyList()) }
            var isFollowing by remember { mutableStateOf(false) }
            var isLoadingProfile by remember { mutableStateOf(true) }
            var isLoadingTweets by remember { mutableStateOf(true) }

            // Загружаем профиль пользователя
            LaunchedEffect(userHandle) {
                RetrofitInstance.apiService.getUserProfile(userHandle)
                    .enqueue(object : Callback<UserProfileResponse> {
                        override fun onResponse(
                            call: Call<UserProfileResponse>,
                            response: Response<UserProfileResponse>
                        ) {
                            isLoadingProfile = false
                            if (response.isSuccessful && response.body() != null) {
                                val profile = response.body()!!
                                user = User(
                                    id = "user_${profile.handle}",
                                    handle = profile.handle,
                                    email = "${profile.handle}@example.com",
                                    registrationDate = profile.createdAt
                                )
                                isFollowing = profile.isSubscribed
                                Log.d("PROFILE", "Loaded profile for ${profile.handle}, subscribed: ${profile.isSubscribed}")
                            } else {
                                Log.e("PROFILE", "Failed to load profile: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<UserProfileResponse>, t: Throwable) {
                            isLoadingProfile = false
                            Log.e("PROFILE", "Failed to load profile", t)
                        }
                    })
            }

            // Загружаем твиты пользователя
            LaunchedEffect(userHandle) {
                RetrofitInstance.apiService.getUserTweets(userHandle)
                    .enqueue(object : Callback<TweetListResponse> {
                        override fun onResponse(
                            call: Call<TweetListResponse>,
                            response: Response<TweetListResponse>
                        ) {
                            isLoadingTweets = false
                            if (response.isSuccessful && response.body() != null) {
                                val tweetResponses = response.body()!!.tweets
                                userTweets = tweetResponses.map { tweetResponse ->
                                    Tweet(
                                        id = tweetResponse.id.toString(),
                                        authorHandle = tweetResponse.userHandle,
                                        text = tweetResponse.text,
                                        createdAt = tweetResponse.createdAt
                                    )
                                }
                                Log.d("PROFILE", "Loaded ${userTweets.size} tweets for $userHandle")
                            } else {
                                Log.e("PROFILE", "Failed to load tweets: ${response.code()}")
                            }
                        }

                        override fun onFailure(call: Call<TweetListResponse>, t: Throwable) {
                            isLoadingTweets = false
                            Log.e("PROFILE", "Failed to load tweets", t)
                        }
                    })
            }

            // Отображаем ProfileScreen только когда профиль загружен
            if (isLoadingProfile) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (user != null) {
                ProfileScreen(
                    user = user!!,
                    userTweets = userTweets,
                    isFollowing = isFollowing,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFollowClick = {
                        val newFollowingState = !isFollowing
                        if (newFollowingState) {
                            // Подписываемся
                            RetrofitInstance.apiService.subscribeToUser(SubscriptionRequest(userHandle))
                                .enqueue(object : Callback<SubscriptionResponse> {
                                    override fun onResponse(
                                        call: Call<SubscriptionResponse>,
                                        response: Response<SubscriptionResponse>
                                    ) {
                                        if (response.isSuccessful) {
                                            isFollowing = true
                                            Log.d("PROFILE", "Successfully subscribed to $userHandle")
                                        } else {
                                            Log.e("PROFILE", "Failed to subscribe: ${response.code()}")
                                        }
                                    }

                                    override fun onFailure(call: Call<SubscriptionResponse>, t: Throwable) {
                                        Log.e("PROFILE", "Failed to subscribe", t)
                                    }
                                })
                        } else {
                            // Отписываемся
                            RetrofitInstance.apiService.unsubscribeFromUser(SubscriptionRequest(userHandle))
                                .enqueue(object : Callback<Void> {
                                    override fun onResponse(
                                        call: Call<Void>,
                                        response: Response<Void>
                                    ) {
                                        if (response.isSuccessful) {
                                            isFollowing = false
                                            Log.d("PROFILE", "Successfully unsubscribed from $userHandle")
                                        } else {
                                            Log.e("PROFILE", "Failed to unsubscribe: ${response.code()}")
                                        }
                                    }

                                    override fun onFailure(call: Call<Void>, t: Throwable) {
                                        Log.e("PROFILE", "Failed to unsubscribe", t)
                                    }
                                })
                        }
                    }
                )
            }
        }
    }
}
