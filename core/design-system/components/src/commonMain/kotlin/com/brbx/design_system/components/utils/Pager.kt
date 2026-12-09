package com.brbx.design_system.components.utils

import androidx.compose.foundation.pager.PagerState

suspend fun PagerState.scrollToNext() {
    animateScrollToPage(currentPage + 1)
}

suspend fun PagerState.scrollToPrevious() {
    animateScrollToPage(currentPage - 1)
}

fun PagerState.calculatePageOffset(page: Int): Float =
    (currentPage - page) + currentPageOffsetFraction
