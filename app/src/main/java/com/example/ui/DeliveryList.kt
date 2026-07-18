package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeliveryEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeliveryList(
    deliveries: List<DeliveryEntity>,
    availableDates: List<String>,
    selectedDateFilter: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onDateFilterSelect: (String) -> Unit,
    selectedDelivery: DeliveryEntity?,
    onDeliveryClick: (DeliveryEntity) -> Unit,
    onDeleteClick: (DeliveryEntity) -> Unit,
    onToggleCompletionClick: (DeliveryEntity) -> Unit,
    onReplicateAddressClick: (DeliveryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabeçalho da Seção com Contador
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Histórico de Entregas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LogiDarkText
            )
            Surface(
                color = LogiBlueContainer,
                shape = CircleShape
            ) {
                Text(
                    text = "${deliveries.size} Filtradas",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnLogiBlueContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // 1. Campo de Busca por Entregas Diárias / Cliente / Endereço
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Buscar entrega", color = LogiDarkText, style = MaterialTheme.typography.bodyMedium) },
            placeholder = { Text("Nome, rua, cidade ou data...", color = Color(0xFF555555), style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = LogiDarkText) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar busca", tint = LogiDarkText)
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = LogiDarkText,
                unfocusedTextColor = LogiDarkText,
                focusedBorderColor = LogiBlue,
                unfocusedBorderColor = LogiDarkText,
                focusedLabelColor = LogiBlue,
                unfocusedLabelColor = LogiDarkText,
                focusedPlaceholderColor = Color(0xFF555555),
                unfocusedPlaceholderColor = Color(0xFF555555),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("delivery_search_input")
        )

        // 2. Seletor Horizontal de Filtros por Data (Pílulas de Dias)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Filtrar por Dia",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = LogiDarkText
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Opção "Todas"
                val isTodasSelected = selectedDateFilter == "Todas"
                val todasTextColor = if (isTodasSelected) OnLogiBlueContainer else LogiDarkText
                Surface(
                    modifier = Modifier
                        .clickable { onDateFilterSelect("Todas") }
                        .testTag("date_filter_Todas"),
                    shape = CircleShape,
                    color = if (isTodasSelected) LogiBlueContainer else Color.Transparent,
                    contentColor = todasTextColor,
                    border = if (isTodasSelected) null else BorderStroke(1.2.dp, LogiDarkText)
                ) {
                    Text(
                        text = "Todas as Datas",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = todasTextColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                // Datas dinâmicas existentes no banco de dados
                availableDates.sortedDescending().forEach { dateStr ->
                    val isSelected = selectedDateFilter == dateStr
                    val itemTextColor = if (isSelected) OnLogiBlueContainer else LogiDarkText
                    val label = getChipLabel(dateStr)
                    Surface(
                        modifier = Modifier
                            .clickable { onDateFilterSelect(dateStr) }
                            .testTag("date_filter_$dateStr"),
                        shape = CircleShape,
                        color = if (isSelected) LogiBlueContainer else Color.Transparent,
                        contentColor = itemTextColor,
                        border = if (isSelected) null else BorderStroke(1.2.dp, LogiDarkText)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = itemTextColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 3. Lista de Entregas Agrupadas por Dia
        if (deliveries.isEmpty()) {
            EmptyDeliveriesState()
        } else {
            // Agrupar as entregas pela data formatada (dd/MM/yyyy)
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val groupedDeliveries = deliveries.groupBy { sdf.format(Date(it.timestamp)) }
            
            // Ordenar os dias para manter o mais recente primeiro
            val sortedDays = groupedDeliveries.keys.sortedDescending()

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                sortedDays.forEach { dayStr ->
                    val dayDeliveries = groupedDeliveries[dayStr].orEmpty()
                    val groupTitle = getGroupLabel(dayStr)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Cabeçalho do Dia
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F3F8), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = LogiBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = groupTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = LogiDarkText
                                )
                            }
                            Surface(
                                color = Color.White,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, LogiLightGrayBorder)
                            ) {
                                Text(
                                    text = "${dayDeliveries.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LogiDarkText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Itens do Dia
                        dayDeliveries.forEach { delivery ->
                            val isSelected = selectedDelivery?.id == delivery.id
                            DeliveryItemCard(
                                delivery = delivery,
                                isSelected = isSelected,
                                onClick = { onDeliveryClick(delivery) },
                                onDelete = { onDeleteClick(delivery) },
                                onToggleCompletion = { onToggleCompletionClick(delivery) },
                                onReplicateAddress = { onReplicateAddressClick(delivery) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Retorna o rótulo para o cabeçalho de grupo de datas ("Hoje", "Ontem", "Amanhã", etc.)
 */
fun getGroupLabel(dateStr: String): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val todayStr = sdf.format(Date())
    val yesterdayStr = sdf.format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
    val tomorrowStr = sdf.format(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000))
    return when (dateStr) {
        todayStr -> "Hoje ($dateStr)"
        yesterdayStr -> "Ontem ($dateStr)"
        tomorrowStr -> "Amanhã ($dateStr)"
        else -> dateStr
    }
}

/**
 * Retorna o rótulo amigável para a pílula/chip de filtro de datas
 */
fun getChipLabel(dateStr: String): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val todayStr = sdf.format(Date())
    val yesterdayStr = sdf.format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
    val tomorrowStr = sdf.format(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000))
    return when (dateStr) {
        todayStr -> "Hoje"
        yesterdayStr -> "Ontem"
        tomorrowStr -> "Amanhã"
        else -> {
            try {
                val date = sdf.parse(dateStr)
                if (date != null) {
                    SimpleDateFormat("dd/MM", Locale.getDefault()).format(date)
                } else {
                    dateStr
                }
            } catch (e: Exception) {
                dateStr
            }
        }
    }
}

@Composable
fun DeliveryItemCard(
    delivery: DeliveryEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleCompletion: () -> Unit,
    onReplicateAddress: () -> Unit
) {
    // Cores profissionais do HTML
    val cardBgColor by animateColorAsState(
        targetValue = if (isSelected) {
            LogiBlueContainer.copy(alpha = 0.25f)
        } else if (delivery.isCompleted) {
            Color(0xFFFAFAFA)
        } else {
            Color.White
        },
        label = "cardBgColor"
    )

    val borderStroke = if (isSelected) {
        BorderStroke(2.dp, LogiBlue)
    } else if (delivery.isCompleted) {
        BorderStroke(1.dp, Color(0xFFD0D0D0))
    } else {
        BorderStroke(1.2.dp, LogiDarkText)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("delivery_card_${delivery.id}"),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 3.dp else 1.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícone do veículo de transporte com a cor azul LogiBlue, verde (se concluído) ou cinza escuro
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) LogiBlue 
                        else if (delivery.isCompleted) PaymentGreenBg
                        else Color(0xFFF1F3F8)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = if (isSelected) Color.White 
                           else if (delivery.isCompleted) PaymentGreenText 
                           else LogiDarkText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Informações principais do endereço e cliente
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = delivery.clientName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (delivery.isCompleted) Color.Gray else LogiDarkText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${delivery.street}, ${delivery.number}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (delivery.isCompleted) Color.Gray else LogiDarkText
                )
                Text(
                    text = delivery.city,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (delivery.isCompleted) Color.Gray else LogiBlue,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(6.dp))

                // Badge colorido para o status do pagamento e conclusão
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaymentStatusBadge(status = delivery.paymentStatus)
                    if (delivery.isCompleted) {
                        Surface(
                            color = PaymentGreenBg,
                            contentColor = PaymentGreenText,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, PaymentGreenText.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("completion_badge")
                        ) {
                            Text(
                                text = "CONCLUÍDA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Botão para Concluir / Finalizar Entrega
            IconButton(
                onClick = onToggleCompletion,
                modifier = Modifier.testTag("toggle_completion_${delivery.id}")
            ) {
                Icon(
                    imageVector = if (delivery.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (delivery.isCompleted) "Reabrir entrega" else "Concluir entrega",
                    tint = if (delivery.isCompleted) PaymentGreenText else LogiDarkText,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Botão para habilitar uma nova entrega para aquele mesmo endereço
            IconButton(
                onClick = onReplicateAddress,
                modifier = Modifier.testTag("replicate_address_${delivery.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.AddLocation,
                    contentDescription = "Nova entrega para este endereço",
                    tint = LogiBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Exclusão rápida
            IconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.testTag("delete_delivery_${delivery.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Remover entrega",
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun PaymentStatusBadge(status: String) {
    val (bgColor, textColor, label) = when (status) {
        "Já Pago" -> Triple(
            PaymentGreenBg,
            PaymentGreenText,
            "PAGO"
        )
        "Precisa levar Troco" -> Triple(
            PaymentOrangeBg,
            PaymentOrangeText,
            "TROCO"
        )
        "Levar Máquina de Cartão" -> Triple(
            PaymentBlueBg,
            PaymentBlueText,
            "MÁQUINA"
        )
        else -> Triple(
            LogiLightGrayBorder,
            LogiDarkText,
            status
        )
    }

    Surface(
        color = bgColor,
        contentColor = textColor,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.5f)),
        modifier = Modifier.testTag("payment_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Payment,
                contentDescription = null,
                modifier = Modifier.size(10.dp),
                tint = textColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun EmptyDeliveriesState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp)
            .testTag("empty_deliveries_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F3F8))
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = LogiDarkText,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Nenhuma entrega encontrada",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = LogiDarkText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ajuste o filtro por dia ou preencha o formulário para agendar novas entregas.",
            style = MaterialTheme.typography.bodyMedium,
            color = LogiDarkText,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}
