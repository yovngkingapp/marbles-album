package com.tuapp.marblesalbum

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

@Composable
fun AlbumGridScreen(
    marbles: List<Marble>,
    onMarbleClick: (Marble) -> Unit
) {
    if (marbles.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PaperBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay canicas aún",
                fontSize = 18.sp,
                color = InkColor.copy(alpha = 0.6f)
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2), // 2 columnas
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(marbles, key = { it.id }) { marble ->
            MarbleGridItem(marble = marble, onClick = { onMarbleClick(marble) })
        }
    }
}

@Composable
fun MarbleGridItem(marble: Marble, onClick: () -> Unit) {
    val ringColor = when (marble.estado) {
        "TENGO" -> OliveColor
        "QUIERO" -> TerracottaColor
        else -> StoneColor
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .border(4.dp, ringColor, CircleShape)
        ) {
            if (marble.fotoUri.isNotEmpty() && File(marble.fotoUri).exists()) {
                AsyncImage(
                    model = File(marble.fotoUri),
                    contentDescription = marble.apodo,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE0D5C0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?", fontSize = 40.sp, color = InkColor.copy(alpha = 0.3f))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            marble.apodo.ifEmpty { "Sin nombre" },
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            color = InkColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
