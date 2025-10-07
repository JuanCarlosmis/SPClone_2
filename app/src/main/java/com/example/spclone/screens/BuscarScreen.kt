package com.example.spclone.screens

import android.media.MediaPlayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*

data class BuscarCancion(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val duration: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscarScreen(
    onSongSelected: (BuscarCancion) -> Unit = {},
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentlyPlaying by remember { mutableStateOf<BuscarCancion?>(null) }
    var allSongs by remember { mutableStateOf<List<BuscarCancion>>(emptyList()) }

    // 🔥 Leer desde albums/songs en Firebase
    val databaseRef = FirebaseDatabase.getInstance().getReference("albums")

    LaunchedEffect(Unit) {
        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val canciones = snapshot.children.flatMap { albumSnapshot ->
                    val songsSnapshot = albumSnapshot.child("songs")
                    songsSnapshot.children.mapNotNull { songSnapshot ->
                        val title = songSnapshot.child("title").getValue(String::class.java)
                            ?: return@mapNotNull null
                        val artist = songSnapshot.child("artist").getValue(String::class.java) ?: ""
                        val duration =
                            songSnapshot.child("duration").getValue(String::class.java) ?: ""
                        BuscarCancion(
                            id = songSnapshot.key ?: "",
                            title = title,
                            artist = artist,
                            duration = duration
                        )
                    }
                }
                allSongs = canciones
            }

            override fun onCancelled(error: DatabaseError) {
                println("❌ Error al cargar canciones: ${error.message}")
            }
        })
    }

    val filteredSongs = allSongs.filter {
        query.isNotBlank() && (
                it.title.contains(query, ignoreCase = true) ||
                        it.artist.contains(query, ignoreCase = true)
                )
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buscar", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar canción o artista") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredSongs.isEmpty() && query.isNotBlank()) {
                Text("No se encontraron canciones.", color = Color.Gray)
            }

            LazyColumn {
                items(filteredSongs) { song ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSongSelected(song)
                                try {
                                    mediaPlayer?.release()
                                    mediaPlayer = MediaPlayer().apply {
                                        // Aquí puedes agregar lógica si tienes URL de la canción
                                    }
                                    currentlyPlaying = song
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = song.title,
                            color = if (currentlyPlaying?.title == song.title) Color(0xFF1DB954) else Color.White
                        )
                        Text(text = song.artist, color = Color.LightGray)
                        Text(text = song.duration, color = Color.Gray)
                    }
                    Divider(color = Color.DarkGray)
                }
            }
        }
    }
}
