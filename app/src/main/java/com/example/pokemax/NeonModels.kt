package com.example.pokemax

import com.google.gson.annotations.SerializedName

// POST /api/auth/login  ->  { "login": "usuario ou e-mail", "senha": "..." }
data class NeonLoginRequest(
    @SerializedName("login") val login: String,
    @SerializedName("senha") val senha: String
)

// Resposta de sucesso: { "token": "...", "usuario": { "id", "nome_usuario", "email" } }
data class NeonLoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("usuario") val usuario: NeonUsuario
)

data class NeonUsuario(
    @SerializedName("id") val id: Int,
    @SerializedName("nome_usuario") val nomeUsuario: String,
    @SerializedName("email") val email: String? = null
)

// Resposta de erro do servidor: { "erro": "mensagem em português" }
data class NeonErroResponse(
    @SerializedName("erro") val erro: String? = null
)

// Resultado entregue ao ViewModel depois do login
data class NeonAuthResponse(
    val token: String,
    val id: Int,
    val nomeUsuario: String,
    val email: String?
) {
    val displayUsername: String
        get() = nomeUsuario
}
