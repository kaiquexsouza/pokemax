package com.example.pokemax

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest

@Composable
fun PokemonTypeBadge(
    typeName: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 11
) {
    val bgColor = getPokemonTypeColor(typeName)
    val ptName = translatePokemonType(typeName)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = ptName,
            color = Color.White,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PokemonCard(
    pokemon: Pokemon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeBrush = getPokemonTypeBrush(pokemon.details?.types)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = "#${pokemon.id}",
                        color = Color.DarkGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val types = pokemon.details?.types
                    if (!types.isNullOrEmpty()) {
                        types.forEach { slot ->
                            PokemonTypeBadge(
                                typeName = slot.type.name,
                                fontSize = 9
                            )
                        }
                    } else {
                        PokemonTypeBadge(typeName = "normal", fontSize = 9)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = pokemon.pixelArtUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(90.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(typeBrush)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pokemon.name.replaceFirstChar { it.uppercase() },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun PokemonDetailHeader(
    pokemon: PokemonDetail,
    isShiny: Boolean,
    onToggleShiny: () -> Unit,
    onPlayCry: () -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typeBrush = getPokemonTypeBrush(pokemon.types)
    val scrimBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.25f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.25f)
            )
        )
    }
    val context = LocalContext.current

    val activeGifUrl = if (isShiny) pokemon.shinyAnimatedGifUrl else pokemon.animatedGifUrl
    val activeFallbackUrl = if (isShiny) pokemon.shinyFallbackImageUrl else pokemon.fallbackImageUrl

    val gifRequest = remember(pokemon.id, isShiny) {
        ImageRequest.Builder(context)
            .data(activeGifUrl)
            .decoderFactory(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoderDecoder.Factory()
                } else {
                    GifDecoder.Factory()
                }
            )
            .crossfade(true)
            .build()
    }

    var currentImageModel by remember(pokemon.id, isShiny) { mutableStateOf<Any>(gifRequest) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(typeBrush)
            .background(scrimBrush)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onBackClicked,
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Voltar",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = pokemon.name.uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            ) {
                Text(
                    text = pokemon.formattedId,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = onPlayCry,
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.30f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🔊", fontSize = 13.sp)
                    Text(
                        text = "Ouvir",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AsyncImage(
                model = currentImageModel,
                contentDescription = pokemon.name,
                onError = {
                    if (currentImageModel != activeFallbackUrl) {
                        currentImageModel = activeFallbackUrl
                    }
                },
                modifier = Modifier.size(170.dp)
            )

            Surface(
                onClick = onToggleShiny,
                shape = RoundedCornerShape(20.dp),
                color = if (isShiny) Color(0xFFFFD700) else Color.Black.copy(alpha = 0.30f),
                border = BorderStroke(1.dp, if (isShiny) Color(0xFFFFD700) else Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "✦",
                        fontSize = 14.sp,
                        color = if (isShiny) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Shiny",
                        color = if (isShiny) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = pokemon.formattedWeight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Peso",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.types.forEach { slot ->
                        PokemonTypeBadge(typeName = slot.type.name, fontSize = 11)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = pokemon.formattedHeight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Altura",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun PokedexDescriptionCard(
    descriptions: List<String>,
    onSpeakDescription: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (descriptions.isEmpty()) return

    var currentIndex by remember(descriptions) { mutableStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, descriptions.lastIndex)
    val total = descriptions.size

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "DESCRIÇÃO DA POKÉDEX",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = { onSpeakDescription(descriptions[safeIndex]) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(text = "🗣️", fontSize = 14.sp)
                    }
                }

                if (total > 1) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                currentIndex = if (safeIndex > 0) safeIndex - 1 else total - 1
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text(text = "◀", fontSize = 12.sp, color = Color.DarkGray)
                        }

                        Text(
                            text = "${safeIndex + 1} / $total",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.DarkGray
                        )

                        IconButton(
                            onClick = {
                                currentIndex = if (safeIndex < total - 1) safeIndex + 1 else 0
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text(text = "▶", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "\"${descriptions[safeIndex]}\"",
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                color = Color.Black,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun PokemonDetailTabs(
    selectedTab: DetailTab,
    hasEvolution: Boolean,
    onTabSelected: (DetailTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val availableTabs = if (hasEvolution) {
        listOf(DetailTab.STATS, DetailTab.MOVES, DetailTab.EVOL)
    } else {
        listOf(DetailTab.STATS, DetailTab.MOVES)
    }

    val selectedIndex = availableTabs.indexOf(selectedTab).coerceAtLeast(0)

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier.fillMaxWidth(),
        containerColor = Color.Transparent,
        contentColor = Color.White
    ) {
        availableTabs.forEach { tab ->
            Tab(
                selected = (selectedTab == tab),
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = tab.name,
                        fontSize = 16.sp,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTab == tab) Color.White else Color.White.copy(alpha = 0.7f)
                    )
                }
            )
        }
    }
}

@Composable
fun StatBar(
    statName: String,
    value: Int,
    maxVal: Int = 255
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value.toFloat() / maxVal).coerceIn(0.02f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "StatProgress"
    )

    val (statLabel, statGradient) = when (statName.lowercase()) {
        "hp" -> "HP" to listOf(Color(0xFF2E7D32), Color(0xFF4CAF50))
        "attack", "atq" -> "ATQ" to listOf(Color(0xFFD32F2F), Color(0xFFFF5722))
        "defense", "def" -> "DEF" to listOf(Color(0xFF1565C0), Color(0xFF2196F3))
        "special-attack", "sp.atq" -> "SP.ATQ" to listOf(Color(0xFF7B1FA2), Color(0xFFAB47BC))
        "special-defense", "sp.def" -> "SP.DEF" to listOf(Color(0xFF00695C), Color(0xFF26A69A))
        "speed", "veloc" -> "VELOC" to listOf(Color(0xFF00838F), Color(0xFF00E5FF))
        else -> translateStatName(statName) to listOf(Color(0xFF38BDF8), Color(0xFF818CF8))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statLabel,
            modifier = Modifier.width(68.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.15f),
            modifier = Modifier.width(42.dp)
        ) {
            Text(
                text = value.toString(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.20f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(statGradient))
            )
        }
    }
}

@Composable
fun EvolutionChainView(
    evolutionSteps: List<EvolutionStep>,
    onPokemonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        evolutionSteps.forEach { step ->
            val fromGifRequest = remember(step.fromSpeciesId) {
                ImageRequest.Builder(context)
                    .data("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/${step.fromSpeciesId}.gif")
                    .decoderFactory(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            ImageDecoderDecoder.Factory()
                        } else {
                            GifDecoder.Factory()
                        }
                    )
                    .crossfade(true)
                    .build()
            }
            var fromModel by remember(step.fromSpeciesId) { mutableStateOf<Any>(fromGifRequest) }

            val toGifRequest = remember(step.toSpeciesIdOrName) {
                ImageRequest.Builder(context)
                    .data(if (step.isMega) "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/${step.toSpeciesId}.gif" else "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/${step.toSpeciesId}.gif")
                    .decoderFactory(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            ImageDecoderDecoder.Factory()
                        } else {
                            GifDecoder.Factory()
                        }
                    )
                    .crossfade(true)
                    .build()
            }
            var toModel by remember(step.toSpeciesIdOrName) { mutableStateOf<Any>(toGifRequest) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onPokemonClick(step.fromSpeciesIdOrName) }
                    ) {
                        Text(
                            text = "Forma Base:",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AsyncImage(
                            model = fromModel,
                            contentDescription = step.fromSpeciesName,
                            onError = {
                                fromModel = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${step.fromSpeciesId}.png"
                            },
                            modifier = Modifier.size(70.dp)
                        )
                        Text(
                            text = step.fromSpeciesName.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "+",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = step.requirement,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "=",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onPokemonClick(step.toSpeciesIdOrName) }
                    ) {
                        Text(
                            text = if (step.isMega) "Mega Evolução:" else "Resultado:",
                            fontSize = 12.sp,
                            color = if (step.isMega) MaterialTheme.colorScheme.primary else Color.Gray,
                            fontWeight = if (step.isMega) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AsyncImage(
                            model = toModel,
                            contentDescription = step.toSpeciesName,
                            onError = {
                                toModel = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${step.toSpeciesId}.png"
                            },
                            modifier = Modifier.size(70.dp)
                        )
                        Text(
                            text = step.toSpeciesName.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoveDetailDialog(
    moveDetailUiState: MoveDetailUiState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detalhes do Ataque",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Text(
                            text = "✕",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (moveDetailUiState) {
                    is MoveDetailUiState.Loading -> {
                        PokemonLoadingIndicator(modifier = Modifier.padding(24.dp), size = 80.dp)
                    }
                    is MoveDetailUiState.Success -> {
                        val move = moveDetailUiState.moveDetail
                        val movePtName = translateMoveName(move.name)

                        Text(
                            text = movePtName.uppercase(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PokemonTypeBadge(typeName = move.type.name)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Gray)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = translateDamageClass(move.damageClass?.name),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Poder", fontSize = 12.sp, color = Color.Gray)
                                Text(text = move.power?.toString() ?: "--", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Precisão", fontSize = 12.sp, color = Color.Gray)
                                Text(text = if (move.accuracy != null) "${move.accuracy}%" else "--", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "PP", fontSize = 12.sp, color = Color.Gray)
                                Text(text = move.pp?.toString() ?: "--", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "\"${move.description}\"",
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        )

                        if (!move.effectText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Efeito Secundário: ${move.effectText}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    is MoveDetailUiState.Error -> {
                        Text(
                            text = moveDetailUiState.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun PokemonLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    val context = LocalContext.current
    val gifRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.carrega)
            .decoderFactory(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoderDecoder.Factory()
                } else {
                    GifDecoder.Factory()
                }
            )
            .crossfade(true)
            .build()
    }

    AsyncImage(
        model = gifRequest,
        contentDescription = "Carregando...",
        modifier = modifier.size(size)
    )
}

@Composable
fun TypeEffectivenessCard(
    types: List<PokemonTypeSlot>,
    modifier: Modifier = Modifier
) {
    val effectiveness = remember(types) { calculateTypeEffectiveness(types) }

    val hasWeakness = effectiveness.quadWeaknesses.isNotEmpty() || effectiveness.doubleWeaknesses.isNotEmpty()
    val hasResistance = effectiveness.quadResistances.isNotEmpty() || effectiveness.doubleResistances.isNotEmpty()
    val hasImmunity = effectiveness.immunities.isNotEmpty()

    if (!hasWeakness && !hasResistance && !hasImmunity) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "EFETIVIDADE DE TIPOS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (effectiveness.quadWeaknesses.isNotEmpty()) {
                TypeMultiplierGroup(
                    label = "Fraqueza Dupla (4x)",
                    labelColor = Color(0xFFD32F2F),
                    types = effectiveness.quadWeaknesses
                )
            }

            if (effectiveness.doubleWeaknesses.isNotEmpty()) {
                TypeMultiplierGroup(
                    label = "Fraqueza (2x)",
                    labelColor = Color(0xFFE53935),
                    types = effectiveness.doubleWeaknesses
                )
            }

            if (effectiveness.doubleResistances.isNotEmpty()) {
                TypeMultiplierGroup(
                    label = "Resistência (0.5x)",
                    labelColor = Color(0xFF2E7D32),
                    types = effectiveness.doubleResistances
                )
            }

            if (effectiveness.quadResistances.isNotEmpty()) {
                TypeMultiplierGroup(
                    label = "Resistência Dupla (0.25x)",
                    labelColor = Color(0xFF1B5E20),
                    types = effectiveness.quadResistances
                )
            }

            if (effectiveness.immunities.isNotEmpty()) {
                TypeMultiplierGroup(
                    label = "Imunidade (0x)",
                    labelColor = Color(0xFF455A64),
                    types = effectiveness.immunities
                )
            }
        }
    }
}

@Composable
private fun TypeMultiplierGroup(
    label: String,
    labelColor: Color,
    types: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = labelColor
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            types.forEach { typeName ->
                PokemonTypeBadge(typeName = typeName, fontSize = 10)
            }
        }
    }
}

