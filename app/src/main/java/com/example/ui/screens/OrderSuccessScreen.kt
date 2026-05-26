package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.ReceiptLong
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
import com.example.ui.theme.NaturalSageContainer
import com.example.ui.theme.NaturalWarmSand
import com.example.ui.theme.NaturalLabelText
import com.example.viewmodel.FoodDeliveryViewModel
import kotlinx.coroutines.delay

@Composable
fun OrderSuccessScreen(
    viewModel: FoodDeliveryViewModel,
    onNavigateBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = MaterialTheme.colorScheme
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()
    val deliveryProgressState by viewModel.deliveryProgressState.collectAsStateWithLifecycle()
    val estimatedMinutesLeft by viewModel.estimatedMinutesLeft.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Checkmark dynamic bounce graphic
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(NaturalSageContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = themeColors.primary,
                    modifier = Modifier.size(56.dp)
                )
            }

            Text(
                text = "Order Placed Successfully!",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeColors.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Your food is being crafted by our top master chefs and will arrive soon.",
                fontSize = 14.sp,
                color = themeColors.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            // Dynamic Live Tracker Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = themeColors.surface),
                border = BorderStroke(1.dp, NaturalSageContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_delivery_tracker")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Live Delivery Companion",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.onSurface
                    )

                    Divider(color = themeColors.onSurface.copy(alpha = 0.08f))

                    // Live Track Steps
                    TrackerStepRow(
                        title = "Order Placed & Verified",
                        description = "Gourmet Kitchen confirmed our request",
                        completed = true,
                        active = deliveryProgressState == 1,
                        emoji = "📝"
                    )

                    TrackerStepRow(
                        title = "Crafting Gourmet Meal",
                        description = "Preparing fresh ingredients with hygiene",
                        completed = deliveryProgressState >= 2,
                        active = deliveryProgressState == 2,
                        emoji = "🍳"
                    )

                    TrackerStepRow(
                        title = "Delivery Courier Dispatched",
                        description = "Freshly boxed inside temperature insulated kits",
                        completed = deliveryProgressState >= 3,
                        active = deliveryProgressState == 3,
                        emoji = "🛵"
                    )

                    TrackerStepRow(
                        title = "Delivered Hot & Fresh",
                        description = "Enjoy your gourmet bites!",
                        completed = deliveryProgressState >= 4,
                        active = deliveryProgressState == 4,
                        emoji = "😋"
                    )
                }
            }

            // Placed Order items summary info
            lastPlacedOrder?.let { order ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = themeColors.surface),
                    border = BorderStroke(1.dp, NaturalSageContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Order ID: #G${order.timestamp.toString().takeLast(5)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = themeColors.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "Amount: $${String.format("%.2f", order.totalAmount)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = themeColors.primary
                            )
                        }

                        Divider(color = themeColors.onSurface.copy(alpha = 0.06f))

                        Text(
                            text = "Dishes: ${order.itemsSummary}",
                            fontSize = 13.sp,
                            color = themeColors.onSurface,
                            modifier = Modifier.testTag("summary_items_text")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grab more bites button
            Button(
                onClick = {
                    viewModel.clearLastPlacedOrder()
                    onNavigateBackToMenu()
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("back_to_menu_btn")
            ) {
                Text(
                    text = "Grab More Gourmet Bites!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun TrackerStepRow(
    title: String,
    description: String,
    completed: Boolean,
    active: Boolean,
    emoji: String
) {
    val themeColors = MaterialTheme.colorScheme

    val bulletColor = when {
        active -> themeColors.primary
        completed -> themeColors.primary
        else -> NaturalSageContainer
    }

    val textColor = if (completed || active) themeColors.onSurface else themeColors.onSurface.copy(alpha = 0.4f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(bulletColor.copy(alpha = if (active) 0.15f else 1f))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                if (active) {
                    Text(text = emoji, fontSize = 14.sp)
                } else if (completed) {
                    Text(text = "✓", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                } else {
                    Text(text = "•", fontSize = 14.sp, color = themeColors.onSurface.copy(alpha = 0.4f))
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                color = textColor
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.61f)
            )
        }
    }
}
