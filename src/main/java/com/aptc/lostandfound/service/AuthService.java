/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import com.aptc.lostandfound.dto.UserSignupDto;
import com.aptc.lostandfound.dto.UserSigninDto;
import com.aptc.lostandfound.entity.User;

public interface AuthService {
    User signup(UserSignupDto signupDto);
    boolean verifyOtp(String email, String otpCode);
    void resendVerificationOtp(String email);
    void signin(UserSigninDto signinDto);
    String verifySigninOtp(String email, String otpCode);
}
