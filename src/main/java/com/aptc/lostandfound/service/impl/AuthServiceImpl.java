/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service.impl;

import com.aptc.lostandfound.dto.UserSigninDto;
import com.aptc.lostandfound.dto.UserSignupDto;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.repository.UserRepository;
import com.aptc.lostandfound.service.AuthService;
import com.aptc.lostandfound.service.OtpEmailService;
import com.aptc.lostandfound.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.security.SecureRandom;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private OtpEmailService otpEmailService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Override
    @Transactional
    public User signup(UserSignupDto signupDto) {
        if (userRepository.existsByEmail(signupDto.getEmail())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Email is already in use");
        }

        User user = new User();
        user.setEmail(signupDto.getEmail());
        user.setFirstName(signupDto.getFirstName());
        user.setLastName(signupDto.getLastName());
        user.setFullName(signupDto.getFirstName().trim() + " " + signupDto.getLastName().trim());
        user.setPassword(passwordEncoder.encode(signupDto.getPassword()));
        user.setPhoneNumber(signupDto.getPhoneNumber());
        user.setAddress(signupDto.getAddress());
        user.setAdmin(false);
        user.setBanned(false);
        user.setEnabled(false);
        user.setRole("USER");

        // Generate 6-digit OTP for account verification
        String otp = generateOtp();
        user.setOtpCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(15)); // Valid for 15 mins

        User savedUser = userRepository.save(user);
        otpEmailService.sendVerificationCode(savedUser.getEmail(), otp);
        return savedUser;
    }

    @Override
    public boolean verifyOtp(String email, String otpCode) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with email: " + email));

        if (user.getOtpCode() != null && user.getOtpCode().equals(otpCode)) {
            if (user.getOtpExpiry() != null && user.getOtpExpiry().isAfter(LocalDateTime.now())) {
                user.setOtpCode(null);
                user.setOtpExpiry(null);
                user.setVerified(true);
                user.setEnabled(true);
                userRepository.save(user);
                return true;
            } else {
                throw new IllegalArgumentException("OTP has expired");
            }
        }
        throw new IllegalArgumentException("Invalid OTP code");
    }

    @Override
    @Transactional
    public void resendVerificationOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with email: " + email));
        if (user.isVerified()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Account is already verified");
        }

        String otp = generateOtp();
        user.setOtpCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);
        otpEmailService.sendVerificationCode(user.getEmail(), otp);
    }

    private String generateOtp() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    @Override
    @Transactional
    public void signin(UserSigninDto signinDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(signinDto.getEmail(), signinDto.getPassword())
        );

        User user = userRepository.findByEmail(signinDto.getEmail())
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found"));

        if (user.isBanned() || !user.isEnabled() || !user.isVerified()) {
            throw new org.springframework.security.authentication.DisabledException("Account is not active");
        }

        String otp = generateOtp();
        user.setLoginOtpCode(otp);
        user.setLoginOtpExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);
        otpEmailService.sendLoginCode(user.getEmail(), otp);
    }

    @Override
    @Transactional
    public String verifySigninOtp(String email, String otpCode) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with email: " + email));
        if (!user.isEnabled() || !user.isVerified() || user.isBanned()) {
            throw new org.springframework.security.authentication.DisabledException("Account is not active");
        }
        if (user.getLoginOtpCode() == null || !user.getLoginOtpCode().equals(otpCode)) {
            throw new IllegalArgumentException("Invalid sign-in OTP");
        }
        if (user.getLoginOtpExpiry() == null || !user.getLoginOtpExpiry().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Sign-in OTP has expired");
        }

        user.setLoginOtpCode(null);
        user.setLoginOtpExpiry(null);
        userRepository.save(user);
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(), java.util.Collections.emptyList());
        return jwtUtils.generateToken(userDetails);
    }
}
