package com.barbud.barbudbackend.controllers;

import com.barbud.barbudbackend.requests.BarDetailsRequest;
import com.barbud.barbudbackend.requests.CreateBarRequest;
import com.barbud.barbudbackend.requests.UpdateBarRequest;
import com.barbud.barbudbackend.responses.Ingredients;
import com.barbud.barbudbackend.responses.MessageResponse;
import com.barbud.barbudbackend.services.BarService;
import com.barbud.barbudbackend.services.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.barbud.barbudbackend.responses.BarResponse;
import com.barbud.barbudbackend.responses.BarDetailsResponse;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

@RestController
public class BarController {

    private final BarService barService;
    private final JwtService jwtService;

    public BarController(BarService barService, JwtService jwtService) {
        this.barService = barService;
        this.jwtService = jwtService;
    }

    @GetMapping("/bar/ingredients")
    public List<Ingredients> allIngredients() {
        return barService.getAllIngredients();
    }

    @PostMapping("/bar/create")
    public MessageResponse createBar(@Valid @RequestBody CreateBarRequest request) {
        String response = barService.createBarWithIngredients(request);
        return new MessageResponse(response);
    }

    @PostMapping("/bar/my-bars")
    public List<BarResponse> getMyBars(@Valid @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);
        Long userId = jwtService.extractUserId(token);

        return barService.getAllBarsByUserId(userId);
    }

    @PostMapping("/bar/details")
    public BarDetailsResponse getBarDetails(@Valid @RequestBody BarDetailsRequest request) {
        return barService.getBarDetails(request);
    }

    @PutMapping("/bar/update")
    public MessageResponse updateBar(@Valid @RequestBody UpdateBarRequest request) {
        String response = barService.updateBar(request);
        return new MessageResponse(response);
    }

    private String extractToken(String authHeader) {
        if (!authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Authorization header");
        }
        return authHeader.substring(7); // length of "Bearer "
    }
}
