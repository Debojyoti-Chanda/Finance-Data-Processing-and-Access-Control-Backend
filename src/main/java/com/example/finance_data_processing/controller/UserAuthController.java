package com.example.finance_data_processing.controller;

import com.example.finance_data_processing.dto.LoginRequest;
import com.example.finance_data_processing.dto.RegisterUserRequest;
import com.example.finance_data_processing.service.SecurityUserDetailsService;
import com.example.finance_data_processing.service.UserService;
import com.example.finance_data_processing.utils.JWTUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User Authentication", description = "User Authentication API")
@RestController
@RequestMapping("/api/auth")
public class UserAuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTUtils jwtService;

    @Autowired
    private SecurityUserDetailsService userDetailsService;

    // Registration Endpoint
    @Operation(summary = "Register a new user", description = "Register a new user with the given details")
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterUserRequest request) {
        userService.registerUser(request.getEmail(), request.getPassword(), request.getName(), request.getPhoneNumber(), request.getRole());
        return ResponseEntity.ok("User registered successfully");
    }

    @Operation(summary = "Login", description = "Login with email and password")
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequest request) {
        // Authenticate via DaoAuthenticationProvider
        // This will trigger the SecurityUserDetailsService to load user details and validate the password
        // What is UsernamePasswordAuthenticationToken?
        // It's a standard implementation of the Authentication interface in Spring Security that is used for username/password authentication.
        //  It contains the principal (username), credentials (password), and authorities (roles/permissions).
        // This method Controller > AuthenticationManager > DaoAuthenticatioProvider
        // 2nd type of impl. Filter >  AuthenticationManager > DaoAuthenticatioProvider
        System.out.println("Reached here top");
        Authentication authObj;
        try{
            authObj = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception e) {
            throw new EntityNotFoundException("Wrong Password");
        }

        System.out.println("Reached here bottom");
        if(authObj.isAuthenticated()){
            // Generate and return token
            // After successful authentication, load the user details to generate JWT
            UserDetails user = userDetailsService.loadUserByUsername(request.getEmail());
            // Refresh Token can also be generate and sent as a cookie in response
            return ResponseEntity.ok(jwtService.generateToken(user));
        }else{
            return ResponseEntity.notFound().build();
        }

    }
}
