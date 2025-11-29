package com.CarSales.controller;

import com.CarSales.Util.CookieUtil;
import com.CarSales.config.Security.JwtTokenProvider;
import com.CarSales.dto.ApiResponse;
import com.CarSales.dto.LoginRequest;
import com.CarSales.dto.RegisterRequest;
import com.CarSales.dto.UserInfoDto;
import com.CarSales.entity.User;
import com.CarSales.service.AuthService;
import com.CarSales.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserService userService;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider tokenProvider;
    @Autowired
    private CookieUtil cookieUtil;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Authentication authentication = authService.authenticateUser(loginRequest);

        User userPrincipal = (User) authentication.getPrincipal();

        // Generate tokens
        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(authentication);

        // Set cookies
        cookieUtil.createAccessTokenCookie(response, accessToken);
        cookieUtil.createRefreshTokenCookie(response, refreshToken);

        return ResponseEntity.ok(new UserInfoDto(userPrincipal.getId(), userPrincipal.getEmail(), userPrincipal.getRoles(),accessToken));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest, HttpServletRequest request) {
        if (userService.existsByEmail(registerRequest.getEmail())) {
            ApiResponse<?> response = ApiResponse
                    .error("Registration failed.", List.of("Email is already in use!"));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            userService.saveUser(registerRequest);
            ApiResponse<?> response = ApiResponse
                    .success(null, "User registered successfully!");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse<?> response = ApiResponse
                    .error("An internal error occurred, Pleas refresh try again with correct information.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        Optional<String> refreshTokenOpt = CookieUtil.readCookie(request, "refreshToken");

        if (refreshTokenOpt.isPresent() && tokenProvider.validateRefreshToken(refreshTokenOpt.get())) {
            String refreshToken = refreshTokenOpt.get();
            String username = tokenProvider.getUsernameFromJWT(refreshToken, tokenProvider.getJwtRefreshSecretKey()); // Add getter for refresh key

            // Re-create Authentication object from user details
            Optional<User> userDetails = userService.findByEmail(username);
            Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.get().getAuthorities());

            // Issue a new access token ONLY
            String newAccessToken = tokenProvider.generateAccessToken(authentication);
            cookieUtil.createAccessTokenCookie(response, newAccessToken);

            return ResponseEntity.ok().build();
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token.");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(HttpServletResponse response) {
        cookieUtil.clearCookie(response, "accessToken");
        cookieUtil.clearCookie(response, "refreshToken");
        return ResponseEntity.ok("Logout successful");
    }


    public record PasswordResetRequest(String email) {}
    public record PasswordResetConfirmRequest(String token, String newPassword) {}

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<?>> forgotPassword(@RequestBody PasswordResetRequest request) {
        userService.generatePasswordResetToken(request.email());
        return ResponseEntity.ok(ApiResponse.success(null, "If an account with that email exists, a password reset link has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(@RequestBody PasswordResetConfirmRequest request) {
        try {
            userService.resetPassword(request.token(), request.newPassword());
            return ResponseEntity.ok(ApiResponse.success(null, "Password has been reset successfully."));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("Reset Failed", List.of(e.getMessage())));
        }
    }


    private String extractClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        } else {
            return xfHeader.split(",")[0];
        }
    }
}
