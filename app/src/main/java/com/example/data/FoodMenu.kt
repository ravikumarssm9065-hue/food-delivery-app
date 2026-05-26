package com.example.data

data class Restaurant(
    val id: String,
    val name: String,
    val cuisine: String,
    val deliveryTime: String,
    val rating: Double,
    val emoji: String,
    val description: String,
    val accentColor: Long = 0xFF586B2D
)

data class FoodDish(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val rating: Double,
    val prepTime: String,
    val emoji: String,
    val gradientStartColor: Long,
    val gradientEndColor: Long,
    val restaurantId: String
)

object FoodMenu {
    val categories = listOf("All", "Salads", "Burgers", "Pizzas", "Sides", "Desserts", "Drinks")

    val restaurants = listOf(
        Restaurant(
            id = "r1",
            name = "The Organic Garden",
            cuisine = "Organic Salads & Healthy Bowls",
            deliveryTime = "15-25 min",
            rating = 4.9,
            emoji = "🥗",
            description = "Nourishing, certified organic salads and warm Buddha bowls designed inside the Natural Tones garden by ravi kumar."
        ),
        Restaurant(
            id = "r2",
            name = "Burger Harvest",
            cuisine = "Artisanal Burgers & Handcut Fries",
            deliveryTime = "20-30 min",
            rating = 4.8,
            emoji = "🍔",
            description = "Smoky charcoal flame grilled patties built with organic grassfed beef and house ranch sauces."
        ),
        Restaurant(
            id = "r3",
            name = "Pizzeria Natural",
            cuisine = "Woodfired Pizzas & Flatbreads",
            deliveryTime = "22-35 min",
            rating = 4.7,
            emoji = "🍕",
            description = "Cultured sourdough crust cooked quickly in our stone woodfired hearth."
        ),
        Restaurant(
            id = "r4",
            name = "Green Cup Juicery & Patisserie",
            cuisine = "Cold Press Juices & Healthy Pies",
            deliveryTime = "10-20 min",
            rating = 4.6,
            emoji = "🥤",
            description = "Vibrant cold pressed fruit juices, dynamic caffeine blends, and naturally sweetened sweet cakes."
        )
    )

