/* Author: Gard Rwanda Muhozi */
package com.aptc.lostandfound.dto;

import com.aptc.lostandfound.entity.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponseDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String address;

    @JsonProperty("is_admin")
    private boolean admin;

    @JsonProperty("is_banned")
    private boolean banned;

    @JsonProperty("is_verified")
    private boolean verified;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdminUserResponseDto from(User user) {
        return new AdminUserResponseDto(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getAddress(),
                user.isAdmin(),
                user.isBanned(),
                user.isVerified(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
