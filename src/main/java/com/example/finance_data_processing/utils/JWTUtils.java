package com.example.finance_data_processing.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JWTUtils {
    private static final String SECRET_KEY = "tdfydssydfhklmghsrtsdycgvkjhbkhjifr34567sewawrarsdsesdf";
    private static final Long EXPIRY_MIN = 60L;
    private static final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    //Generate JWT Token
    /**
     * Generates a JWT token for the given user details. The token includes the username as the subject and is signed using the HS256 algorithm with a secret key. The token also has an expiration time set to 60 minutes from the time of creation.
     * @param userDetails - the user details for which the token is to be generated (UserDetails object containing username and authorities)
     * @return String - the generated JWT token
     */
    public String generateToken(UserDetails userDetails){
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRY_MIN*60*1000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // Extract username from JWT Token
    /**
     * Extracts the username from the given JWT token.
     * @param token - the JWT token from which to extract the username
     * @return String - the extracted username
     */
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // Validate JWT Token
    /**
     * Validates the given JWT token against the provided user details. The method checks if the username extracted from the token matches the username in the user details. It returns true if the token is valid, and false otherwise.
     * @param token - the JWT token to be validated
     * @param userDetails - the user details to compare against (UserDetails object containing username and authorities)
     * @return boolean - true if the token is valid, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()));
    }
}
