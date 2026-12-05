package com.tuapp.marblesalbum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MarblesApp()
        }
    }
}

enum class Screen { PAGES, GRID, ADD }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarblesApp() {
    var crashError by remember { mutableStateOf<String?>(null) }

    // Si hay un error, lo mostramos en pantalla
    if (crashError != null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Red), contentAlignment = Alignment.Center) {
            Text("ERROR:\n\n$crashError", color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(24.dp))
        }
        return
    }

    try {
        val viewModel: MarbleViewModel = viewModel()
        val marbles by viewModel.marbles.collectAsState()
        var screen by remember { mutableStateOf(Screen.PAGES) }
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Spacer(Modifier.height(24.dp))
                    Text("Marbles Album", modifier = Modifier.padding(16.dp), fontSize = 24.sp, fontFamily = FontFamily.Serif, color = InkColor)
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.ViewAgenda, contentDescription = null) },
                        label = { Text("Ver por páginas") },
                        selected = screen == Screen.PAGES,
                        onClick = { screen = Screen.PAGES; scope.launch { drawerState.close() } },
                        modifier = Modifier.padding(8.dp)
                    )
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Slideshow, contentDescription = "Diapositiva") },
                        label = { Text("Ver álbum completo") },
                        selected = screen == Screen.GRID,
                        onClick = { screen = Screen.GRID; scope.launch { drawerState.close() } },
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Mi Colección", fontFamily = FontFamily.Serif) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperBackground, titleContentColor = InkColor, navigationIconContentColor = InkColor)
                    )
                },
                floatingActionButton = {
                    if (screen != Screen.ADD) {
                        FloatingActionButton(onClick = { screen = Screen.ADD }, containerColor = OliveColor, contentColor = Color.White) {
                            Icon(Icons.Default.Add, contentDescription = "Agregar")
                        }
                    }
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding).fillMaxSize().background(PaperBackground)) {
                    when (screen) {
                        Screen.PAGES -> AlbumScreen(marbles = marbles)
                        Screen.GRID -> AlbumGridScreen(marbles = marbles, onMarbleClick = { })
                        Screen.ADD -> AddMarbleScreen(
                            onSave = { viewModel.addMarble(it); screen = Screen.PAGES },
                            onCancel = { screen = Screen.PAGES }
                        )
                    }
                }
            }
        }
    } catch (e: Throwable) {
        crashError = e.message ?: e.toString()
    }
}
