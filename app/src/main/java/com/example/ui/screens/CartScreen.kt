package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CartItem
import com.example.ui.theme.NaturalSageContainer
import com.example.ui.theme.NaturalWarmSand
import com.example.ui.theme.NaturalLabelText
import com.example.viewmodel.FoodDeliveryViewModel

@Composable
fun CartScreen(
    viewModel: FoodDeliveryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val themeColors = MaterialTheme.colorScheme

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val tax = subtotal * 0.08
    val deliveryFee = if (cartItems.isEmpty()) 0.0 else 3.99
    val finalTotal = subtotal + tax + deliveryFee

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Screen Top Header Bar
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Your Food Cart", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Go Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = themeColors.background,
                    titleContentColor = themeColors.onSurface,
                    navigationIconContentColor = themeColors.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (cartItems.isEmpty()) {
                EmptyCartState(onBrowseClick = onNavigateBack)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems) { item ->
                        CartListItem(
                            item = item,
                            onIncrement = { viewModel.incrementCartItem(item) },
                            onDecrement = { viewModel.decrementCartItem(item) },
                            onRemove = { viewModel.removeCartItem(item) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        BillSummaryCard(
                            subtotal = subtotal,
                            tax = tax,
                            deliveryFee = deliveryFee,
                            total = finalTotal
                        )
                    }
                }

                // Place order action footer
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
                            onClick = onNavigateToPayment,
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("checkout_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ShoppingCartCheckout, contentDescription = "Checkout")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Proceed to Payment • $${String.format("%.2f", finalTotal)}",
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
    }
}

@Composable
fun EmptyCartState(
    onBrowseClick: () -> Unit
) {
    val themeColors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(themeColors.primary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🛒💨", fontSize = 56.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your Cart is Empty",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = themeColors.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Looks like you haven't added any meals to your delivery tray yet.",
            fontSize = 14.sp,
            color = themeColors.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onBrowseClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary)
        ) {
            Text(text = "Browse Delicious Menu", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CartListItem(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    val themeColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = themeColors.surface),
        border = BorderStroke(1.dp, NaturalSageContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Graphic
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(themeColors.background),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.imageUrl, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.onSurface
                )
                Text(
                    text = "$${String.format("%.2f", item.price)} each",
                    fontSize = 12.sp,
                    color = themeColors.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Quantity Controllers Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = themeColors.background,
                            contentColor = themeColors.primary
                        ),
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .testTag("decrement_${item.id}")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Less", modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = item.quantity.toString(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.onSurface,
                        modifier = Modifier.testTag("qty_${item.id}")
                    )

                    IconButton(
                        onClick = onIncrement,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = themeColors.background,
                            contentColor = themeColors.primary
                        ),
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .testTag("increment_${item.id}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "More", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Total price & Trash action
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Text(
                    text = "$${String.format("%.2f", item.price * item.quantity)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                IconButton(
                    onClick = onRemove,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.Red.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("remove_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Remove item",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BillSummaryCard(
    subtotal: Double,
    tax: Double,
    deliveryFee: Double,
    total: Double
) {
    val themeColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = themeColors.surface),
        border = BorderStroke(1.dp, NaturalSageContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bill_summary")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Order Bill Breakdown",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = themeColors.onSurface
            )

            Divider(color = themeColors.onSurface.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Basket Subtotal", fontSize = 13.sp, color = themeColors.onSurface.copy(alpha = 0.6f))
                Text(text = "$${String.format("%.2f", subtotal)}", fontSize = 13.sp, color = themeColors.onSurface)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Sales Tax (8%)", fontSize = 13.sp, color = themeColors.onSurface.copy(alpha = 0.6f))
                Text(text = "$${String.format("%.2f", tax)}", fontSize = 13.sp, color = themeColors.onSurface)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Standard Delivery", fontSize = 13.sp, color = themeColors.onSurface.copy(alpha = 0.6f))
                Text(
                    text = if (deliveryFee > 0) "$${String.format("%.2f", deliveryFee)}" else "Free",
                    fontSize = 13.sp,
                    color = if (deliveryFee > 0) themeColors.onSurface else themeColors.tertiary,
                    fontWeight = if (deliveryFee > 0) FontWeight.Normal else FontWeight.Bold
                )
            }

            Divider(color = themeColors.onSurface.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Grand Total", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = themeColors.onSurface)
                Text(
                    text = "$${String.format("%.2f", total)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeColors.primary
                )
            }
        }
    }
}
