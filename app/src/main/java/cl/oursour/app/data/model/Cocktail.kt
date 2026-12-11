
package cl.oursour.app.data.model
import java.io.Serializable

data class Cocktail(
    val id: Int,
    val categoryId: Int,
    val name: String,
    val description: String,
    val type: String,
    val difficulty: String,
    val preparationTemperature: String,
    val instructions: List<String>,
    val imageUrl: String? = null
): Serializable
