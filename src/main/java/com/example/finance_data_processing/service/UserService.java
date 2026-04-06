package com.example.finance_data_processing.service;

import com.example.finance_data_processing.model.User;
import com.example.finance_data_processing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// This class acts similar to implementation of UserDetailsService interface, making connections with DB,
// Storing users, Encoding  password
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registers a new user with the provided details. The method first checks if the email or phone number is already in use. If not, it creates a new User object, encodes the password, and saves the user to the database. The role is set to "USER" by default.
     * @param email - the email address of the new user
     * @param rawPassword - the raw password that will be encoded before saving
     * @param name - the full name of the user
     * @param phoneNumber - the phone number of the user
     * @param role - the role of the user (e.g., "USER", "OWNER", "ADMIN")
     * @throws IllegalArgumentException if the email or phone number is already in use
     *
     */
    public void registerUser(String email, String rawPassword, String name, String phoneNumber, String role) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }
        if(userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number already in use");
        }
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .name(name)
                .phoneNumber(phoneNumber)
                .role(role)
                .status("ACTIVE")
                .build();

        userRepository.save(user);
    }
}
