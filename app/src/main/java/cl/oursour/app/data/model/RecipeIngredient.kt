
package cl.oursour.app.data.model

data class RecipeIngredient(
    val recipeId: Int,
    val ingredientId: Int,
    val quantity: String?,
    val isOptional: Boolean
)
