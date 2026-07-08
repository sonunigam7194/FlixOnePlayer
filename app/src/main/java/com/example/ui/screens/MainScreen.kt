package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Song
import com.example.ui.theme.SpotifyBlack
import com.example.ui.theme.SpotifyDarkGrey
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyLightGrey
import com.example.ui.theme.SpotifyMediumGrey
import com.example.ui.theme.SpotifyWhite
import com.example.ui.viewmodel.PlayerViewModel
import com.example.ui.viewmodel.RepeatMode
import java.util.Calendar
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: PlayerViewModel) {
    var currentTab by remember { mutableIntStateOf(0) }
    var isNowPlayingExpanded by remember { mutableStateOf(false) }

    // Observers from ViewModel
    val allSongs by viewModel.allSongs.collectAsState()
    val favoriteSongs by viewModel.favoriteSongs.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scanMessage by viewModel.scanMessage.collectAsState()

    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(SpotifyBlack)
                    .navigationBarsPadding()
            ) {
                // Persistent Mini Player above the standard navigation bar
                currentSong?.let { song ->
                    MiniPlayer(
                        song = song,
                        isPlaying = isPlaying,
                        progress = if (duration > 0) currentPosition.toFloat() / duration else 0f,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onNextClick = { viewModel.playNext() },
                        onClick = { isNowPlayingExpanded = true }
                    )
                }

                // Bottom Navigation Bar
                NavigationBar(
                    containerColor = SpotifyBlack,
                    tonalElevation = 8.dp,
                    modifier = Modifier.height(64.dp)
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpotifyGreen,
                            selectedTextColor = SpotifyWhite,
                            unselectedIconColor = SpotifyLightGrey,
                            unselectedTextColor = SpotifyLightGrey,
                            indicatorColor = Color.Transparent
                        ),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_home_tab")
                    )

                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpotifyGreen,
                            selectedTextColor = SpotifyWhite,
                            unselectedIconColor = SpotifyLightGrey,
                            unselectedTextColor = SpotifyLightGrey,
                            indicatorColor = Color.Transparent
                        ),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == 1) Icons.Filled.LibraryMusic else Icons.Outlined.LibraryMusic,
                                contentDescription = "Library"
                            )
                        },
                        label = { Text("Library", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_library_tab")
                    )

                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpotifyGreen,
                            selectedTextColor = SpotifyWhite,
                            unselectedIconColor = SpotifyLightGrey,
                            unselectedTextColor = SpotifyLightGrey,
                            indicatorColor = Color.Transparent
                        ),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == 2) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Liked"
                            )
                        },
                        label = { Text("Liked", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_liked_tab")
                    )
                }
            }
        },
        containerColor = SpotifyBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Dynamic Screen view based on selected bottom tab
            when (currentTab) {
                0 -> HomeScreen(
                    allSongs = allSongs,
                    recentlyPlayed = recentlyPlayed,
                    onSongClick = { song -> viewModel.playSong(song, allSongs) },
                    onScanClick = { viewModel.scanDevice() },
                    isScanning = isScanning
                )
                1 -> LibraryScreen(
                    allSongs = allSongs,
                    onSongClick = { song, playlist -> viewModel.playSong(song, playlist) },
                    onScanClick = { viewModel.scanDevice() },
                    isScanning = isScanning
                )
                2 -> LikedScreen(
                    likedSongs = favoriteSongs,
                    onSongClick = { song -> viewModel.playSong(song, favoriteSongs) }
                )
            }

            // Scanning overlays / toast messages banner
            scanMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SpotifyGreen)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = SpotifyBlack,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = msg,
                            color = SpotifyBlack,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Full-Screen Now Playing overlay animation
    AnimatedVisibility(
        visible = isNowPlayingExpanded,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(400)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(400)
        ) + fadeOut()
    ) {
        currentSong?.let { song ->
            val isFav = favoriteSongs.any { it.id == song.id }
            val updatedSong = song.copy(isFavorite = isFav)

            NowPlayingScreen(
                song = updatedSong,
                isPlaying = isPlaying,
                currentPosition = currentPosition,
                duration = duration,
                isShuffleEnabled = viewModel.isShuffleEnabled.collectAsState().value,
                repeatMode = viewModel.repeatMode.collectAsState().value,
                onDismiss = { isNowPlayingExpanded = false },
                onPlayPauseClick = { viewModel.togglePlayPause() },
                onNextClick = { viewModel.playNext() },
                onPreviousClick = { viewModel.playPrevious() },
                onSeek = { pos -> viewModel.seekTo(pos) },
                onFavoriteToggle = { viewModel.toggleFavorite(updatedSong) },
                onShuffleToggle = { viewModel.toggleShuffle() },
                onRepeatToggle = { viewModel.toggleRepeat() }
            )
        }
    }
}

