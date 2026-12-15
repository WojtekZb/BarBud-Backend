package com.barbud.barbudbackend.controllers;

import com.barbud.barbudbackend.requests.LoginRequest;
import com.barbud.barbudbackend.requests.RefreshRequest;
import com.barbud.barbudbackend.requests.RegisterRequest;
import com.barbud.barbudbackend.responses.LoginResponse;
import com.barbud.barbudbackend.services.AuthService;
import com.barbud.barbudbackend.services.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("auth/refresh")
    public LoginResponse refresh(@Valid @RequestHeader("Authorization") String authHeader){
        String token = extractToken(authHeader);

        if (!jwtService.isTokenValid(token)
                || !"refresh".equals(jwtService.extraxtTokenType(token))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        return authService.refresh(token);
    }

    @PostMapping("auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }

    @PostMapping("/auth/register")
    public LoginResponse register(@Valid @RequestBody RegisterRequest request) {
        String step1 = authService.register(request);

        if (!"User added".equals(step1)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Authorization header");
        }

        LoginRequest loginRequest = new LoginRequest(
                request.getEmail(),
                request.getPassword()
        );
        return authService.login(loginRequest);
    }

    private String extractToken(String authHeader) {
        if (!authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Authorization header");
        }
        return authHeader.substring(7); // length of "Bearer "
    }
}
