package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import com.example.data.local.SongDao
import com.example.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SongRepository(private val songDao: SongDao) {

    val allSongs: Flow<List<Song>> = songDao.getAllSongs()
    val favoriteSongs: Flow<List<Song>> = songDao.getFavoriteSongs()
    val recentlyPlayed: Flow<List<Song>> = songDao.getRecentlyPlayed()

    suspend fun setFavorite(songId: Long, isFav: Boolean) {
        songDao.setFavorite(songId, isFav)
    }

    suspend fun updateLastPlayed(songId: Long) {
        songDao.updateLastPlayed(songId, System.currentTimeMillis())
    }

    suspend fun getSongById(songId: Long): Song? {
        return songDao.getSongById(songId)
    }

    /**
     * Scans the local device MediaStore for audio files,
     * and inserts any new found songs into the local database.
     */
    suspend fun scanLocalSongs(context: Context): Int = withContext(Dispatchers.IO) {
        val songsList = mutableListOf<Song>()
        try {
            val contentResolver = context.contentResolver
            val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION
            )
            
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                null,
                "${MediaStore.Audio.Media.TITLE} ASC"
            )
            
            cursor?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    val title = c.getString(titleCol) ?: "Unknown Song"
                    val artist = c.getString(artistCol) ?: "Unknown Artist"
                    val album = c.getString(albumCol) ?: "Unknown Album"
                    val duration = c.getLong(durationCol)
                    val songUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString()
                    
                    val cleanArtist = if (artist.contains("<unknown>", ignoreCase = true)) "Unknown Artist" else artist
                    val cleanAlbum = if (album.contains("<unknown>", ignoreCase = true)) "Unknown Album" else album
                    
                    // Filter out short files (e.g. less than 5 seconds notification sounds)
                    if (duration > 5000) {
                        songsList.add(
                            Song(
                                id = id,
                                title = title,
                                artist = cleanArtist,
                                album = cleanAlbum,
                                duration = duration,
                                uriString = songUri
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SongRepository", "Error scanning local MediaStore: ", e)
        }

        if (songsList.isNotEmpty()) {
            songDao.insertSongs(songsList)
        }
        return@withContext songsList.size
    }

    /**
     * Seeds default music tracks (e.g. stable public-domain streams)
     * so that the application is immediately interactive even on empty emulators.
     */
    suspend fun seedPresetTracks() = withContext(Dispatchers.IO) {
        val presets = listOf(
            Song(
                id = -1L,
                title = "Acoustic Breeze",
                artist = "Ukulele Indie Trio",
                album = "Cozy Cabin Sessions",
                duration = 154000L,
                uriString = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"
            ),
            Song(
                id = -2L,
                title = "Summer Chillout",
                artist = "Lofi Sunset Beats",
                album = "Golden Hour EP",
                duration = 372000L,
                uriString = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
            ),
            Song(
                id = -3L,
                title = "Retro Synthwave",
                artist = "Digital Nebula",
                album = "Neon Outrun",
                duration = 423000L,
                uriString = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
            ),
            Song(
                id = -4L,
                title = "Midnight Jazz Groove",
                artist = "The Coffee Lounge Quartet",
                album = "Late Night Rain",
                duration = 518000L,
                uriString = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3"
            )
        )
        songDao.insertSongs(presets)
    }

    suspend fun clearAll() {
        songDao.clearAllSongs()
    }
}
