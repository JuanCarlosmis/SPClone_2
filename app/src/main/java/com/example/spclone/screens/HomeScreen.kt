package com.example.spclone.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onAlbumClick: (String) -> Unit = {},
    onNavigateToUser: () -> Unit,
    onNavigateToBuscar: () -> Unit,
    onCrearClick: () -> Unit,
    onNavigateToBiblioteca: () -> Unit
) {
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                onLogout = onLogout,
                onBuscarClick = onNavigateToBuscar,
                onBibliotecaClick = onNavigateToBiblioteca,
                onCrearClick = onCrearClick
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            item {
                FilterRow(onUserClick = onNavigateToUser)

                SectionTitle("Los éxitos del momento")
                MusicRow(
                    items = listOf(
                        "Éxitos Perú" to Pair("Bad Bunny, Fuerza Regida, Beéle, Maluma...",
                            "https://cdn.shopify.com/s/files/1/0643/7784/8031/files/BB_DROP_2_1080_x_700_px_4_540x.png?v=1659305578"),
                        "Éxitos del Ayer" to Pair("J Balvin, Myke Towers, Maluma...",
                            "https://t2.genius.com/unsafe/952x0/https%3A%2F%2Fimages.genius.com%2Fe7c9c4bb5e57dc888bfaada17162a1f6.1000x1000x1.png"),
                        "Viva Latino" to Pair("Fuerza Regida, Feid, J E...",
                            "https://akamai.sscdn.co/uploadfile/letras/albuns/4/f/d/b/3493331751652321.jpg")
                    ),
                    onItemClick = onAlbumClick
                )

                SectionTitle("Listas")
                MusicRow(
                    items = listOf(
                        "Top 50 - PERU" to Pair("Lo más escuchado hoy en Perú",
                            "https://charts-images.scdn.co/assets/locale_en/regional/weekly/region_pe_large.jpg"),
                        "Top 50 - GLOBAL" to Pair("Las canciones más reproducidas del mundo",
                            "https://charts-images.scdn.co/assets/locale_en/regional/weekly/region_global_large.jpg")
                    ),
                    onItemClick = onAlbumClick
                )

                SectionTitle("Recientes")
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun FilterRow(onUserClick: () -> Unit) {
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "U"
    val userInitial = userEmail.first().uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(text = userInitial, selected = false, onClick = onUserClick)
        FilterChip(text = "Todas", selected = true)
        FilterChip(text = "Música", selected = false)
        FilterChip(text = "Podcasts", selected = false)
    }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit = {}) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Color(0xFF1DB954) else Color.DarkGray,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = text, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun MusicRow(
    items: List<Pair<String, Pair<String, String>>>,
    onItemClick: (String) -> Unit = {}
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items) { (title, pair) ->
            val (desc, imageUrl) = pair
            Column(
                modifier = Modifier
                    .width(140.dp)
                    .clickable { onItemClick(title) }
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(140.dp),
                    color = Color.DarkGray
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUrl),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(text = desc, color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    onLogout: () -> Unit,
    onBuscarClick: () -> Unit,
    onBibliotecaClick: () -> Unit,
    onCrearClick: () -> Unit
) {
    NavigationBar(containerColor = Color.Black) {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Inicio", tint = Color.White) },
            label = { Text("Inicio", color = Color.White) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onBuscarClick() },
            icon = { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = Color.White) },
            label = { Text("Buscar", color = Color.White) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onBibliotecaClick() },
            icon = { Icon(Icons.Filled.Book, contentDescription = "Biblioteca", tint = Color.White) },
            label = { Text("Biblioteca", color = Color.White) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onCrearClick() },
            icon = { Icon(Icons.Filled.Add, contentDescription = "Crear Playlist", tint = Color.White) },
            label = { Text("Crear", color = Color.White) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onLogout() },
            icon = { Icon(Icons.Filled.ExitToApp, contentDescription = "Salir", tint = Color.White) },
            label = { Text("Salir", color = Color.White) }
        )
    }
}
