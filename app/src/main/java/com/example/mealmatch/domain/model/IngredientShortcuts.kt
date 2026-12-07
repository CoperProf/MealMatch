package com.example.mealmatch.domain.model

/**
 * Ingrédients courants proposés en un toucher sur l'Accueil (« Quick add »).
 * Certains noms usuels n'existent pas tels quels dans TheMealDB : on utilise alors l'écriture
 * du catalogue (« Penne Pasta » plutôt que « Pasta »). Un nom absent du catalogue n'est pas affiché.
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

    /** Raccourcis reconnus par le catalogue, dans l'ordre de la liste, avec le nom du catalogue. */
    fun availableIn(catalog: IngredientCatalog): List<Ingredient> =
        names.mapNotNull { catalog.find(it)?.ingredient }.distinct()
}
