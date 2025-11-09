package ru.mirea.tweets.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import ru.mirea.tweets.R
import ru.mirea.tweets.TweetsApplication
import ru.mirea.tweets.api.UserInfoResponse
import ru.mirea.tweets.ui.theme.SwitchThumbUnchecked
import ru.mirea.tweets.ui.theme.SwitchTrackUnchecked

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    user: UserInfoResponse?,
    isLoading: Boolean,
    isError: Boolean,
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TweetsApplication
    var darkThemeEnabled by remember { mutableStateOf(app.darkTheme) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.settings_title)) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.settings_back)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                        Text(stringResource(R.string.settings_loading))
                    }
                }
            }

            isError -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.settings_error),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            user != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.padding_medium))
                ) {
                    // Profile Section
                    Text(
                        text = stringResource(R.string.settings_profile_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.padding_medium)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(R.dimen.padding_small)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                        ) {
                            Text(
                                text = stringResource(R.string.settings_handle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "@${user.handle}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
                            )

                            Text(
                                text = stringResource(R.string.settings_email),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    // Appearance Section
                    Text(
                        text = stringResource(R.string.settings_appearance_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = dimensionResource(R.dimen.padding_medium)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(R.dimen.padding_small)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.padding_medium)),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.settings_dark_theme),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Switch(
                                checked = darkThemeEnabled,
                                onCheckedChange = { checked ->
                                    darkThemeEnabled = checked
                                    onThemeChange(checked)
                                },
                                colors = SwitchDefaults.colors(
                                    uncheckedThumbColor = SwitchThumbUnchecked,
                                    uncheckedTrackColor = SwitchTrackUnchecked,
                                    uncheckedBorderColor = SwitchTrackUnchecked
                                )
                            )
                        }
                    }

                }
            }
            // Actions Section
        }
        Text(
            text = stringResource(R.string.settings_actions_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
        )

        Button(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text(stringResource(R.string.settings_logout))
        }
    }
}
