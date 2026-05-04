package com.gabrielpeixoto.lcoolougasolinaestendido
import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.Manifest


object PostoStorage {

    private const val KEY = "postos"
    private val gson = Gson()

    fun salvar(context: Context, lista: List<Posto>) {
        val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
        val json = gson.toJson(lista)
        prefs.edit().putString(KEY, json).apply()
    }

    fun carregar(context: Context): MutableList<Posto> {
        val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
        val json = prefs.getString(KEY, null)

        if (json.isNullOrEmpty()) return mutableListOf()

        val type = object : TypeToken<MutableList<Posto>>() {}.type
        return gson.fromJson(json, type)
    }
}