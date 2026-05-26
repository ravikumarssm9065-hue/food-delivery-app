package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NaturalSageContainer
import com.example.ui.theme.NaturalSearchBg
import com.example.ui.theme.NaturalWarmSand
import com.example.ui.theme.NaturalLabelText
import com.example.viewmodel.FoodDeliveryViewModel

@Composable
fun PaymentScreen(
    viewModel: FoodDeliveryViewModel,
    onNavigateBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = MaterialTheme.colorScheme

    var cardHolder by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    var paymentMethod by remember { mutableStateOf("card") } // "card", "gpay", "cod"

    var cardError by remember { mutableStateOf<String?>(null) }
    var expiryError by remember { mutableStateOf<String?>(null) }
    var cvvError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Bar (Natural Tones)
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Checkout Payment", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = themeColors.background,
                    titleContentColor = themeColors.onSurface,
                    navigationIconContentColor = themeColors.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive Custom Pay Selector Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaymentMethodTab(
                        title = "Credit Card",
                        icon = Icons.Default.CreditCard,
                        selected = paymentMethod == "card",
                        onClick = { paymentMethod = "card" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_tab_card")
                    )
                    PaymentMethodTab(
                        title = "Google Pay",
                        icon = Icons.Default.Lock,
                        selected = paymentMethod == "gpay",
                        onClick = { paymentMethod = "gpay" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_tab_gpay")
                    )
                    PaymentMethodTab(
                        title = "Cash on Deliv",
                        icon = Icons.Default.Payments,
                        selected = paymentMethod == "cod",
                        onClick = { paymentMethod = "cod" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pay_tab_cod")
                    )
                }

                if (paymentMethod == "card") {
                    // LIVE DIGITIZED CARD MOCK-UP
                    CardMockup(
                        holder = cardHolder,
                        number = cardNumber,
                        expiry = expiryDate,
                        cvv = cvv
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Input fields for Credit Card
                    OutlinedTextField(
                        value = cardHolder,
                        onValueChange = { cardHolder = it },
                        label = { Text("Cardholder Full Name", color = NaturalLabelText) },
                        placeholder = { Text("e.g. Ravikumar") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColors.primary,
                            unfocusedBorderColor = NaturalSageContainer,
                            focusedLabelColor = themeColors.primary,
                            unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                            focusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cardholders_name_input")
                    )

                    OutlinedTextField(
                        value = cardNumber,
                        onValueChange = {
                            if (it.length <= 16 && it.all { char -> char.isDigit() }) {
                                cardNumber = it
                                cardError = null
                            }
                        },
                        label = { Text("Card Number", color = NaturalLabelText) },
                        placeholder = { Text("0000 0000 0000 0000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = cardError != null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColors.primary,
                            unfocusedBorderColor = NaturalSageContainer,
                            focusedLabelColor = themeColors.primary,
                            unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                            focusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_number_input")
                    )
                    if (cardError != null) {
                        Text(cardError ?: "", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = {
                                if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                    expiryDate = it
                                    expiryError = null
                                }
                            },
                            label = { Text("Expiry (MMYY)", color = NaturalLabelText) },
                            placeholder = { Text("12/28") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = expiryError != null,
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = themeColors.primary,
                                unfocusedBorderColor = NaturalSageContainer,
                                focusedLabelColor = themeColors.primary,
                                unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                focusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("expiry_input")
                        )

                        OutlinedTextField(
                            value = cvv,
                            onValueChange = {
                                if (it.length <= 3 && it.all { char -> char.isDigit() }) {
                                    cvv = it
                                    cvvError = null
                                }
                            },
                            label = { Text("CVV Code", color = NaturalLabelText) },
                            placeholder = { Text("•••") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = cvvError != null,
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = themeColors.primary,
                                unfocusedBorderColor = NaturalSageContainer,
                                focusedLabelColor = themeColors.primary,
                                unfocusedContainerColor = NaturalSearchBg.copy(alpha = 0.5f),
                                focusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cvv_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (expiryError != null) {
                            Text(expiryError ?: "", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                        if (cvvError != null) {
                            Text(cvvError ?: "", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                    }

                } else if (paymentMethod == "gpay") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.04f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⚡", fontSize = 48.sp)
                            Text(
                                "One-click Google Pay Enabled",
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onBackground
                            )
                            Text(
                                "Proceed below to instantly authorize via wallet.",
                                fontSize = 12.sp,
                                color = themeColors.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                } else if (paymentMethod == "cod") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.04f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🛵💵", fontSize = 48.sp)
                            Text(
                                "Pay Cash on Hand-off",
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onBackground
                            )
                            Text(
                                "Prepare cash or digital UPI scan during delivery hand-over.",
                                fontSize = 12.sp,
                                color = themeColors.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            }

            // Pay action footer button
            Surface(
                tonalElevation = 8.dp,
                color = themeColors.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(20.dp)
                ) {
                    Button(
                        onClick = {
                            if (paymentMethod == "card") {
                                var isError = false
                                if (cardNumber.length < 16) {
                                    cardError = "Please enter 16 digits Card Number."
                                    isError = true
                                }
                                if (expiryDate.length < 4) {
                                    expiryError = "Format error."
                                    isError = true
                                }
                                if (cvv.length < 3) {
                                    cvvError = "CVV error."
                                    isError = true
                                }
                                if (!isError) {
                                    viewModel.placeOrder(cardHolder, cardNumber)
                                    onOrderPlaced()
                                }
                            } else {
                                viewModel.placeOrder("Mock Wallet", "0000")
                                onOrderPlaced()
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("pay_now_button")
                    ) {
                        Text(
                            text = if (paymentMethod == "card") "Securely Pay Now" else "Confirm & Place Order",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) themeColors.primary else NaturalSageContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else themeColors.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                color = if (selected) Color.White else themeColors.onSurface.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CardMockup(
    holder: String,
    number: String,
    expiry: String,
    cvv: String
) {
    val themeColors = MaterialTheme.colorScheme
    val formattedCardNo = remember(number) {
        val padded = number.padEnd(16, '•')
        padded.chunked(4).joinToString("  ")
    }

    val formattedExpiry = remember(expiry) {
        if (expiry.length >= 2) {
            "${expiry.substring(0, 2)}/${expiry.substring(2)}"
        } else {
            expiry.padEnd(2, '•') + "/••"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        themeColors.primary,
                        Color(0xFF1B3C0D)
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gourmet Pay",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
                // Small Gold Chip Mock
                Box(
                    modifier = Modifier
                        .size(36.dp, 26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE5A93B))
                )
            }

            // Card Number
            Text(
                text = formattedCardNo,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Info rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "CARDHOLDER",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = holder.ifBlank { "RAVIKUMAR SHANKAR" }.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(
                            text = "EXPIRES",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = formattedExpiry,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Column {
                        Text(
                            text = "CVV",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = cvv.ifBlank { "•••" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
