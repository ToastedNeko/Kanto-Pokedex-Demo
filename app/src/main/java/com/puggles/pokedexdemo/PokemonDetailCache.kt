package com.puggles.pokedexdemo

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class SavedDetail(
    val detail: PokemonDetailResponse,
    val flavorTextEntries: List<FlavorTextEntry>,
    val genus: String? = null
)

class PokemonDetailCache(context: Context) {
    private val folder = context.filesDir
    private val gson = Gson()

    private fun fileFor(id: Int) = File(folder, "detail_$id.json")

    // faster performance opening; file work runs on background thread so the screen doesn't freeze
    suspend fun save(id: Int, saved: SavedDetail) = withContext(Dispatchers.IO) {
        fileFor(id).writeText(gson.toJson(saved))
    }

    // if Pokemon was never saved, return null
    suspend fun load(id: Int): SavedDetail? = withContext(Dispatchers.IO) {
        val file = fileFor(id)
        if (!file.exists()) return@withContext null

        try {
            gson.fromJson(file.readText(), SavedDetail::class.java)
        } catch (e: Exception) {
            null
        }
    }
}