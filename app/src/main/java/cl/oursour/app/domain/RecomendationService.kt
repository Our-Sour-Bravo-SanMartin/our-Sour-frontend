
package cl.oursour.app.domain

import cl.oursour.app.data.model.Cocktail
import cl.oursour.app.data.repository.CocktailRepository
import cl.oursour.app.data.repository.IngredientRepository

data class CocktailRecommendation(
    val cocktail: Cocktail,
    val missingIngredients: Int,
    val availableIngredients: Int,
    val totalRequiredIngredients: Int
) {
    val canPrepare: Boolean
        get() = missingIngredients == 0
}

object RecommendationService {

    fun getRecommendations(
        selectedIngredientIds: Set<Int>
    ): List<CocktailRecommendation> {

        return CocktailRepository.cocktails.map { cocktail ->

            val requiredIngredients =
                IngredientRepository.recipeIngredients.filter {
                    it.recipeId == cocktail.id && !it.isOptional
                }

            val available = requiredIngredients.count {
                it.ingredientId in selectedIngredientIds
            }

            val missing = requiredIngredients.size - available

            CocktailRecommendation(
                cocktail = cocktail,
                missingIngredients = missing,
                availableIngredients = available,
                totalRequiredIngredients = requiredIngredients.size
            )
        }.sortedWith(
            compareBy<CocktailRecommendation> {
                it.missingIngredients
            }.thenByDescending {
                it.availableIngredients
            }
        )
    }
}
