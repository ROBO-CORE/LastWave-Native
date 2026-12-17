package com.lastwave.app.ui.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.lastwave.app.R
import com.lastwave.app.data.playlist.LOCAL_SONGS_MODE
import com.lastwave.app.data.playlist.PlaylistRepository
import com.lastwave.app.data.playlist.SavedPlaylist
import com.lastwave.app.ui.playlist.LocalMusicHub
import com.lastwave.app.ui.settings.DownloadsScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class OfflineViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    val localSongs: StateFlow<SavedPlaylist?> = playlistRepository.playlists
        .map { all -> all.firstOrNull { it.mode == LOCAL_SONGS_MODE } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        // The built-in "Local songs" playlist may not exist yet on a fresh install.
        viewModelScope.launch { runCatching { playlistRepository.ensureLocalSongs() } }
    }
}

private enum class OfflineSection(val labelRes: Int) {
    DOWNLOADS(R.string.offline_downloads),
    ON_PHONE(R.string.offline_on_phone),
}

/** Offline tab: LastWave downloads and the other music stored on the phone. */
@Composable
fun OfflineScreen(viewModel: OfflineViewModel = hiltViewModel()) {
    val localSongs by viewModel.localSongs.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf(OfflineSection.DOWNLOADS) }

    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OfflineSection.entries.forEach { entry ->
                FilterChip(
                    selected = section == entry,
                    onClick = { section = entry },
                    label = { Text(stringResource(entry.labelRes)) },
                )
            }
        }
        Box(Modifier.fillMaxSize()) {
            when (section) {
                OfflineSection.DOWNLOADS -> DownloadsScreen()
                OfflineSection.ON_PHONE -> localSongs?.let { LocalMusicHub(playlist = it, onBack = {}) }
            }
        }
    }
}
