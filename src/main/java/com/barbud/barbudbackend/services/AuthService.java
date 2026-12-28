package com.barbud.barbudbackend.services;

import com.barbud.barbudbackend.interfaces.IAuthRepo;
import com.barbud.barbudbackend.requests.LoginRequest;
import com.barbud.barbudbackend.requests.RegisterRequest;
import com.barbud.barbudbackend.responses.LoginResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final IAuthRepo authRepo;
    private final JwtService jwtService;

    public AuthService(IAuthRepo authRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.authRepo = authRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    private boolean passwordValidation(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasCapital = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasCapital = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }

        return hasCapital && hasNumber && hasSpecial;
    }

    public LoginResponse login(LoginRequest request){
        String userPass = authRepo.passwordLookup(request.getEmail()).orElse(null);

        if (passwordEncoder.matches(request.getPassword(), userPass)){
            Long userId = authRepo.userIdLookup(request.getEmail());
            String username = authRepo.usernameLookup(request.getEmail()).orElse(null);

            String accessToken = jwtService.generateAccessToken(userId, request.getEmail());
            String refreshToken = jwtService.generateRefreshToken(userId, request.getEmail());

            LocalDateTime refreshTokenExpiry = LocalDateTime.now().plusDays(30);
            String hashRefreshToken = passwordEncoder.encode(refreshToken);

            authRepo.saveRefreshToken(request.getEmail(), hashRefreshToken, refreshTokenExpiry);

            return new LoginResponse(
                    userId,
                    username,
                    accessToken,
                    refreshToken
            );
        }
        else throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Authorization header");
    }

    public String register(RegisterRequest request){
        if (passwordValidation(request.getPassword())) {
            String hashPass = passwordEncoder.encode(request.getPassword());
            return authRepo.register(request.getEmail(), request.getUsername(), hashPass);
        }
        else return "User couldnt be added.";
    }

    public LoginResponse refresh(String token){

        String email = jwtService.extractEmail(token);
        Long userId = jwtService.extractUserId(token);
        String username = authRepo.usernameLookup(email).orElse(null);

        String savedRefreshToken = authRepo.refreshTokenLookup(email).orElse(null);

        if (!passwordEncoder.matches(token, savedRefreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Authorization header");
        }

        String AccessToken = jwtService.generateAccessToken(userId, email);
        String RefreshToken = jwtService.generateRefreshToken(userId, email);
        LocalDateTime RefreshExpiry = LocalDateTime.now().plusDays(30);

        authRepo.saveRefreshToken(email, RefreshToken, RefreshExpiry);

        return new LoginResponse(
                userId,
                username,
                AccessToken,
                RefreshToken
        );
    }

    public void logout(String token){
        String email = jwtService.extractEmail(token);
        authRepo.logout(email);
    }
}
