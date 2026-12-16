package com.puggles.pokedexdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puggles.pokedexdemo.ui.theme.PokedexDemoTheme
import androidx.compose.foundation.clickable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.grid.items

class MainActivity : ComponentActivity() {

    private val viewModel: PokemonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexDemoTheme {
                val navController = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "list",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("list") {
                            PokemonListScreen(
                                viewModel = viewModel, onPokemonClick = { id ->
                                    navController.navigate("detail/$id")
                                })
                        }
                        composable("detail/{pokemonId}") { backStackEntry ->
                            val pokemonId =
                                backStackEntry.arguments?.getString("pokemonId")?.toIntOrNull() ?: 1
                            PokemonDetailScreen(
                                pokemonId = pokemonId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    viewModel: PokemonViewModel, onPokemonClick: (Int) -> Unit
) {
    val pokemonList = viewModel.pokemonList.collectAsState().value
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentVersion = viewModel.currentVersion.collectAsState().value
    val loadFailed = viewModel.loadFailed.collectAsState().value
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val showBackToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 5 } }
    val caughtCount = pokemonList.count { it.isCaught }
    // controls message bar at bottom to show Pokemon marked caught and UNDO option
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val toggleWithUndo: (Pokemon) -> Unit = { pokemon ->
        val wasCaught = pokemon.isCaught
        viewModel.toggleCaught(pokemon.id)
        haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)

        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = if (wasCaught) "${pokemon.name} unmarked" else "${pokemon.name} marked caught",
                actionLabel = "UNDO",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.toggleCaught(pokemon.id)
            }
        }
    }
    var showFilters by remember { mutableStateOf(true) }
    // scrolling hides the filters, scrolling up shows
    val filterScrollWatcher = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // negative y moves down list; positive y is moves up list
                // 5f ignores tiny wiggles
                if (available.y < -5f) showFilters = false
                if (available.y > 5f) showFilters = true
                return Offset.Zero
            }
        }
    }
    // keeps search for what a user typed after opening Pokemon and returning
    var searchText by rememberSaveable { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    // all the picked types; empty = no type filter
    var pickedTypes by rememberSaveable { mutableStateOf(listOf<String>()) }
    var listStyle by rememberSaveable { mutableStateOf(ListStyle.FULL) }
    // only Pokemon shown that match the search
    val query = searchText.trim()
    // match a Pokemon in search with name, id/number, or type(s), ignoring case
    val filteredList = pokemonList.filter { pokemon ->
        val matchesSearch = query.isEmpty() || pokemon.name.contains(
            query, ignoreCase = true
        ) || pokemon.id.toString() == query.trimStart('0') || pokemon.types.any {
            it.startsWith(
                query, ignoreCase = true
            )
        }
        // no type picked, everything matches
        // otherwise, it must have at least one of the picked types
        val matchesType = pickedTypes.isEmpty() || pokemon.types.any { it in pickedTypes }
        // must match the search and the type
        matchesSearch && matchesType
    }

    // narrow the badge row as a user types into the search bar
    val matchingTypes = viewModel.gen1Types.filter { it.startsWith(query, ignoreCase = true) }
    // if nothing typed or no matches, show all types
    // else if the type matches, plus any other picked, can be un-picked
    val visibleTypes = if (matchingTypes.isEmpty()) {
        viewModel.gen1Types
    } else {
        viewModel.gen1Types.filter { it in matchingTypes || it in pickedTypes }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            viewModel.exportAllCaught { data ->
                scope.launch {
                    context.contentResolver.openOutputStream(it)?.use { stream ->
                        stream.write(data.toByteArray())
                    }
                    android.widget.Toast.makeText(
                        context, "Exported all versions", android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // launcher that opens the file picker when the user taps Import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val text = BufferedReader(InputStreamReader(stream)).use { reader ->
                        reader.readText()
                    }
                    viewModel.importAllCaught(text) { worked ->
                        val message = if (worked) "Imported all versions"
                        else "That file isn't a Kanto Dex backup"

                        android.widget.Toast.makeText(
                            context, message, android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("KANTO DEX", fontWeight = FontWeight.Bold) },

            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = gameColor(currentVersion),
                titleContentColor = onGameColor(currentVersion),
                actionIconContentColor = onGameColor(currentVersion)
            ),

            actions = {
                Row(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .background(Color.White, RoundedCornerShape(50))
                        .border(2.dp, Color.Black, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = ImageBitmap.imageResource(R.drawable.pokeball),
                        contentDescription = "Caught",
                        modifier = Modifier.size(18.dp),
                        filterQuality = FilterQuality.None
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "$caughtCount/${pokemonList.size}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                }
                DropdownMenu(
                    expanded = showMenu, onDismissRequest = { showMenu = false }) {

                    // view styles; ✓ marks the current one
                    DropdownMenuItem(
                        text = { Text(if (listStyle == ListStyle.FULL) "✓ List" else "List") },
                        onClick = {
                            showMenu = false
                            listStyle = ListStyle.FULL
                        })
                    DropdownMenuItem(
                        text = { Text(if (listStyle == ListStyle.COMPACT) "✓ Compact" else "Compact") },
                        onClick = {
                            showMenu = false
                            listStyle = ListStyle.COMPACT
                        })
                    DropdownMenuItem(
                        text = { Text(if (listStyle == ListStyle.GRID) "✓ Pokédex grid" else "Pokédex grid") },
                        onClick = {
                            showMenu = false
                            listStyle = ListStyle.GRID
                        })
                    HorizontalDivider()

                    DropdownMenuItem(text = { Text("Export Caught") }, onClick = {
                        showMenu = false
                        exportLauncher.launch("pokedex_caught.txt")
                    })
                    DropdownMenuItem(text = { Text("Restore Caught") }, onClick = {
                        showMenu = false
                        importLauncher.launch("*/*")
                    })
                    DropdownMenuItem(text = { Text("Reset All") }, onClick = {
                        showMenu = false
                        showResetDialog = true
                    })
                }
            })
        HorizontalDivider(thickness = 1.dp, color = Color.Black)

        AnimatedVisibility(visible = showFilters) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp, 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GameVersion.entries.forEach { version ->
                        Button(
                            onClick = { viewModel.setVersion(version) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (version == currentVersion) gameColor(version)
                                else MaterialTheme.colorScheme.surfaceVariant,

                                contentColor = if (version == currentVersion) onGameColor(version)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(version.name, maxLines = 1, softWrap = false)
                        }
                    }
                }
                // search box for a user's query
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text("Search name, number or type") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    // show X when there is text to clear from the search bar
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(50)
                )

                // row of type badges that a user can swipe through
                // can tap and un-tap a filter to select and clear it
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (pickedTypes.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { pickedTypes = emptyList() }
                                .padding(vertical = 6.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Clear types",
                                    modifier = Modifier.size(12.dp)
                                )
                                Text("CLEAR", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // types only fit what is typed by a user
                    visibleTypes.forEach { type ->
                        val isPicked = type in pickedTypes
                        Box(
                            modifier = Modifier
                                // when a type is chosen, fade others out
                                .alpha(if (pickedTypes.isEmpty() || isPicked) 1f else 0.35f)
                                .clip(RoundedCornerShape(50))
                                // add type or remove it if it's already picked
                                .clickable {
                                    pickedTypes =
                                        if (isPicked) pickedTypes - type else pickedTypes + type
                                }
                                .padding(vertical = 6.dp)) {
                            TypeBadge(type, picked = isPicked)
                        }
                    }
                }
            }
        }
//        HorizontalDivider(thickness = 1.dp, color = Color.Black)

        if (pokemonList.isEmpty() && loadFailed) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No internet connection", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Kanto Dex needs internet the first time to download the Pokédex. After that, it works offline.",
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                // calls retry() function in ViewModel to reload the Pokedex
                Button(
                    onClick = { viewModel.retry() }, colors = ButtonDefaults.buttonColors(
                        containerColor = gameColor(currentVersion),
                        contentColor = onGameColor(currentVersion)
                    )
                ) {
                    Text("Retry")
                }
            }

            // still loading (list empty, but hasn't failed)
        } else if (pokemonList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (filteredList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No Pokémon found", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Try a different name, number or type.", textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))

                // clear the search and picked types
                TextButton(onClick = {
                    searchText = ""
                    pickedTypes = emptyList()
                }) {
                    Text("Clear search")
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // grid when "Pokédex grid" is picked
                if (listStyle == ListStyle.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        state = gridState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(filterScrollWatcher)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)

                    ) {
                        items(filteredList) { pokemon ->
                            PokedexTile(
                                pokemon = pokemon,
                                version = currentVersion,
                                onToggleCaught = { toggleWithUndo(pokemon) },
                                onClick = { onPokemonClick(pokemon.id) })
                        }
                    }

                    // otherwise the list (List or Compact)
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(filterScrollWatcher)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(filteredList) { pokemon ->
                            PokemonItem(
                                pokemon = pokemon,
                                version = currentVersion,
                                style = listStyle,
                                onToggleCaught = { toggleWithUndo(pokemon) },
                                onClick = { onPokemonClick(pokemon.id) })

                            HorizontalDivider(
                                thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
                if (showBackToTop) {
                    val backToTopPress = remember { MutableInteractionSource() }
                    val goToTop: () -> Unit = {
                        showFilters = true
                        scope.launch { listState.animateScrollToItem(0) }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth(0.5f)
                            .height(64.dp)
//                            .background(Color.Red.copy(alpha = 0.25f))
                            .clickable(
                                interactionSource = backToTopPress, indication = null
                            ) { goToTop() })

                    // invisible safe zone around the button
                    // catches taps so the list behind can't be tapped
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
//                            .background(Color.Red.copy(alpha = 0.25f))
                            .clickable(
                                interactionSource = backToTopPress, indication = null
                            ) { goToTop() }
                            .padding(horizontal = 24.dp, vertical = 8.dp)) {
                        Button(
                            onClick = goToTop,
                            interactionSource = backToTopPress,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = gameColor(currentVersion),
                                contentColor = onGameColor(currentVersion)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.KeyboardArrowUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Back to top", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Reset all?") },
                text = { Text("This will clear every Pokémon caught for Red, Blue, and Yellow.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetDialog = false
                            viewModel.resetAll()
                            android.widget.Toast.makeText(
                                context, "All versions reset.", android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }) {
                        Text("Reset")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Cancel")
                    }
                })
        }
    }
}

