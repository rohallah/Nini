package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.model.TrackWithFavorite
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TrackItemCard
import com.example.ui.components.categoryIconFor
import com.example.ui.state.MainUiState

@Composable
fun LibraryScreen(
    uiState: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onToggleDownloadedOnly: () -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onClearFilters: () -> Unit,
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
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_library),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = uiState.filter.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (uiState.filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "پاک کردن جستجو"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.filter.downloadedOnly,
                        onClick = onToggleDownloadedOnly,
                        label = { Text(stringResource(R.string.filter_downloaded_only)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.testTag("filter_downloaded_chip")
                    )
                    FilterChip(
                        selected = uiState.filter.favoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        label = { Text(stringResource(R.string.filter_favorites_only)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.testTag("filter_favorites_chip")
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.filter.selectedCategoryId == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text(stringResource(R.string.filter_all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("cat_chip_all")
                    )
                }
                items(uiState.categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = uiState.filter.selectedCategoryId == category.id,
                        onClick = {
                            onSelectCategory(
                                if (uiState.filter.selectedCategoryId == category.id) null else category.id
                            )
                        },
                        label = { Text(category.title) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIconFor(category.iconName),
                                contentDescription = null
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.testTag("cat_chip_${category.id}")
                    )
                }
            }

            if (uiState.filteredTracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val hasFilter = uiState.filter.searchQuery.isNotBlank() ||
                        uiState.filter.selectedCategoryId != null ||
                        uiState.filter.downloadedOnly ||
                        uiState.filter.favoritesOnly

                    EmptyStateCard(
                        icon = Icons.Rounded.LibraryMusic,
                        title = if (hasFilter) "موردی یافت نشد" else "کتابخانه آماده دریافت لالایی‌هاست",
                        description = if (hasFilter) {
                            "با تغییر فیلترها یا عبارت جستجو دوباره امتحان کنید."
                        } else {
                            "تمامی ۱۳ دسته‌بندی آماده است؛ فهرست کامل آهنگ‌ها و لینک‌های صوتی در مرحله سوم به کتابخانه اضافه می‌شود."
                        },
                        actionLabel = if (hasFilter) "حذف فیلترها" else null,
                        onActionClick = if (hasFilter) onClearFilters else null
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.filteredTracks, key = { it.track.id }) { track ->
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
