package com.tuapp.marblesalbum

import java.util.UUID

data class Marble(
    val id: String = UUID.randomUUID().toString(),
    val apodo: String = "",
    val fotoUri: String = "",
    val estado: String = "TENGO", // TENGO / QUIERO / NO_COMPRAR
    val fechaObtencion: Long = System.currentTimeMillis(),
    val quienMeLaDio: String = "",
    val esFavorita: Boolean = false,
    val infoExtra: String = ""
)
