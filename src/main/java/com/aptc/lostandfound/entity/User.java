/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    private String firstName;
    private String lastName;
    @JsonIgnore
    @Column(name = "full_name", nullable = false)
    private String fullName;
    @JsonIgnore
    private String password;
    private String phoneNumber;
    private String address;

    @JsonProperty("is_admin")
    @Column(nullable = false)
    private boolean isAdmin = false;
    @JsonProperty("is_banned")
    @Column(nullable = false)
    private boolean isBanned = false;

    // Retained for compatibility with the existing users table. A user becomes
    // enabled only after completing OTP verification.
    @JsonIgnore
    @Column(nullable = false)
    private boolean enabled = false;

    @JsonIgnore
    @Column(nullable = false)
    private String role = "USER";

    // New fields for OTP functionality
    @JsonIgnore
    private String otpCode;
    @JsonIgnore
    private LocalDateTime otpExpiry;
    @JsonIgnore
    private String loginOtpCode;
    @JsonIgnore
    private LocalDateTime loginOtpExpiry;
    private boolean isVerified = false;

    @org.hibernate.annotations.CreationTimestamp
    private LocalDateTime createdAt;
    @org.hibernate.annotations.UpdateTimestamp
    private LocalDateTime updatedAt;
}
