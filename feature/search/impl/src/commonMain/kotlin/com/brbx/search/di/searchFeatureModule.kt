package com.brbx.search.di

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brbx.navigation.singleSerializer
import com.brbx.search.SearchRoute
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
internal val searchFeatureModule = module {
    singleSerializer<SearchRoute> {
        subclass(SearchRoute::class, serializer = SearchRoute.serializer())
    }
    navigation<SearchRoute> {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(text = "Search route", modifier = Modifier.padding(50.dp))
        }
    }
}