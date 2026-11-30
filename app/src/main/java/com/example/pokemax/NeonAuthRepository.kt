package com.example.pokemax

import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

// Login com a mesma conta do site Pokeverse.
// O app chama a API do site; quem consulta o banco Neon e confere a senha é o servidor.
class NeonAuthRepository(
    baseUrl: String = "https://pokeverse-30es.onrender.com/api/"
) {
    // O servidor gratuito do Render "dorme" sem uso e pode levar até ~60 s para acordar.
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(90, TimeUnit.SECONDS)
        .build()

    private val apiService: NeonApiService = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NeonApiService::class.java)

    private val gson = Gson()

    suspend fun authenticateUser(usernameOrEmail: String, password: String): Result<NeonAuthResponse> {
        val login = usernameOrEmail.trim()
        if (login.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Por favor, preencha o usuário/e-mail e a senha."))
        }

        return try {
            val resposta = apiService.login(NeonLoginRequest(login = login, senha = password))
            val corpo = resposta.body()

            if (resposta.isSuccessful && corpo != null) {
                Result.success(
                    NeonAuthResponse(
                        token = corpo.token,
                        id = corpo.usuario.id,
                        nomeUsuario = corpo.usuario.nomeUsuario,
                        email = corpo.usuario.email
                    )
                )
            } else {
                Result.failure(Exception(mensagemDeErro(resposta.code(), resposta.errorBody()?.string())))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Não foi possível conectar ao servidor. Verifique sua internet e tente de novo."))
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao entrar: ${e.message}"))
        }
    }

    // Usa a mensagem que o servidor mandou ({"erro": "..."}); se não houver, uma genérica.
    private fun mensagemDeErro(codigo: Int, corpoErro: String?): String {
        val doServidor = try {
            gson.fromJson(corpoErro, NeonErroResponse::class.java)?.erro
        } catch (_: Exception) {
            null
        }
        if (!doServidor.isNullOrBlank()) return doServidor

        return when (codigo) {
            401 -> "Usuário/e-mail ou senha incorretos."
            429 -> "Muitas tentativas de login. Espere 15 minutos e tente de novo."
            else -> "Erro no servidor ($codigo). Tente de novo em instantes."
        }
    }
}
