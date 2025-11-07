package ru.mirea.tweets.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import ru.mirea.tweets.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTweetScreen(
    onBackClick: () -> Unit,
    onTweetCreated: () -> Unit
) {
    var tweetText by remember { mutableStateOf("") }
    val maxTweetLength = 280

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.create_tweet_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.create_tweet_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    Button(
                        onClick = {
                            // Mock: just navigate back
                            onTweetCreated()
                        },
                        enabled = tweetText.isNotBlank() && tweetText.length <= maxTweetLength,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.padding(end = dimensionResource(R.dimen.padding_small))
                    ) {
                        Text(stringResource(R.string.create_tweet_post))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            OutlinedTextField(
                value = tweetText,
                onValueChange = { if (it.length <= maxTweetLength) tweetText = it },
                placeholder = { Text(stringResource(R.string.create_tweet_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textStyle = MaterialTheme.typography.bodyLarge,
                maxLines = Int.MAX_VALUE
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Text(
                text = stringResource(R.string.create_tweet_character_count, tweetText.length, maxTweetLength),
                style = MaterialTheme.typography.bodySmall,
                color = if (tweetText.length > maxTweetLength) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
