package petklinik.backend.security

import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority

class ApiKeyAuthenticationProvider : AuthenticationProvider {

    private val apiKeys = mapOf("test-api-key" to "petclinic-client")

    override fun authenticate(authentication: Authentication): Authentication {
        val token = authentication as ApiKeyAuthenticationToken
        val apiKey = token.credentials as String
        val clientName = apiKeys[apiKey]
            ?: throw BadCredentialsException("Invalid API key")
        return ApiKeyAuthenticationToken(
            apiKey,
            clientName,
            listOf(SimpleGrantedAuthority("ROLE_PARTNER"))
        )
    }

    override fun supports(authentication: Class<*>): Boolean =
        ApiKeyAuthenticationToken::class.java.isAssignableFrom(authentication)
}
