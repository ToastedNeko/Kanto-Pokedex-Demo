/*
* Calls PokeApi to get details for each Pokemon when a Pokemon is selected in the app
*
* */

package com.puggles.pokedexdemo

import android.R.attr.navigationIcon
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import java.nio.file.WatchEvent
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(pokemonId: Int, viewModel: PokemonViewModel, onBack: () -> Unit) {
    var detail by remember { mutableStateOf<PokemonDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    // goes up by 1 each time Retry is tapped,
    // which re-runs the download for this Pokémon's details
    var retryCount by remember { mutableIntStateOf(0) }
    var flavorTextEntries by remember { mutableStateOf<List<FlavorTextEntry>>(emptyList()) }
    var genus by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableStateOf(DexTab.INFO) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pokemonId, retryCount) {
        scope.launch {
            val saved = viewModel.detailCache.load(pokemonId)
            if (saved != null) {
                detail = saved.detail
                flavorTextEntries = saved.flavorTextEntries
                genus = saved.genus
                isLoading = false
            }

            try {
                val api = Retrofit.Builder().baseUrl("https://pokeapi.co/api/v2/")
                    .addConverterFactory(GsonConverterFactory.create()).build()
                    .create(PokemonApi::class.java)

                val freshDetail = api.getPokemonDetail(pokemonId)
                val species = api.getPokemonSpecies(pokemonId)
                val freshText = species.flavorTextEntries ?: emptyList()
                // pick English species title, ie "Seed Pokemon"
                val freshGenus = species.genera?.firstOrNull { it.language?.name == "en" }?.genus

                detail = freshDetail
                flavorTextEntries = freshText
                genus = freshGenus
                viewModel.detailCache.save(
                    pokemonId, SavedDetail(freshDetail, freshText, freshGenus)
                )

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (detail != null) {
        val p = detail!!
        val currentVersion = viewModel.currentVersion.collectAsState().value

        // match the caught or not caught state of each pokemon
        val pokemon = viewModel.pokemonList.collectAsState().value.find { it.id == pokemonId }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gameColor(currentVersion))
                // keeps the top row below the phone's status bar (clock, battery)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(
                        "◀ BACK", color = onGameColor(currentVersion), fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                val isCaught = pokemon?.isCaught == true
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable { viewModel.toggleCaught(pokemonId) }
                        .padding(start = 14.dp, end = 6.dp)) {
                    Text(
                        if (isCaught) "Caught" else "Catch",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    PokeBallButton(
                        isCaught = isCaught,
                        onClick = { viewModel.toggleCaught((pokemonId)) },
                        size = 24.dp,
                        tapPadding = 4.dp
                    )
                }
            }

            HorizontalDivider(thickness = 3.dp, color = Color.Black)

            // scrolling content
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // game colored block with all the boxes
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    val totalInches = (p.height * 3.93701).toInt()
                    val feet = totalInches / 12
                    val inches = totalInches % 12
                    val pounds = String.format(Locale.US, "%.1f", p.weight * 0.220462)
                    val versionName = currentVersion.name.lowercase()
                    val englishEntries = flavorTextEntries.filter { it.language?.name == "en" }
                    val flavorText =
                        (englishEntries.firstOrNull() { it.version?.name == versionName }
                            ?: englishEntries.firstOrNull())
                            ?.flavorText
                            ?.replace("\n", " ")?.replace("\u000c", " ")

                    // 1 card similar to gen 1 Pokedex
                    when (selectedTab) {
                        DexTab.INFO -> {
                            DexBox {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        coil.compose.AsyncImage(
                                            model = spriteUrl(p.id, currentVersion),
                                            contentDescription = p.name,
                                            modifier = Modifier
                                                .size(120.dp)
                                                .clipToBounds()
                                                .graphicsLayer(scaleX = 1.6f, scaleY = 1.6f),
                                            filterQuality = FilterQuality.None
                                        )
                                        Text("No.${p.id.toString().padStart(3, '0')}")
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            p.name.uppercase(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(genus?.removeSuffix(" Pokémon")?.uppercase() ?: "")
                                        Text("HT ${feet}′${inches.toString().padStart(2, '0')}″")
                                        Text("WT ${pounds}lb")
                                    }
                                }
                                DexRail()

                                if (!flavorText.isNullOrBlank()) {
                                    Text(text = flavorText, fontSize = 16.sp)
                                }
                            }
                        }

                        DexTab.STATS -> {
                            // stats box
                            DexBox {
                                Text(
                                    text = "Base Stats",
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                // get Gen 1 data from Gen1Stats
                                // lookup Pokemon's row
                                val stats = gen1Stats[p.id]
                                if (stats != null) {
                                    StatRow("HP", stats.hp)
                                    StatRow("ATTACK", stats.attack)
                                    StatRow("DEFENSE", stats.defense)
                                    StatRow("SPEED", stats.speed)
                                    StatRow("SPECIAL", stats.special)
                                }
                            }
                        }

                        DexTab.CRY, DexTab.AREA -> {
                            DexBox {
                                Text(
                                    "Coming soon",
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                DexBox {
                    Row {
                        DexMenuItem("INFO", picked = selectedTab == DexTab.INFO) {
                            selectedTab = DexTab.INFO
                        }
                        DexMenuItem("CRY", picked = selectedTab == DexTab.CRY) {
                            selectedTab = DexTab.CRY
                        }
                    }
                    Row {
                        DexMenuItem("AREA", picked = selectedTab == DexTab.AREA) {
                            selectedTab = DexTab.AREA
                        }
                        DexMenuItem("STATS", picked = selectedTab == DexTab.STATS) {
                            selectedTab = DexTab.STATS
                        }
                    }
                }
            }
        }

    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("No internet connection", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                isLoading = true
                retryCount++
            }) {
                Text("Retry")
            }
            TextButton(onClick = onBack) {
                Text("Back to list")
            }
        }
    }
}

// dexbox appearance
@Composable
fun DexBox(content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides Color.Black) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RectangleShape)
                .border(4.dp, Color.Black, RectangleShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}

// black line with small white squares, like gen 1 Pokédex divider
@Composable
fun DexRail(squares: Int = 8) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.Black)
        )
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(squares) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color.White)
                        .border(2.dp, Color.Black)
                )
            }
        }
    }

}

// options for detail screen's bottom menu
enum class DexTab { INFO, CRY, AREA, STATS }

@Composable
fun RowScope.DexMenuItem(label: String, picked: Boolean, onClick: () -> Unit) {
    Text(
        text = if (picked) "▶ $label" else "  $label",
        fontSize = 18.sp,
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 6.dp))
}

@Composable
fun StatRow(label: String, value: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text("$value")
    }
}

// formatting for stats
fun statLabel(apiName: String): String = if (apiName == "hp") {
    "HP"
} else {
    apiName.split("-").joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }
}