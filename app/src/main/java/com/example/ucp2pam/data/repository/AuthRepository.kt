
package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import com.example.ucp2pam.data.remote.RetrofitClient

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Result<LoginResponse> {

        return try {
            val response = RetrofitClient.apiService.login(
                LoginRequest(
                    email = email,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val result = response.body()

                if (result != null) {
                    Result.success(result)
                } else {
                    Result.failure(
                        Exception("Respons login kosong")
                    )
                }
            } else {
                Result.failure(
                    Exception("Login gagal: ${response.code()}")
                )
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
