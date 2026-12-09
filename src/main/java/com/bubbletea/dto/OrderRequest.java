package com.bubbletea.dto;

import jakarta.validation.constraints.NotNull;

public record OrderRequest(@NotNull Long customerId) {
}
