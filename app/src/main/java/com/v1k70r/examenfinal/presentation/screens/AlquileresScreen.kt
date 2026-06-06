package com.v1k70r.examenfinal.presentation.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v1k70r.examenfinal.domain.model.UiState
import com.v1k70r.examenfinal.presentation.components.HabitacionCard
import com.v1k70r.examenfinal.presentation.viewmodel.HabitacionesViewModel
import com.v1k70r.examenfinal.presentation.viewmodel.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlquileresScreen(viewModel: HabitacionesViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val query by viewModel.query.collectAsState()
    val selectedHabitacion by viewModel.selectedHabitacion.collectAsState()
    val favoritos by viewModel.favoritos.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val precioRange by viewModel.precioRange.collectAsState()
    val isGridView by viewModel.isGridView.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val listaFiltrada by viewModel.listaFiltrada.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    if (selectedHabitacion != null) {
        val h = selectedHabitacion!!
        DetalleScreen(
            habitacion = h,
            isFavorito = favoritos.contains(h.id),
            onBack = { viewModel.clearSeleccion() },
            onContactar = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(h.url))
                context.startActivity(intent)
            },
            onToggleFavorito = { viewModel.toggleFavorito(h.id) },
            onMapa = {
                val uri = "geo:${h.latitud},${h.longitud}?q=${h.referencia}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                context.startActivity(intent)
            }
        )
        return
    }

    val sortLabel = when (sortOrder) {
        SortOrder.NONE -> "\u2195"
        SortOrder.ASC -> "\u2191 Precio"
        SortOrder.DESC -> "\u2193 Precio"
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Alquileres",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.actualizarQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                placeholder = { Text("Buscar por ciudad...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { viewModel.toggleSort() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sortOrder != SortOrder.NONE)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(sortLabel, color = Color.White, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = { viewModel.toggleViewMode() }) {
                        Text(
                            if (isGridView) "\u2630" else "\u25A6",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = "${listaFiltrada.size} ${if (listaFiltrada.size == 1) "habitaci\u00F3n" else "habitaciones"}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            RangeSlider(
                value = precioRange,
                onValueChange = { viewModel.actualizarPrecioRange(it) },
                valueRange = 0f..500f,
                steps = 9,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Q 0", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                Text("Q 500", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }

            when (val state = uiState) {
                is UiState.Loading -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        items(5) {
                            ShimmerCard()
                        }
                    }
                }
                is UiState.Success -> {
                    if (listaFiltrada.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron habitaciones",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    } else {
                        PullToRefreshBox(
                            isRefreshing = isRefreshing,
                            onRefresh = { viewModel.refresh() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (isGridView) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                ) {
                                    items(listaFiltrada, key = { it.id }) { habitacion ->
                                        HabitacionCard(
                                            habitacion = habitacion,
                                            isFavorito = favoritos.contains(habitacion.id),
                                            isGrid = true,
                                            onCardClick = { viewModel.selectHabitacion(habitacion) },
                                            onContactar = {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(habitacion.url))
                                                context.startActivity(intent)
                                            },
                                            onToggleFavorito = { viewModel.toggleFavorito(habitacion.id) }
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 8.dp)
                                ) {
                                    items(listaFiltrada, key = { it.id }) { habitacion ->
                                        HabitacionCard(
                                            habitacion = habitacion,
                                            isFavorito = favoritos.contains(habitacion.id),
                                            isGrid = false,
                                            onCardClick = { viewModel.selectHabitacion(habitacion) },
                                            onContactar = {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(habitacion.url))
                                                context.startActivity(intent)
                                            },
                                            onToggleFavorito = { viewModel.toggleFavorito(habitacion.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShimmerCard() {
    val transition = rememberInfiniteTransition()
    val alpha = transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.LightGray.copy(alpha = alpha.value))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.LightGray.copy(alpha = alpha.value))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.LightGray.copy(alpha = alpha.value))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.LightGray.copy(alpha = alpha.value))
                )
            }
        }
    }
}
