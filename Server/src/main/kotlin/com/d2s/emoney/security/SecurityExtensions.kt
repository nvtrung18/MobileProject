package com.d2s.emoney.security

import org.springframework.security.core.context.SecurityContextHolder

/** Extracts the currently authenticated user from the Spring SecurityContext. */
fun currentUser(): AuthenticatedUser =
    SecurityContextHolder.getContext().authentication.principal as AuthenticatedUser
