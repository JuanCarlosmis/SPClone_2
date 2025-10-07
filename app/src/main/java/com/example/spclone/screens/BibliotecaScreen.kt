package com.example.spclone.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class Playlist(
    val id: String = "",
    val name: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaScreen(
    navController: NavController,
    onBack: () -> Unit
) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val playlistsRef = FirebaseDatabase.getInstance().getReference("users/$userId/playlists")
    var playlists by remember { mutableStateOf<List<Playlist>>(emptyList()) }

    LaunchedEffect(userId) {
        playlistsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull {
                    val id = it.key ?: return@mapNotNull null
                    val name = it.child("name").getValue(String::class.java) ?: "Sin nombre"
                    Playlist(id, name)
                }
                playlists = list
            }

            override fun onCancelled(error: DatabaseError) {
                println("Error cargando playlists: ${error.message}")
            }
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tu Biblioteca", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
        ) {
            if (playlists.isEmpty()) {
                Text("No tienes playlists aún.", color = Color.White)
            } else {
                LazyColumn {
                    items(playlists) { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    val encodedName = java.net.URLEncoder.encode(playlist.name, "UTF-8")
                                    navController.navigate("editar_playlist/${playlist.id}/$encodedName/Todas")
                                },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = playlist.name, color = Color.White, fontSize = 16.sp)
                            TextButton(onClick = {
                                playlistsRef.child(playlist.id).removeValue()
                            }) {
                                Text("Eliminar", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}
