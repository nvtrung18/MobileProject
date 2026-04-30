package com.d2s.emoney.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration-ms}") private val expirationMs: Long,
    @Value("\${jwt.refresh-expiration-ms}") private val refreshExpirationMs: Long
) {
    private val signingKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret))
    }

    fun generateAccessToken(userId: Long, email: String, role: String): String =
        buildToken(userId, email, role, expirationMs, "access")

    fun generateRefreshToken(userId: Long, email: String, role: String): String =
        buildToken(userId, email, role, refreshExpirationMs, "refresh")

    private fun buildToken(
        userId: Long, email: String, role: String, expiry: Long, tokenType: String
    ): String = Jwts.builder()
        .subject(email)
        .claim("userId", userId)
        .claim("role", role)
        .claim("type", tokenType)
        .issuedAt(Date())
        .expiration(Date(System.currentTimeMillis() + expiry))
        .signWith(signingKey)
        .compact()

    fun extractEmail(token: String): String = parseClaims(token).subject
    fun extractUserId(token: String): Long = parseClaims(token)["userId"].toString().toLong()
    fun extractRole(token: String): String = parseClaims(token)["role"].toString()

    fun isAccessTokenValid(token: String): Boolean = runCatching {
        val c = parseClaims(token)
        c.expiration.after(Date()) && c["type"] == "access"
    }.getOrDefault(false)

    fun isRefreshTokenValid(token: String): Boolean = runCatching {
        val c = parseClaims(token)
        c.expiration.after(Date()) && c["type"] == "refresh"
    }.getOrDefault(false)

    private fun parseClaims(token: String): Claims =
        Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).payload
}
