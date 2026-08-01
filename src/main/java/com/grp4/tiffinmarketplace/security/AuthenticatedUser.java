package com.grp4.tiffinmarketplace.security;

/**
 * The principal placed into the SecurityContext after a JWT is validated.
 * Controllers can grab this via @AuthenticationPrincipal to know who's calling.
 */
public record AuthenticatedUser(Long userId, String email, String role) {
}
