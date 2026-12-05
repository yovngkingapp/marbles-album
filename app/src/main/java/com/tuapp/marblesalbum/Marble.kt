package com.tuapp.marblesalbum

import java.util.UUID

data class Marble(
    var id: String = UUID.randomUUID().toString(),
    var apodo: String = "",
    var fotoUri: String = "",
    var estado: String = "TENGO", // TENGO / QUIERO / NO_COMPRAR
    var fechaObtencion: Long = System.currentTimeMillis(),
    var quienMeLaDio: String = "",
    var esFavorita: Boolean = false,
    var infoExtra: String = ""
)
