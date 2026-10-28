package com.brbx.feature_common.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Immutable
sealed interface CommonText {
    @JvmInline value class Raw(val value: String) : CommonText
    @JvmInline value class Res(val value: StringResource) : CommonText
}

fun raw(value: String): CommonText = CommonText.Raw(value)
fun resource(value: StringResource): CommonText = CommonText.Res(value)

fun String.asCommonText(): CommonText = CommonText.Raw(this)
fun StringResource.asCommonText(): CommonText = CommonText.Res(this)

@Composable
fun CommonText.asString(): String =
    when (this) {
        is CommonText.Raw -> value
        is CommonText.Res -> stringResource(resource = value)
    }

suspend fun CommonText.suspendAsString(): String =
    when (this) {
        is CommonText.Raw -> value
        is CommonText.Res -> getString(resource = value)
    }