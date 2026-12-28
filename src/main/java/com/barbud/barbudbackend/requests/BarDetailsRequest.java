package com.barbud.barbudbackend.requests;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BarDetailsRequest {
    @NotNull
    private Long userId;

    @NotNull
    private Long barId;
}
