package com.tuapp.marblesalbum

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

// Paleta del álbum
val PaperBackground = Color(0xFFF5F0E6)
val InkColor = Color(0xFF3E3A35)
val OliveColor = Color(0xFF6B8E23)
val TerracottaColor = Color(0xFFCD853F)
val StoneColor = Color(0xFF8C8C8C)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumScreen(marbles: List<Marble>) {
    if (marbles.isEmpty()) {
        EmptyAlbum()
        return
    }
    val pagerState = rememberPagerState(pageCount = { marbles.size })
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            MarblePage(marbles[page])
        }
    }
}

@Composable
fun EmptyAlbum() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Tu álbum está vacío",
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif,
                color = InkColor
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Toca el botón + para agregar tu primera canica",
                fontSize = 14.sp,
                color = InkColor.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MarblePage(marble: Marble) {
    val ringColor = when (marble.estado) {
        "TENGO" -> OliveColor
        "QUIERO" -> TerracottaColor
        else -> StoneColor
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (marble.fotoUri.isNotEmpty() && File(marble.fotoUri).exists()) {
                AsyncImage(
                    model = File(marble.fotoUri),
                    contentDescription = marble.apodo,
                    modifier = Modifier
                        .size(260.dp)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .border(6.dp, ringColor, CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFFE0D5C0))
                        .border(6.dp, ringColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?", fontSize = 80.sp, color = InkColor.copy(alpha = 0.3f))
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        Text(
            marble.apodo.ifEmpty { "Sin nombre" },
            fontSize = 32.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.SemiBold,
            color = InkColor,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            when (marble.estado) {
                "TENGO" -> "En la colección"
                "QUIERO" -> "En la lista de deseos"
                else -> "Descartada"
            },
            fontSize = 14.sp,
            color = ringColor,
            fontWeight = FontWeight.Medium
        )
        if (marble.esFavorita) {
            Spacer(Modifier.height(8.dp))
            Text("♥ Favorita", color = Color(0xFFB22222), fontSize = 14.sp)
        }
        if (marble.quienMeLaDio.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "De: ${marble.quienMeLaDio}",
                fontSize = 13.sp,
                color = InkColor.copy(alpha = 0.7f)
            )
        }
        if (marble.infoExtra.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                marble.infoExtra,
                fontSize = 13.sp,
                color = InkColor.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}
