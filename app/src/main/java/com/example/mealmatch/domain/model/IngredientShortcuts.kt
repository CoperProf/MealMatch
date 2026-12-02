package com.example.mealmatch.domain.model

/**
 * Raccourcis d'ingrédients courants sur l'Accueil (D-086, liste de l'équipe, B-04).
 * « Pasta », « Bell pepper », « Bean » et « Chocolate » n'existent pas sous ce nom dans TheMealDB :
 * ils sont remplacés par leur équivalent du catalogue (Q-088). Un nom inconnu reste masqué.
 */
object IngredientShortcuts {

    val names: List<String> = listOf(
        "Chicken", "Beef", "Pork", "Salmon", "Tuna", "Shrimp",
        "Egg", "Milk", "Butter", "Cheese", "Cream", "Yogurt",
        "Flour", "Sugar", "Salt", "Pepper", "Rice", "Penne Pasta", "Bread",
        "Potato", "Tomato", "Onion", "Garlic", "Carrot", "Red Pepper", "Broccoli",
        "Spinach", "Lettuce", "Mushroom", "Cucumber",
        "Lemon", "Lime", "Apple", "Banana", "Strawberry", "Orange", "Avocado",
        "Black Beans", "Lentil", "Chickpea",
        "Olive oil", "Vinegar", "Mustard", "Honey",
        "Parsley", "Basil", "Thyme", "Rosemary", "Cinnamon", "Dark Chocolate"
    )

    /** Raccourcis disponibles, avec le nom du catalogue, dans l'ordre de la liste. */
    fun availableIn(catalog: IngredientCatalog): List<Ingredient> =
        names.mapNotNull { catalog.find(it)?.ingredient }.distinct()
}
