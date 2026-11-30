package com.example.pokemax

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// API do site Pokeverse. O app nunca acessa o banco Neon direto:
// o servidor confere a senha (bcrypt) e devolve um token JWT.
interface NeonApiService {
    @POST("auth/login")
    suspend fun login(
        @Body request: NeonLoginRequest
    ): Response<NeonLoginResponse>

    @GET("auth/eu")
    suspend fun eu(
        @Header("Authorization") authorization: String
    ): Response<NeonUsuario>
}
