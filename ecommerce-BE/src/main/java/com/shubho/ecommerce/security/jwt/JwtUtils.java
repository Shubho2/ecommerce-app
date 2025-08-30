package com.shubho.ecommerce.security.jwt;

import com.shubho.ecommerce.security.services.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value( "${spring.app.jwtExpirationMs}")
    private int jwtExpirationInMs;

    @Value( "${spring.app.jwtSecret}")
    private String jwtSecret;

    @Value( "${spring.app.jwtCookieName}")
    private String jwtCookie;

    /**
     * Extracts the JWT from the Authorization header of the HTTP request.
     *
     * @param request the HttpServletRequest containing the Authorization header
     * @return the JWT as a String, or null if not found
     */
    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        logger.debug("Authorization Header: {}", bearerToken);
        if(bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Remove "Bearer " prefix
        } else {
            return null; // No JWT found in the header
        }
    }

    /**
     * Creates a cookie to delete the JWT by setting its value to an empty string and max age to 0.
     *
     * @return a ResponseCookie that deletes the JWT cookie
     */
    public ResponseCookie getCleanJwtCookie() {
        return ResponseCookie.from(jwtCookie, "")
                .path("/api")
                .build();
    }

    /**
     * Extracts the JWT from a cookie named "jwt".
     *
     * @param request the HttpServletRequest containing the cookies
     * @return the JWT as a String, or null if not found
     */
    public String getJwtFromCookie(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, jwtCookie);
        if (cookie != null) {
            return cookie.getValue();
        } else {
            logger.debug("JWT cookie not found");
            return null;
        }
    }

    /**
     * Generates a JWT cookie for the provided UserDetails.
     *
     * @param userDetails the UserDetails object containing user information
     * @return a ResponseCookie containing the JWT
     */
    public ResponseCookie generateJwtCookie(UserDetailsImpl userDetails) {
        String jwt = generateTokenFromUsername(userDetails);
        return ResponseCookie.from(jwtCookie, jwt)
                .path("/api")
                .maxAge(24 * 60 * 60) // 1 day in seconds
                .httpOnly(false) // Set to true if you want to prevent JavaScript access
                .build();
    }

    /**
     * Generates a JWT token from the provided UserDetails.
     *
     * @param userDetails the UserDetails object containing user information
     * @return a JWT token as a String
     */
    public String generateTokenFromUsername(UserDetails userDetails) {
        String username = userDetails.getUsername();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + jwtExpirationInMs))
                .signWith(key())
                .compact();
    }

    /**
     * Extracts the username from the provided JWT token.
     *
     * @param token the JWT token
     * @return the username extracted from the token, or null if parsing fails
     */
    public String getUsernameFromJwtToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build().parseSignedClaims(token)
                    .getPayload().getSubject();
        } catch (Exception e) {
            logger.error("JWT parsing error: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Returns the secret key used for signing and verifying JWT tokens.
     *
     * @return a Key object representing the secret key
     */
    public Key key() {
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }

    /**
     * Validates the provided JWT token.
     *
     * @param authToken the JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateJwtToken(String authToken) {
        try {
            System.out.println("Auth Token: " + authToken);
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException exception) {
            logger.error("Invalid JWT token: {}", exception.getMessage());
        } catch (ExpiredJwtException exception) {
            logger.error("Expired JWT token: {}", exception.getMessage());
        } catch (UnsupportedJwtException exception) {
            logger.error("Unsupported JWT token: {}", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            logger.error("JWT claims string is empty: {}", exception.getMessage());
        }
        return false;
    }
}
