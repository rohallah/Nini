package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.model.DownloadStatus
import com.example.data.local.model.TrackWithFavorite
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TrackItemCard
import com.example.ui.components.formatFileSizeMb
import com.example.ui.state.MainUiState

@Composable
fun DownloadsScreen(
    uiState: MainUiState,
    onBrowseLibraryClick: () -> Unit,
    onPlayTrackClick: (TrackWithFavorite) -> Unit,
    onDownloadTrackClick: (TrackWithFavorite) -> Unit,
    onCancelDownloadClick: (String) -> Unit,
    onClearAllDownloadsClick: () -> Unit,
    onFavoriteTrackClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrDownloaded = uiState.allTracks.filter {
        it.track.downloadStatus == DownloadStatus.DOWNLOADED ||
            it.track.downloadStatus == DownloadStatus.DOWNLOADING ||
            it.track.downloadStatus == DownloadStatus.QUEUED ||
            it.track.downloadStatus == DownloadStatus.PAUSED
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_downloads),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SdStorage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.storage_used_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${uiState.downloadedTracks.size} فایل آفلاین • ${formatFileSizeMb(uiState.totalDownloadedBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (uiState.downloadedTracks.isNotEmpty()) {
                        IconButton(
                            onClick = onClearAllDownloadsClick,
                            modifier = Modifier.testTag("clear_all_downloads_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "حذف همه دانلودها",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            if (activeOrDownloaded.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.CloudDone,
                    title = stringResource(R.string.empty_downloads_title),
                    description = stringResource(R.string.empty_downloads_desc),
                    actionLabel = stringResource(R.string.hero_cta_browse),
                    onActionClick = onBrowseLibraryClick
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(activeOrDownloaded, key = { it.track.id }) { track ->
                        TrackItemCard(
                            item = track,
                            isActiveTrack = uiState.player.currentTrack?.track?.id == track.track.id,
                            isPlaying = uiState.player.isPlaying,
                            onPlayClick = { onPlayTrackClick(track) },
                            onDownloadClick = { onDownloadTrackClick(track) },
                            onCancelDownloadClick = { onCancelDownloadClick(track.track.id) },
                            onFavoriteClick = { onFavoriteTrackClick(track.track.id) }
                        )
                    }
                }
            }
        }
    }
}
