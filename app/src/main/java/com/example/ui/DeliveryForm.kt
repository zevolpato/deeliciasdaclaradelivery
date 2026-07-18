package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.data.DeliveryEntity

@Composable
fun DeliveryForm(
    onAddDelivery: (clientName: String, street: String, number: String, city: String, paymentStatus: String, timestamp: Long) -> Unit,
    prefillDelivery: DeliveryEntity? = null,
    onPrefillHandled: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cities = listOf("Guaratinguetá", "Aparecida", "Potim")
    val paymentStatuses = listOf("Já Pago", "Precisa levar Troco", "Levar Máquina de Cartão")

    var clientName by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf(cities[0]) }
    var selectedPaymentStatus by remember { mutableStateOf(paymentStatuses[0]) }

    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(prefillDelivery) {
        if (prefillDelivery != null) {
            clientName = prefillDelivery.clientName
            street = prefillDelivery.street
            number = prefillDelivery.number
            if (cities.contains(prefillDelivery.city)) {
                selectedCity = prefillDelivery.city
            }
            onPrefillHandled()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Nova Entrega",
            style = MaterialTheme.typography.titleMedium,
            color = LogiDarkText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 2.dp)
        )

        // Campo: Nome do Cliente
        OutlinedTextField(
            value = clientName,
            onValueChange = {
                clientName = it
                showError = false
            },
            label = { Text("Nome do Cliente", style = MaterialTheme.typography.bodyMedium, color = LogiDarkText) },
            placeholder = { Text("Ex: João Silva", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF555555)) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Cliente", tint = LogiDarkText) },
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
                focusedLeadingIconColor = LogiBlue,
                unfocusedLeadingIconColor = LogiDarkText,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("client_name_input"),
            isError = showError && clientName.isBlank()
        )

        // Linha: Logradouro e Número
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = street,
                onValueChange = {
                    street = it
                    showError = false
                },
                label = { Text("Logradouro", style = MaterialTheme.typography.bodyMedium, color = LogiDarkText) },
                placeholder = { Text("Rua/Av", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF555555)) },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = "Rua", tint = LogiDarkText) },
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
                    focusedLeadingIconColor = LogiBlue,
                    unfocusedLeadingIconColor = LogiDarkText,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .weight(0.7f)
                    .testTag("street_input"),
                isError = showError && street.isBlank()
            )

            OutlinedTextField(
                value = number,
                onValueChange = {
                    number = it
                    showError = false
                },
                label = { Text("Nº", style = MaterialTheme.typography.bodyMedium, color = LogiDarkText) },
                placeholder = { Text("123", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF555555)) },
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
                    .weight(0.3f)
                    .testTag("number_input"),
                isError = showError && number.isBlank()
            )
        }

        // Seletor Horizontal de Cidade (Pílulas do HTML)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Cidade",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = LogiDarkText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cities.forEach { city ->
                    val isSelected = selectedCity == city
                    val itemTextColor = if (isSelected) OnLogiBlueContainer else LogiDarkText
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedCity = city }
                            .testTag("city_option_$city"),
                        shape = CircleShape,
                        color = if (isSelected) LogiBlueContainer else Color.Transparent,
                        contentColor = itemTextColor,
                        border = if (isSelected) null else BorderStroke(1.2.dp, LogiDarkText)
                    ) {
                        Text(
                            text = city,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = itemTextColor,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .fillMaxWidth(),
                            fontSize = 12.sp,
                            maxLines = 1,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // Seletor de Status de Pagamento (Grid interativa do HTML)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Status de Pagamento",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = LogiDarkText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Opção 1: Já Pago
                val isPagoSelected = selectedPaymentStatus == "Já Pago"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedPaymentStatus = "Já Pago" }
                        .testTag("payment_option_Já_Pago"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPagoSelected) PaymentGreenBg else Color(0xFFF1F3F8),
                    border = BorderStroke(
                        width = if (isPagoSelected) 2.dp else 1.2.dp,
                        color = if (isPagoSelected) PaymentGreenText else LogiDarkText
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = "PAGO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPagoSelected) PaymentGreenText else LogiDarkText,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = if (isPagoSelected) PaymentGreenText else LogiDarkText
                        ) {}
                    }
                }

                // Opção 2: Precisa levar Troco
                val isTrocoSelected = selectedPaymentStatus == "Precisa levar Troco"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedPaymentStatus = "Precisa levar Troco" }
                        .testTag("payment_option_Precisa_levar_Troco"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isTrocoSelected) LogiBlueContainer else Color(0xFFF1F3F8),
                    border = BorderStroke(
                        width = if (isTrocoSelected) 2.dp else 1.2.dp,
                        color = if (isTrocoSelected) LogiBlue else LogiDarkText
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = "TROCO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isTrocoSelected) LogiBlue else LogiDarkText,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = if (isTrocoSelected) LogiBlue else LogiDarkText
                        ) {}
                    }
                }

                // Opção 3: Levar Máquina de Cartão
                val isMaquinaSelected = selectedPaymentStatus == "Levar Máquina de Cartão"
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedPaymentStatus = "Levar Máquina de Cartão" }
                        .testTag("payment_option_Levar_Máquina_de_Cartão"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isMaquinaSelected) PaymentBlueBg else Color(0xFFF1F3F8),
                    border = BorderStroke(
                        width = if (isMaquinaSelected) 2.dp else 1.2.dp,
                        color = if (isMaquinaSelected) PaymentBlueText else LogiDarkText
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = "MÁQUINA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isMaquinaSelected) PaymentBlueText else LogiDarkText,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = if (isMaquinaSelected) PaymentBlueText else LogiDarkText
                        ) {}
                    }
                }
            }
        }

        if (showError) {
            Text(
                text = "Por favor, preencha todos os campos obrigatórios.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Botão de Envio (Estilo Professional Polish)
        Button(
            onClick = {
                if (clientName.isBlank() || street.isBlank() || number.isBlank()) {
                    showError = true
                } else {
                    onAddDelivery(clientName, street, number, selectedCity, selectedPaymentStatus, System.currentTimeMillis())
                    clientName = ""
                    street = ""
                    number = ""
                    selectedCity = cities[0]
                    selectedPaymentStatus = paymentStatuses[0]
                    showError = false
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = LogiBlue,
                contentColor = OnLogiBlue
            ),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(top = 4.dp)
                .testTag("submit_button")
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Adicionar",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "CADASTRAR ENTREGA",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}