    val dishes = listOf(
        // Salads for The Organic Garden
        FoodDish(
            id = "sal1",
            name = "Wild Harvest Buddha Bowl",
            description = "Hearty warm quinoa, locally picked baby kale, crispy toasted chickpeas, cherry tomatoes, with rich dynamic gold tahini dressing.",
            price = 13.99,
            category = "Salads",
            rating = 4.9,
            prepTime = "12 min",
            emoji = "🥗",
            gradientStartColor = 0xFFD4FC79,
            gradientEndColor = 0xFF96E6A1,
            restaurantId = "r1"
        ),
        FoodDish(
            id = "sal2",
            name = "Summer Melon Mint Bowl",
            description = "Crisp organic watermelon squares, estate crushed peppermint leaves, crumbled French feta, and balsamic reductions.",
            price = 11.49,
            category = "Salads",
            rating = 4.8,
            prepTime = "10 min",
            emoji = "🍉",
            gradientStartColor = 0xFFFF9A9E,
            gradientEndColor = 0xFFFECFEF,
            restaurantId = "r1"
        ),

        // Burgers for Burger Harvest
        FoodDish(
            id = "b1",
            name = "Classic Cheeseburger",
            description = "Smoky beef patty, melted Cheddar, special house burger sauce, lettuce, and pickles.",
            price = 8.99,
            category = "Burgers",
            rating = 4.8,
            prepTime = "15 min",
            emoji = "🍔",
            gradientStartColor = 0xFFFFD27E,
            gradientEndColor = 0xFFEE9617,
            restaurantId = "r2"
        ),
        FoodDish(
            id = "b2",
            name = "Spicy Jalapeno Burger",
            description = "Grilled beef burger, melted pepper jack cheese, bold spicy mayo, crispy onion strings, and fresh sliced jalapenos.",
            price = 9.49,
            category = "Burgers",
            rating = 4.7,
            prepTime = "18 min",
            emoji = "🌶️🍔",
            gradientStartColor = 0xFFFF8E8E,
            gradientEndColor = 0xFFE52D27,
            restaurantId = "r2"
        ),
        FoodDish(
            id = "b3",
            name = "Avocado Bacon Burger",
            description = "Tender grilled patty topped with rich sliced avocado, smoky hickory bacon, and fresh garden herb dressing.",
            price = 10.99,
            category = "Burgers",
            rating = 4.9,
            prepTime = "20 min",
            emoji = "🥑🍔",
            gradientStartColor = 0xFFD4FC79,
            gradientEndColor = 0xFF96E6A1,
            restaurantId = "r2"
        ),
        
        // Pizzas for Pizzeria Natural
        FoodDish(
            id = "p1",
            name = "Margherita Special",
            description = "Rustic Italian sourdough base, slow-cooked Pomodoro sauce, fresh creamy buffalo mozzarella, and fresh sweet basil.",
            price = 12.99,
            category = "Pizzas",
            rating = 4.6,
            prepTime = "22 min",
            emoji = "🍕",
            gradientStartColor = 0xFFFF9A9E,
            gradientEndColor = 0xFFFECFEF,
            restaurantId = "r3"
        ),
        FoodDish(
            id = "p2",
            name = "Double-Smoked Pepperoni",
            description = "Layered pepperoni chips, loads of whole milk mozzarella cheese, spiced house marinara sauce, and sweet honey drizzle.",
            price = 14.99,
            category = "Pizzas",
            rating = 4.9,
            prepTime = "25 min",
            emoji = "🍕🔥",
            gradientStartColor = 0xFFF093FB,
            gradientEndColor = 0xFFF5576C,
            restaurantId = "r3"
        ),
        FoodDish(
            id = "p3",
            name = "Earthy Mushroom & Truffle",
            description = "Sautéed wild woodland portobello and white button mushrooms with delicate truffle-oil infusion and sharp parmesan.",
            price = 15.49,
            category = "Pizzas",
            rating = 4.7,
            prepTime = "24 min",
            emoji = "🍄🍕",
            gradientStartColor = 0xFFE0C3FC,
            gradientEndColor = 0xFF8EC5FC,
            restaurantId = "r3"
        ),

        // Sides divided between r2 and r3
        FoodDish(
            id = "s1",
            name = "Golden French Fries",
            description = "Double-fried crispy skin-on Idaho potatoes, served with signature dipping dynamic herb fry sauce.",
            price = 3.99,
            category = "Sides",
            rating = 4.5,
            prepTime = "10 min",
            emoji = "🍟",
            gradientStartColor = 0xFFFEE140,
            gradientEndColor = 0xFFFA709A,
            restaurantId = "r2"
        ),
        FoodDish(
            id = "s2",
            name = "Mozzarella Crispy Sticks",
            description = "Herb seasoned breaded stringy mozzarella poles, crisped until oozing, served with tangy warm Marinara cup.",
            price = 4.99,
            category = "Sides",
            rating = 4.8,
            prepTime = "12 min",
            emoji = "🧀🍟",
            gradientStartColor = 0xFF84FAB0,
            gradientEndColor = 0xFF8FD3F4,
            restaurantId = "r3"
        ),

        // Desserts for Green Cup Juicery
        FoodDish(
            id = "d1",
            name = "Red Velvet Lava Cake",
            description = "Soft warm molten red chocolate cake with a sweet vanilla cream-cheese lava center, topped with dust cocoa.",
            price = 5.99,
            category = "Desserts",
            rating = 4.9,
            prepTime = "10 min",
            emoji = "🍰",
            gradientStartColor = 0xFFFF5F6D,
            gradientEndColor = 0xFFFFC371,
            restaurantId = "r4"
        ),
        FoodDish(
            id = "d2",
            name = "Double Glazed Chocolate Donut",
            description = "Rich classic donut glazed in pure dark and white chocolate swirls, with festive crispy rainbow sprinkles.",
            price = 3.49,
            category = "Desserts",
            rating = 4.7,
            prepTime = "5 min",
            emoji = "🍩",
            gradientStartColor = 0xFFFAB2FF,
            gradientEndColor = 0xFF1904E5,
            restaurantId = "r4"
        ),

        // Drinks for Green Cup Juicery
        FoodDish(
            id = "dr1",
            name = "Ice Strawberry Lemonade",
            description = "Hand-squeezed refreshing sour lemons, double-muddled with ripe field strawberries and cold crushed ice.",
            price = 2.99,
            category = "Drinks",
            rating = 4.6,
            prepTime = "5 min",
            emoji = "🥤🍋",
            gradientStartColor = 0xFFFFF1EB,
            gradientEndColor = 0xFFACE0F9,
            restaurantId = "r4"
        ),
        FoodDish(
            id = "dr2",
            name = "Creamy Cappuccino Bliss",
            description = "Organic Arabica espresso shot with thick layered milk micro-foam, decorated with delicate barista art.",
            price = 3.49,
            category = "Drinks",
            rating = 4.7,
            prepTime = "8 min",
            emoji = "☕",
            gradientStartColor = 0xFFE2D1C3,
            gradientEndColor = 0xFFFDFCFB,
            restaurantId = "r4"
        )
    )
}
