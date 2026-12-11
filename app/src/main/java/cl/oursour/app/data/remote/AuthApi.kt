package cl.oursour.app.data.remote

import cl.oursour.app.data.dto.ActualizarPerfilRequest
import cl.oursour.app.data.dto.UsuarioResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import cl.oursour.app.data.dto.LoginRequest
import cl.oursour.app.data.dto.LoginResponse
import cl.oursour.app.data.dto.RegistroRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import cl.oursour.app.data.dto.CambiarPasswordRequest

interface AuthApi {

    @POST("usuarios/login")
    suspend fun login(
        @Body datos: LoginRequest
    ): Response<LoginResponse>

    @POST("usuarios/registro")
    suspend fun registrar(
        @Body datos: RegistroRequest
    ): Response<UsuarioResponse>

    @GET("usuarios/perfil")
    suspend fun obtenerPerfil(
        @Header("Authorization") authorization: String
    ): Response<UsuarioResponse>

    @PUT("usuarios/perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") authorization: String,
        @Body datos: ActualizarPerfilRequest
    ): Response<UsuarioResponse>

    @PUT("usuarios/perfil/password")
    suspend fun cambiarPassword(
        @Header("Authorization") authorization: String,
        @Body datos: CambiarPasswordRequest
    ): Response<Unit>
}