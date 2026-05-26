package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FoodDish
import com.example.data.FoodMenu
import com.example.data.Restaurant
import com.example.ui.theme.NaturalSageContainer
import com.example.ui.theme.NaturalSearchBg
import com.example.ui.theme.NaturalWarmSand
import com.example.ui.theme.NaturalLabelText
import com.example.viewmodel.FoodDeliveryViewModel

@Composable
fun MenuScreen(
    viewModel: FoodDeliveryViewModel,
    onNavigateToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    
    // Track active global delivery states
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()
    val deliveryProgressState by viewModel.deliveryProgressState.collectAsStateWithLifecycle()
    val estimatedMinutesLeft by viewModel.estimatedMinutesLeft.collectAsStateWithLifecycle()

    val totalCartQuantity = cartItems.sumOf { it.quantity }
    val themeColors = MaterialTheme.colorScheme

    // Selected Restaurant navigation state
    var selectedRestaurant by remember { mutableStateOf<Restaurant?>(null) }
    
    // Bottom Sheet detailed item dialog
    var selectedDetailedDish by remember { mutableStateOf<FoodDish?>(null) }
    
    // Dialog to see the live tracking full step steps (even if they backed out from Success Screen)
    var showActiveTrackingDialog by remember { mutableStateOf(false) }

    // Reset Search query when changing selections
    LaunchedEffect(selectedRestaurant) {
        viewModel.setSearchQuery("")
    }

    // Filtered lists based on current state
    val filteredRestaurants = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            FoodMenu.restaurants
        } else {
            FoodMenu.restaurants.filter { rest ->
                rest.name.contains(searchQuery, ignoreCase = true) ||
                rest.cuisine.contains(searchQuery, ignoreCase = true) ||
                rest.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val filteredDishes = remember(searchQuery, selectedRestaurant, selectedCategory) {
        val currId = selectedRestaurant?.id ?: ""
        FoodMenu.dishes.filter { dish ->
            val matchesRestaurant = dish.restaurantId == currId
            val matchesCategory = selectedCategory == "All" || dish.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() || 
                    dish.name.contains(searchQuery, ignoreCase = true) ||
                    dish.description.contains(searchQuery, ignoreCase = true)
            matchesRestaurant && matchesCategory && matchesSearch
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // --- HEADER PORTION ---
            Card(
                colors = CardDefaults.cardColors(containerColor = themeColors.surface),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                border = BorderStroke(1.dp, NaturalSageContainer.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    
                    // Main Welcoming & Cart Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(NaturalSageContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🌱", fontSize = 20.sp)
                            }
                            Column {
                                Text(
                                    text = "fooding",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = themeColors.primary
                                )
                                Text(
                                    text = "by ravi kumar",
                                    fontSize = 10.sp,
                                    color = NaturalLabelText,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Shopping Cart Button
                        BadgedBox(
                            badge = {
                                if (totalCartQuantity > 0) {
                                    Badge(
                                        containerColor = themeColors.primary,
                                        contentColor = Color.White
                                    ) {
                                        Text(totalCartQuantity.toString())
                                    }
                                }
                            },
                            modifier = Modifier
                                .clickable { onNavigateToCart() }
                                .padding(8.dp)
                                .testTag("cart_badge_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Shop Cart",
                                tint = themeColors.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Welcome personal note
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hello ${userName ?: "Gourmet"}! 👋",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onSurface
                            )
                            Text(
                                text = if (selectedRestaurant == null) 
                                    "Browse fresh organic restaurants" 
                                else 
                                    "Exploring ${selectedRestaurant?.name}",
                                fontSize = 12.sp,
                                color = NaturalLabelText
                            )
                        }

                        // Quick Back Button if inside detail Mode
                        if (selectedRestaurant != null) {
                            Button(
                                onClick = { selectedRestaurant = null },
                                colors = ButtonDefaults.buttonColors(containerColor = NaturalSageContainer),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = themeColors.primary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("BRANDS", fontSize = 11.sp, color = themeColors.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Dynamic Search Textfield (Changes behavior based on Selection)
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = if (selectedRestaurant == null) 
                                    "Search restaurants or cuisines..." 
                                else 
                                    "Search dishes in here...",
                                color = NaturalLabelText.copy(alpha = 0.8f)
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search icon", tint = themeColors.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = NaturalLabelText)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColors.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = NaturalSearchBg,
                            unfocusedContainerColor = NaturalSearchBg,
                            focusedTextColor = themeColors.onSurface,
                            unfocusedTextColor = themeColors.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_field")
                    )
                }
            }

            // --- Real-time Order Companion Tracking Bar (If an active order is processing) ---
            lastPlacedOrder?.let { order ->
                val statusText = when (deliveryProgressState) {
                    1 -> "Confirmed & Preparing"
                    2 -> "Chef is crafting meals"
                    3 -> "Courier on scooters"
                    else -> "Arrived Hot & Fresh"
                }
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = NaturalSageContainer),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, themeColors.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clickable { showActiveTrackingDialog = true }
                        .testTag("active_tracker_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "🛵", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "Track Active Order: $statusText",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.primary
                                )
                                Text(
                                    text = if (estimatedMinutesLeft > 0) "Estimated arrival in $estimatedMinutesLeft mins" else "Enjoy your delicious bites now!",
                                    fontSize = 10.sp,
                                    color = themeColors.primary.copy(alpha = 0.8f)
                                )
                            }
                        }
                        
                        Text(
                            text = "TRACK →",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = themeColors.primary
                        )
                    }
                }
            }

            // --- VIEW MODE 1: RESTAURANT ENTRANCE LIST ---
            if (selectedRestaurant == null) {
                // Loyalty discount banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NaturalWarmSand)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            Text("🏷️", fontSize = 18.sp)
                            Column {
                                Text("Gourmet First Order Harvest", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Claim 15% discount on all checkout bills!", fontSize = 10.sp, color = NaturalLabelText)
                            }
                        }
                        Text("ACTIVE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = themeColors.primary)
                    }
                }

                // Grid/List of Restaurants
                if (filteredRestaurants.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🥗", fontSize = 48.sp)
                        Text("No restaurants match your search", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NaturalLabelText)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        item {
                            Text(
                                text = "Premium Organic Brands",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.onSurface,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        items(filteredRestaurants) { rest ->
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, NaturalSageContainer),
                                colors = CardDefaults.cardColors(containerColor = themeColors.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedRestaurant = rest }
                                    .testTag("restaurant_card_${rest.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Soft circular graphic for restaurant icon
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(NaturalSageContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(rest.emoji, fontSize = 28.sp)
                                    }

                                    // Details of Restaurant
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = rest.name,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = themeColors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(Icons.Outlined.Star, contentDescription = "Star", tint = themeColors.primary, modifier = Modifier.size(14.dp))
                                                Text(rest.rating.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeColors.onSurface)
                                            }
                                        }

                                        Text(
                                            text = rest.cuisine,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = themeColors.primary
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = rest.description,
                                                fontSize = 11.sp,
                                                color = NaturalLabelText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Default.Timer, contentDescription = "Delivery Estimate", tint = NaturalLabelText, modifier = Modifier.size(12.dp))
                                                Text(rest.deliveryTime, fontSize = 11.sp, color = NaturalLabelText, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } 
            
            // --- VIEW MODE 2: SPECIFIC RESTAURANT MENU DETAIL ---
            else {
                val currentRest = selectedRestaurant!!

                // Horizontal Category slides inside restaurant menu details
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(FoodMenu.categories) { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setSelectedCategory(category) },
                            label = { Text(category, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            shape = RoundedCornerShape(16.dp),
                            border = null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = themeColors.primary,
                                selectedLabelColor = Color.White,
                                containerColor = NaturalSageContainer,
                                labelColor = themeColors.onSurface
                            ),
                            elevation = FilterChipDefaults.filterChipElevation(elevation = 1.dp),
                            modifier = Modifier.testTag("category_pill_$category")
                        )
                    }
                }

                // Food Dish List of selected restaurant
                if (filteredDishes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestaurantMenu,
                            contentDescription = "Empty menu icon",
                            tint = themeColors.primary.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No matching items",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.onBackground
                        )
                        Text(
                            text = "Try another category or clear the search query.",
                            fontSize = 12.sp,
                            color = NaturalLabelText,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        item {
                            Text(
                                text = "Delicious items from ${currentRest.name}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NaturalLabelText,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        items(filteredDishes) { dish ->
                            FoodCard(
                                dish = dish,
                                onAddClick = { viewModel.addDishToCart(dish) },
                                onItemClick = { selectedDetailedDish = dish }
                            )
                        }
                    }
                }
            }
        }

        // --- BACK TO MENU Standard Bottom FAB (Avoid overlapping with floating systems) ---
        // Covered in standard activity spacer layout.

        // --- DISH DETAILS MODAL ---
        selectedDetailedDish?.let { dish ->
            AlertDialog(
                onDismissRequest = { selectedDetailedDish = null },
                shape = RoundedCornerShape(26.dp),
                containerColor = themeColors.surface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dish.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { selectedDetailedDish = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close description")
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(dish.gradientStartColor), Color(dish.gradientEndColor))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = dish.emoji, fontSize = 56.sp)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.Star, contentDescription = "Stars", tint = themeColors.primary, modifier = Modifier.size(16.dp))
                                Text(text = "${dish.rating}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = "Prepared duration", tint = themeColors.primary, modifier = Modifier.size(16.dp))
                                Text(text = dish.prepTime, fontSize = 13.sp)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(themeColors.primary.copy(alpha = 0.1f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = dish.category, fontSize = 10.sp, color = themeColors.primary, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = dish.description,
                            fontSize = 14.sp,
                            color = themeColors.onSurface.copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )

                        Text(
                            text = "Guaranteed Nutrients",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.onSurface
                        )

                        Text(
                            text = "• Freshly harvested local hand-crafted organic greens\n• High fiber and low calories designed by ravi kumar\n• Zero artificial sweeteners or MSG additives",
                            fontSize = 12.sp,
                            color = themeColors.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.addDishToCart(dish)
                            selectedDetailedDish = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = themeColors.primary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_add_to_cart")
                    ) {
                        Text("Add to Cart • $${String.format("%.2f", dish.price)}", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            )
        }

        // --- FULL LIVE TRACKING OVERLAY DIALOG ---
        if (showActiveTrackingDialog && lastPlacedOrder != null) {
            AlertDialog(
                onDismissRequest = { showActiveTrackingDialog = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = themeColors.surface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Delivery tracking", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = themeColors.onSurface)
                        IconButton(onClick = { showActiveTrackingDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close tracking details")
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = if (estimatedMinutesLeft > 0) "Arriving in approx. $estimatedMinutesLeft minutes." else "Enjoy your fresh feast!",
                            fontSize = 13.sp,
                            color = NaturalLabelText,
                            fontWeight = FontWeight.Bold
                        )

                        // 4 stages tracker view inside overlay dialog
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
                },
                confirmButton = {
                    TextButton(onClick = { showActiveTrackingDialog = false }) {
                        Text("Close Status Indicator", fontWeight = FontWeight.Bold, color = themeColors.primary)
                    }
                }
            )
        }
    }
}

// Reuse existing Card styling inside MenuScreen.kt to keep standard designs
@Composable
fun FoodCard(
    dish: FoodDish,
    onAddClick: () -> Unit,
    onItemClick: () -> Unit
) {
    val themeColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = themeColors.surface),
        border = BorderStroke(1.dp, NaturalSageContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick() }
            .testTag("food_card_${dish.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Food emoji canvas block
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(dish.gradientStartColor), Color(dish.gradientEndColor))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = dish.emoji, fontSize = 40.sp)
            }

            // Food details & action column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = dish.description,
                    fontSize = 11.sp,
                    color = NaturalLabelText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${String.format("%.2f", dish.price)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = themeColors.primary
                    )

                    // Add to basket button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(themeColors.primary)
                            .clickable { onAddClick() }
                            .testTag("add_icon_${dish.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add dish",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
