package com.example.mealmatch.data

import com.example.mealmatch.data.remote.MealsPayload
import com.example.mealmatch.data.remote.NetworkModule
import com.example.mealmatch.data.remote.dto.MealDto
import com.example.mealmatch.data.remote.dto.MealSummaryDto
import com.example.mealmatch.data.remote.mapper.toDomain
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lecture des réponses de TheMealDB (phase 6, sections 3 et 4), sur des extraits du format réel. */
class MealRemoteMapperTest {

    private val json = NetworkModule.json

    private fun parse(text: String): JsonObject = json.parseToJsonElement(text).jsonObject

    private val detailResponse = """
        {"meals":[{
          "idMeal":"52772",
          "strMeal":"Teriyaki Chicken Casserole",
          "strCategory":"Chicken",
          "strArea":"Japanese",
          "strCountry":"Japan",
          "strInstructions":"Preheat oven.\r\nBake for 35 minutes.",
          "strMealThumb":"https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
          "strTags":"Meat,Casserole",
          "strYoutube":"https://www.youtube.com/watch?v=4aZr5hZXP_s",
          "strIngredient1":"soy sauce","strMeasure1":"3/4 cup",
          "strIngredient2":"  chicken   breasts ","strMeasure2":"2",
          "strIngredient3":"","strMeasure3":"",
          "strIngredient4":"brown rice","strMeasure4":"",
          "strIngredient5":null,"strMeasure5":null,
          "dateModified":null
        }]}
    """.trimIndent()

    @Test
    fun `detail is converted to a meal`() {
        val payload = MealsPayload.from(parse(detailResponse)) as MealsPayload.Items
        val meal = json.decodeFromJsonElement<MealDto>(payload.meals.first()).toDomain()!!

        assertEquals("52772", meal.id)
        assertEquals("Japan", meal.origin)
        assertEquals("Preheat oven.\nBake for 35 minutes.", meal.instructions)
        assertEquals(listOf("soy sauce", "chicken breasts", "brown rice"), meal.ingredients.map { it.ingredient.name })
        assertEquals(listOf("3/4 cup", "2", ""), meal.ingredients.map { it.measure })
    }

    @Test
    fun `origin falls back to area and numeric id is accepted`() {
        val response = parse("""{"meals":[{"idMeal":53466,"strMeal":"Waterzooi","strArea":"Belgian","strCountry":null}]}""")
        val payload = MealsPayload.from(response) as MealsPayload.Items
        val meal = json.decodeFromJsonElement<MealDto>(payload.meals.first()).toDomain()!!
        assertEquals("53466", meal.id)
        assertEquals("Belgian", meal.origin)
        assertNull(meal.category)
        assertNull(meal.thumbnailUrl)
        assertTrue(meal.ingredients.isEmpty())
    }

    @Test
    fun `filter item without name is dropped`() {
        val response = parse("""{"meals":[{"idMeal":"1","strMeal":"A"},{"idMeal":"2","strMeal":"  "}]}""")
        val payload = MealsPayload.from(response) as MealsPayload.Items
        val summaries = payload.meals.mapNotNull { json.decodeFromJsonElement<MealSummaryDto>(it).toDomain() }
        assertEquals(listOf("1"), summaries.map { it.id })
    }

    @Test
    fun `meals field shapes are classified`() {
        assertEquals(MealsPayload.NoData, MealsPayload.from(parse("""{"meals":null}""")))
        assertEquals(MealsPayload.NoData, MealsPayload.from(parse("""{"meals":[]}""")))
        assertEquals(MealsPayload.NoData, MealsPayload.from(parse("""{"meals":"no data found"}""")))
        assertEquals(MealsPayload.NoData, MealsPayload.from(parse("""{}""")))
        assertEquals(MealsPayload.AccessMessage, MealsPayload.from(parse("""{"meals":{"message":"Access denied"}}""")))
    }
}
