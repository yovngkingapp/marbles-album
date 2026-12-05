package com.tuapp.marblesalbum

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object SimpleStore {
    private const val PREFS = "marbles_prefs"
    private const val KEY = "marbles"

    fun save(context: Context, marbles: List<Marble>) {
        val arr = JSONArray()
        marbles.forEach { m ->
            val obj = JSONObject().apply {
                put("id", m.id)
                put("apodo", m.apodo)
                put("fotoUri", m.fotoUri)
                put("estado", m.estado)
                put("fechaObtencion", m.fechaObtencion)
                put("quienMeLaDio", m.quienMeLaDio)
                put("esFavorita", m.esFavorita)
                put("infoExtra", m.infoExtra)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    fun load(context: Context): List<Marble> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        val arr = JSONArray(json)
        val list = mutableListOf<Marble>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                Marble(
                    id = o.getString("id"),
                    apodo = o.getString("apodo"),
                    fotoUri = o.getString("fotoUri"),
                    estado = o.getString("estado"),
                    fechaObtencion = o.getLong("fechaObtencion"),
                    quienMeLaDio = o.getString("quienMeLaDio"),
                    esFavorita = o.getBoolean("esFavorita"),
                    infoExtra = o.getString("infoExtra")
                )
            )
        }
        return list
    }
}
