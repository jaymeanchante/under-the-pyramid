package com.example.under_the_pyramid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.under_the_pyramid.model.Artwork
import com.example.under_the_pyramid.ui.theme.UnderThePyramidTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initTts(this)
        viewModel.loadArtworks(this)
        setContent {
            UnderThePyramidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val artworks by viewModel.artworks
    val selectedArtwork by viewModel.selectedArtwork
    val searchText by viewModel.searchText
    val isPlaying by viewModel.isPlaying
    val playbackSpeed by viewModel.playbackSpeed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo), // Replace with your logo
                contentDescription = "Logo",
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Under the Pyramid", style = MaterialTheme.typography.headlineSmall)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        SearchBar(
            searchText = searchText,
            onSearchTextChanged = { viewModel.onSearchTextChanged(it) },
            artworks = artworks,
            onArtworkSelected = { viewModel.onArtworkSelected(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Image
        selectedArtwork?.let {
            Image(
                painter = rememberAsyncImagePainter(model = "file:///android_asset/${it.file}"),
                contentDescription = it.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Media Player Controls
        MediaPlayerControls(
            isPlaying = isPlaying,
            onPlayStop = { viewModel.playOrStop() },
            onNext = { viewModel.nextArtwork() },
            playbackSpeed = playbackSpeed,
            onSpeedChange = { viewModel.setPlaybackSpeed(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Artwork Info
        selectedArtwork?.let {
            ArtworkInfo(artwork = it)
        }
    }
}

@Composable
fun SearchBar(
    searchText: String,
    onSearchTextChanged: (String) -> Unit,
    artworks: List<Artwork>,
    onArtworkSelected: (Artwork) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                onSearchTextChanged(it)
                expanded = it.isNotEmpty()
            },
            label = { Text("Search by name or artist") },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            val filteredArtworks = artworks.filter {
                it.name.contains(searchText, ignoreCase = true) ||
                        it.artist.contains(searchText, ignoreCase = true)
            }
            filteredArtworks.forEach { artwork ->
                DropdownMenuItem(
                    text = { Text(artwork.name) },
                    onClick = {
                        onArtworkSelected(artwork)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun MediaPlayerControls(
    isPlaying: Boolean,
    onPlayStop: () -> Unit,
    onNext: () -> Unit,
    playbackSpeed: Float,
    onSpeedChange: (Float) -> Unit
) {
    Column {
        Slider(value = 0f, onValueChange = {}) // Placeholder for progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onSpeedChange(if (playbackSpeed == 1.0f) 1.5f else 1.0f) }) {
                Text(text = "${playbackSpeed}x")
            }
            IconButton(onClick = onPlayStop) {
                Icon(
                    painter = painterResource(id = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                    contentDescription = "Play/Stop"
                )
            }
            IconButton(onClick = onNext) {
                Icon(painter = painterResource(id = R.drawable.ic_next), contentDescription = "Next")
            }
        }
    }
}

@Composable
fun ArtworkInfo(artwork: Artwork) {
    Column {
        Text(text = "${artwork.name} by ${artwork.artist}", style = MaterialTheme.typography.bodyLarge)
        Text(text = "Date: ${artwork.year}", style = MaterialTheme.typography.bodyMedium)
        Text(text = "Technique: ${artwork.technique}", style = MaterialTheme.typography.bodyMedium)
    }
}
