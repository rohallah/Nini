package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.model.TrackWithFavorite
import com.example.ui.components.CategoryCompactCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TrackItemCard
import com.example.ui.components.formatFileSizeMb
import com.example.ui.state.MainUiState

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onCategoryClick: (String) -> Unit,
    onBrowseLibraryClick: () -> Unit,
    onOpenSearchClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenDownloadsClick: () -> Unit,
    onOpenSleepTimerClick: () -> Unit,
    onPlayTrackClick: (TrackWithFavorite) -> Unit,
    onDownloadTrackClick: (TrackWithFavorite) -> Unit,
    onFavoriteTrackClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                HomeTopHeader(
                    onSearchClick = onOpenSearchClick,
                    onSettingsClick = onOpenSettingsClick
                )
            }

            item {
                SleepingBabyHeroBanner(
                    sleepTimerRemainingSeconds = uiState.player.sleepTimerRemainingSeconds,
                    onBrowseClick = onBrowseLibraryClick,
                    onTimerClick = onOpenSleepTimerClick
                )
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_categories),
                    actionLabel = stringResource(R.string.see_all),
                    onActionClick = onBrowseLibraryClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { category ->
                        CategoryCompactCard(
                            category = category,
                            onClick = { onCategoryClick(category.id) },
                            modifier = Modifier.width(156.dp)
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_recent),
                    actionLabel = if (uiState.recentTracks.isNotEmpty()) stringResource(R.string.see_all) else null,
                    onActionClick = onBrowseLibraryClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.recentTracks.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.empty_recent_title),
                        description = stringResource(R.string.empty_recent_desc),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        uiState.recentTracks.take(4).forEach { track ->
                            TrackItemCard(
                                item = track,
                                isActiveTrack = uiState.player.currentTrack?.track?.id == track.track.id,
                                isPlaying = uiState.player.isPlaying,
                                onPlayClick = { onPlayTrackClick(track) },
                                onDownloadClick = { onDownloadTrackClick(track) },
                                onFavoriteClick = { onFavoriteTrackClick(track.track.id) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.section_popular),
                    actionLabel = stringResource(R.string.see_all),
                    onActionClick = onBrowseLibraryClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.popularTracks.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Star,
                        title = stringResource(R.string.empty_popular_title),
                        description = stringResource(R.string.empty_popular_desc),
                        actionLabel = stringResource(R.string.hero_cta_browse),
                        onActionClick = onBrowseLibraryClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        uiState.popularTracks.take(5).forEach { track ->
                            TrackItemCard(
                                item = track,
                                isActiveTrack = uiState.player.currentTrack?.track?.id == track.track.id,
                                isPlaying = uiState.player.isPlaying,
                                onPlayClick = { onPlayTrackClick(track) },
                                onDownloadClick = { onDownloadTrackClick(track) },
                                onFavoriteClick = { onFavoriteTrackClick(track.track.id) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "${stringResource(R.string.section_downloaded)} (${formatFileSizeMb(uiState.totalDownloadedBytes)})",
                    actionLabel = stringResource(R.string.see_all),
                    onActionClick = onOpenDownloadsClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.downloadedTracks.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.CloudDone,
                        title = stringResource(R.string.empty_downloads_title),
                        description = stringResource(R.string.empty_downloads_desc),
                        actionLabel = stringResource(R.string.hero_cta_browse),
                        onActionClick = onBrowseLibraryClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        uiState.downloadedTracks.take(4).forEach { track ->
                            TrackItemCard(
                                item = track,
                                isActiveTrack = uiState.player.currentTrack?.track?.id == track.track.id,
                                isPlaying = uiState.player.isPlaying,
                                onPlayClick = { onPlayTrackClick(track) },
                                onDownloadClick = { onDownloadTrackClick(track) },
                                onFavoriteClick = { onFavoriteTrackClick(track.track.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_group_url)
    val telegramError = stringResource(R.string.telegram_open_error)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.img_app_logo_emblem_1797598239222),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl))
                        val launched = runCatching { context.startActivity(intent) }.isSuccess
                        if (!launched) {
                            Toast.makeText(context, telegramError, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("home_telegram_btn")
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_telegram),
                        contentDescription = stringResource(R.string.cd_telegram_group),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("home_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.nav_library),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("home_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepingBabyHeroBanner(
    sleepTimerRemainingSeconds: Int?,
    onBrowseClick: () -> Unit,
    onTimerClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_hero_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_sleeping_baby_hero_1797598238312),
                contentDescription = stringResource(R.string.cd_sleeping_baby),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color(0xFF1A2542).copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.88f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = Color(0xFF4A90D9),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (sleepTimerRemainingSeconds != null) {
                                "تایمر خواب فعال"
                            } else {
                                "۱۳ دسته‌بندی آرامش‌بخش"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF1A2233)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onBrowseClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("hero_browse_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.hero_cta_browse))
                        }

                        FilledTonalButton(
                            onClick = onTimerClick,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color.White.copy(alpha = 0.92f),
                                contentColor = Color(0xFF1A2233)
                            ),
                            modifier = Modifier.testTag("hero_timer_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.hero_cta_sleep_timer))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null) {
            TextButton(onClick = onActionClick) {
                Text(actionLabel)
            }
        }
    }
}
