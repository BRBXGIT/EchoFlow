package com.brbx.data.builder

interface ScAuthUrlBuilder {
    val currentCodeVerifier: String?
    val currentState: String?

    fun buildUrl(): String
    fun clear()
}
