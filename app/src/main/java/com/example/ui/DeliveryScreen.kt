package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DeliveryEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryScreen(
    viewModel: DeliveryViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var prefillDelivery by remember { mutableStateOf<DeliveryEntity?>(null) }

    LaunchedEffect(state.error) {
        state.error?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LogiBlue)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "@DeeliciasdaClara-Delivery",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnLogiBlueContainer,
                                letterSpacing = (-0.5).sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = LogiDarkText
                    ),
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.selectDelivery(null)
                                viewModel.setSearchQuery("")
                                viewModel.selectDateFilter("Todas")
                            },
                            modifier = Modifier.testTag("reset_selection_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Limpar Filtros e Seleção",
                                tint = LogiDarkText
                            )
                        }
                    },
                    modifier = Modifier.testTag("app_top_bar")
                )
                // Divisor inferior sutil do design
                HorizontalDivider(color = LogiLightGrayBorder, thickness = 1.dp)
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(LogiBackground)
    ) { innerPadding ->
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LogiBackground)
                .padding(innerPadding)
                .testTag("delivery_screen_scrollable"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // 1. Formulário de Cadastro (Dentro de um card com fundo branco e borda sutil)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    border = CardDefaults.outlinedCardBorder(enabled = true),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DeliveryForm(
                            onAddDelivery = { name, street, num, city, payStatus, timestamp ->
                                viewModel.addDelivery(name, street, num, city, payStatus, timestamp)
                            },
                            prefillDelivery = prefillDelivery,
                            onPrefillHandled = { prefillDelivery = null }
                        )
                    }
                }
            }

            // 2. Mapa de Localização (Mostra as entregas filtradas no dia selecionado)
            item {
                Column {
                    MapViewComponent(
                        deliveries = state.filteredDeliveries,
                        selectedDelivery = state.selectedDelivery,
                        onMarkerClick = { delivery ->
                            viewModel.selectDelivery(delivery)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Mapa de Localização",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LogiDarkText,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )
                }
            }

            // 3. Busca, Filtro e Lista de Entregas Agrupadas por Dia
            item {
                DeliveryList(
                    deliveries = state.filteredDeliveries,
                    availableDates = state.availableDates,
                    selectedDateFilter = state.selectedDateFilter,
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    onDateFilterSelect = { viewModel.selectDateFilter(it) },
                    selectedDelivery = state.selectedDelivery,
                    onDeliveryClick = { viewModel.selectDelivery(it) },
                    onDeleteClick = { viewModel.deleteDelivery(it) },
                    onToggleCompletionClick = { viewModel.toggleDeliveryCompletion(it) },
                    onReplicateAddressClick = { prefillDelivery = it }
                )
            }
        }
    }
}