// user has choice of layout for Pokédex list
enum class ListStyle { FULL, COMPACT, GRID }

@Composable
fun PokemonItem(
    pokemon: Pokemon,
    version: GameVersion,
    onToggleCaught: () -> Unit,
    onClick: () -> Unit,
    style: ListStyle = ListStyle.FULL
) {
    // compact gen1 original list style
    val isFull = style == ListStyle.FULL
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {

        // isFull shows sprite ONLY in the full list view for the Pokédex
        if (isFull) {
            val placeholder = BitmapPainter(
                ImageBitmap.imageResource(R.drawable.placeholder_pokeball),
                filterQuality = FilterQuality.None
            )

            coil.compose.AsyncImage(
                model = spriteUrl(pokemon.id, version),
                contentDescription = pokemon.name,
                modifier = Modifier.size(64.dp),
                filterQuality = FilterQuality.None,
                placeholder = placeholder, // show placeholder while loading sprite
                error = placeholder // show placeholder if not sprite loaded
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "#${pokemon.id.toString().padStart(3, '0')}  ${pokemon.name}",
                fontSize = if (isFull) 18.sp else 16.sp
            )
            if (isFull && pokemon.types.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pokemon.types.forEach { type ->
                        TypeBadge(type)
                    }
                }
            }
        }

        // gen1 style list in compact; uncaught Pokeball is faint and still tappable
        Box(modifier = Modifier.alpha(if (!isFull && !pokemon.isCaught) 0.25f else 1f)) {
            PokeBallButton(
                isCaught = pokemon.isCaught,
                onClick = onToggleCaught,
                size = if (isFull) 32.dp else 24.dp,
                tapPadding = if (isFull) 20.dp else 12.dp,
                extraStartPadding = 16.dp,
            )
        }
    }
}

