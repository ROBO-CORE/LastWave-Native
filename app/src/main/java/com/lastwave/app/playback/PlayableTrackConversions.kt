package com.lastwave.app.playback

import com.lastwave.app.data.generate.GeneratedTrack
import com.lastwave.app.data.generate.LocalAudioFormats

internal fun PlayableTrack.toGeneratedTrack() = GeneratedTrack(
    name = title,
    artist = artist,
    artworkUrl = artworkUrl,
    album = album,
    trackNumber = trackNumber,
    durationMs = durationMs,
    // Only files with no videoId keep their path/URI. A song with a videoId that plays from
    // its downloaded file must stay a YouTube track, or the heart looks for a "local:" like.
    url = if (videoId.isNullOrBlank()) {
        LocalAudioFormats.importedPathOrNull(playbackUrl).orEmpty()
    } else {
        "https://music.youtube.com/watch?v=$videoId"
    },
)
