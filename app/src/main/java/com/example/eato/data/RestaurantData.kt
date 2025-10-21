package com.example.eato.data

data class Restaurant(
    val id: String,
    val name: String,
    val caption: String,
    val imageResource: Int,
    val isOpen: Boolean = true
)

object RestaurantData {
    val restaurants = listOf(
        Restaurant(
            id = "burger_barn",
            name = "Burger Barn",
            caption = "Bite into happiness, one burger at a time!",
            imageResource = com.example.eato.R.drawable.burger_barn
        ),
        Restaurant(
            id = "pizza_palace",
            name = "Pizza Palace",
            caption = "Slices of heaven, fresh from the oven!",
            imageResource = com.example.eato.R.drawable.pizza_palace
        ),
        Restaurant(
            id = "sushi_station",
            name = "Sushi Station",
            caption = "Fresh rolls, bold flavors, pure delight!",
            imageResource = com.example.eato.R.drawable.sushi_station
        ),
        Restaurant(
            id = "coffee_corner",
            name = "Coffee Corner",
            caption = "Fuel your day, one cup at a time.",
            imageResource = com.example.eato.R.drawable.coffee_corner
        )
    )
}
