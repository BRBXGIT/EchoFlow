package com.brbx.network.constants

object ScOAuthContract {
    const val AuthorizeUrl = "${NetworkHosts.SoundCloudAuthBaseUrl}authorize"
    const val TokenEndpoint = "oauth/token"

    const val ParamClientId = "client_id"
    const val ParamClientSecret = "client_secret"
    const val ParamRedirectUri = "redirect_uri"
    const val ParamResponseType = "response_type"
    const val ParamCodeChallengeMethod = "code_challenge_method"
    const val ParamCodeChallenge = "code_challenge"
    const val ParamCodeVerifier = "code_verifier"
    const val ParamState = "state"
    const val ParamCode = "code"
    const val ParamGrantType = "grant_type"
    const val ParamRefreshToken = "refresh_token"

    const val ResponseTypeCode = "code"
    const val CodeChallengeMethodS256 = "S256"
    const val GrantTypeAuthorizationCode = "authorization_code"
    const val GrantTypeRefreshToken = "refresh_token"

    const val DesktopStateMarker = "desktop"
}
