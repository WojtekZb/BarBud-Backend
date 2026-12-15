package com.barbud.barbudbackend.requests;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MyBarsRequest {

    @NotNull
    private Long userId;
}
