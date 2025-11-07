package ru.mirea.tweets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import ru.mirea.tweets.R
import ru.mirea.tweets.model.Tweet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    tweets: List<Tweet>,
    searchHistory: List<String>,
    searchResults: List<String>,
    onSearchQueryChange: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onSearchHistoryItemClick: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onCreateTweetClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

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
                LazyColumn {
                    items(searchResults) { user ->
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
        }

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