// one tile in the Pokedex grid
// caught is full color; not caught is faded
@Composable
fun PokedexTile(
    pokemon: Pokemon,
    version: GameVersion,
    onToggleCaught: () -> Unit,
    onClick: () -> Unit
) {
//    val silhouetteColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val placeholder = BitmapPainter(
                ImageBitmap.imageResource(R.drawable.placeholder_pokeball),
                filterQuality = FilterQuality.None
            )

            coil.compose.AsyncImage(
                model = spriteUrl(pokemon.id, version),
                contentDescription = pokemon.name,
                modifier = Modifier
                    .size(128.dp)
                    .alpha(if(pokemon.isCaught) 1f else 0.3f),
                filterQuality = FilterQuality.None,
                placeholder = placeholder,
                error = placeholder

            )
            Text(
                "#${pokemon.id.toString().padStart(3, '0')}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                pokemon.name,
                fontSize = 16.sp,
                // long names get "..." instead of wrapping
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            PokeBallButton(
                isCaught = pokemon.isCaught,
                onClick = onToggleCaught,
                size = 24.dp,
                tapPadding = 10.dp
            )
        }
    }
}

@Composable
fun PokeBallButton(
    isCaught: Boolean,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    tapPadding: Dp = 8.dp,
    extraStartPadding: Dp = 0.dp
) {
    val pressState = remember { MutableInteractionSource() }

    // outer Box = the whole tap area (including the extra left space), with no highlight of its own
    Box(
        modifier = Modifier
            .clickable(
                interactionSource = pressState, indication = null
            ) { onClick() }
            .padding(start = extraStartPadding)) {
        Image(
            bitmap = ImageBitmap.imageResource(
                if (isCaught) R.drawable.pokeball else R.drawable.pokeball_gray
            ),
            contentDescription = if (isCaught) "Caught" else "Not caught",
            modifier = Modifier
                .clip(CircleShape)
                .indication(pressState, ripple())
                .padding(tapPadding)
                .size(size),
            filterQuality = FilterQuality.None
        )
    }
}

// labels for Pokemon types
@Composable
fun TypeBadge(type: String, picked: Boolean = false) {

    Text(
        text = if (picked) "✓ ${type.uppercase()}" else type.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = onTypeColor(type),
        modifier = Modifier
            .background(typeColor(type), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

// colors for each Pokemon type badge
fun typeColor(type: String): Color = when (type) {
    "normal" -> Color(0xFFA8A878)
    "fire" -> Color(0xFFF08030)
    "water" -> Color(0xFF6890F0)
    "electric" -> Color(0xFFF8D030)
    "grass" -> Color(0xFF78C850)
    "ice" -> Color(0xFF98D8D8)
    "fighting" -> Color(0xFFC03028)
    "poison" -> Color(0xFFA040A0)
    "ground" -> Color(0xFFE0C068)
    "flying" -> Color(0xFFA890F0)
    "psychic" -> Color(0xFFF85888)
    "bug" -> Color(0xFFA8B820)
    "rock" -> Color(0xFFB8A038)
    "ghost" -> Color(0xFF705898)
    "dragon" -> Color(0xFF7038F8)

    else -> Color.Gray
}

fun onTypeColor(type: String): Color = when (type) {
    "electric", "ice", "ground" -> Color.Black
    else -> Color.White
}