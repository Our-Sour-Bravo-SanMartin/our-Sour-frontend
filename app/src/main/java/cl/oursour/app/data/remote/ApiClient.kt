package cl.oursour.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val USUARIOS_BASE_URL =
        "http://10.0.2.2:8081/"

    private const val RECETAS_BASE_URL =
        "http://10.0.2.2:8082/"

    private const val COMERCIAL_BASE_URL =
        "http://10.0.2.2:8083/"

    private val usuariosRetrofit: Retrofit by lazy {
        crearRetrofit(USUARIOS_BASE_URL)
    }

    private val recetasRetrofit: Retrofit by lazy {
        crearRetrofit(RECETAS_BASE_URL)
    }

    private val comercialRetrofit: Retrofit by lazy {
        crearRetrofit(COMERCIAL_BASE_URL)
    }

    val authApi: AuthApi by lazy {
        usuariosRetrofit.create(AuthApi::class.java)
    }

    val recetasApi: RecetasApi by lazy {
        recetasRetrofit.create(RecetasApi::class.java)
    }

    val ingredientesUsuarioApi: IngredientesUsuarioApi by lazy {
        recetasRetrofit.create(IngredientesUsuarioApi::class.java)
    }

    val comercialApi: ComercialApi by lazy {
        comercialRetrofit.create(ComercialApi::class.java)
    }

    private fun crearRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}