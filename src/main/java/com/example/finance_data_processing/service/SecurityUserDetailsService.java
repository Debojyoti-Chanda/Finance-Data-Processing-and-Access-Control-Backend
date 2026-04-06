package com.example.finance_data_processing.service;

import com.example.finance_data_processing.model.SecurityUser;
import com.example.finance_data_processing.model.User;
import com.example.finance_data_processing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class SecurityUserDetailsService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    // Load user by email (used as username in our case)
    /**
     * Loads the user details for authentication based on the provided email. The method queries the UserRepository to find a user with the given email. If a user is found, it wraps the User entity in a SecurityUser object (which implements UserDetails) and returns it. If no user is found, it throws a UsernameNotFoundException.
     * @param email - the email address of the user to be loaded
     * @return UserDetails - a SecurityUser object containing user information for authentication
     * @throws UsernameNotFoundException if no user is found with the provided email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    return new UsernameNotFoundException("User not found with email: " + email);
                });
        return new SecurityUser(user);
    }

}
