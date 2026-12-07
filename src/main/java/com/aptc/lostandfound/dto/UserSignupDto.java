/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserSignupDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "First name is required")
    @JsonAlias("firstName")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @JsonAlias("lastName")
    private String lastName;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    @NotBlank(message = "Phone number is required")
    @JsonAlias("phoneNumber")
    private String phoneNumber;

    private String address;
}
