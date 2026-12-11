
package cl.oursour.app.data.model
import java.io.Serializable

data class Category(
    val id: Int,
    val name: String,
    val description: String = ""
): Serializable
