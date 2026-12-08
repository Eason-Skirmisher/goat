package com.bubbletea;

public record ErrorResponse(int status, String error, String message) {
}
