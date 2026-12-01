/*
* Saves downloaded Pokemon list--the names and types--to a file
* located on the phone. This will allow a user to access the Pokemon's data offline.
*
* */

package com.puggles.pokedexdemo

import android.content.Context
import com.google.gson.Gson
import java.io.File

class PokemonListCache(context: Context) {
    private val file = File(context.filesDir, " pokemon_list.json")
    private val gson = Gson()

    // save the list to the file as a JSON
    fun save(list: List<Pokemon>) {
        file.writeText(gson.toJson(list))
    }

    fun load(): List<Pokemon> {
        if (!file.exists()) return emptyList()

        return try {
            gson.fromJson(file.readText(), Array<Pokemon>::class.java)?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}