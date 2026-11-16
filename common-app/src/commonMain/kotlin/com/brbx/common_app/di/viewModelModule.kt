package com.brbx.common_app.di

import com.brbx.common_app.view_model.AppViewModel
import com.brbx.common_app.view_model.AuthStateDelegate
import com.brbx.common_app.view_model.AuthStateDelegateImpl
import com.brbx.feature_common.view_model.mviDelegateOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.viewModel

internal val viewModelModule = module {
    mviDelegateOf(::AuthStateDelegateImpl) bind AuthStateDelegate::class

    viewModel<AppViewModel>()
}