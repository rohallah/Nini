package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.model.TrackWithFavorite
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TrackItemCard
import com.example.ui.state.MainUiState

@Composable
fun FavoritesScreen(
    uiState: MainUiState,
    onBrowseLibraryClick: () -> Unit,
    onPlayTrackClick: (TrackWithFavorite) -> Unit,
    onDownloadTrackClick: (TrackWithFavorite) -> Unit,
    onFavoriteTrackClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_favorites),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (uiState.favoriteTracks.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Favorite,
                    title = stringResource(R.string.empty_favorites_title),
                    description = stringResource(R.string.empty_favorites_desc),
                    actionLabel = stringResource(R.string.hero_cta_browse),
                    onActionClick = onBrowseLibraryClick
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.favoriteTracks, key = { it.track.id }) { track ->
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
