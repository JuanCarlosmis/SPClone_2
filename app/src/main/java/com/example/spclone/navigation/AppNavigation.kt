package com.example.spclone.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.spclone.screens.*
import com.google.firebase.auth.FirebaseAuth
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var isLoggedIn by remember {
        mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "home" else "login",
        modifier = modifier
    ) {

        // ✅ Login
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    isLoggedIn = true
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // ✅ Registro
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = {
                    isLoggedIn = true
                    navController.navigate("home") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ✅ Pantalla principal
        composable("home") {
            HomeScreen(
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    isLoggedIn = false
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onAlbumClick = { albumTitle ->
                    val encodedTitle = URLEncoder.encode(albumTitle, StandardCharsets.UTF_8.toString())
                    navController.navigate("album/$encodedTitle")
                },
                onNavigateToUser = {
                    navController.navigate("user")
                },
                onNavigateToBuscar = {
                    navController.navigate("buscar")
                },
                onNavigateToBiblioteca = {
                    navController.navigate("biblioteca")
                },
                onCrearClick = {
                    navController.navigate("crear_Playlist")
                }
            )
        }

        // ✅ Pantalla de usuario
        composable("user") {
            UserScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ✅ Detalle de álbum
        composable(
            route = "album/{albumTitle}",
            arguments = listOf(navArgument("albumTitle") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedTitle = backStackEntry.arguments?.getString("albumTitle") ?: ""
            val albumTitle = URLDecoder.decode(encodedTitle, StandardCharsets.UTF_8.toString())

            AlbumScreen(
                albumTitle = albumTitle,
                onBackClick = {
                    navController.popBackStack()
                },
                onSongClick = { song ->
                    println("🎵 Reproduciendo: ${song.title} - ${song.artist}")
                }
            )
        }

        // ✅ Buscar
        composable("buscar") {
            BuscarScreen(
                onSongSelected = { song ->
                    println("🎶 Seleccionado: ${song.title}")
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ✅ Crear playlist
        composable("crear_Playlist") {
            CrearPlaylistScreen(
                navController = navController,
                onBack = {
                    navController.popBackStack()
                    true
                }
            )
        }

        // ✅ Editar playlist
        composable(
            route = "editar_playlist/{playlistId}/{playlistName}/{albumTitle}",
            arguments = listOf(
                navArgument("playlistId") { type = NavType.StringType },
                navArgument("playlistName") { type = NavType.StringType },
                navArgument("albumTitle") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""
            val playlistNameEncoded = backStackEntry.arguments?.getString("playlistName") ?: ""
            val albumTitleEncoded = backStackEntry.arguments?.getString("albumTitle") ?: ""

            val playlistName = URLDecoder.decode(playlistNameEncoded, StandardCharsets.UTF_8.toString())
            val albumTitle = URLDecoder.decode(albumTitleEncoded, StandardCharsets.UTF_8.toString())

            EditarPlaylistScreen(
                playlistId = playlistId,
                playlistName = playlistName,
                albumTitle = albumTitle,
                navController = navController
            )
        }

        // ✅ Biblioteca
        composable("biblioteca") {
            BibliotecaScreen(
                navController = navController,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
