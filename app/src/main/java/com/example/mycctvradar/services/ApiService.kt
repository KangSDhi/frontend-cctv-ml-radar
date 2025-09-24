package com.example.mycctvradar.services

import com.example.mycctvradar.dto.CCTVResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json

val httpClient = HttpClient(OkHttp) {
    install(ContentNegotiation){
        json()
    }
}

suspend fun fetchCCTVList(): CCTVResponse {
    return httpClient.get("http://182.253.40.178:3000/api/v1/cctv/last").body()
}