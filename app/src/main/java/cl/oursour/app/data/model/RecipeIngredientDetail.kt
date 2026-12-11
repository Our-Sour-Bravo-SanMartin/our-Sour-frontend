package cl.oursour.app.data.model

data class RecipeIngredientDetail(
    val ingredient: Ingredient,
    val quantity: String?,
    val isOptional: Boolean
)
