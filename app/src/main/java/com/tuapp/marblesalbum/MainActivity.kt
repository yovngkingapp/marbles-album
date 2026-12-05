package com.tuapp.marblesalbum

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel

enum class Screen { ALBUM, ADD }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MarblesApp()
        }
    }
}

@Composable
fun MarblesApp() {
    val viewModel: MarbleViewModel = viewModel()
    val marbles by viewModel.marbles.collectAsState()
    var screen by remember { mutableStateOf(Screen.ALBUM) }

    Scaffold(
        floatingActionButton = {
            if (screen == Screen.ALBUM) {
                FloatingActionButton(
                    onClick = { screen = Screen.ADD },
                    containerColor = OliveColor,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(PaperBackground)
        ) {
            when (screen) {
                Screen.ALBUM -> AlbumScreen(marbles = marbles)
                Screen.ADD -> AddMarbleScreen(
                    onSave = {
                        viewModel.addMarble(it)
                        screen = Screen.ALBUM
                    },
                    onCancel = { screen = Screen.ALBUM }
                )
            }
        }
    }
}
