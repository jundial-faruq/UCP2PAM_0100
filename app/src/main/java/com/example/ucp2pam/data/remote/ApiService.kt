
package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}
