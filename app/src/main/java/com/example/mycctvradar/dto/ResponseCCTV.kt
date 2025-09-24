package com.example.mycctvradar.dto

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