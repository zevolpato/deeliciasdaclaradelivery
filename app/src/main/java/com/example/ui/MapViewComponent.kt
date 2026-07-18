package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import com.example.ui.theme.LogiBlue
import com.example.ui.theme.OnLogiBlue
import com.example.data.DeliveryEntity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapViewComponent(
    deliveries: List<DeliveryEntity>,
    selectedDelivery: DeliveryEntity?,
    onMarkerClick: (DeliveryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Configuração inicial padrão (Centro do Vale do Paraíba - Guaratinguetá)
    val defaultLocation = LatLng(-22.8139, -45.1925)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 12f)
    }

    // Anima a câmera para centralizar na entrega selecionada sempre que ela mudar
    LaunchedEffect(selectedDelivery) {
        selectedDelivery?.let {
            val destination = LatLng(it.latitude, it.longitude)
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(destination, 15f),
                durationMs = 1000
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("map_view_container")
    ) {
        // Renderiza o mapa integrado
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            deliveries.filter { !it.isCompleted }.forEach { delivery ->
                Marker(
                    state = MarkerState(position = LatLng(delivery.latitude, delivery.longitude)),
                    title = delivery.clientName,
                    snippet = "${delivery.street}, ${delivery.number} - ${delivery.city}",
                    onClick = {
                        onMarkerClick(delivery)
                        false // Retorna falso para manter o comportamento padrão (exibir info window)
                    }
                )
            }
        }

        // Botão flutuante no topo-direito do mapa para abrir o Google Maps
        IconButton(
            onClick = {
                val uri = if (selectedDelivery != null) {
                    "google.navigation:q=${selectedDelivery.latitude},${selectedDelivery.longitude}"
                } else {
                    "geo:-22.8139,-45.1925?q=Guaratinguetá"
                }
                val gmmIntentUri = Uri.parse(uri)
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                try {
                    context.startActivity(mapIntent)
                } catch (e: Exception) {
                    val fallbackUrl = if (selectedDelivery != null) {
                        "https://www.google.com/maps/search/?api=1&query=${selectedDelivery.latitude},${selectedDelivery.longitude}"
                    } else {
                        "https://www.google.com/maps/search/?api=1&query=Guaratinguetá"
                    }
                    val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl))
                    context.startActivity(fallbackIntent)
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(44.dp)
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f), CircleShape)
                .testTag("general_open_maps_button")
        ) {
            Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Abrir no Google Maps",
                tint = LogiBlue,
                modifier = Modifier.size(22.dp)
            )
        }

        // Card flutuante sobre o mapa detalhando o ponto atual em foco
        AnimatedVisibility(
            visible = selectedDelivery != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        ) {
            selectedDelivery?.let { delivery ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📍 Entrega selecionada",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Text(
                                    text = "${delivery.clientName} - ${delivery.paymentStatus}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${delivery.street}, ${delivery.number} — ${delivery.city}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Coord: %.5f, %.5f".format(delivery.latitude, delivery.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Botão para abrir o Google Maps e traçar rota
                            androidx.compose.material3.Button(
                                onClick = {
                                    val gmmIntentUri = Uri.parse("google.navigation:q=${delivery.latitude},${delivery.longitude}")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                        setPackage("com.google.android.apps.maps")
                                    }
                                    try {
                                        context.startActivity(mapIntent)
                                    } catch (e: Exception) {
                                        val fallbackUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${delivery.latitude},${delivery.longitude}")
                                        val fallbackIntent = Intent(Intent.ACTION_VIEW, fallbackUri)
                                        context.startActivity(fallbackIntent)
                                    }
                                },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = LogiBlue,
                                    contentColor = OnLogiBlue
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("open_gmaps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = "Abrir Google Maps",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ROTA",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
