package com.brbx.onboarding.model

import com.brbx.onboarding.utils.CommonPagesCollageFactory
import echoflow.feature.onboarding.impl.generated.resources.Res
import echoflow.feature.onboarding.impl.generated.resources.onboarding_auth_button_label
import echoflow.feature.onboarding.impl.generated.resources.onboarding_auth_description
import echoflow.feature.onboarding.impl.generated.resources.onboarding_auth_title
import echoflow.feature.onboarding.impl.generated.resources.onboarding_greeting_description
import echoflow.feature.onboarding.impl.generated.resources.onboarding_greeting_title

internal fun <T> createGreetingPage(payload: T) = OnboardingPage(
    title = Res.string.onboarding_greeting_title,
    description = Res.string.onboarding_greeting_description,
    collage = CommonPagesCollageFactory.greeting,
    action = null,
    payload = payload,
)

internal fun <T> createAuthPage(payload: T) = OnboardingPage(
    title = Res.string.onboarding_auth_title,
    description = Res.string.onboarding_auth_description,
    collage = CommonPagesCollageFactory.authentication,
    action = OnboardingPage.Action(
        enabledText = Res.string.onboarding_auth_button_label,
    ),
    payload = payload,
)
