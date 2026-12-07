/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.controller;

import com.aptc.lostandfound.dto.ApiResponse;
import com.aptc.lostandfound.dto.AuthResponseDto;
import com.aptc.lostandfound.dto.OtpVerifyDto;
import com.aptc.lostandfound.dto.OtpResendDto;
import com.aptc.lostandfound.dto.UserSigninDto;
import com.aptc.lostandfound.dto.UserSignupDto;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.repository.UserRepository;
import com.aptc.lostandfound.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<User>> signup(@Valid @RequestBody UserSignupDto signupDto) {
        User savedUser = authService.signup(signupDto);
        savedUser.setPassword(null); // Hide password in response
        ApiResponse<User> response = new ApiResponse<>(201, "User registered successfully", savedUser);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, String>>> verifyOtp(@Valid @RequestBody OtpVerifyDto otpVerifyDto) {
        authService.verifyOtp(otpVerifyDto.getEmail(), otpVerifyDto.getOtpCode());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200, "Account verified successfully", Map.of("result", "Success"));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Map<String, String>>> resendOtp(@Valid @RequestBody OtpResendDto request) {
        authService.resendVerificationOtp(request.getEmail());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200,
                "A new verification code was sent to your email", Map.of("result", "Sent"));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<Map<String, String>>> signin(@Valid @RequestBody UserSigninDto signinDto) {
        authService.signin(signinDto);
        ApiResponse<Map<String, String>> response = new ApiResponse<>(202,
                "A sign-in code was sent to your registered email", Map.of("result", "OTP sent"));
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping("/verify-signin-otp")
    public ResponseEntity<AuthResponseDto> verifySigninOtp(@Valid @RequestBody OtpVerifyDto otpVerifyDto) {
        String token = authService.verifySigninOtp(otpVerifyDto.getEmail(), otpVerifyDto.getOtpCode());
        User user = userRepository.findByEmail(otpVerifyDto.getEmail()).orElseThrow();
        user.setPassword(null);

        AuthResponseDto response = new AuthResponseDto(200, "Signed in successfully", token, user);
        return ResponseEntity.ok(response);
    }
}
