package br.edu.graosapi.dto;

import jakarta.validation.constraints.NotBlank;

// DTO de entrada do login; os campos não podem ser ausentes ou somente espaços.
public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
