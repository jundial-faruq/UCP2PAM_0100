package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.remote.RetrofitClient
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import retrofit2.Response

class HewanRepository(private val tokenManager: TokenManager) {

    private val api = RetrofitClient.apiService

    // Ambil token dari DataStore + tambahkan "Bearer "
    private suspend fun bearer(): String {
        val token = tokenManager.getToken().first()
            ?: throw Exception("Sesi habis, silakan login ulang")
        return "Bearer $token"
    }

    // Ambil pesan error dari backend, mis. {"message":"Hewan tidak ditemukan"}
    private fun <T> Response<T>.errorMessage(): String {
        val raw = errorBody()?.string()
        val msg = try {
            raw?.let { JSONObject(it).optString("message") }
        } catch (e: Exception) { null }
        return when {
            !msg.isNullOrBlank() -> msg
            code() == 401 || code() == 403 -> "Sesi habis, silakan login ulang"
            else -> "Terjadi kesalahan (${code()})"
        }
    }

    suspend fun getAll(): Result<List<Hewan>> = try {
        val res = api.getAllHewan(bearer())
        if (res.isSuccessful) Result.success(res.body()?.data ?: emptyList())
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getById(id: Int): Result<Hewan> = try {
        val res = api.getHewanById(bearer(), id)
        val data = res.body()?.data
        if (res.isSuccessful && data != null) Result.success(data)
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun create(request: HewanRequest): Result<String> = try {
        val res = api.createHewan(bearer(), request)
        if (res.isSuccessful) Result.success(res.body()?.message ?: "Data berhasil ditambahkan")
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun update(id: Int, request: HewanRequest): Result<String> = try {
        val res = api.updateHewan(bearer(), id, request)
        if (res.isSuccessful) Result.success(res.body()?.message ?: "Update berhasil")
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun delete(id: Int): Result<String> = try {
        val res = api.deleteHewan(bearer(), id)
        if (res.isSuccessful) Result.success(res.body()?.message ?: "Data berhasil dihapus")
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: Exception) {
        Result.failure(e)
    }
}