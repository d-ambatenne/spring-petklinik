package petklinik.backend.security

import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.GrantedAuthority

class ApiKeyAuthenticationToken : AbstractAuthenticationToken {

    private val apiKey: String
    private val principal: Any?

    /** Unauthenticated token (before validation). */
    constructor(apiKey: String) : super(null) {
        this.apiKey = apiKey
        this.principal = null
        isAuthenticated = false
    }

    /** Authenticated token (after validation). */
    constructor(apiKey: String, principal: Any, authorities: Collection<GrantedAuthority>) : super(authorities) {
        this.apiKey = apiKey
        this.principal = principal
        isAuthenticated = true
    }

    override fun getCredentials(): Any = apiKey

    override fun getPrincipal(): Any? = principal
}
