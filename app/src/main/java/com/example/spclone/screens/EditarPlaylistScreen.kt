package com.example.spclone.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

fun getAllSongs(): List<Pair<String, String>> {
    return listOf(
        "No tiene Sentido" to "Beéle",
        "BAILE INoLVIDABLE" to "Bad Bunny",
        "COQUETA" to "Fuerza Regida, Grupo Frontera",
        "La Plena - W Sound 05" to "W Sound, Beéle, Ovy On The Drums",
        "YO y TÚ" to "Ovy On The Drums, Quevedo, Beéle",
        "Hace Mucho Tiempo" to "Arcángel",
        "Borro Cassette" to "Maluma",
        "UN PESO" to "J Balvin, Bad Bunny, Marciano Cantero",
        "Primera Cita" to "Carín León",
        "Sola (Remix)" to "Anuel AA, Daddy Yankee, Zion & Lennox, Farruko, Wisin",
        "Culpable" to "Junior H",
        "Chula Vente" to "Luis R Conriquez, Fuerza Regida, Neton Vega",
        "TU VAS SIN" to "Rels B",
        "TODO KE VER" to "Jere Klein, Katteyes, Mateo on the Beatz",
        "ESTA ES TU CASA NENA" to "Kapo, Camilo",
        "Shiny" to "Easykid",
        "si te pillara" to "Beéle",
        "Golden" to "HUNTR/X, EJAE, AUDREY NUNA, REI AMI, KPop Demon Hunters Cast",
        "Back to friends" to "sombr",
        "Ordinary" to "Alex Warren",
        "Don't Say You Love Me" to "Jin",
        "Man I Need" to "Olivia Dean"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPlaylistScreen(
    playlistId: String,
    playlistName: String,
    albumTitle: String, // aún requerido por compatibilidad
    navController: NavController
) {
    var songs by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var showDialog by remember { mutableStateOf(false) }
    val availableSongs = getAllSongs()

    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val playlistRef = FirebaseDatabase.getInstance().getReference("users/$userId/playlists/$playlistId")

    // Escuchar canciones en Firebase
    LaunchedEffect(playlistId) {
        playlistRef.child("songs").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val songMap = mutableMapOf<String, String>()
                snapshot.children.forEach { child ->
                    val songText = child.getValue(String::class.java)
                    val key = child.key
                    if (key != null && songText != null) {
                        songMap[key] = songText
                    }
                }
                songs = songMap
            }

            override fun onCancelled(error: DatabaseError) {
                println("❌ Error: ${error.message}")
            }
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(playlistName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        // Eliminar la playlist completa
                        playlistRef.removeValue()
                        navController.popBackStack()
                    }) {
                        Text("Eliminar", color = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Canciones en la playlist",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
            ) {
                Text("Agregar canción desde álbum", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(songs.entries.toList()) { (key, songText) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                // Confirmar eliminación
                                playlistRef.child("songs").child(key).removeValue()
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎵 $songText",
                            color = Color.LightGray,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "🗑",
                            color = Color.Red,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Selecciona una canción", color = Color.White) },
                containerColor = Color.DarkGray,
                text = {
                    Column {
                        availableSongs.forEach { (title, artist) ->
                            val display = "$title - $artist"
                            Text(
                                text = display,
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .clickable {
                                        playlistRef.child("songs").push().setValue(display)
                                        showDialog = false
                                    }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cerrar", color = Color.White)
                    }
                }
            )
        }
    }
}
