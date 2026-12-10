
package com.example.ucp2pam.data.model

data class LoginResponse(
    val message: String,
    val token: String,
    val user: LoginUser
)

data class LoginUser(
    val id: Int,
    val username: String
)