@Composable
fun HomeScreen(
    allSongs: List<Song>,
    recentlyPlayed: List<Song>,
    onSongClick: (Song) -> Unit,
    onScanClick: () -> Unit,
    isScanning: Boolean
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = greeting,
                    color = SpotifyWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("home_greeting")
                )
                IconButton(
                    onClick = onScanClick,
                    modifier = Modifier
                        .background(SpotifyDarkGrey, CircleShape)
                        .testTag("scan_button_home")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Scan Media",
                        tint = if (isScanning) SpotifyGreen else SpotifyWhite
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Recent grid of folders or preset tracks
        item {
            Text(
                text = "Recently Listened",
                color = SpotifyWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val gridSongs = allSongs.take(6)
            if (gridSongs.isNotEmpty()) {
                Box(modifier = Modifier.height(200.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(gridSongs) { song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SpotifyDarkGrey)
                                    .clickable { onSongClick(song) }
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .background(SpotifyMediumGrey)
                                ) {
                                    BeautifulAlbumArt(
                                        seed = song.id,
                                        title = song.title,
                                        isPlaying = false,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = song.title,
                                    color = SpotifyWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No songs scanned yet. Click refresh above to scan local files.",
                    color = SpotifyLightGrey,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Quick list of scanned local songs
        item {
            Text(
                text = "Quick Play Queue",
                color = SpotifyWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (allSongs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SpotifyDarkGrey),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No Music Found",
                            color = SpotifyWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Scan your device using the refresh button",
                            color = SpotifyLightGrey,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(allSongs.take(15)) { song ->
                SongRow(
                    song = song,
                    onClick = { onSongClick(song) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun LibraryScreen(
    allSongs: List<Song>,
    onSongClick: (Song, List<Song>) -> Unit,
    onScanClick: () -> Unit,
    isScanning: Boolean
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredSongs = remember(allSongs, searchQuery) {
        if (searchQuery.isBlank()) {
            allSongs
        } else {
            allSongs.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.artist.contains(searchQuery, ignoreCase = true) ||
                        it.album.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FlixOne Library",
                color = SpotifyWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onScanClick,
                modifier = Modifier
                    .background(SpotifyDarkGrey, CircleShape)
                    .testTag("scan_button_library")
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        color = SpotifyGreen,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Scan Media",
                        tint = SpotifyWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search text field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search songs, artists, albums...", color = SpotifyLightGrey, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = SpotifyLightGrey) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = SpotifyLightGrey)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SpotifyDarkGrey,
                unfocusedContainerColor = SpotifyDarkGrey,
                focusedBorderColor = SpotifyGreen,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = SpotifyWhite,
                unfocusedTextColor = SpotifyWhite,
                cursorColor = SpotifyGreen
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("library_search_input"),
            maxLines = 1,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${filteredSongs.size} tracks total",
                color = SpotifyLightGrey,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredSongs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (searchQuery.isEmpty()) "Empty Library" else "No search results",
                        color = SpotifyWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "Try scanning your device for MP3 files" else "Check the spelling or try another keyword",
                        color = SpotifyLightGrey,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("library_songs_list")
            ) {
                items(filteredSongs) { song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(song, filteredSongs) }
                    )
                }
            }
        }
    }
}

@Composable
fun LikedScreen(
    likedSongs: List<Song>,
    onSongClick: (Song) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Liked Songs",
            color = SpotifyWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("liked_songs_header")
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium header card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = SpotifyDarkGrey)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SpotifyGreen.copy(alpha = 0.2f), SpotifyBlack)
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(SpotifyGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Heart",
                        tint = SpotifyBlack,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Your Collection",
                        color = SpotifyWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${likedSongs.size} tracks saved offline",
                        color = SpotifyLightGrey,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (likedSongs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No Liked Songs Yet",
                        color = SpotifyWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tapping the heart icon on any song to save it here!",
                        color = SpotifyLightGrey,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("liked_songs_list")
            ) {
                items(likedSongs) { song ->
                    SongRow(
                        song = song,
                        onClick = { onSongClick(song) }
                    )
                }
            }
        }
    }
}

@Composable
fun SongRow(
    song: Song,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SpotifyMediumGrey)
        ) {
            BeautifulAlbumArt(
                seed = song.id,
                title = song.title,
                isPlaying = false,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.title,
                color = SpotifyWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${song.artist} • ${song.album}",
                color = SpotifyLightGrey,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = song.durationFormatted,
            color = SpotifyLightGrey,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(SpotifyDarkGrey)
            .clickable { onClick() }
            .testTag("mini_player_container")
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SpotifyMediumGrey)
                ) {
                    BeautifulAlbumArt(
                        seed = song.id,
                        title = song.title,
                        isPlaying = isPlaying,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = song.title,
                        color = SpotifyWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("mini_player_title")
                    )
                    Text(
                        text = song.artist,
                        color = SpotifyLightGrey,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPlayPauseClick,
                    modifier = Modifier.testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = SpotifyWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier.testTag("mini_player_next")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next",
                        tint = SpotifyWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Extremely clean Spotify-green thin progress line at the bottom
        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            color = SpotifyGreen,
            trackColor = SpotifyMediumGrey
        )
    }
}

@Composable
fun NowPlayingScreen(
    song: Song,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    isShuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    onDismiss: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onFavoriteToggle: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("now_playing_screen")
    ) {
        // Top row (chevron down / close)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("now_playing_back")
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Collapse",
                    tint = SpotifyWhite,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = "NOW PLAYING",
                color = SpotifyWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.size(32.dp)) // Spacer to keep title centered
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Huge glowing rotating Album Art Cover
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(SpotifyDarkGrey)
                .testTag("now_playing_art_container"),
            contentAlignment = Alignment.Center
        ) {
            BeautifulAlbumArt(
                seed = song.id,
                title = song.title,
                isPlaying = isPlaying,
                modifier = Modifier.fillMaxSize(0.85f)
            )
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Title + Artist + Favorite heart Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = SpotifyWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("now_playing_title")
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = song.artist,
                    color = SpotifyLightGrey,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier.testTag("now_playing_heart")
            ) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Like Song",
                    tint = if (song.isFavorite) SpotifyGreen else SpotifyWhite,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SeekBar Slider
        Column(modifier = Modifier.fillMaxWidth()) {
            var sliderValue by remember(currentPosition) { mutableStateOf(currentPosition.toFloat()) }
            var isUserDragging by remember { mutableStateOf(false) }

            Slider(
                value = if (isUserDragging) sliderValue else currentPosition.toFloat(),
                onValueChange = {
                    isUserDragging = true
                    sliderValue = it
                },
                onValueChangeFinished = {
                    isUserDragging = false
                    onSeek(sliderValue.toLong())
                },
                valueRange = 0f..(if (duration > 0) duration.toFloat() else 100f),
                colors = SliderDefaults.colors(
                    activeTrackColor = SpotifyGreen,
                    inactiveTrackColor = SpotifyMediumGrey,
                    thumbColor = SpotifyWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Current position formatted MM:SS
                val posSecs = (currentPosition / 1000) % 60
                val posMins = (currentPosition / (1000 * 60)) % 60
                Text(
                    text = String.format("%d:%02d", posMins, posSecs),
                    color = SpotifyLightGrey,
                    fontSize = 12.sp
                )

                // Total duration formatted MM:SS
                val durSecs = (duration / 1000) % 60
                val durMins = (duration / (1000 * 60)) % 60
                Text(
                    text = String.format("%d:%02d", durMins, durSecs),
                    color = SpotifyLightGrey,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Playback Core Control Buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button
            IconButton(
                onClick = onShuffleToggle,
                modifier = Modifier.testTag("now_playing_shuffle")
            ) {
                Icon(
                    imageVector = Icons.Filled.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffleEnabled) SpotifyGreen else SpotifyLightGrey,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Previous Button
            IconButton(
                onClick = onPreviousClick,
                modifier = Modifier.testTag("now_playing_previous")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = "Previous",
                    tint = SpotifyWhite,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Central Play/Pause Big FAB button
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SpotifyWhite)
                    .testTag("now_playing_play_pause")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "PlayPause",
                    tint = SpotifyBlack,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Next Button
            IconButton(
                onClick = onNextClick,
                modifier = Modifier.testTag("now_playing_next")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Next",
                    tint = SpotifyWhite,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Repeat Button
            IconButton(
                onClick = onRepeatToggle,
                modifier = Modifier.testTag("now_playing_repeat")
            ) {
                val icon = when (repeatMode) {
                    RepeatMode.ONE -> Icons.Filled.RepeatOne
                    else -> Icons.Filled.Repeat
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "Repeat",
                    tint = if (repeatMode != RepeatMode.OFF) SpotifyGreen else SpotifyLightGrey,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))
    }
}

/**
 * Renders a highly customized dynamic abstract vinyl art with rotating concentric rings on canvas.
 * Unbelievably performant, fully native, and avoids stale static image loads.
 */
@Composable
fun BeautifulAlbumArt(
    seed: Long,
    title: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "disc_rotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing)
        ),
        label = "rotation_angle"
    )

    // Compute deterministic colors and shapes based on the song's attributes
    val colorAccent = remember(seed) {
        val hash = seed.hashCode().absoluteValue
        val hues = listOf(
            Color(0xFF1ED760), // Spotify green
            Color(0xFFBB86FC), // Modern purple
            Color(0xFF3700B3), // Royal blue
            Color(0xFF03DAC6), // Teal cyan
            Color(0xFFCF6679), // Warm pink/red
            Color(0xFFFFB74D)  // Gold orange
        )
        hues[hash % hues.size]
    }

    val innerAccent = remember(seed) {
        val hash = seed.hashCode().absoluteValue
        val secondaries = listOf(
            Color(0xFF0D5A2B),
            Color(0xFF311B92),
            Color(0xFF006064),
            Color(0xFFE65100),
            Color(0xFF4A0E17)
        )
        secondaries[(hash + 1) % secondaries.size]
    }

    val currentRotation = if (isPlaying) angle else 0f

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width / 2f

        // 1. Solid deep dark outer vinyl body
        drawCircle(
            color = Color(0xFF161616),
            radius = outerRadius,
            center = center
        )

        // Rotate animated layers
        rotate(degrees = currentRotation, pivot = center) {
            // 2. Beautiful gradient outer ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(colorAccent, innerAccent, Color(0xFF121212), colorAccent),
                    center = center
                ),
                radius = outerRadius * 0.9f,
                center = center,
                style = Stroke(width = size.width * 0.05f)
            )

            // 3. Dynamic decorative spiral lines to simulate vinyl grooves
            for (i in 1..4) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = outerRadius * (0.35f + i * 0.12f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 4. Glowing Neon Center Label
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colorAccent, innerAccent, Color(0xFF2E2E2E)),
                    center = center,
                    radius = outerRadius * 0.35f
                ),
                radius = outerRadius * 0.35f,
                center = center
            )

            // Geometric lines representing equalizer/waveform spikes
            val strokeWidth = 3.dp.toPx()
            for (degree in 0 until 360 step 30) {
                val angleRad = Math.toRadians(degree.toDouble())
                val spikeLength = outerRadius * 0.1f * ((seed.absoluteValue % (degree / 30 + 1)) % 3 + 1)
                val startX = center.x + (outerRadius * 0.25f * Math.cos(angleRad)).toFloat()
                val startY = center.y + (outerRadius * 0.25f * Math.sin(angleRad)).toFloat()
                val endX = center.x + ((outerRadius * 0.25f + spikeLength) * Math.cos(angleRad)).toFloat()
                val endY = center.y + ((outerRadius * 0.25f + spikeLength) * Math.sin(angleRad)).toFloat()

                drawLine(
                    color = SpotifyWhite.copy(alpha = 0.7f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = strokeWidth
                )
            }
        }

        // 5. Absolute center record spindle pinhole (always centered, static)
        drawCircle(
            color = SpotifyBlack,
            radius = outerRadius * 0.08f,
            center = center
        )
    }
}
