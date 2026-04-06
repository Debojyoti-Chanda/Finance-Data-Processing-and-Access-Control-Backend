package com.example.finance_data_processing.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private String email;
    private String phoneNumber;
    private String passwordHash; // Store hashed password for security
    private String role; // e.g., "Viewer", "Analyst" , "Admin"
    private String status; // Active / Inactive
}
