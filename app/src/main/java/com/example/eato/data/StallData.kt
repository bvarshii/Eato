package com.example.eato.data

import com.example.eato.R
import com.example.eato.models.MenuItem
import com.example.eato.models.Stall

object StallData {
    val stalls = listOf(
        Stall(
            id = "burger_barn",
            name = "Burger Barn",
            email = "burger@eato.com",
            caption = "Bite into happiness, one burger at a time!",
            menuItems = listOf(
                MenuItem("bb1", "Classic Cheeseburger", 150.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb2", "Veggie Delight Burger", 130.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb3", "BBQ Chicken Burger", 180.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb4", "Double Patty Burger", 220.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb5", "Spicy Paneer Burger", 160.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb6", "Bacon Burger", 200.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb7", "Mini Sliders (3 pcs)", 120.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb8", "French Fries", 80.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb9", "Onion Rings", 90.0, R.drawable.ic_launcher_foreground),
                MenuItem("bb10", "Soft Drink", 50.0, R.drawable.ic_launcher_foreground)
            )
        ),
        Stall(
            id = "pizza_palace",
            name = "Pizza Palace",
            email = "pizza@eato.com",
            caption = "Slices of heaven, fresh from the oven!",
            menuItems = listOf(
                MenuItem("pp1", "Margherita", 250.0, R.drawable.margherita),
                MenuItem("pp2", "Farmhouse", 320.0, R.drawable.farmhouse),
                MenuItem("pp3", "Pepperoni", 350.0, R.drawable.pepperoni),
                MenuItem("pp4", "Veggie Supreme", 300.0, R.drawable.veggie_supreme),
                MenuItem("pp5", "BBQ Chicken Pizza", 380.0, R.drawable.bbq_chicken_pizza),
                MenuItem("pp6", "Cheese Burst", 400.0, R.drawable.cheese_burst),
                MenuItem("pp7", "Garlic Bread", 100.0, R.drawable.garlic_bread),
                MenuItem("pp8", "Paneer Tikka Pizza", 330.0, R.drawable.paneer_tikka_pizza),
                MenuItem("pp9", "Cold Drink", 50.0, R.drawable.cold_drink),
                MenuItem("pp10", "Chocolate Lava Cake", 120.0, R.drawable.chocolate_lava_cake)
            )
        ),
        Stall(
            id = "sushi_station",
            name = "Sushi Station",
            email = "sushi@eato.com",
            caption = "Fresh rolls, bold flavors, pure delight!",
            menuItems = listOf(
                MenuItem("ss1", "California Roll", 200.0, R.drawable.california_roll),
                MenuItem("ss2", "Spicy Tuna Roll", 250.0, R.drawable.spicy_tuna_roll),
                MenuItem("ss3", "Veggie Maki", 180.0, R.drawable.veggie_maki),
                MenuItem("ss4", "Salmon Nigiri (2 pcs)", 220.0, R.drawable.ic_launcher_foreground),
                MenuItem("ss5", "Ebi Tempura Roll", 260.0, R.drawable.ebi_tempura_roll),
                MenuItem("ss6", "Dragon Roll", 300.0, R.drawable.dragon_roll),
                MenuItem("ss7", "Miso Soup", 100.0, R.drawable.miso_soup),
                MenuItem("ss8", "Seaweed Salad", 120.0, R.drawable.seaweed_salad),
                MenuItem("ss9", "Green Tea", 80.0, R.drawable.green_tea),
                MenuItem("ss10", "Mochi Ice Cream", 150.0, R.drawable.mochi_ice_cream)
            )
        ),
        Stall(
            id = "coffee_corner",
            name = "Coffee Corner",
            email = "coffee@eato.com",
            caption = "Fuel your day, one cup at a time.",
            menuItems = listOf(
                MenuItem("cc1", "Espresso", 100.0, R.drawable.espresso),
                MenuItem("cc2", "Cappuccino", 150.0, R.drawable.cappuccino),
                MenuItem("cc3", "Latte", 160.0, R.drawable.latte),
                MenuItem("cc4", "Mocha", 180.0, R.drawable.mocha),
                MenuItem("cc5", "Americano", 120.0, R.drawable.americano),
                MenuItem("cc6", "Cold Brew", 170.0, R.drawable.cold_brew),
                MenuItem("cc7", "Iced Latte", 180.0, R.drawable.iced_latte),
                MenuItem("cc8", "Croissant", 120.0, R.drawable.croissant),
                MenuItem("cc9", "Muffin", 100.0, R.drawable.muffin),
                MenuItem("cc10", "Hot Chocolate", 140.0, R.drawable.hot_chocolate)
            )
        )
    )
}
