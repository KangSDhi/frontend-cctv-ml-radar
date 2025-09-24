package com.example.mycctvradar

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable

@Serializable
data class CCTVItem(
    val nama_cctv: String,
    val objek: Int,
    val waktu: String
)

@Serializable
data class CCTVResponse(
    val http_code: Int,
    val message: String,
    val data: List<CCTVItem>,
)

val httpClient = HttpClient(OkHttp) {
    install(ContentNegotiation){
        json()
    }
}

suspend fun fetchCCTVList(): CCTVResponse {
    return httpClient.get("http://182.253.40.178:3000/api/v1/cctv/last").body()
}