package com.brbx.feature_common.model

import androidx.compose.runtime.Immutable

@Immutable
data class UiUser(
    val urn: String,
    val name: String,
    val avatarUrl: String?,
    val permalink: String,
)
