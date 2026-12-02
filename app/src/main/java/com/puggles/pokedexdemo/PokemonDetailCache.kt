package com.puggles.pokedexdemo

import android.content.Context
import com.google.gson.Gson
import java.io.File

data class SavedDetail(
    val detail: PokemonDetailResponse,
    val flavorTextEntries: List<FlavorTextEntry>
)

class PokemonDetailCache(context: Context){
    private val folder = context.filesDir
    private val gson = Gson()

    private fun fileFor(id: Int) = File(folder, "detail_$id.json")

    fun save(id: Int, saved: SavedDetail) {
        fileFor(id).writeText(gson.toJson(saved))
    }

    // if Pokemon was never saved, return null
    fun load(id: Int): SavedDetail? {
        val file = fileFor(id)
        if(!file.exists()) return null

        return try {
            gson.fromJson(file.readText(), SavedDetail::class.java)
        } catch (e: Exception) {
            null
        }
    }

}