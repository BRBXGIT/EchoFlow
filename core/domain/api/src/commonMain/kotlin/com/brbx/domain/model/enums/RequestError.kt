package com.brbx.domain.model.enums

enum class RequestError {
    // --- Http Errors (4xx, 5xx) ---
    Conflict,
    TooManyRequests,
    PayloadTooLarge,
    ServerError,
    Unauthorized,
    NotFound,
    // --- Local / Connectivity Errors ---
    RequestTimeout,
    Internet,
    // --- Fallback ---
    Unknown,
    // --- Extra ---
    CsrfAttack
}