package com.example.ui.viewmodel

import android.app.Application
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Song
import com.example.data.repository.SongRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RepeatMode {
    OFF, ALL, ONE
}

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SongRepository
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    // Database flow streams
    val allSongs: StateFlow<List<Song>>
    val favoriteSongs: StateFlow<List<Song>>
    val recentlyPlayed: StateFlow<List<Song>>

    // Scanned status
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanMessage = MutableStateFlow<String?>(null)
    val scanMessage: StateFlow<String?> = _scanMessage.asStateFlow()

    // Playback state
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    // The active queue / playlist
    private var activePlaylist: List<Song> = emptyList()
    private var originalPlaylist: List<Song> = emptyList() // to restore shuffle sequence

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SongRepository(database.songDao())

        allSongs = repository.allSongs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        favoriteSongs = repository.favoriteSongs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        recentlyPlayed = repository.recentlyPlayed.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // On first start, check if DB is empty and seed default tracks so there's music right away!
        viewModelScope.launch {
            allSongs.collect { songs ->
                if (songs.isEmpty() && !_isScanning.value) {
                    repository.seedPresetTracks()
                }
            }
        }
    }

    fun scanDevice() {
        if (_isScanning.value) return
        _isScanning.value = true
        _scanMessage.value = "Scanning local device for audio..."
        viewModelScope.launch {
            try {
                val count = repository.scanLocalSongs(getApplication())
                if (count > 0) {
                    _scanMessage.value = "Found $count local songs!"
                } else {
                    _scanMessage.value = "No local audio found. Showing offline preset tracks."
                    repository.seedPresetTracks()
                }
            } catch (e: Exception) {
                Log.e("PlayerViewModel", "Scan error: ", e)
                _scanMessage.value = "Scanning failed. Loaded default tracks."
                repository.seedPresetTracks()
            } finally {
                _isScanning.value = false
                delay(3000)
                _scanMessage.value = null
            }
        }
    }

    fun playSong(song: Song, playlistContext: List<Song>) {
        if (playlistContext.isNotEmpty()) {
            originalPlaylist = playlistContext
            activePlaylist = if (_isShuffleEnabled.value) {
                playlistContext.shuffled()
            } else {
                playlistContext
            }
        } else if (activePlaylist.isEmpty()) {
            activePlaylist = listOf(song)
            originalPlaylist = listOf(song)
        }

        // Release previous media player if active
        mediaPlayer?.release()
        _isPlaying.value = false
        stopProgressTracker()

        _currentSong.value = song
        _duration.value = song.duration

        try {
            val context = getApplication<Application>()
            mediaPlayer = MediaPlayer().apply {
                // If it's a content URI string or a cloud MP3 stream url
                setDataSource(context, Uri.parse(song.uriString))
                prepare()
                start()
            }

            _isPlaying.value = true
            startProgressTracker()

            // Update recently played in DB
            viewModelScope.launch {
                repository.updateLastPlayed(song.id)
            }

            // Set completion listener to automatically play next
            mediaPlayer?.setOnCompletionListener {
                playNext()
            }

        } catch (e: Exception) {
            Log.e("PlayerViewModel", "Error playing song: ${song.title}", e)
            _isPlaying.value = false
            _scanMessage.value = "Unable to play: ${song.title}"
            viewModelScope.launch {
                delay(3000)
                _scanMessage.value = null
            }
            // Gracefully move to next song
            playNext()
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
            stopProgressTracker()
        } else {
            player.start()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    fun playNext() {
        val song = _currentSong.value ?: return
        if (activePlaylist.isEmpty()) return

        if (_repeatMode.value == RepeatMode.ONE) {
            playSong(song, activePlaylist)
            return
        }

        val currentIndex = activePlaylist.indexOfFirst { it.id == song.id }
        if (currentIndex == -1) return

        if (currentIndex < activePlaylist.size - 1) {
            // Play next song in playlist
            val nextSong = activePlaylist[currentIndex + 1]
            playSong(nextSong, activePlaylist)
        } else {
            // At the end of playlist
            if (_repeatMode.value == RepeatMode.ALL) {
                val firstSong = activePlaylist.first()
                playSong(firstSong, activePlaylist)
            } else {
                // Stop playback
                mediaPlayer?.stop()
                _isPlaying.value = false
                _currentPosition.value = 0L
                stopProgressTracker()
            }
        }
    }

    fun playPrevious() {
        val song = _currentSong.value ?: return
        if (activePlaylist.isEmpty()) return

        // If song is more than 3 seconds in, restart the song
        if (_currentPosition.value > 3000L) {
            seekTo(0)
            return
        }

        val currentIndex = activePlaylist.indexOfFirst { it.id == song.id }
        if (currentIndex == -1) return

        if (currentIndex > 0) {
            val prevSong = activePlaylist[currentIndex - 1]
            playSong(prevSong, activePlaylist)
        } else {
            if (_repeatMode.value == RepeatMode.ALL) {
                val lastSong = activePlaylist.last()
                playSong(lastSong, activePlaylist)
            } else {
                seekTo(0)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        mediaPlayer?.let { player ->
            player.seekTo(positionMs.toInt())
            _currentPosition.value = positionMs
        }
    }

    fun toggleShuffle() {
        val enabled = !_isShuffleEnabled.value
        _isShuffleEnabled.value = enabled
        
        val current = _currentSong.value
        if (current != null) {
            if (enabled) {
                // Shuffle playlist keeping current song at front or just shuffling active
                activePlaylist = originalPlaylist.filter { it.id != current.id }.shuffled().toMutableList().apply {
                    add(0, current)
                }
            } else {
                activePlaylist = originalPlaylist
            }
        }
    }

    fun toggleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val newFav = !song.isFavorite
            repository.setFavorite(song.id, newFav)
            
            // If current song is the one favorited, update current song state
            if (_currentSong.value?.id == song.id) {
                _currentSong.value = _currentSong.value?.copy(isFavorite = newFav)
            }
        }
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = viewModelScope.launch {
            while (true) {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        _currentPosition.value = player.currentPosition.toLong()
                        // Ensure matching duration dynamically if it differs
                        if (player.duration > 0) {
                            _duration.value = player.duration.toLong()
                        }
                    }
                }
                delay(200)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        mediaPlayer = null
        stopProgressTracker()
    }
}
