package ru.mirea.tweets.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import ru.mirea.tweets.R
import ru.mirea.tweets.model.SearchState
import ru.mirea.tweets.model.Tweet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    tweets: List<Tweet>,
    searchHistory: List<String>,
    searchState: SearchState,
    isFeedLoading: Boolean = false,
    feedError: String? = null,
    onSearchQueryChange: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onSearchHistoryItemClick: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onRetrySearch: () -> Unit,
    onRetryFeed: () -> Unit = {},
    onCreateTweetClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateTweetClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.feed_create_tweet),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
    }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        TopAppBar(
            title = { Text(stringResource(R.string.feed_title)) },
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        SearchBar(
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
                onSearchQueryChange(it)
            },
            onSearch = { },
            active = isSearchActive,
            onActiveChange = { isSearchActive = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isSearchActive) dimensionResource(R.dimen.padding_none) else dimensionResource(R.dimen.padding_medium))
                .padding(top = dimensionResource(R.dimen.padding_extra_small)),
            placeholder = { Text(stringResource(R.string.feed_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.feed_search_description)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.feed_clear_description),
                        modifier = Modifier.clickable {
                            searchQuery = ""
                            onSearchQueryChange("")
                            isSearchActive = false
                            focusManager.clearFocus()
                        }
                    )
                }
            },
            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                dividerColor = MaterialTheme.colorScheme.outline
            )
        ) {
            if (searchQuery.isEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (searchHistory.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimensionResource(R.dimen.padding_none)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.feed_recent_searches),
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = onClearSearchHistory) {
                                Text(stringResource(R.string.feed_clear_all))
                            }
                        }
                        searchHistory.forEach { historyItem ->
                            ListItem(
                                headlineContent = { Text(historyItem) },
                                leadingContent = { Icon(Icons.Default.Search, contentDescription = null) },
                                modifier = Modifier.clickable {
                                    searchQuery = historyItem
                                    onSearchHistoryItemClick(historyItem)
                                }
                            )
                        }
                    }
                }
            } else {
                when (searchState) {
                    is SearchState.Idle -> {
                        // Ничего не показываем
                    }
                    is SearchState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is SearchState.Success -> {
                        LazyColumn {
                            items(searchState.results) { user ->
                                ListItem(
                                    headlineContent = { Text("@$user") },
                                    modifier = Modifier.clickable {
                                        isSearchActive = false
                                        onUserClick(user)
                                    }
                                )
                            }
                        }
                    }
                    is SearchState.Empty -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(R.dimen.padding_large)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.feed_no_results),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                            Text(
                                text = stringResource(R.string.feed_no_results_message),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is SearchState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(R.dimen.padding_large)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.feed_error),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                            Text(
                                text = stringResource(R.string.feed_error_message),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                            Button(
                                onClick = {
                                    onRetrySearch()
                                }
                            ) {
                                Text(stringResource(R.string.feed_retry_button))
                            }
                        }
                    }
                }
            }
        }

        when {
            isFeedLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            feedError != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.padding_large)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.feed_error),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = feedError,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    Button(
                        onClick = { onRetryFeed() }
                    ) {
                        Text(stringResource(R.string.feed_retry_button))
                    }
                }
            }
            tweets.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.padding_large)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.feed_no_results),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = stringResource(R.string.feed_no_results_message),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.padding_small))
                ) {
                    items(tweets) { tweet ->
                        TweetItem(
                            tweet = tweet,
                            onAuthorClick = { onUserClick(tweet.authorHandle) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
        }
    }
}

@Composable
fun TweetItem(
    tweet: Tweet,
    onAuthorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_medium))
    ) {
        Text(
            text = "@${tweet.authorHandle}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable(onClick = onAuthorClick)
                .padding(bottom = dimensionResource(R.dimen.padding_extra_small))
    )
        Text(
            text = tweet.text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
        )
        Text(
            text = tweet.createdAt,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
