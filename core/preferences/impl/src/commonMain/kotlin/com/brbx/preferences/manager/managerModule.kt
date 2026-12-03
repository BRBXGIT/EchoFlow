package com.brbx.preferences.manager

import com.brbx.preferences.ScAuthPrefsManager
import com.brbx.preferences.StoreQualifier
import org.koin.dsl.module

internal val managerModule = module {
    single<ScAuthPrefsManager> {
        ScAuthPrefsManagerImpl(store = get(qualifier = StoreQualifier.Auth))
    }
}