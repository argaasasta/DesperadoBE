package com.isas.desperadobe.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimNames
import org.springframework.security.oauth2.jwt.JwtClaimValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder

@Configuration
class GoogleAuthConfig(
  @Value("\${app.google.client-id}") private val clientId: String,
) {
  @Bean
  fun googleJwtDecoder(): JwtDecoder {
    // withIssuerLocation -> otomatis ambil JWKS dari
    // https://accounts.google.com/.well-known/openid-configuration
    val decoder = NimbusJwtDecoder.withIssuerLocation("https://accounts.google.com").build()

    val audienceValidator: OAuth2TokenValidator<Jwt> =
      JwtClaimValidator<List<String?>>(JwtClaimNames.AUD) { aud -> aud.contains(clientId) }

    decoder.setJwtValidator(
      DelegatingOAuth2TokenValidator(
        JwtValidators.createDefaultWithIssuer("https://accounts.google.com"),
        audienceValidator,
      ),
    )
    return decoder
  }
}