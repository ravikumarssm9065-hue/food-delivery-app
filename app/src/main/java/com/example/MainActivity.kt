package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FoodDeliveryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Simple, extremely robust, compile-safe routing enum
enum class Screen {
    LOGIN, MENU, CART, PAYMENT, SUCCESS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun MainAppContent() {
    val viewModel: FoodDeliveryViewModel = viewModel()
    
    // Auth-aware route initialization
    var currentScreen by remember { mutableStateOf(Screen.LOGIN) }
    
    // Manage user session
    val userEmail by viewModel.userEmail.collectAsState()
    
    // Dialog for historic receipts
    var showHistoryDialog by remember { mutableStateOf(false) }
    val ordersList by viewModel.ordersList.collectAsState()

    // Sync route with VM auth (Auto Logout resets route)
    LaunchedEffect(userEmail) {
        if (userEmail == null) {
            currentScreen = Screen.LOGIN
        } else if (currentScreen == Screen.LOGIN) {
            currentScreen = Screen.MENU
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Cross-screen animating route hosts
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "screen_navigation"
        ) { screen ->
            when (screen) {
                Screen.LOGIN -> {
                    LoginScreen(
                        viewModel = viewModel,
                        onLoginSuccess = { currentScreen = Screen.MENU }
                    )
                }
                Screen.MENU -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        MenuScreen(
                            viewModel = viewModel,
                            onNavigateToCart = { currentScreen = Screen.CART }
                        )

                        // Floating Historic Receipts & Logout Buttons
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ExtendedFloatingActionButton(
                                onClick = { showHistoryDialog = true },
                                icon = { Icon(Icons.Default.History, contentDescription = "Order History") },
                                text = { Text("Receipts") },
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary,
                                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                                modifier = Modifier.testTag("receipts_fab")
                            )

                            ExtendedFloatingActionButton(
                                onClick = { viewModel.logout() },
                                icon = { Icon(Icons.Default.Logout, contentDescription = "Log out") },
                                text = { Text("Logout") },
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.error,
                                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                                modifier = Modifier.testTag("logout_fab")
                            )
                        }
                    }
                }
                Screen.CART -> {
                    CartScreen(
                        viewModel = viewModel,
                        onNavigateBack = { currentScreen = Screen.MENU },
                        onNavigateToPayment = { currentScreen = Screen.PAYMENT }
                    )
                }
                Screen.PAYMENT -> {
                    PaymentScreen(
                        viewModel = viewModel,
                        onNavigateBack = { currentScreen = Screen.CART },
                        onOrderPlaced = { currentScreen = Screen.SUCCESS }
                    )
                }
                Screen.SUCCESS -> {
                    OrderSuccessScreen(
                        viewModel = viewModel,
                        onNavigateBackToMenu = { currentScreen = Screen.MENU }
                    )
                }
            }
        }

        // Beautiful Receipts / History overlay
        if (showHistoryDialog) {
            AlertDialog(
                onDismissRequest = { showHistoryDialog = false },
                title = {
                    Text(
                        text = "Your Gourmet Orders",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    if (ordersList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No order receipts found. Place some orders first!",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontSize = 14.sp,
                                modifier = Modifier.testTag("empty_receipts_message")
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                        ) {
                            ordersList.forEach { order ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .testTag("receipt_item_${order.id}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            val dateString = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                                                .format(Date(order.timestamp))
                                            Text(
                                                text = dateString,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "$${String.format("%.2f", order.totalAmount)}",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = order.itemsSummary,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHistoryDialog = false }) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
