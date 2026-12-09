package com.bubbletea.dto;

import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CupRequest(
        @NotBlank String drinkId,
        @NotNull Size size,
        @NotNull Ice ice,
        @NotNull List<String> toppings) {
}
