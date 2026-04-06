package com.example.finance_data_processing.filter;

import com.example.finance_data_processing.service.SecurityUserDetailsService;
import com.example.finance_data_processing.utils.JWTUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTValidationFilter  extends OncePerRequestFilter {

    @Autowired
    private SecurityUserDetailsService userDetailsService;

    @Autowired
    private JWTUtils jwtService;

    // This filter intercepts incoming HTTP requests to validate the JWT token.
    //  It checks for the presence of the Authorization header, extracts the token, and validates it.
    // If the token is valid, it sets the authentication in the SecurityContext,
    // allowing the request to proceed with the authenticated user's details.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            //
            filterChain.doFilter(request, response);
            return;
        }
        String jwt = authHeader.substring(7);

        String userEmail = jwtService.extractUsername(jwt);

        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Load user details from database with the extracted username (here userEmail) we got from the token and validate token
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            if (jwtService.isTokenValid(jwt, userDetails)) {
                // Create auth token which contains user details and credentials (null in this case since we are not using them after authentication)
                // Set authorities from user details to the token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                // Set additional details from request like IP, session info etc.
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // Update Security Context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);

    }
}
