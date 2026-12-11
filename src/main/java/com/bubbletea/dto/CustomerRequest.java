package com.bubbletea.dto;

import com.bubbletea.model.CustomerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerRequest(@NotBlank String name, @NotNull CustomerType type) {
}
